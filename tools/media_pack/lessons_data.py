# -*- coding: utf-8 -*-
"""
Source of truth for the Hana Math Grade-1 media production packs.
Each lesson = 6 shots of 8 seconds (Gemini/Veo clip length), 16:9.
shot tuple: (visual_en, narration_fa_with_full_harakat, on_screen_overlay_fa, hana_expression_en)
Narration per shot is kept <= ~18 words so it fits an 8-second clip at child-friendly pace.
All arithmetic below was computed independently; see tools/media_pack/verify_math.py.
"""

L = {}

L["G1-L01"] = dict(
 goal="مقایسه و دسته‌بندی اشیا بر اساس رنگ، شکل و اندازه",
 mis="کودک فقط به یک ویژگی (مثلاً رنگ) نگاه می‌کند و ویژگی خواسته‌شده (اندازه) را نادیده می‌گیرد.",
 setting="a bright playroom with a low wooden table and two empty woven baskets",
 objects=["6 balls: 3 red, 3 blue; in each colour one small, one medium, one large","2 woven baskets with blank tags","wooden table"],
 shots=[
  ("Hana pours a mixed pile of red and blue balls of three sizes onto the table, looks curious.",
   "سَلام دوستِ مَن! مَن هانا هَستَم. بِبین چه تُوپ‌هایِ رَنگارَنگی داریم!", "", "curious, bright smile"),
  ("Close-up of the balls; Hana points slowly at one red ball and one blue ball.",
   "بَعضی قِرمِزَند و بَعضی آبی. بَعضی کوچَکَند و بَعضی بُزُرگ.", "", "thinking, finger on chin"),
  ("Hana places all red balls in the left basket and all blue balls in the right basket.",
   "می‌تَوانیم آن‌ها را بَر اَساسِ رَنگ دَسته‌بَندی کُنیم: قِرمِزها اینجا، آبی‌ها آنجا.", "دسته‌بندی با رنگ", "explaining, calm"),
  ("Hana empties the baskets and now lines the balls up from smallest to largest, ignoring colour.",
   "حالا فَقَط بِه اَندازه نِگاه می‌کُنیم: کوچَک، مُتَوَسِّط، بُزُرگ.", "کوچک ← متوسط ← بزرگ", "focused, gentle"),
  ("Hana holds up one large blue ball and one small red ball, then looks at the camera and waits.",
   "حالا نوبَتِ توست! کُدام تُوپ بُزُرگ‌تَر اَست؟ خوب فِکر کُن.", "کدام بزرگ‌تر است؟", "encouraging, waiting"),
  ("Hana claps happily; the large blue ball glows softly.",
   "آفَرین! تُوپِ آبی بُزُرگ‌تَر اَست. هَر بار فَقَط بِه یِک ویژِگی نِگاه کُن.", "", "celebrating"),
 ])

L["G1-L02"] = dict(
 goal="شناخت مفاهیم فضایی بالا، پایین، چپ و راست",
 mis="کودک چپ و راستِ خودش را با چپ و راستِ شخصِ روبه‌رو اشتباه می‌گیرد.",
 setting="a cosy bedroom with a two-shelf bookcase and a window",
 objects=["wooden bookcase with an upper and lower shelf","teddy bear","toy car","red apple","green apple"],
 shots=[
  ("Hana stands in front of a bookcase holding a teddy bear and a toy car.",
   "سَلام! اِمروز بازیِ جا بِه جا کَردَن داریم. بیا با هَم بازی کُنیم.", "", "playful"),
  ("Hana puts the teddy bear on the upper shelf and points up.",
   "خِرس را می‌گُذارَم بالا. بالا یَعنی نَزدیکِ سَقف.", "بالا", "explaining"),
  ("Hana puts the toy car on the lower shelf and points down.",
   "ماشین را می‌گُذارَم پایین. پایین یَعنی نَزدیکِ زَمین.", "پایین", "explaining"),
  ("Hana faces away from camera (same direction as viewer), raises her right hand holding a red apple, then left hand holding a green apple.",
   "سیبِ قِرمِز دَر دَستِ راست، سیبِ سَبز دَر دَستِ چَپ. دَستِ راستَت را بالا بِبَر!", "راست / چپ", "cheerful, looking over shoulder"),
  ("Hana turns to face the camera and asks, pointing at the bookcase.",
   "حالا بِگو: خِرس بالاست یا پایین؟", "خرس کجاست؟", "waiting, encouraging"),
  ("Teddy bear on top shelf waves; Hana gives a thumbs-up.",
   "آفَرین! خِرس بالاست. همیشه از جایِ خودَت چَپ و راست را پِیدا کُن.", "", "proud"),
 ])

L["G1-L03"] = dict(
 goal="پیدا کردن و ادامه دادن الگوهای تصویری و رنگی ساده",
 mis="کودک فقط عضو بعدی را حدس می‌زند و بخش تکرارشونده‌ی الگو را تشخیص نمی‌دهد.",
 setting="a sunny garden table with a string and big wooden beads",
 objects=["a long cord","large wooden beads: red and yellow","one bead slot left empty at the end"],
 shots=[
  ("Hana threads beads on a cord: red, yellow, red, yellow, red, yellow.",
   "سَلام! بِبین مُهره‌ها را چِطور پُشتِ سَرِ هَم می‌چینَم.", "", "happy"),
  ("Close-up of the bead string; each red–yellow pair gets a soft glow outline one after another.",
   "قِرمِز، زَرد؛ قِرمِز، زَرد؛ قِرمِز، زَرد. این یِک اَلگوست.", "قرمز، زرد، قرمز، زرد…", "rhythmic, nodding"),
  ("Hana taps each repeating pair, the pairs pulse in sequence.",
   "اَلگو یَعنی چیزی که دوباره و دوباره تِکرار می‌شَوَد.", "الگو = تکرار", "explaining"),
  ("Hana adds red, then yellow, completing a new pair.",
   "بَعد از زَرد، نوبَتِ قِرمِز اَست، بَعد دوباره زَرد.", "", "confident"),
  ("String ends with: red, yellow, red, ___ (empty slot glowing). Hana waits.",
   "حالا تو بِگو: بَعد از قِرمِز، چه رَنگی می‌آیَد؟", "قرمز، زرد، قرمز، ؟", "waiting, encouraging"),
  ("A yellow bead slides into the empty slot; Hana cheers.",
   "آفَرین! زَرد می‌آیَد. اَوَّل تِکّه‌یِ تِکراری را پِیدا کُن.", "", "celebrating"),
 ])

L["G1-L04"] = dict(
 goal="مقایسه‌ی تعداد دو گروه با تناظر یک‌به‌یک (بیشتر، کمتر، مساوی)",
 mis="کودک گروهی را که فضای بیشتری گرفته (پخش‌تر است) بیشتر می‌داند.",
 setting="a kitchen table with plates and cups",
 objects=["5 cupcakes","3 small plates","2 more plates (for equal case)"],
 shots=[
  ("Hana looks at 5 cupcakes and 3 plates on the table.",
   "سَلام! اینجا کیک داریم و بُشقاب. کُدام بیشتَر اَست؟", "", "curious"),
  ("Hana puts one cupcake on each plate, one by one; 3 cupcakes on plates, 2 left over.",
   "روی هَر بُشقاب یِک کیک می‌گُذاریم. یِکی، یِکی.", "یک‌به‌یک", "focused"),
  ("Two leftover cupcakes glow.",
   "دو کیک بی‌بُشقاب ماند. پَس کیک‌ها بیشتَرَند و بُشقاب‌ها کَمتَر.", "۵ بیشتر از ۳ است", "explaining"),
  ("Hana brings two more plates; now every cupcake has a plate.",
   "دو بُشقابِ دیگَر آوَردَم. حالا هَر کیک یِک بُشقاب دارَد. هَر دو مُساوی‌اَند.", "۵ مساوی ۵", "pleased"),
  ("Four apples spread wide in one row, five apples tightly bunched in another. Hana waits.",
   "حالا تو بِگو: کُدام رَدیف سیبِ بیشتَری دارَد؟ بِشُمار، نَه اینکه نِگاه کُنی!", "کدام بیشتر است؟", "playful, waiting"),
  ("Apples are paired one-to-one; the bunched row has one extra apple which glows.",
   "آفَرین! رَدیفِ پایین پَنج سیب دارَد. پَنج از چَهار بیشتَر اَست.", "", "celebrating"),
 ])

