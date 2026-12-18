# گزارش اعتبارسنجی صوت و زبان فارسی — Hana Math 3.0.0

## پیاده‌سازی واقعی در کد (`audio/AudioEngine.kt`)
- موتور: `android.speech.tts.TextToSpeech` با زبان `Locale("fa","IR")` و تلاش جایگزین `Locale("fa")`.
- سه وضعیت: `READY_FA`، `FALLBACK_TEXT_ONLY`، `ERROR_UNAVAILABLE`.
- خواندن به‌صورت قطعه‌قطعه در صف TTS؛ قطعه اول با `QUEUE_FLUSH` تا هیچ‌گاه دو صدا روی هم نیفتند.
- توابع: `speakLessonInstruction`، `speakQuestion` (متن و گزینه‌ها)، `speakHint`، `speakFeedback` (درست/نادرست)؛ `pause`، `resume`، `stop`، `repeatLast`.
- پیش از ارسال به TTS: `PersianMathFormatter.toSpokenPersian` اعداد و عملگرها را به گفتار فارسی تبدیل می‌کند. تست واحد نمونه: `"حاصل 13 - 6 = 7 است."` → `"حاصل سیزده منهای شش مساوی هفت است."`
- `AudioControlBar.kt`: دکمه‌های پخش، مکث/ادامه، توقف، تکرار و نمایش وضعیت موتور.
- نوار بالای `AudioControlBar` در صورت نبود موتور فارسی پیام «موتور TTS فارسی روی دستگاه یافت نشد» را نشان می‌دهد.

## آنچه آزمایش شد
| مورد | روش | نتیجه |
|---|---|---|
| منطق پخش/تکرار/توقف/جلوگیری از هم‌پوشانی/fallback | JUnit با `FakeTtsBackend` (`audioEngine_supportsPlayPauseResumeStopRepeatAntiOverlapAndFallback`) | PASS |
| تبدیل ریاضی به گفتار و BiDi | JUnit `persianMathFormatter_enforcesLtrBiDiIsolationAcrossAllOperations` | PASS |
| پخش واقعی صدای فارسی روی شبیه‌ساز | اجرای `48490583330`؛ `adb shell dumpsys texttospeech` خروجی خالی داد و برنامه در حالت fallback بود | **انجام نشد / تأیید نشد** |

## نتیجه صادقانه
- منطق داخلی صوت تست شده است.
- **پخش واقعی صدای فارسی روی دستگاه یا شبیه‌ساز تأیید نشده است.** شبیه‌ساز API 34 مورد استفاده موتور TTS فارسی نداشت. وضعیت `FALLBACK_TEXT_ONLY` موفقیت صوتی نیست.
- تلفظ اصطلاحات (کسر، صورت کسر، مخرج، یکان، دهگان، ...) در گفتار واقعی شنیده و تأیید نشده است؛ فقط تبدیل اعداد به حروف در تست واحد بررسی شده.
