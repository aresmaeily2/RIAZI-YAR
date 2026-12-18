# گزارش ساخت (Build) — Hana Math 3.0.0

- مخزن: https://github.com/aresmaeily2/RIAZI-YAR
- شاخه: `feat/hana-math-v3.0.0`
- اجرای CI مرجع: https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50277310446 (commit `fe9737f9e36bd61b5a5c5330c00fb01ccb2ebd23`) — **موفق، هر دو Job**
- اجرای موفق پیشین: https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50276896127 (commit `300635c`)

## محیط CI (`.github/workflows/android_native_ci.yml`)
- JDK 17 (Temurin)، Android SDK 35، Gradle 8.10.2 (wrapper)، NDK لازم نیست.
- محل ساخت: GitHub Actions (روی این رایانه Java/Gradle/Android SDK نصب نیست و ساخت فقط در CI انجام شد).

## گام‌های اجراشده و نتیجه در اجرای 50277310446
| گام | نتیجه |
|---|---|
| JUnit Unit Tests (`InteractionValidatorTest`، ۷ تست) | PASS — `tests="7" failures="0" errors="0" skipped="0"` |
| Owner Panel 8-Digit Security & HTTP API Tests (۷ تست) | PASS |
| Android Lint (debug) | PASS — **۰ خطا، ۱۸ هشدار** (`DefaultLocale` ۱، `GradleDependency` ۱۰، `ModifierParameter` ۲، `ObsoleteLintCustomCheck` ۳، `OldTargetApi` ۱، `UnusedResources` ۱) |
| Assemble Debug | PASS |
| Assemble Release | PASS (بدون امضا، چون Secretها تعریف نشده‌اند) |
| Bundle Release (AAB) | PASS (بدون امضا) |
| آپلود Artifactها | PASS |

## خروجی‌های ساخت (Artifact `hana-math-v3.0.0-artifacts`)
| فایل | حجم | SHA-256 |
|---|---|---|
| `app-debug.apk` | 12,197,774 بایت (۱۱.۶ MB) | `33adabfe037ae6d93c7a4a30b776ff1b4e4582caf3ff50267cb3be28344623e1` |
| `app-release-unsigned.apk` | 3,108,461 بایت (۲.۹۶ MB) | `40f3efc1de42ce4fc691f75075d52d177a719b7e2c50c450ca30f460acfbd591` |
| `app-release.aab` | 5,244,333 بایت (۵.۰ MB) | `df6250ad131abb2b4e20d0a060352e5f546720eccdb0c05795ee27a7ad2a3b38` |

این فایل‌ها الان در Artifactهای Actions هستند، نه در GitHub Release.

## امضا
- `gh secret list -R aresmaeily2/RIAZI-YAR` خالی است: `KEYSTORE_BASE64`، `KEYSTORE_PASSWORD`، `KEY_ALIAS`، `KEY_PASSWORD` وجود ندارند.
- در نتیجه خروجی Release **unsigned** است و طبق قوانین، به‌عنوان نسخه نهایی منتشر نمی‌شود.
- گام «Sign release APK/AAB + apksigner verify» در workflow آماده است و پس از تعریف Secretها فایل امضاشده می‌سازد و `apksigner_verify.txt` را در Artifact `hana-math-v3.0.0-signing-report` می‌گذارد. این مسیر امضا هنوز اجرا نشده است.

## دانلود و نصب
- `app-debug.apk` ساخته شده، اما **نصب و اجرای واقعی آن روی دستگاه فیزیکی انجام نشده**؛ فقط APK debug در شبیه‌ساز CI نصب و تست شده است.
- خطای ANR «Pixel Launcher isn't responding» که در اجرای قبلی روی اسکرین‌شات افتاده بود با `settings put global hide_error_dialogs 1` در اسکریپت CI مهار شد؛ در اسکرین‌شات اجرای جدید دیالوگ ANR دیده نمی‌شود.