L["G1-L05"] = dict(
 goal="شناخت نظم و ترتیب در چیدمان (اول، دوم، سوم و چیدن از کوچک به بزرگ)",
 mis="کودک ترتیب را از سمت اشتباه می‌شمارد یا اندازه را با جایگاه قاطی می‌کند.",
 setting="a toy race track in a playroom",
 objects=["3 toy animals: rabbit, turtle, cat","finish line flag","3 nesting cups of different sizes"],
 shots=[
  ("Three toy animals reach a finish line one after another: rabbit, cat, turtle.",
   "سَلام! مُسابِقه تَمام شُد. بِبینیم چه کَسی اَوَّل رِسید.", "", "excited"),
  ("Rabbit crosses first and gets a small gold star.",
   "خَرگوش اَوَّل رِسید. گُربه دُوُّم رِسید. لاک‌پُشت سِوُّم رِسید.", "اول، دوم، سوم", "explaining"),
  ("Hana lines up three nesting cups: small, medium, large.",
   "حالا لیوان‌ها را می‌چینیم: کوچَک، مُتَوَسِّط، بُزُرگ. این یِک تَرتیب اَست.", "کوچک ← بزرگ", "calm"),
  ("Hana swaps two cups so the order breaks, frowns playfully, then fixes it.",
   "اَگَر جایِشان را عَوَض کُنیم، تَرتیب بِه هَم می‌ریزَد.", "", "playful frown then smile"),
  ("Three cups in random order; Hana points and waits.",
   "حالا تو بِگو: کُدام لیوان باید اَوَّل بیایَد؟", "کدام اول است؟", "waiting"),
  ("The smallest cup moves to the front; Hana cheers.",
   "آفَرین! کوچَک‌تَرین لیوان اَوَّل می‌آیَد. تَرتیب یَعنی هَر چیز سَرِ جایِ خودَش.", "", "celebrating"),
 ])

L["G1-L06"] = dict(
 goal="آشنایی با عددهای ۱ و ۲، شمارش و نوشتن آن‌ها",
 mis="کودک هنگام شمردن یک شیء را دو بار می‌شمارد.",
 setting="a sunny window sill with a flower pot",
 objects=["1 sunflower","2 butterflies","large Persian numeral cards ۱ and ۲ (overlay in post)"],
 shots=[
  ("Hana waters a single sunflower in a pot.",
   "سَلام! بِبین، یِک گُلِ آفتاب‌گَردان داریم.", "", "warm smile"),
  ("Hana holds up one finger next to the flower.",
   "یِک گُل. یِک اَنگُشت. عَدَدِ یِک اینطور نِوِشته می‌شَوَد.", "۱", "explaining"),
  ("Two butterflies land on the flower, Hana counts touching the air near each.",
   "دو پَروانه آمَدَند: یِک، دو. دو پَروانه.", "۱، ۲", "delighted"),
  ("Hana holds up two fingers; numeral 2 appears in post.",
   "دو اَنگُشت. عَدَدِ دو اینطور نِوِشته می‌شَوَد.", "۲", "explaining"),
  ("Two shoes on the floor; Hana points and waits.",
   "حالا تو بِشُمار: چَند کَفش اینجاست؟", "چند کفش؟", "waiting"),
  ("Shoes glow one after another as counted; Hana cheers.",
   "آفَرین! دو کَفش. هَر چیز را فَقَط یِک بار بِشُمار.", "۲", "celebrating"),
 ])

L["G1-L07"] = dict(
 goal="آشنایی با عددهای ۳ و ۴ و نمایش تصویری آن‌ها",
 mis="کودک آخرین عدد شمرده‌شده را تعداد کل نمی‌داند و دوباره از اول می‌شمارد.",
 setting="a farmyard picnic blanket",
 objects=["3 ducklings","4 carrots","dot cards with 3 and 4 dots"],
 shots=[
  ("Three ducklings waddle onto the blanket next to Hana.",
   "سَلام! جوجه اُردَک‌ها آمَدَند. بیا بِشُماریم.", "", "excited"),
  ("Hana touches each duckling gently as she counts.",
   "یِک، دو، سه. سه جوجه اُردَک داریم.", "۳", "counting"),
  ("Hana lines up carrots and counts.",
   "حالا هَویج‌ها: یِک، دو، سه، چَهار. چَهار هَویج.", "۴", "counting"),
  ("Hana shows a dot card with 4 dots arranged in a square.",
   "آخَرین عَدَدی که می‌گوییم، یَعنی هَمه‌یِ آن‌ها با هَم.", "۴ = ●●●●", "explaining"),
  ("Three balloons float above; Hana waits.",
   "حالا تو بِشُمار: چَند بادکُنَک می‌بینی؟", "چند بادکنک؟", "waiting"),
  ("Balloons glow 1-2-3; Hana claps.",
   "آفَرین! سه بادکُنَک. آخَرین عَدَد، جَوابِ ماست.", "۳", "celebrating"),
 ])

L["G1-L08"] = dict(
 goal="آشنایی با عدد ۵ و دیدن دسته‌های پنج‌تایی (دست، قاب پنج‌خانه)",
 mis="کودک ۵ را فقط با شمردنِ تک‌تک می‌شناسد و دسته‌ی پنج‌تایی را یک‌جا نمی‌بیند.",
 setting="a classroom rug with a five-frame mat",
 objects=["a 5-cell frame mat","5 red counters","Hana's open hand"],
 shots=[
  ("Hana opens her hand and wiggles five fingers.",
   "سَلام! یِک دَستِ مَن چَند اَنگُشت دارَد؟", "", "playful"),
  ("Hana counts each finger.",
   "یِک، دو، سه، چَهار، پَنج. پَنج اَنگُشت!", "۵", "counting"),
  ("Hana places 5 counters in a five-cell frame, one per cell.",
   "این قاب پَنج خانه دارَد. وَقتی پُر شَوَد، یَعنی پَنج.", "قاب پنج‌تایی", "explaining"),
  ("Frame shows 4 counters and one empty cell, Hana points at the empty cell.",
   "اینجا یِک خانه خالی اَست. پَس فَقَط چَهار تا داریم.", "۴ + یک خانه خالی", "thinking"),
  ("A full five-frame flashes for 2 seconds then hides; Hana waits.",
   "زود نِگاه کُن! بِدونِ شِمُردَن بِگو چَند تا بود؟", "چند تا بود؟", "waiting, playful"),
  ("The full frame reappears; Hana cheers.",
   "آفَرین! پَنج تا. قابِ پُر یَعنی پَنج.", "۵", "celebrating"),
 ])

L["G1-L09"] = dict(
 goal="مقایسه‌ی عددهای ۱ تا ۵ و استفاده از علامت‌های کوچک‌تر (<) و بزرگ‌تر (>)",
 mis="کودک جهت علامت را برعکس می‌نویسد؛ دهانه‌ی علامت باید رو به عدد بزرگ‌تر باشد.",
 setting="a pond with a friendly cartoon crocodile toy (generic, not branded)",
 objects=["2 piles of fish crackers: 4 and 2","a soft toy crocodile with an open mouth","cards for 4, 2, 3, 5"],
 shots=[
  ("Hana sits by two piles: 4 fish crackers on the left, 2 on the right.",
   "سَلام! اینجا چَهار ماهی داریم و آنجا دو ماهی.", "۴      ۲", "curious"),
  ("A toy crocodile turns its open mouth toward the pile of 4.",
   "تِمساحِ گُرُسنه دَهانَش را بِه طَرَفِ عَدَدِ بُزُرگ‌تَر باز می‌کُنَد.", "", "playful"),
  ("Crocodile mouth morphs into the symbol > between 4 and 2.",
   "می‌خوانیم: چَهار بُزُرگ‌تَر اَز دو.", "۴ > ۲", "explaining"),
  ("Cards 3 and 5: mouth opens toward 5, morphs into <.",
   "سه کوچَک‌تَر اَز پَنج. باز هَم دَهان رو بِه پَنج اَست.", "۳ < ۵", "explaining"),
  ("Cards 1 and 4 with an empty circle between; Hana waits.",
   "حالا تو بِگو: دَهانِ تِمساح بِه کُدام طَرَف باز شَوَد؟", "۱ ○ ۴", "waiting"),
  ("Mouth opens toward 4; symbol < appears; Hana cheers.",
   "آفَرین! یِک کوچَک‌تَر اَز چَهار. دَهان هَمیشه رو بِه بُزُرگ‌تَر.", "۱ < ۴", "celebrating"),
 ])

