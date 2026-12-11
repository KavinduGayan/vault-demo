#!/bin/sh
# Puts the demo key-value pairs into Vault. Safe to re-run.
set -e

# Dev mode already has a KV (key-value) store mounted at "secret/".
# Save three key-value pairs under the path secret/vault-demo:
vault kv put secret/vault-demo \
  db.username=demo_user \
  db.password='S3cr3t-From-Vault!' \
  api.key=sk-1234567890

echo ">> Done. Vault UI: http://localhost:8200  (token: root)"
