package com.kavindu.vault_demo;

import com.kavindu.vault_demo.service.VaultSecretService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs without Vault: Vault is disabled and VaultSecretService is mocked. */
@SpringBootTest
@AutoConfigureMockMvc
class VaultDemoApplicationTests {

	@MockitoBean
	VaultSecretService vault;

	@Autowired
	MockMvc mvc;

	@Test
	void startupValuesComeFromProperties() throws Exception {
		mvc.perform(get("/api/startup-values"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$['db.username']").value("test_user"));
	}

	@Test
	void readsAllPairsAtPath() throws Exception {
		when(vault.readAll("vault-demo/payment")).thenReturn(Map.of("merchantId", "M-1"));

		mvc.perform(get("/api/secrets/vault-demo/payment"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.merchantId").value("M-1"));
	}

	@Test
	void readsOneValue() throws Exception {
		when(vault.readValue("vault-demo", "api.key")).thenReturn("sk-1");

		mvc.perform(get("/api/secrets/vault-demo").param("key", "api.key"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$['api.key']").value("sk-1"));
	}

	@Test
	void missingPathIs404() throws Exception {
		mvc.perform(get("/api/secrets/nothing-here"))
				.andExpect(status().isNotFound());
	}
}