L["G1-L10"] = dict(
 goal="درک مفهوم صفر به‌عنوان «هیچ» و کاربرد آن",
 mis="کودک فکر می‌کند صفر یعنی «یک چیز گرد» یا اصلاً عدد نیست.",
 setting="a kitchen with a cookie jar",
 objects=["a glass cookie jar","3 cookies","an empty plate"],
 shots=[
  ("Hana shows a cookie jar with 3 cookies.",
   "سَلام! توی این ظَرف سه کُلوچه هَست.", "۳", "happy"),
  ("Hana gives one cookie each to three friends off-screen, counting down.",
   "یِکی بِه دوستَم دادَم… دو… سه. حالا چَند تا ماند؟", "", "generous"),
  ("Close-up of the completely empty jar.",
   "هیچ کُلوچه‌ای نَمانده. بِه هیچ می‌گوییم صِفر.", "۰", "explaining"),
  ("The numeral 0 (Persian dot-style ۰) appears in post next to an empty plate.",
   "صِفر هَم یِک عَدَد اَست؛ یَعنی هیچ چیز.", "۰ = هیچ", "calm"),
  ("A birdcage with no birds inside; Hana waits.",
   "حالا تو بِگو: چَند پَرَنده توی قَفَس اَست؟", "چند پرنده؟", "waiting"),
  ("Hana smiles; a bird flies by outside the cage.",
   "آفَرین! صِفر پَرَنده. وَقتی هیچ چیز نیست، می‌گوییم صِفر.", "۰", "celebrating"),
 ])

L["G1-L11"] = dict(
 goal="درک مفهوم جمع به‌عنوان «روی هم گذاشتن» و نماد به‌اضافه (+)",
 mis="کودک دو گروه را جدا می‌شمارد ولی آن‌ها را با هم نمی‌شمارد.",
 setting="a garden with two small baskets",
 objects=["basket A with 2 oranges","basket B with 3 oranges","one big bowl"],
 shots=[
  ("Hana holds two baskets: one with 2 oranges, one with 3.",
   "سَلام! توی این سَبَد دو پُرتِقال هَست، توی آن یِکی سه پُرتِقال.", "۲     ۳", "cheerful"),
  ("Hana pours both baskets into one big bowl.",
   "همه را روی هَم می‌ریزیم توی یِک کاسه.", "", "explaining"),
  ("Hana counts the oranges in the bowl.",
   "یِک، دو، سه، چَهار، پَنج. حالا پَنج پُرتِقال داریم.", "۵", "counting"),
  ("Equation builds in post under the bowl.",
   "دو بِه‌اضافه‌یِ سه، مُساوی پَنج. عَلامَتِ بِه‌اضافه یَعنی روی هَم گُذاشتَن.", "۲ + ۳ = ۵", "explaining"),
  ("1 apple and 2 apples on two plates; Hana waits.",
   "حالا تو بِگو: یِک بِه‌اضافه‌یِ دو چَند می‌شَوَد؟", "۱ + ۲ = ؟", "waiting"),
  ("Apples slide together, glow 1-2-3; Hana claps.",
   "آفَرین! سه می‌شَوَد. جَمع یَعنی گُروه‌ها را با هَم بِشُماریم.", "۱ + ۲ = ۳", "celebrating"),
 ])

L["G1-L12"] = dict(
 goal="شناخت ترکیب‌های عدد ۵ (دوست‌های عدد ۵)",
 mis="کودک فقط یک ترکیب (مثل ۴ و ۱) را می‌شناسد و بقیه را نمی‌بیند.",
 setting="a craft table with a two-colour bead bracelet",
 objects=["a bracelet with 5 beads that slide","bead colours: pink and purple"],
 shots=[
  ("Hana holds a bracelet with 5 beads, all pink.",
   "سَلام! دَستبَندِ مَن پَنج مُهره دارَد.", "۵", "happy"),
  ("Hana flips 1 bead to purple: 4 pink, 1 purple.",
   "چَهار صورَتی و یِک بَنَفش. چَهار و یِک، دوست‌هایِ پَنج‌اَند.", "۴ + ۱ = ۵", "explaining"),
  ("Hana flips another: 3 pink, 2 purple.",
   "سه صورَتی و دو بَنَفش. سه و دو هَم با هَم پَنج می‌شَوَند.", "۳ + ۲ = ۵", "explaining"),
  ("Pairs appear as a stair pattern: 5+0, 4+1, 3+2, 2+3, 1+4, 0+5.",
   "دوست‌هایِ پَنج زیادَند، وَلی هَمیشه با هَم پَنج می‌شَوَند.", "۵+۰، ۴+۱، ۳+۲، ۲+۳، ۱+۴، ۰+۵", "calm"),
  ("2 pink beads visible, the rest covered by Hana's hand; Hana waits.",
   "دو مُهره را می‌بینی. زیرِ دَستَم چَند مُهره پِنهان اَست؟", "۲ + ؟ = ۵", "playful, waiting"),
  ("Hand lifts: 3 purple beads; Hana cheers.",
   "آفَرین! سه مُهره. دو و سه، دوست‌هایِ پَنج‌اَند.", "۲ + ۳ = ۵", "celebrating"),
 ])

L["G1-L13"] = dict(
 goal="جمع کردن با جلو رفتن روی محور اعداد تا ۵",
 mis="کودک خانه‌ی شروع را هم یک قدم می‌شمارد.",
 setting="a hopscotch-style number line painted on a playground (0 to 5)",
 objects=["floor number line 0–5 with clear tick marks","a toy frog"],
 shots=[
  ("A floor number line 0–5; Hana stands next to it with a toy frog.",
   "سَلام! این مِحوَرِ اَعداد اَست. قورباغه می‌خواهَد جَمع کُنَد.", "۰ ۱ ۲ ۳ ۴ ۵", "excited"),
  ("Frog sits on 2.",
   "قورباغه روی دو می‌ایستَد. اینجا شُروع اَست؛ آن را نِمی‌شُماریم.", "شروع: ۲", "explaining"),
  ("Frog makes 3 hops to the right: 3, 4, 5, each hop counted.",
   "سه پَرِش بِه جُلو: یِک، دو، سه. رِسید روی پَنج.", "۲ + ۳ = ۵", "counting"),
  ("Arc arrows remain above the line showing three hops.",
   "در جَمع، روی مِحوَر بِه جُلو می‌رَویم.", "جمع = جلو", "explaining"),
  ("Frog sits on 1; text '1 + 3'; Hana waits.",
   "حالا تو: اَز یِک، سه پَرِش جُلو بِرو. کُجا می‌رَسی؟", "۱ + ۳ = ؟", "waiting"),
  ("Frog hops 2, 3, 4; Hana cheers.",
   "آفَرین! روی چَهار. یِک بِه‌اضافه‌یِ سه می‌شَوَد چَهار.", "۱ + ۳ = ۴", "celebrating"),
 ])

L["G1-L14"] = dict(
 goal="حل مسئله‌های ساده‌ی جمع با کمک شکل",
 mis="کودک عددهای داستان را بدون فهم موقعیت کنار هم می‌گذارد.",
 setting="a park bench with birds",
 objects=["3 sparrows on a bench","2 sparrows flying in"],
 shots=[
  ("Three sparrows sit on a bench; Hana sits nearby with a notebook.",
   "سَلام! یِک داستان داریم. روی نیمکَت سه گُنجِشک نِشَسته‌اَند.", "۳", "storytelling"),
  ("Two more sparrows fly in and land.",
   "دو گُنجِشکِ دیگَر هَم آمَدَند.", "+ ۲", "surprised"),
  ("Hana draws 3 circles and 2 circles in her notebook (shown clearly).",
   "بَرایِ فَهمیدَن، شِکل می‌کِشیم: سه دایِره و دو دایِره.", "○○○ ○○", "explaining"),
  ("Hana counts all circles; equation appears.",
   "هَمه را می‌شُماریم: پَنج. سه بِه‌اضافه‌یِ دو مُساوی پَنج.", "۳ + ۲ = ۵", "counting"),
  ("1 cat on a rug, then 3 kittens join; Hana waits.",
   "حالا تو: یِک گُربه بود، سه بَچّه‌گُربه آمَدَند. چَند گُربه شُد؟", "۱ + ۳ = ؟", "waiting"),
  ("Cats glow 1–4; Hana cheers.",
   "آفَرین! چَهار گُربه. اَوَّل داستان را شِکل بِکِش، بَعد بِشُمار.", "۱ + ۳ = ۴", "celebrating"),
 ])

