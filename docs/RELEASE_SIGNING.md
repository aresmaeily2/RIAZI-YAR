# Release signing — Hana Math 3.0.0

Status 2026-12-20: pipeline ready; production key not yet provided (owner). Test builds use a throw-away key (`owner_test_build.yml`).

## One-time: create the production key (owner, on a trusted computer)
```
keytool -genkeypair -v -keystore hana-release.jks -alias hana -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=Hana Math, O=RIAZI-YAR, C=IR"
base64 -w0 hana-release.jks > hana-release.b64
```
Keep `hana-release.jks` and both passwords in two offline backups. Losing the key means future versions cannot update installed apps. Never commit it.

## GitHub secrets (Settings → Secrets and variables → Actions)
| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | contents of `hana-release.b64` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | `hana` |
| `KEY_PASSWORD` | key password |

## What CI does when the secrets exist (`android_native_ci.yml`)
1. Decodes the keystore to `$RUNNER_TEMP` (chmod 600, never printed).
2. `assembleRelease bundleRelease` for both flavours, signed via `signingConfigs.release` (`app/build.gradle.kts`, reads env only), R8 + resource shrinking on.
3. For every release APK: `apksigner verify --verbose --print-certs` and `zipalign -c -P 16 4`; for every AAB: `jarsigner -verify`. Output in artifact `apksigner_verify.txt`.
4. SHA-256 of every APK/AAB in the artifacts.
Without the secrets the release outputs are unsigned and CI writes a warning (`BLOCKED_OWNER_INPUT`).

## Release (only after the owner's decision)
Merge PR → tag `v3.0.0` on the merge commit → CI on the tag → GitHub Release with
`app-offline-release.apk`, `app-online-release.apk`, `app-offline-release.aab`, `app-online-release.aab`, `SHA256SUMS.txt`, release notes.
Note: apps installed from the owner-test builds (test key) must be uninstalled before installing the production-signed build.
