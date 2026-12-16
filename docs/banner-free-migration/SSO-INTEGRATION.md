# Central authentication integration (not deployed)

Use a central identity provider with short-lived, audience-bound credentials. Each module must verify identity server-side and map the immutable employee identifier to its existing enabled user and module permissions. Never trust roles or employee IDs supplied by browser JavaScript.

## Migration gates
1. Inventory current live authentication implementations for all six modules, including guest rules, password hashing, registration and session expiry.
2. Choose identity provider and enrollment process. Do not export passwords or password hashes to GitHub or the browser.
3. Implement server-side verification in an isolated Grill staging deployment. Preserve existing login until migration is tested.
4. Test disabled accounts, cross-module token replay, role escalation, expiry, logout, guest access, and audit logging.
5. Add remaining modules only after pilot acceptance. Central logout must revoke or invalidate module sessions.
6. Android biometric authentication may unlock a securely stored session; it does not replace server-side authorization.

## Blockers
No direct Apps Script deployment access is available through the current GitHub connection. Current live module source and identity-provider configuration must be verified before implementation. No fake login screen or client-only authorization is to be deployed.

Existing module links, permissions, databases and version numbers remain unchanged.