L["G1-L15"] = dict(
 goal="درک مفهوم تفریق به‌عنوان «برداشتن/کم کردن» و نماد منها (−)",
 mis="کودک در تفریق، اشیای برداشته‌شده را هم در جواب می‌شمارد یا به‌جای کم کردن جمع می‌کند.",
 setting="a tree with apples in an orchard",
 objects=["5 red apples in a basket","Hana takes 2 apples out and puts them in a bag"],
 shots=[
  ("Hana shows a basket with 5 apples.",
   "سَلام! توی سَبَد پَنج سیب داریم. بیا بِشُماریم: یِک، دو، سه، چَهار، پَنج.", "۵", "cheerful"),
  ("Hana takes out 2 apples and puts them in her bag (clearly leaving the basket).",
   "دو سیب بَرمی‌دارَم و توی کیفَم می‌گُذارَم.", "− ۲", "explaining"),
  ("Close-up of the basket: 3 apples left; the 2 removed apples appear faded/crossed in post.",
   "چَند سیب ماند؟ یِک، دو، سه. سه سیب ماند.", "۳", "counting"),
  ("Equation builds in post.",
   "پَنج مِنهایِ دو، مُساوی سه. مِنها یَعنی کَم کَردَن.", "۵ − ۲ = ۳", "explaining"),
  ("4 balloons, 1 pops (gentle, no scary sound); Hana waits.",
   "حالا تو: چَهار بادکُنَک بود، یِکی تَرَکید. چَند تا ماند؟", "۴ − ۱ = ؟", "waiting"),
  ("3 balloons glow; Hana cheers.",
   "آفَرین! سه تا. در تَفریق، فَقَط چیزهایی را که ماندِه‌اَند می‌شُماریم.", "۴ − ۱ = ۳", "celebrating"),
 ])

L["G1-L16"] = dict(
 goal="تفریق کردن با عقب رفتن روی محور اعداد تا ۵",
 mis="کودک در تفریق به جلو می‌رود یا خانه‌ی شروع را می‌شمارد.",
 setting="playground floor number line 0–5",
 objects=["floor number line 0–5","toy kangaroo"],
 shots=[
  ("Kangaroo on 5 of a floor number line; Hana beside it.",
   "سَلام! کانگورو روی پَنج اَست. اِمروز عَقَب می‌پَرَد.", "شروع: ۵", "playful"),
  ("Kangaroo hops left twice: 4, 3.",
   "دو پَرِش بِه عَقَب: یِک، دو. رِسید روی سه.", "۵ − ۲ = ۳", "counting"),
  ("Arc arrows pointing left remain.",
   "در تَفریق، روی مِحوَر بِه عَقَب می‌رَویم.", "تفریق = عقب", "explaining"),
  ("Side-by-side: plus arrows right, minus arrows left.",
   "جَمع بِه جُلو، تَفریق بِه عَقَب.", "+ ← جلو   − → عقب", "explaining"),
  ("Kangaroo on 4, text '4 − 3'; Hana waits.",
   "حالا تو: اَز چَهار، سه پَرِش عَقَب بِرو. کُجا می‌رَسی؟", "۴ − ۳ = ؟", "waiting"),
  ("Kangaroo hops 3, 2, 1; Hana cheers.",
   "آفَرین! روی یِک. چَهار مِنهایِ سه می‌شَوَد یِک.", "۴ − ۳ = ۱", "celebrating"),
 ])

L["G1-L17"] = dict(
 goal="دیدن ارتباط جمع و تفریق در خانواده‌ی عددها تا ۵",
 mis="کودک جمع و تفریق را دو موضوع بی‌ارتباط می‌بیند.",
 setting="a toy shelf with blocks",
 objects=["2 blue blocks","3 yellow blocks"],
 shots=[
  ("Hana puts 2 blue blocks and 3 yellow blocks in a row.",
   "سَلام! دو مُکَعَّبِ آبی و سه مُکَعَّبِ زَرد داریم.", "۲ و ۳", "cheerful"),
  ("Blocks joined; equation 2 + 3 = 5.",
   "با هَم می‌شَوَند پَنج: دو بِه‌اضافه‌یِ سه، مُساوی پَنج.", "۲ + ۳ = ۵", "explaining"),
  ("Hana removes the 3 yellow blocks.",
   "حالا سه زَرد را بَرمی‌دارَم. دو آبی می‌مانَد.", "۵ − ۳ = ۲", "explaining"),
  ("Four equations appear as a family tree: 2+3=5, 3+2=5, 5−3=2, 5−2=3.",
   "این‌ها یِک خانِواده‌اَند: هَمه با دو و سه و پَنج ساخته می‌شَوَند.", "۲+۳=۵  ۳+۲=۵  ۵−۳=۲  ۵−۲=۳", "warm"),
  ("1 + 4 = 5 shown; '5 − 4 = ?' blank; Hana waits.",
   "یِک بِه‌اضافه‌یِ چَهار می‌شَوَد پَنج. پَس پَنج مِنهایِ چَهار چَند می‌شَوَد؟", "۵ − ۴ = ؟", "waiting"),
  ("Answer 1 appears; Hana cheers.",
   "آفَرین! یِک. جَمع و تَفریق مِثلِ دو دوستِ صَمیمی‌اَند.", "۵ − ۴ = ۱", "celebrating"),
 ])

L["G1-L18"] = dict(
 goal="آشنایی با عددهای ۶ و ۷ و شمارش آن‌ها (۵ و یک، ۵ و دو)",
 mis="کودک بعد از ۵ دوباره از ۱ شروع می‌کند.",
 setting="a ladybug garden",
 objects=["ladybug with 6 spots","7 strawberries","ten-frame mat"],
 shots=[
  ("Hana shows a big friendly ladybug toy with 6 spots.",
   "سَلام! این کَفشدوزَک چَند خال دارَد؟ بیا بِشُماریم.", "", "curious"),
  ("Spots light up as counted: 5 on one side, 1 on the other.",
   "یِک، دو، سه، چَهار، پَنج، شِش. شِش خال.", "۶ = ۵ + ۱", "counting"),
  ("Seven strawberries placed in a ten-frame: top row full (5), 2 below.",
   "پَنج توت‌فَرَنگی بالا، دو تا پایین. پَنج و دو می‌شَوَد هَفت.", "۷ = ۵ + ۲", "explaining"),
  ("Hana counts on from 5: six, seven.",
   "می‌شَوَد اَز پَنج اِدامه داد: شِش، هَفت.", "۵ ← ۶ ← ۷", "explaining"),
  ("Ten-frame with 5 + 1 counters; Hana waits.",
   "حالا تو بِگو: این قاب چَند تا دارَد؟", "چند تا؟", "waiting"),
  ("Counters glow; Hana cheers.",
   "آفَرین! شِش تا. پَنج و یِک می‌شَوَد شِش.", "۶", "celebrating"),
 ])

L["G1-L19"] = dict(
 goal="آشنایی با عددهای ۸ و ۹ و نمایش آن‌ها با چوب‌خط",
 mis="کودک در چوب‌خط، خط پنجم را جدا نمی‌کشد و دسته‌ی پنج‌تایی را نمی‌بیند.",
 setting="a chalkboard in a classroom",
 objects=["chalk tally marks","8 crayons","9 stars stickers"],
 shots=[
  ("Hana at a chalkboard draws four vertical tally lines.",
   "سَلام! با چوب‌خَط هَم می‌شَوَد شِمُرد. یِک، دو، سه، چَهار.", "||||", "explaining"),
  ("Hana draws a diagonal line across the four.",
   "خَطِّ پَنجُم را کَج می‌کِشیم. این یَعنی یِک دَسته‌یِ پَنج‌تایی.", "𝍸 = ۵", "explaining"),
  ("She adds three more lines: 5 + 3.",
   "پَنج و سه می‌شَوَد هَشت.", "𝍸 ||| = ۸", "counting"),
  ("She adds one more line: 5 + 4.",
   "یِک خَطِّ دیگَر: پَنج و چَهار می‌شَوَد نُه.", "𝍸 |||| = ۹", "counting"),
  ("Eight crayons in a box; Hana waits.",
   "حالا تو: چَند مِدادشَمعی می‌بینی؟ با چوب‌خَط بِشُمار.", "چند تا؟", "waiting"),
  ("Tally 5+3 drawn next to the crayons; Hana cheers.",
   "آفَرین! هَشت تا. دَسته‌هایِ پَنج‌تایی شِمُردَن را آسان می‌کُنَند.", "۸", "celebrating"),
 ])

