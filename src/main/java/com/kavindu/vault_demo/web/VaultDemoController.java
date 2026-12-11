package com.kavindu.vault_demo.web;

import com.kavindu.vault_demo.service.VaultSecretService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class VaultDemoController {

    // WAY 1: loaded from Vault once, at startup, like any normal property
    @Value("${db.username}")
    private String dbUsername;

    @Value("${db.password}")
    private String dbPassword;

    // WAY 2: read from Vault whenever you call it
    private final VaultSecretService vault;

    public VaultDemoController(VaultSecretService vault) {
        this.vault = vault;
    }

    /** Values injected at startup with @Value. */
    @GetMapping("/startup-values")
    public Map<String, String> startupValues() {
        return Map.of("db.username", dbUsername, "db.password", dbPassword);
    }

    /** Save key-value pairs: PUT /api/secrets/vault-demo/payment  {"key":"value"} */
    @PutMapping("/secrets/{*path}")
    public Map<String, Object> save(@PathVariable String path, @RequestBody Map<String, Object> pairs) {
        vault.save(clean(path), pairs);
        return Map.of("saved", clean(path));
    }

    /** Read all pairs at a path: GET /api/secrets/vault-demo */
    @GetMapping("/secrets/{*path}")
    public ResponseEntity<Map<String, Object>> read(@PathVariable String path,
                                                    @RequestParam(required = false) String key) {
        if (key != null) {
            Object value = vault.readValue(clean(path), key);
            return value == null ? ResponseEntity.notFound().build()
                    : ResponseEntity.ok(Map.of(key, value));
        }
        Map<String, Object> pairs = vault.readAll(clean(path));
        return pairs == null || pairs.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(pairs);
    }

    private static String clean(String path) {
        return path.startsWith("/") ? path.substring(1) : path;
    }
}
