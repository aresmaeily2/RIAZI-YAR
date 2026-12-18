# Owner Panel Security Report — 2026-12-18

## Change
In-memory `Map`s for challenges, grants, sessions, rate/lockout state and the audit log were replaced with durable SQLite storage (`owner-panel/server/persistentStore.mjs`, Node built-in `node:sqlite`, no third-party dependency). Default DB: `owner-panel/data/owner-gate.sqlite` (git-ignored, chmod 600), override with `OWNER_PANEL_DB`.

## Controls and evidence (local run, Node v22.23.5, `npm test` → 11 pass / 0 fail)

| Requirement | Implementation | Test |
|---|---|---|
| Code exactly 8 digits, server-generated | `crypto.randomInt(10_000_000, 100_000_000)` | #1, #2 |
| 6-digit code rejected | regex `^\d{8}$` | #2 |
| Salted hash only | scrypt + 16-byte salt; plaintext never persisted | #1, P5 |
| Expiry ≤ 15 min | `CODE_TTL_MS = 900000` | #3 |
| Single use | `consumed` flag persisted | #3, P2 |
| Max 3 failed attempts + lockout | challenge invalidated, actor locked 15 min | #4, P3 |
| Rate limiting | 4 requests / 10 min then lockout | P4 |
| CSRF | per-session token; only SHA-256 hash stored; 12 h session TTL | #4, P1, P6 |
| Push only with owner grant | single-use grant, 10 min, branch-bound | #4, P2 |
| No secrets in logs/DB | redaction of `ghp_/github_pat_` tokens and 8-digit codes; raw DB scan | P5 |
| State survives restart | engine re-opened on same DB file | P1–P4 |

## Remaining
- HTTPS termination and owner delivery channel for the code (currently returned once in the API response) must be decided before production exposure.
- CI confirmation pending push (workflow now installs Node 22).