L["G1-L20"] = dict(
 goal="مقایسه و مرتب کردن عددهای ۰ تا ۹",
 mis="کودک عدد بزرگ‌تر را بر اساس اندازه‌ی نوشتن یا شکل رقم انتخاب می‌کند، نه مقدار آن.",
 setting="a staircase with 10 numbered steps 0–9",
 objects=["number staircase 0–9","cards 7, 3, 9, 0"],
 shots=[
  ("Hana stands at the bottom of a staircase whose steps are numbered 0 to 9.",
   "سَلام! این پِلّه‌ها اَز صِفر تا نُه شُماره دارَند.", "۰ تا ۹", "cheerful"),
  ("Hana climbs; each step lights up its number.",
   "هَر چه بالاتَر می‌رَوَم، عَدَد بُزُرگ‌تَر می‌شَوَد.", "", "explaining"),
  ("Hana compares steps 7 and 3 by standing on 7 and pointing down to 3.",
   "هَفت بالاتَر اَز سه اَست. پَس هَفت بُزُرگ‌تَر اَست.", "۷ > ۳", "explaining"),
  ("Cards 7, 3, 9, 0 shuffle, then sort into 0, 3, 7, 9.",
   "مُرَتَّب می‌کُنیم اَز کوچَک بِه بُزُرگ: صِفر، سه، هَفت، نُه.", "۰، ۳، ۷، ۹", "focused"),
  ("Cards 6 and 8; Hana waits.",
   "حالا تو بِگو: شِش بُزُرگ‌تَر اَست یا هَشت؟", "۶ ○ ۸", "waiting"),
  ("Symbol < appears; Hana cheers.",
   "آفَرین! هَشت بُزُرگ‌تَر اَست. شِش کوچَک‌تَر اَز هَشت.", "۶ < ۸", "celebrating"),
 ])

L["G1-L21"] = dict(
 goal="جمع و تفریق عددها تا ۹ با شکل و چوب‌خط",
 mis="کودک در جمع با شکل، یکی از گروه‌ها را دوباره می‌شمارد.",
 setting="a beach with seashells",
 objects=["6 shells","3 more shells","tally on sand"],
 shots=[
  ("Hana collects 6 shells into a pile on the sand.",
   "سَلام! شِش صَدَف جَمع کَردَم.", "۶", "happy"),
  ("Three more shells added; Hana draws tally in sand.",
   "سه صَدَفِ دیگَر پِیدا کَردَم. با چوب‌خَط می‌نِویسیم.", "𝍸 | + |||", "explaining"),
  ("Count on from 6: 7, 8, 9.",
   "اَز شِش اِدامه می‌دَهیم: هَفت، هَشت، نُه.", "۶ + ۳ = ۹", "counting"),
  ("A wave takes 4 shells away.",
   "موج چَهار صَدَف را بُرد. نُه مِنهایِ چَهار، مُساوی پَنج.", "۹ − ۴ = ۵", "explaining"),
  ("7 shells, 2 roll away; Hana waits.",
   "حالا تو: هَفت صَدَف بود، دو تا رَفتَند. چَند تا ماند؟", "۷ − ۲ = ؟", "waiting"),
  ("Remaining shells glow; Hana cheers.",
   "آفَرین! پَنج تا. با شِکل و چوب‌خَط، حِساب روشَن می‌شَوَد.", "۷ − ۲ = ۵", "celebrating"),
 ])

L["G1-L22"] = dict(
 goal="جمع و تفریق روی محور اعداد تا ۹",
 mis="کودک جهت حرکت را در جمع و تفریق قاطی می‌کند.",
 setting="a train track numbered 0–9",
 objects=["toy train","track with stations 0–9"],
 shots=[
  ("Toy train on station 4 of a track numbered 0–9.",
   "سَلام! قَطار در ایستگاهِ چَهار اَست.", "شروع: ۴", "excited"),
  ("Train moves forward 3 stations: 5, 6, 7.",
   "سه ایستگاه جُلو می‌رَوَد: پَنج، شِش، هَفت.", "۴ + ۳ = ۷", "counting"),
  ("Train moves back 5 stations from 9 to 4.",
   "حالا اَز نُه، پَنج ایستگاه عَقَب: هَشت، هَفت، شِش، پَنج، چَهار.", "۹ − ۵ = ۴", "counting"),
  ("Right arrow labelled + and left arrow labelled −.",
   "بِه‌اضافه یَعنی جُلو. مِنها یَعنی عَقَب.", "+ جلو   − عقب", "explaining"),
  ("Train at 8; '8 − 3 = ?'; Hana waits.",
   "حالا تو: اَز هَشت، سه ایستگاه عَقَب. کُجا می‌رَسی؟", "۸ − ۳ = ؟", "waiting"),
  ("Train arrives at 5; Hana cheers.",
   "آفَرین! ایستگاهِ پَنج. هَشت مِنهایِ سه می‌شَوَد پَنج.", "۸ − ۳ = ۵", "celebrating"),
 ])

L["G1-L23"] = dict(
 goal="شناخت شکل‌های هندسی پایه: دایره، مربع، مثلث و مستطیل",
 mis="کودک مربعِ کج‌شده (چرخیده) را مربع نمی‌داند یا مستطیل را با مربع یکی می‌گیرد.",
 setting="Hana's room with everyday objects",
 objects=["round clock (circle)","square napkin","triangular slice of watermelon","rectangular book","cut-out shapes"],
 shots=[
  ("Hana holds up a round wall clock and traces its edge.",
   "سَلام! این ساعَت گِرد اَست. بِه این شِکل می‌گوییم دایِره.", "دایره", "curious"),
  ("Hana holds a square napkin and traces 4 equal sides.",
   "این دَستمال چَهار ضِلعِ هَم‌اَندازه دارَد. این مُرَبَّع اَست.", "مربع", "explaining"),
  ("Hana holds a triangular slice of watermelon and traces 3 sides.",
   "این تِکّه هِندِوانه سه ضِلع دارَد. این مُثَلَّث اَست.", "مثلث", "explaining"),
  ("Hana holds a rectangular book; two long sides and two short sides glow.",
   "این کِتاب دو ضِلعِ دِراز و دو ضِلعِ کوتاه دارَد. این مُستَطیل اَست.", "مستطیل", "explaining"),
  ("A square rotated 45° (diamond orientation); Hana waits.",
   "حالا تو بِگو: اَگَر مُرَبَّع را بِچَرخانیم، باز هَم مُرَبَّع اَست؟", "این چه شکلی است؟", "waiting"),
  ("Square rotates back; Hana cheers.",
   "آفَرین! بَله، هَنوز مُرَبَّع اَست. چَرخیدَن شِکل را عَوَض نِمی‌کُنَد.", "مربع", "celebrating"),
 ])

L["G1-L24"] = dict(
 goal="شمارش ضلع‌ها و گوشه‌های شکل‌های هندسی",
 mis="کودک یک ضلع یا گوشه را دو بار می‌شمارد چون از نقطه‌ی شروع علامت نمی‌گذارد.",
 setting="a sandbox where Hana draws shapes with a stick",
 objects=["triangle and rectangle drawn in sand","small flags to mark corners"],
 shots=[
  ("Hana draws a triangle in sand.",
   "سَلام! با چوب یِک مُثَلَّث می‌کِشَم.", "", "happy"),
  ("She runs her finger along each side; sides light up 1, 2, 3.",
   "ضِلع‌ها را می‌شُماریم: یِک، دو، سه. مُثَلَّث سه ضِلع دارَد.", "۳ ضلع", "counting"),
  ("She places a flag on each corner: 1, 2, 3.",
   "گوشه‌ها را هَم می‌شُماریم: یِک، دو، سه. سه گوشه.", "۳ گوشه", "counting"),
  ("She draws a rectangle, puts a flag at the first corner as a start mark, then counts 4.",
   "مُستَطیل: اَز پَرچَم شُروع می‌کُنیم تا دوباره نَشماریم. چَهار ضِلع، چَهار گوشه.", "۴ ضلع، ۴ گوشه", "explaining"),
  ("A square appears; Hana waits.",
   "حالا تو بِگو: مُرَبَّع چَند گوشه دارَد؟", "چند گوشه؟", "waiting"),
  ("Corners glow 1–4; Hana cheers.",
   "آفَرین! چَهار گوشه. اَز یِک جا شُروع کُن و دورَش بِچَرخ.", "۴", "celebrating"),
 ])

L["G1-L25"] = dict(
 goal="شناخت تقارن و رنگ‌آمیزی متقارن ساده",
 mis="کودک نیمه‌ی دوم را با همان جهت (نه آینه‌ای) رنگ می‌کند.",
 setting="an art table with paper and a small mirror",
 objects=["paper butterfly folded in half","paint drops","a hand mirror"],
 shots=[
  ("Hana unfolds a paper butterfly; a fold line in the middle.",
   "سَلام! این پَروانه را از وَسَط تا کَردِه‌اَم.", "خط تقارن", "curious"),
  ("Hana dabs red paint on the left wing near the fold.",
   "روی بالِ چَپ نَزدیکِ خَط رَنگ می‌زَنَم.", "", "focused"),
  ("She folds and opens; the same spot appears mirrored on the right wing.",
   "تا می‌کُنیم و باز می‌کُنیم. دو طَرَف مِثلِ هَم شُد، مِثلِ آینه.", "قرینه", "delighted"),
  ("Hana holds a mirror at the fold line of a half heart drawing; full heart appears.",
   "وَقتی دو نیمه مِثلِ آینه یِکی باشَند، می‌گوییم شِکل مُتَقارِن اَست.", "متقارن", "explaining"),
  ("Left wing has a blue dot at the top corner, right wing blank; Hana waits.",
   "حالا تو: نُقطه‌یِ آبی بایَد کُجایِ بالِ راست بیایَد؟", "کجا؟", "waiting"),
  ("Blue dot appears at the mirrored top corner; Hana cheers.",
   "آفَرین! بالا، رو بِه رویِ هَمان نُقطه، با فاصِله‌یِ یِکسان اَز خَط.", "", "celebrating"),
 ])

