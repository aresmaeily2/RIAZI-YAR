# درس ۳۰ — آشنایی با اعداد ۱۶ تا ۲۰ و جدول ارزش مکانی

**شناسه:** `G1-L30`  
**هدف آموزشی فیلم:** شناخت عددهای ۱۶ تا ۲۰ و جدول ارزش مکانی (دهگان و یکان)  
**بدفهمی هدف:** کودک رقم دهگان و یکان را جابه‌جا می‌کند (مثلاً ۱۸ را ۸۱ می‌نویسد).  
**مدت:** 48 ثانیه (6 نما × 8 ثانیه)  
**نسبت تصویر:** 16:9 (نسخه 9:16 با برش مرکزی)  
**فایل خروجی مقصد:** `app/src/main/assets/media/video/G1-L30.mp4` (H.264, 1080p, ≤ 6 MB)

## نحوه‌ی استفاده

هر نما یک Prompt مستقل ۸ ثانیه‌ای است. هر بلوک را جداگانه به Gemini (Veo) بدهید و تصویر مرجع کاراکتر (`media_production/reference/hana_turnaround.jpg` و `hana_expression_sheet.jpg`) را به‌عنوان Reference Image ضمیمه کنید. صدا را «فقط محیط و موسیقی ملایم، بدون گفتار» تولید کنید؛ نریشن فارسی جداگانه ضبط و میکس می‌شود.

### Prompt نمای 1 (00:00–00:08)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: Hana shows a board with two columns: tens on the left, ones on the right (as Persian numerals are written left-to-right).
EXPRESSION & BODY: explaining; movements smooth, natural and unhurried. Hana speaks softly toward the camera with natural, subtle mouth movement.
Camera: slow push-in from medium-wide to medium shot, eye level of the child.
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

### Prompt نمای 2 (00:08–00:16)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: One bundle in tens, 6 sticks in ones: 16.
EXPRESSION & BODY: explaining; movements smooth, natural and unhurried. Hana is mostly silent and focused on the objects (voice-over will be added).
Camera: medium close-up on Hana's hands and the objects, slight high angle, locked off.
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

### Prompt نمای 3 (00:16–00:24)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: Sticks added one at a time: 17, 18, 19.
EXPRESSION & BODY: counting; movements smooth, natural and unhurried. Hana is mostly silent and focused on the objects (voice-over will be added).
Camera: medium shot, locked off, Hana and the full object set in frame.
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

### Prompt نمای 4 (00:24–00:32)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: Ones column has 10 sticks; Hana bundles them and moves the new bundle to tens: 2 | 0.
EXPRESSION & BODY: excited; movements smooth, natural and unhurried. Hana is mostly silent and focused on the objects (voice-over will be added).
Camera: slow lateral dolly following the objects as they move, objects stay clearly countable.
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

### Prompt نمای 5 (00:32–00:40)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: Board: 1 bundle, 8 sticks; Hana waits.
EXPRESSION & BODY: waiting; movements smooth, natural and unhurried. Hana speaks softly toward the camera with natural, subtle mouth movement.
Camera: static medium close-up, Hana looks directly into the lens and pauses expectantly for the viewer.
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

### Prompt نمای 6 (00:40–00:48)

```text
CHARACTER LOCK — HANA (must match exactly in every shot): a 7-year-old Iranian girl, stylized 3D feature-animation look with natural child proportions (head about 1/5.5 of body height, NOT chibi, NOT big-head). Oval face, soft rounded cheeks, small straight nose, dark-brown almond-shaped eyes with natural lashes, thin natural dark-brown eyebrows, fair warm-beige skin with a light rosy tint, small closed-mouth gentle smile by default, NO makeup, NO lipstick. Hair: dark chocolate-brown, straight, long (reaching mid-chest), center-left part, a few soft wisps framing the face, worn down, held by a wide deep-purple fabric headband with a small twisted knot on top. Outfit (default): mustard-ochre crew-neck sweatshirt, plain with no text or logos, small dusty-pink scalloped elbow patches, cream-beige relaxed trousers, white sneakers with lilac laces. Personality: calm, kind, curious, encouraging; moves like a real 7-year-old, never exaggerated.

STYLE: high-quality stylized 3D animation, soft global illumination, warm key light from the upper left, gentle rim light, subsurface scattering on skin, fabric with visible soft texture, pastel and warm colour palette (mustard, purple, cream, soft teal, coral), shallow depth of field, clean uncluttered child-friendly set. Original design — do not imitate any existing studio's characters.

SETTING: classroom with a large place-value board, bright, safe, tidy, child-friendly.
OBJECTS (exact counts, clearly separated and countable): place-value board with columns دهگان and یکان; 2 bundles of 10 sticks; 9 loose sticks.
ACTION: Numeral 18 appears; Hana cheers.
EXPRESSION & BODY: celebrating; movements smooth, natural and unhurried. Hana speaks softly toward the camera with natural, subtle mouth movement.
Camera: gentle pull-back to medium-wide, soft sparkle particles (subtle, not flashing).
MOOD: warm, safe, encouraging, wonder of discovery.
EDUCATIONAL ACCURACY: every quantity on screen must exactly match the action; leave clean empty space in the upper third for numerals added in post.
AUDIO: soft room ambience and a light playful marimba bed only; no speech, no lyrics.
FORMAT: 16:9, 1920x1080, 24 fps, 8 seconds, single continuous shot.
AVOID: any written text, letters, numbers or symbols rendered in the scene (all numerals/text are composited in post), logos, brand marks, real currency designs, extra fingers, distorted hands, changing hairstyle or outfit, makeup, scary or sudden motion, flashing lights, more or fewer objects than specified, objects appearing or vanishing without a visible action.
```

