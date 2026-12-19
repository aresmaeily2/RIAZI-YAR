# گزارش امنیت پنل مالک — Hana Math 3.0.0

- مخزن: https://github.com/aresmaeily2/RIAZI-YAR — شاخه `feat/hana-math-v3.0.0`
- مسیر: `owner-panel/`
- تاریخ بررسی: 2026-12-18

## وضعیت چه چیزی واقعاً آزمایش شد

| مورد | شاهد | وضعیت |
|---|---|---|
| کد دقیقاً ۸ رقمی (۱۰٬۰۰۰٬۰۰۰ تا ۹۹٬۹۹۹٬۹۹۹) | تست ۱ و ۲ در `owner-panel/tests/ownerPanelSecurity.test.mjs`؛ `crypto.randomInt(10_000_000, 100_000_000)` در `authGateEngine.mjs` | PASS |
| رد کد ۶ رقمی | تست ۲ (کد `123456` → `INVALID_FORMAT_MUST_BE_8_DIGITS`) و تست HTTP (۴۰۰) | PASS |
| ذخیره فقط salt + scrypt hash (۶۴ بایت هگز) | تست ۱؛ کد خام هرگز در شیء ذخیره‌شده یا در فایل پایدار نیست | PASS |
| انقضای ۱۵ دقیقه | تست ۳ (`CODE_TTL_MS = 15 * 60 * 1000`) | PASS |
| یک‌بارمصرف بودن کد و مجوز Push | تست ۳ و ۶ (استفاده دوم → `CODE_ALREADY_USED` / رد grant) | PASS |
| حداکثر ۳ تلاش ناموفق + قفل موقت ۱۵ دقیقه | تست ۴ و ۶ | PASS |
| Rate limiting (۴ درخواست در ۱۰ دقیقه) | پیاده‌سازی `MAX_REQUESTS_PER_WINDOW` در `authGateEngine.mjs` | PASS (کد) |
| محافظت CSRF | HMAC-SHA256 با راز ۳۲ بایتی؛ تست ۴ (توکن نامعتبر → ۴۰۳) | PASS |
| مسدود بودن Push بدون تأیید مالک | تست ۴ و ۵ (HTTP ۴۰۳) | PASS |
| پاک‌سازی کد و توکن از تاریخچه | `redactSecrets` + تست ۴ (تاریخچه کد ۸ رقمی و `github_pat_` ندارد) | PASS |
| **پایداری پس از Restart سرور** | `server/persistentStore.mjs` (FileStore اتمیک با مجوز 0600) + تست‌های ۶ و ۷ | **PASS (افزوده‌شده در این دوره)** |
| پاک‌سازی رکوردهای منقضی | `_prune` با دوره نگهداری ۲۴ ساعت پس از انقضا؛ سقف ۵۰۰ نشست و ۲۰۰۰ رکورد تاریخچه؛ تست ۷ | PASS |

اجرای واقعی محلی (2026-12-18، Node v24.20.0): `cd owner-panel && npm test` → **۷ تست، ۷ قبول، ۰ رد**.
در CI نیز گام «Run Owner Panel 8-Digit Security & HTTP API Tests» اجرا می‌شود.

## تغییر این دوره

پیش‌تر چالش‌ها، نشست‌ها، مجوزها، وضعیت قفل و تاریخچه فقط در `Map`های حافظه بودند و با Restart از بین می‌رفتند. اکنون:

- `persistentStore.mjs`: ذخیره‌سازی JSON اتمیک (فایل موقت + rename) با مجوز 0600، بارگذاری با بازیابی فایل خراب.
- `OwnerAuthGateEngine({ store })`: بارگذاری حالت در سازنده، ذخیره در هر رویداد و هر نشست، پاک‌سازی دوره‌ای.
- `server/index.mjs`: مسیر پیش‌فرض `owner-panel/data/owner-panel-state.json` (در `.gitignore`) یا متغیر محیطی `OWNER_PANEL_STORE`.

## محدودیت‌های باقی‌مانده

1. مسیر `/api/auth/history` بدون احراز هویت پاسخ می‌دهد (فقط داده پاک‌سازی‌شده). پیشنهاد: محدود کردن به نشست مالک.
2. ذخیره‌سازی فایل JSON برای یک سرور محلی تک‌نمونه مناسب است؛ برای چند نمونه هم‌زمان به پایگاه داده مشترک نیاز است.
3. اتصال واقعی به GitHub در `executeCallback` فقط وقتی `GITHUB_TOKEN` در محیط باشد کار می‌کند؛ هیچ توکنی در مخزن یا کد نیست (بررسی `gh secret list`: هیچ Secretی تعریف نشده).