L["G1-L26"] = dict(
 goal="ساخت الگوهای هندسی ترکیبی (شکل و رنگ با هم)",
 mis="کودک فقط به شکل یا فقط به رنگ توجه می‌کند و الگوی دو‌ویژگی را نمی‌بیند.",
 setting="a floor with large foam shape tiles",
 objects=["foam tiles: red circle, blue triangle, red circle, blue triangle…","one green square as a distractor"],
 shots=[
  ("Hana lays foam tiles: red circle, blue triangle, red circle, blue triangle.",
   "سَلام! یِک جاده‌یِ شِکلی می‌سازیم.", "", "playful"),
  ("Pair 'red circle + blue triangle' glows each time it repeats.",
   "دایِره‌یِ قِرمِز، مُثَلَّثِ آبی؛ دوباره دایِره‌یِ قِرمِز، مُثَلَّثِ آبی.", "●▲●▲", "rhythmic"),
  ("Hana points out that both shape AND colour repeat.",
   "هَم شِکل تِکرار می‌شَوَد، هَم رَنگ.", "شکل + رنگ", "explaining"),
  ("New pattern: square, square, circle; square, square, circle.",
   "این یِکی سه تایی اَست: مُرَبَّع، مُرَبَّع، دایِره.", "■■● ■■●", "explaining"),
  ("Pattern: red circle, blue triangle, red circle, ___; Hana waits.",
   "حالا تو بِگو: بَعدی چه شِکلی و چه رَنگی اَست؟", "●▲● ؟", "waiting"),
  ("Blue triangle slides in; Hana cheers.",
   "آفَرین! مُثَلَّثِ آبی. بِه شِکل و رَنگ با هَم نِگاه کُن.", "●▲●▲", "celebrating"),
 ])

L["G1-L27"] = dict(
 goal="آشنایی با عدد ۱۰ و مفهوم یک بسته‌ی ده‌تایی",
 mis="کودک بسته‌ی ده‌تایی را «یک» می‌شمارد بدون اینکه بداند درونش ده تا است.",
 setting="a pencil workshop table",
 objects=["10 pencils","a rubber band","a full ten-frame"],
 shots=[
  ("Hana lines up pencils and counts to ten.",
   "سَلام! مِدادها را می‌شُماریم: یِک، دو، سه، … نُه، دَه.", "۱۰", "counting"),
  ("Hana puts the ten pencils into a ten-frame: two full rows of five.",
   "دو رَدیفِ پَنج‌تایی. پَنج و پَنج می‌شَوَد دَه.", "۵ + ۵ = ۱۰", "explaining"),
  ("Hana wraps the ten pencils with a rubber band into one bundle.",
   "حالا با کِش می‌بَندیم. این یِک بَسته‌یِ دَه‌تایی اَست.", "۱ بسته = ۱۰", "explaining"),
  ("She opens the bundle to show the 10 inside, then closes it.",
   "یِک بَسته، اَمّا داخِلَش دَه مِداد اَست.", "", "warm"),
  ("A bundle of 10 straws; Hana waits.",
   "حالا تو بِگو: در این بَسته چَند نِی هَست؟", "چند تا؟", "waiting"),
  ("Bundle opens, straws counted 1–10; Hana cheers.",
   "آفَرین! دَه نِی. یِک بَسته‌یِ دَه‌تایی یَعنی دَه تا.", "۱۰", "celebrating"),
 ])

L["G1-L28"] = dict(
 goal="شناخت ترکیب‌های عدد ۱۰ (دوست‌های عدد ۱۰)",
 mis="کودک ۶ و ۳ یا ۷ و ۴ را دوست ۱۰ می‌داند چون شمردن را کامل نمی‌کند.",
 setting="a ten-frame on a classroom table",
 objects=["ten-frame","red and yellow two-sided counters"],
 shots=[
  ("Ten-frame: 7 red counters, 3 empty cells.",
   "سَلام! هَفت خانه پُر اَست. چَند خانه خالی مانده؟", "۷", "curious"),
  ("Hana fills the 3 empty cells with yellow counters.",
   "سه تا. هَفت و سه می‌شَوَد دَه.", "۷ + ۳ = ۱۰", "explaining"),
  ("Frame changes: 6 red + 4 yellow.",
   "شِش و چَهار هَم دَه می‌شَوَد.", "۶ + ۴ = ۱۰", "explaining"),
  ("Pairs: 9+1, 8+2, 7+3, 6+4, 5+5 shown as frames.",
   "نُه و یِک، هَشت و دو، هَفت و سه، شِش و چَهار، پَنج و پَنج.", "۹+۱ ۸+۲ ۷+۳ ۶+۴ ۵+۵", "calm"),
  ("Frame shows 8 red; Hana waits.",
   "حالا تو بِگو: هَشت با چَند تا دَه می‌شَوَد؟", "۸ + ؟ = ۱۰", "waiting"),
  ("Two yellow counters fill the gap; Hana cheers.",
   "آفَرین! دو تا. هَشت و دو می‌شَوَد دَه.", "۸ + ۲ = ۱۰", "celebrating"),
 ])

L["G1-L29"] = dict(
 goal="شناخت عددهای ۱۱ تا ۱۵ به‌صورت یک بسته‌ی ده‌تایی و چند یکی",
 mis="کودک ۱۳ را «یک و سه» یا ۳۱ می‌خواند و نقش بسته‌ی ده‌تایی را نمی‌بیند.",
 setting="a craft table with bundles of sticks",
 objects=["1 bundle of 10 sticks","5 loose sticks","place-value mat: دهگان | یکان"],
 shots=[
  ("Hana places one bundle of 10 sticks and 3 loose sticks on the table.",
   "سَلام! یِک بَسته‌یِ دَه‌تایی و سه چوبِ تَکی داریم.", "", "cheerful"),
  ("She counts: 'ten' for the bundle, then 11, 12, 13.",
   "دَه… یازدَه، دَوازدَه، سیزدَه.", "۱۳", "counting"),
  ("Bundle goes in the left 'tens' column; 3 loose sticks in 'ones'.",
   "سیزدَه یَعنی یِک دَه‌تایی و سه یِکی.", "۱۳ = ۱۰ + ۳", "explaining"),
  ("She adds 2 more loose sticks: 15.",
   "دو چوبِ دیگَر: چَهاردَه، پانزدَه. یِک دَه‌تایی و پَنج یِکی.", "۱۵ = ۱۰ + ۵", "counting"),
  ("1 bundle + 1 loose stick; Hana waits.",
   "حالا تو بِگو: یِک دَه‌تایی و یِک یِکی چَند می‌شَوَد؟", "۱۰ + ۱ = ؟", "waiting"),
  ("Numeral 11 appears; Hana cheers.",
   "آفَرین! یازدَه. اَوَّل بَسته را بِشُمار، بَعد تَکی‌ها را.", "۱۱", "celebrating"),
 ])

L["G1-L30"] = dict(
 goal="شناخت عددهای ۱۶ تا ۲۰ و جدول ارزش مکانی (دهگان و یکان)",
 mis="کودک رقم دهگان و یکان را جابه‌جا می‌کند (مثلاً ۱۸ را ۸۱ می‌نویسد).",
 setting="classroom with a large place-value board",
 objects=["place-value board with columns دهگان and یکان","2 bundles of 10 sticks","9 loose sticks"],
 shots=[
  ("Hana shows a board with two columns: tens on the left, ones on the right (as Persian numerals are written left-to-right).",
   "سَلام! این جَدوَلِ اَرزِشِ مَکانی اَست: دَهگان و یِکان.", "دهگان | یکان", "explaining"),
  ("One bundle in tens, 6 sticks in ones: 16.",
   "یِک دَه‌تایی و شِش یِکی می‌شَوَد شانزدَه.", "دهگان ۱ | یکان ۶  →  ۱۶ = ۱۰ + ۶", "explaining"),
  ("Sticks added one at a time: 17, 18, 19.",
   "هِفدَه، هِجدَه، نوزدَه.", "۱۷ ۱۸ ۱۹", "counting"),
  ("Ones column has 10 sticks; Hana bundles them and moves the new bundle to tens: 2 | 0.",
   "دَه یِکی شُد؛ آن‌ها را می‌بَندیم. حالا دو دَه‌تایی و صِفر یِکی: بیست.", "دهگان ۲ | یکان ۰  →  ۲۰ = ۱۰ + ۱۰", "excited"),
  ("Board: 1 bundle, 8 sticks; Hana waits.",
   "حالا تو بِگو: یِک دَه‌تایی و هَشت یِکی چَند اَست؟", "دهگان ۱ | یکان ۸  →  ؟", "waiting"),
  ("Numeral 18 appears; Hana cheers.",
   "آفَرین! هِجدَه. اَوَّل دَهگان را می‌گوییم، بَعد یِکان.", "۱۸", "celebrating"),
 ])

