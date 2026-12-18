# ممیزی محتوای دیداری — Hana Math 3.0.0

## تصاویر هانا

| فایل | مسیر | حجم | استفاده |
|---|---|---|---|
| `hana_happy_welcome.png` | `app/src/main/res/drawable-nodpi/` | ۷۵ KB | `HanaPose.HAPPY_WELCOME` در `HanaMascotCard` |
| `hana_thinking.png` | همان | ۷۵ KB | `HanaPose.THINKING` |
| `hana_surprised.png` | همان | ۷۳ KB | `HanaPose.SURPRISED` |
| `hana_explaining.png` | همان | ۵۸ KB | `HanaPose.EXPLAINING` (صفحه درس) |
| `hana_counting.png` | همان | ۶۹ KB | `HanaPose.COUNTING` |
| `hana_solving.png` | همان | ۷۷ KB | `HanaPose.SOLVING` (تمرین مستقل) |
| `hana_manipulatives.png` | همان | ۶۲ KB | `HanaPose.MANIPULATIVES` |
| `hana_celebrating.png` | همان | ۶۸ KB | `HanaPose.CELEBRATING` (پاسخ درست) |
| `hana_guiding_error.png` | همان | ۶۰ KB | `HanaPose.GUIDING_ERROR` (خطای اول) |
| `hana_try_again.png` | همان | ۷۵ KB | `HanaPose.TRY_AGAIN` (خطای دوم) |

- هر ده فایل PNG واقعی با امضای معتبر هستند (تست `tenHanaImagesAndPreservedEducationalDrawables_existAndAreValidPngs`).
- در اسکرین‌شات واقعی شبیه‌ساز (Artifact اجرای `48490583330` → `emulator_evidence/01_home_welcome_hana.png`) تصویر هانا کنار پیام خوشامد دیده می‌شود.
- **ناهماهنگی هویت**: تصویر `hana_happy_welcome.png` دختری با موی کوتاه فرفری قهوه‌ای، گل سفید روی مو و بلوز صورتی ستاره‌دار است. این با توضیح قفل چهره در پرامپت‌های ویدیو (موی بلند تا سینه، هدبند بنفش) یکی نیست. یکسان‌سازی باید با تصویر مرجع مالک انجام شود.

## آیکون ساخته‌شده قدیمی

- `app/src/main/res/drawable/ic_mascot_owl.xml` در هیچ فایل Kotlin یا XML برنامه ارجاعی نداشت (grep = ۰). در این دوره حذف شد (کامیت `fe9737f`).
- `ic_apple_counter.xml`، `ic_cube_block.xml` و `ic_star_reward.xml` حفظ شده‌اند و در ابزارهای آموزشی استفاده می‌شوند.

## مدل‌های دیداری درس‌ها

- هر ۳۹ درس یک `visual_model_type` دارد (۳۵ نوع متمایز).
- `LessonVisualModelView.kt` مدل تعاملی رسم‌شده با Compose برای این نوع‌ها دارد: `sorting_groups`, `color_shape_pattern`, `ordered_sequence`, `geometric_pattern`, `spatial_grid`, `analog_clock_face`, `geometry_shapes`, `polygon_sides_vertices`, `symmetry_grid`, `ten_frame_bundle`, `ten_frame_bonds`, `make_a_ten_frames`, `place_value_blocks`, `place_value_table`, `nonstandard_ruler`, `subtraction_crossout`, `subtraction_20`, `iranian_coins_tray`.
- **شکاف واقعی**: ۱۶ نوع دیگر به شاخه عمومی «شمارنده سیب» (`ic_apple_counter` با دکمه +۱/−۱) می‌افتند:
  `one_to_one_match`, `counting_objects`, `tally_bundles`, `comparison_bars`, `comparison_bars_20`, `empty_vs_nonempty`, `addition_combine`, `number_bonds_5`, `number_line_add`, `number_line_sub`, `number_line_9`, `story_addition`, `fact_family_triangle`, `addition_subtraction_9`, `skip_counting_jumps`, `two_step_story`, `comprehensive_mastery_map`.
  این درس‌ها مدل دیداری اختصاصی ندارند و گیت ۲ برای آن‌ها **عبور نکرده** است.

## تصاویر اختصاصی هر درس

- هیچ تصویر یا صحنه سه‌بعدی اختصاصی برای ۳۹ درس در `app/src/main/assets` یا `res/` وجود ندارد (فقط JSON و ۱۰ تصویر هانا).
- تولید تصاویر در این دوره انجام نشد (تولید ویدیو طبق درخواست مالک خارج از محدوده بود؛ سهمیه روزانه مدل تصویر نیز در حساب AI Studio تمام شده بود).
- وضعیت: **NOT DONE** — در `docs/REMAINING_ISSUES.md` ثبت شده است.
