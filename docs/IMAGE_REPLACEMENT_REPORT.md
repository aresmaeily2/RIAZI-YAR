# گزارش جایگزینی و وضعیت تصاویر — Hana Math 3.0.0

| مورد | وضعیت | شاهد |
|---|---|---|
| ماسکوت قدیمی جغد در کد | حذف شد (بدون ارجاع بود) | `git show fe9737f` |
| شخصیت اصلی هانا | ۱۰ تصویر PNG در `drawable-nodpi`، نمایش در `HanaMascotCard` | `HanaMascotCard.kt`، تست واحد |
| آیکون‌های لانچر | `mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher.png` اضافه شده | شاخه نسبت به `master` |
| ابزارهای آموزشی اصلی | حفظ شده‌اند: `ic_apple_counter`, `ic_cube_block`, `ic_star_reward` | تست واحد + grep |
| ترازوی دوکفه‌ای، محور اعداد، چوب‌خط، ارزش مکانی، ساعت، هندسه | در `InteractionRouter.kt` به‌صورت Canvas/Compose پیاده‌سازی شده‌اند | `app/src/main/java/.../ui/interactions/InteractionRouter.kt` |
| تصاویر اختصاصی ۳۹ درس | ساخته نشده | `docs/VISUAL_CONTENT_AUDIT.md` |

هیچ تصویر تزئینی نامرتبط به‌جای ابزار آموزشی قرار داده نشد و هیچ‌کدام از اشیای آموزشی اصلی حذف نشد.
