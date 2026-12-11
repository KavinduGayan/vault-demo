# Vault Demo: save and read key-value pairs

A minimal Spring Boot project showing two things:

1. **How to put key-value pairs into HashiCorp Vault**
2. **How to read them from your app**, at startup or whenever you need them

## The idea

Vault stores secrets as **key-value pairs under a path**, like a folder of maps:

```
secret/                      <- the KV store
└── vault-demo               <- a path
    ├── db.username = demo_user
    ├── db.password = S3cr3t-From-Vault!
    └── api.key     = sk-1234567890
```

## Step 1: start Vault and save the pairs

You need Docker Desktop running.

```bash
docker compose up -d
```

This starts Vault and runs `vault/init.sh`, which saves the pairs with one command:

```bash
vault kv put secret/vault-demo db.username=demo_user db.password='S3cr3t-From-Vault!' api.key=sk-1234567890
```

Other useful commands (run them inside the container):

```bash
docker exec vault vault kv get secret/vault-demo                    # show all pairs
docker exec vault vault kv get -field=api.key secret/vault-demo     # show one value
docker exec vault vault kv patch secret/vault-demo api.key=sk-NEW   # change one value
```

Or use the UI: http://localhost:8200, sign in with token `root`, open **secret/ → vault-demo**.

## Step 2: read them in Spring Boot

`application.yaml` connects the app to Vault:

```yaml
spring:
  application:
    name: vault-demo        # -> reads secret/vault-demo
  config:
    import: vault://        # load Vault at startup
  cloud:
    vault:
      uri: http://localhost:8200
      token: root
```

### Way 1: at startup, with `@Value`

Every pair in `secret/vault-demo` becomes a normal Spring property:

```java
@Value("${db.password}")
private String dbPassword;
```

Simple, but the value is read once. If you change it in Vault, restart the app.

### Way 2: whenever you need it, with `VaultTemplate`

See `service/VaultSecretService.java`:

```java
VaultKeyValueOperations kv = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);

kv.put("vault-demo/payment", Map.of("apiSecret", "abc"));    // save
Map<String, Object> pairs = kv.get("vault-demo/payment").getData();  // read
```

This always gets the current value from Vault, so changes show up without a restart.

## Step 3: run the app and try it

```bash
./mvnw spring-boot:run
```

Run the requests in `requests.http` (IntelliJ), or with curl:

```bash
curl localhost:8080/api/startup-values                          # Way 1

curl -X PUT localhost:8080/api/secrets/vault-demo/payment \
     -H "Content-Type: application/json" \
     -d '{"merchantId":"M-1001","apiSecret":"my-payment-secret"}'  # save

curl localhost:8080/api/secrets/vault-demo/payment              # read all pairs
curl "localhost:8080/api/secrets/vault-demo/payment?key=apiSecret"  # read one value
```

**Try this:** change `api.key` with `vault kv patch` (above), then call
`/api/secrets/vault-demo?key=api.key` again. Way 2 shows the new value
straight away; Way 1 only after a restart.

## Note

Vault runs in **dev mode** here: data is kept in memory (lost when the container
stops) and the token is `root`. That's fine for learning, not for production.