L["G1-L31"] = dict(
 goal="مقایسه و مرتب کردن عددهای تا ۲۰",
 mis="کودک فقط رقم یکان را مقایسه می‌کند (مثلاً ۹ را از ۱۲ بزرگ‌تر می‌داند).",
 setting="a library with numbered books on a shelf",
 objects=["books labelled 9, 12, 17, 20","place-value sticks"],
 shots=[
  ("Hana holds books numbered 12 and 9.",
   "سَلام! دَوازدَه بُزُرگ‌تَر اَست یا نُه؟", "۱۲ ○ ۹", "curious"),
  ("Sticks show: 12 = one bundle + 2; 9 = 9 loose sticks, no bundle.",
   "دَوازدَه یِک بَسته‌یِ دَه‌تایی دارَد، وَلی نُه هیچ بَسته‌ای نَدارَد.", "", "explaining"),
  ("Symbol > appears.",
   "پَس دَوازدَه بُزُرگ‌تَر اَز نُه اَست. اَوَّل دَهگان را مُقایِسه کُن.", "۱۲ > ۹", "explaining"),
  ("Books 17, 9, 20, 12 shuffled then sorted 9, 12, 17, 20 on shelf.",
   "اَز کوچَک بِه بُزُرگ: نُه، دَوازدَه، هِفدَه، بیست.", "۹، ۱۲، ۱۷، ۲۰", "focused"),
  ("Books 15 and 19; Hana waits.",
   "حالا تو: پانزدَه و نوزدَه؛ کُدام بُزُرگ‌تَر اَست؟", "۱۵ ○ ۱۹", "waiting"),
  ("Symbol < appears; Hana cheers.",
   "آفَرین! نوزدَه. دَهگانِ هَر دو یِکی اَست، پَس یِکان را مُقایِسه می‌کُنیم.", "۱۵ < ۱۹", "celebrating"),
 ])

L["G1-L32"] = dict(
 goal="جمع با روش کامل کردن بسته‌ی ده‌تایی (مثل ۸ + ۵)",
 mis="کودک عدد دوم را درست تجزیه نمی‌کند (مثلاً ۵ را به ۲ و ۲ می‌شکند).",
 setting="two ten-frames on a table",
 objects=["two ten-frames","8 red counters","5 yellow counters"],
 shots=[
  ("First ten-frame has 8 red counters; 5 yellow counters wait outside.",
   "سَلام! هَشت بِه‌اضافه‌یِ پَنج چَند می‌شَوَد؟ بیا دَه بِسازیم.", "۸ + ۵ = ؟", "curious"),
  ("Hana moves 2 yellow counters to fill the first frame.",
   "دو تا اَز پَنج تا را می‌گُذاریم تا قاب پُر شَوَد. حالا دَه داریم.", "۸ + ۲ = ۱۰", "explaining"),
  ("The remaining 3 yellow counters go into the second frame.",
   "اَز پَنج تا، سه تا ماند.", "۵ = ۲ + ۳", "explaining"),
  ("Equation chain builds.",
   "دَه بِه‌اضافه‌یِ سه می‌شَوَد سیزدَه.", "۸ + ۵ = ۱۰ + ۳ = ۱۳", "confident"),
  ("Frame with 9 counters and 4 outside; Hana waits.",
   "حالا تو: نُه بِه‌اضافه‌یِ چَهار. اَوَّل نُه را دَه کُن.", "۹ + ۴ = ؟", "waiting"),
  ("1 moves in, 3 remain; 13 appears; Hana cheers.",
   "آفَرین! نُه و یِک می‌شَوَد دَه، دَه و سه می‌شَوَد سیزدَه.", "۹ + ۴ = ۱۳", "celebrating"),
 ])

L["G1-L33"] = dict(
 goal="تفریق از عددهای تا ۲۰ روی محور و با شکل (گذر از ده)",
 mis="کودک در گذر از ده، ده را جا می‌اندازد یا دوباره می‌شمارد.",
 setting="a long floor number line 0–20",
 objects=["number line 0–20 with 10 highlighted","toy bunny","ten-frames"],
 shots=[
  ("Bunny on 14 of a 0–20 floor number line; 10 is highlighted.",
   "سَلام! چَهاردَه مِنهایِ شِش چَند می‌شَوَد؟ خَرگوش روی چَهاردَه اَست.", "۱۴ − ۶ = ؟", "curious"),
  ("Bunny hops back 4 to land exactly on 10.",
   "اَوَّل چَهار پَرِش عَقَب تا بِه دَه بِرِسیم.", "۱۴ − ۴ = ۱۰", "explaining"),
  ("Bunny hops back 2 more: 9, 8.",
   "شِش یَعنی چَهار و دو. حالا دو پَرِشِ دیگَر: نُه، هَشت.", "۱۰ − ۲ = ۸", "counting"),
  ("Equation chain builds above the line.",
   "پَس چَهاردَه مِنهایِ شِش می‌شَوَد هَشت.", "۱۴ − ۶ = ۸", "confident"),
  ("Bunny on 12; '12 − 5 = ?'; Hana waits.",
   "حالا تو: دَوازدَه مِنهایِ پَنج. اَوَّل تا دَه بِرو.", "۱۲ − ۵ = ؟", "waiting"),
  ("Bunny hops 2 to 10, then 3 to 7; Hana cheers.",
   "آفَرین! دو تا تا دَه، سه تایِ دیگَر تا هَفت. جَواب هَفت.", "۱۲ − ۵ = ۷", "celebrating"),
 ])

L["G1-L34"] = dict(
 goal="شناخت الگوهای عددی: شمارش دوتا‌دوتا و پنج‌تا‌پنج‌تا",
 mis="کودک در شمارش دوتادوتا، عدد را یکی‌یکی جلو می‌برد.",
 setting="a shoe rack and a basket of gloves",
 objects=["5 pairs of socks","4 hands/gloves with 5 fingers each","number line 0–20"],
 shots=[
  ("Hana lines up pairs of socks.",
   "سَلام! جوراب‌ها جُفت‌جُفت‌اَند. دوتا دوتا می‌شُماریم.", "", "playful"),
  ("Each pair glows as she counts: 2, 4, 6, 8, 10.",
   "دو، چَهار، شِش، هَشت، دَه.", "۲ ۴ ۶ ۸ ۱۰", "rhythmic"),
  ("Hops of 2 drawn on a number line.",
   "هَر بار دو تا جُلو می‌رَویم.", "+۲ +۲ +۲", "explaining"),
  ("Four gloved hands; count by fives: 5, 10, 15, 20.",
   "حالا دَستکِش‌ها: پَنج، دَه، پانزدَه، بیست.", "۵ ۱۰ ۱۵ ۲۰", "rhythmic"),
  ("Sequence 2, 4, 6, __; Hana waits.",
   "حالا تو بِگو: دو، چَهار، شِش… بَعدی چیست؟", "۲، ۴، ۶، ؟", "waiting"),
  ("8 appears; Hana cheers.",
   "آفَرین! هَشت. هَر بار دو تا اِضافه می‌کُنیم.", "۸", "celebrating"),
 ])

L["G1-L35"] = dict(
 goal="حل مسئله‌های دو مرحله‌ای ساده تا ۲۰",
 mis="کودک فقط مرحله‌ی اول را حل می‌کند و همان را جواب نهایی می‌داند.",
 setting="a fruit market stall",
 objects=["7 apples in a basket","5 more apples","3 apples given away"],
 shots=[
  ("Hana has 7 apples in a basket at a market stall.",
   "سَلام! مَن هَفت سیب داشتَم.", "۷", "storytelling"),
  ("A vendor gives her 5 more apples.",
   "پَنج سیبِ دیگَر خَریدَم. مَرحَله‌یِ اَوَّل: هَفت بِه‌اضافه‌یِ پَنج می‌شَوَد دَوازدَه.", "۷ + ۵ = ۱۲", "explaining"),
  ("Hana gives 3 apples to a friend.",
   "بَعد سه سیب بِه دوستَم دادَم. مَرحَله‌یِ دُوُّم: دَوازدَه مِنهایِ سه.", "۱۲ − ۳ = ؟", "explaining"),
  ("Remaining apples counted: 9.",
   "دَوازدَه مِنهایِ سه می‌شَوَد نُه. پَس نُه سیب دارَم.", "۱۲ − ۳ = ۹", "confident"),
  ("Story: 6 birds, 4 come, 2 fly away; Hana waits.",
   "حالا تو: شِش پَرَنده بود، چَهار تا آمَدَند، دو تا رَفتَند. چَند تا ماند؟", "۶ + ۴ − ۲ = ؟", "waiting"),
  ("Steps shown: 6+4=10, 10−2=8; Hana cheers.",
   "آفَرین! اَوَّل دَه، بَعد هَشت. هَر دو مَرحَله را حَل کُن.", "۶ + ۴ = ۱۰ ، ۱۰ − ۲ = ۸", "celebrating"),
 ])

