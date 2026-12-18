# گزارش وضعیت GitHub، PR و Release — Hana Math 3.0.0

- مخزن: https://github.com/aresmaeily2/RIAZI-YAR
- شاخه کاری: `feat/hana-math-v3.0.0`
- شاخه مبنا: `master` در `a020776`
- تاریخ گزارش: 2026-12-18

## وضعیت چه چیزی واقعاً ثبت شده است

| مرحله | وضعیت | شاهد |
|---|---|---|
| بررسی زنده مخزن | انجام شد | شاخه در ابتدا تک‌کامیت یتیم بدون merge-base با `master` بود |
| حل اختلاف با `master` (۲ کامیت) | انجام شد بدون بازنویسی تاریخچه | `git merge -s ours --allow-unrelated-histories origin/master` → `0a13df4`؛ سپس `LICENSE` از master → `5a98100`. اکنون merge-base = `a020776` و شاخه ۰ عقب است |
| Force push / بازنویسی تاریخچه | انجام نشد | — |
| Push شاخه | انجام شد | `fe9737f..` روی `origin/feat/hana-math-v3.0.0` |
| CI روی شاخه | **موفق** | https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50277310446 (هر دو Job) |
| CI روی شاخه (اجرای قبلی) | موفق | https://github.com/aresmaeily2/RIAZI-YAR/actions/runs/50276896127 |
| Secret در مخزن | یافت نشد | `gh secret list` خالی؛ `.gitignore` شامل `owner-panel/data/` |
| PR رسمی به `master` | ساخته شد | https://github.com/aresmaeily2/RIAZI-YAR/pull/2 (باز) |
| Merge به `master` | **انجام نشده — نیازمند تأیید صریح مالک** | — |
| تگ `v3.0.0` | **ایجاد نشده** | — |
| GitHub Release `v3.0.0` | **ایجاد نشده** | — |
| Release امضاشده APK/AAB | **BLOCKED_OWNER_INPUT** | Secretهای `KEYSTORE_BASE64`، `KEYSTORE_PASSWORD`، `KEY_ALIAS`، `KEY_PASSWORD` تعریف نشده‌اند |
| APK debug قابل دانلود در Release | موجود نیست (فقط Artifact موقت Actions) | Artifact `hana-math-v3.0.0-artifacts` |

## کامیت‌های شاخه نسبت به `master`
```
(full list: git log --oneline master..feat/hana-math-v3.0.0)
```
- `0a13df4` اتصال تاریخچه master به شاخه
- `5a98100` افزودن LICENSE از master
- `f13887e` testTag و اصلاح اسکرول تست Compose
- `38273c4` CI: رمزگشایی keystore، بررسی امضا، مهار ANR، گزارش امضا
- `8d1446d` پنل مالک: FileStore پایدار + تست‌ها + gitignore
- `307ee85` ابزار ممیزی مستقل محتوا `tools/audit_content.py`
- `300635c` اصلاح workflow (انتقال بررسی keystore به shell)
- `fe9737f` حذف drawable بی‌استفاده `ic_mascot_owl.xml`
- کامیت مستندات (این سری فایل‌ها)

## محدودیت‌ها
- Release نهایی بدون امضای مالک ممکن نیست. انتشار APK unsigned به‌عنوان نسخه نهایی ممنوع است.
- لینک دانلود Release واقعی وجود ندارد چون Release ساخته نشده است.
