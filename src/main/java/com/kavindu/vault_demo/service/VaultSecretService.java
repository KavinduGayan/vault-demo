package com.kavindu.vault_demo.service;

import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultKeyValueOperations;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import java.util.Map;

/**
 * Save and read key-value pairs in Vault whenever you need them.
 * VaultTemplate is created for you by Spring Cloud Vault.
 */
@Service
public class VaultSecretService {

    private final VaultKeyValueOperations kv;

    public VaultSecretService(VaultTemplate vaultTemplate) {
        // "secret" is the KV store in Vault (version 2 in dev mode)
        this.kv = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);
    }

    /** Save key-value pairs at a path, e.g. path "vault-demo/payment". */
    public void save(String path, Map<String, Object> pairs) {
        kv.put(path, pairs);
    }

    /** Read all key-value pairs at a path, or null if there are none. */
    public Map<String, Object> readAll(String path) {
        VaultResponse response = kv.get(path);
        return response == null ? null : response.getData();
    }

    /** Read one value, e.g. readValue("vault-demo", "db.password"). */
    public Object readValue(String path, String key) {
        Map<String, Object> pairs = readAll(path);
        return pairs == null ? null : pairs.get(key);
    }
}