L["G1-L36"] = dict(
 goal="آشنایی با ساعت عقربه‌ای و خواندن ساعت‌های تمام",
 mis="کودک عقربه‌ی کوچک (ساعت‌شمار) و بزرگ (دقیقه‌شمار) را جابه‌جا می‌خواند.",
 setting="Hana's bedroom wall clock and a morning routine",
 objects=["large analog clock with Persian numerals ۱–۱۲","short thick hour hand","long thin minute hand"],
 shots=[
  ("Hana points at a big analog clock on the wall.",
   "سَلام! این ساعَت دو عَقرَبه دارَد.", "", "curious"),
  ("Long minute hand glows, points straight up at 12.",
   "عَقرَبه‌یِ بُزُرگ دَقیقه‌شُمار اَست. در ساعَتِ تَمام، روی دَوازدَه می‌ایستَد.", "عقربه بزرگ ← ۱۲", "explaining"),
  ("Short hour hand glows, points to 7.",
   "عَقرَبه‌یِ کوچَک ساعَت‌شُمار اَست. اینجا روی هَفت اَست.", "عقربه کوچک ← ۷", "explaining"),
  ("Hana yawns, gets up — morning; 'ساعت ۷' appears.",
   "پَس ساعَت هَفتِ صُبح اَست؛ وَقتِ بیدار شُدَن!", "ساعت ۷", "sleepy then cheerful"),
  ("Clock: minute hand on 12, hour hand on 3; Hana waits.",
   "حالا تو بِگو: ساعَت چَند اَست؟ اَوَّل عَقرَبه‌یِ کوچَک را نِگاه کُن.", "ساعت چند است؟", "waiting"),
  ("'ساعت ۳' appears; Hana cheers.",
   "آفَرین! ساعَت سه. عَقرَبه‌یِ کوچَک ساعَت را می‌گویَد.", "ساعت ۳", "celebrating"),
 ])

L["G1-L37"] = dict(
 goal="مقایسه‌ی طول‌ها با واحدهای غیراستاندارد (وجب، گام، مداد)",
 mis="کودک بین واحدها فاصله یا روی هم‌افتادگی می‌گذارد یا از لبه‌ی شیء شروع نمی‌کند.",
 setting="a classroom with a table and a rug",
 objects=["identical new pencils","a table","a rug","Hana's hand span"],
 shots=[
  ("Hana looks at a table and wonders how long it is.",
   "سَلام! این میز چِقَدر دِراز اَست؟ با مِداد اَندازه می‌گیریم.", "", "curious"),
  ("Hana lays identical pencils end to end from the table edge with no gaps: 5 pencils.",
   "مِدادها را پُشتِ سَرِ هَم می‌چینیم، بی فاصِله، اَز لَبه‌یِ میز: پَنج مِداد.", "۵ مداد", "counting"),
  ("Hana measures with hand spans: 4 spans.",
   "با وَجَبِ دَستَم هَم اَندازه می‌گیرَم: چَهار وَجَب.", "۴ وجب", "counting"),
  ("Split screen: gap between pencils marked wrong (red X), no gaps marked right (green check).",
   "اَگَر فاصِله بِگُذاریم، اَندازه دُرُست نیست.", "بدون فاصله ✓", "explaining"),
  ("A book measured as 2 pencils, a notebook as 3 pencils; Hana waits.",
   "حالا تو بِگو: کِتابِ دو مِدادی بُلَندتَر اَست یا دَفتَرِ سه مِدادی؟", "۲ مداد ○ ۳ مداد", "waiting"),
  ("Notebook glows; Hana cheers.",
   "آفَرین! دَفتَر بُلَندتَر اَست، چون مِدادِ بیشتَری جا می‌گیرَد.", "۳ > ۲", "celebrating"),
 ])

L["G1-L38"] = dict(
 goal="آشنایی با سکه‌ها و شمردن پول تا ۲۰ واحد",
 mis="کودک تعداد سکه‌ها را می‌شمارد، نه ارزش آن‌ها را.",
 setting="a toy shop counter",
 objects=["generic play coins with values 1, 2, 5, 10 (no real currency design)","a toy car with price tag 18"],
 shots=[
  ("Hana at a toy shop counter with play coins labelled 1, 2, 5, 10.",
   "سَلام! این سِکّه‌ها اَرزِشِ مُتَفاوِت دارَند: یِک، دو، پَنج و دَه.", "۱ ۲ ۵ ۱۰", "cheerful"),
  ("One 10-coin next to ten 1-coins with an equals sign.",
   "یِک سِکّه‌یِ دَه‌تایی بِه اَندازه‌یِ دَه سِکّه‌یِ یِکی می‌اَرزَد.", "۱۰ = ۱+۱+…+۱", "explaining"),
  ("Hana counts coins 10, 5, 2, 1 by value: 10, 15, 17, 18.",
   "اَز بُزُرگ شُروع می‌کُنیم: دَه، پانزدَه، هِفدَه، هِجدَه.", "۱۰+۵+۲+۱ = ۱۸", "counting"),
  ("Toy car price tag 18; Hana pays happily.",
   "قیمَتِ ماشین هِجدَه اَست. پولِ ما دَقیقاً کافی اَست.", "۱۸", "pleased"),
  ("Coins 10, 5, 5 shown; Hana waits.",
   "حالا تو بِشُمار: دَه و پَنج و پَنج، رویِ هَم چَند می‌شَوَد؟", "۱۰ + ۵ + ۵ = ؟", "waiting"),
  ("Total 20 appears; Hana cheers.",
   "آفَرین! بیست. اَرزِشِ سِکّه‌ها را بِشُمار، نَه تَعدادِشان را.", "= ۲۰", "celebrating"),
 ])

L["G1-L39"] = dict(
 goal="مرور جامع مهارت‌های ریاضی پایه‌ی اول",
 mis="کودک مهارت‌ها را جدا از هم می‌بیند؛ مرور باید پیوند آن‌ها را نشان دهد.",
 setting="a small celebration stage with a 'treasure map' of the year",
 objects=["treasure map with 5 stations: counting, add/subtract, shapes, numbers to 20, clock & money","gold stars"],
 shots=[
  ("Hana unrolls a treasure map with five stations.",
   "سَلام! اِمروز نَقشه‌یِ گَنجِ یِک سالِ ریاضی را با هَم مُرور می‌کُنیم.", "", "excited"),
  ("Station 1: shapes and counting; Hana quickly counts 3 triangles and 4 squares.",
   "ایستگاهِ اَوَّل: شِکل‌ها و شِمارِش. سه مُثَلَّث و چَهار مُرَبَّع.", "۳ ▲  ۴ ■", "brisk"),
  ("Station 2: 6 + 7 via making ten.",
   "ایستگاهِ دُوُّم: شِش بِه‌اضافه‌یِ هَفت. شِش و چَهار می‌شَوَد دَه، دَه و سه می‌شَوَد سیزدَه.", "۶ + ۷ = ۱۳", "explaining"),
  ("Station 3: place value 17 = 1 ten and 7 ones; Station 4: clock at 9.",
   "هِفدَه یَعنی یِک دَه‌تایی و هَفت یِکی. ساعَت هَم نُه اَست.", "۱۷ = ۱۰ + ۷ ، ساعت ۹", "explaining"),
  ("Final station: '15 − 7 = ?'; Hana waits.",
   "ایستگاهِ آخَر، نوبَتِ توست: پانزدَه مِنهایِ هَفت چَند می‌شَوَد؟", "۱۵ − ۷ = ؟", "waiting"),
  ("Treasure chest opens with gold stars; 8 appears; Hana celebrates.",
   "آفَرین! هَشت. پانزدَه، مِنهایِ پَنج، مِنهایِ دو. تو قَهرَمانی!", "۱۵ − ۷ = ۸", "celebrating, confetti"),
 ])
