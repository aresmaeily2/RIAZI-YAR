package com.mathmvp.riazi_yar.ui.navigation

import com.mathmvp.riazi_yar.core.StudentNames
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.mathmvp.riazi_yar.adaptive.PlacementDiagnosticEngine
import com.mathmvp.riazi_yar.audio.AudioEngine
import com.mathmvp.riazi_yar.audio.TtsEngineStatus
import com.mathmvp.riazi_yar.content.AssessmentBank
import com.mathmvp.riazi_yar.content.LessonContentV2
import com.mathmvp.riazi_yar.content.RemedialBank
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import com.mathmvp.riazi_yar.ui.components.AudioControlBar
import com.mathmvp.riazi_yar.ui.components.HanaMascotCard
import com.mathmvp.riazi_yar.ui.components.HanaPose
import com.mathmvp.riazi_yar.ui.components.LessonVideoCard
import com.mathmvp.riazi_yar.ui.components.LessonVisualModelView
import com.mathmvp.riazi_yar.ui.interactions.InteractionRouter
import com.mathmvp.riazi_yar.ui.interactions.InteractionValidator
import com.mathmvp.riazi_yar.ui.screens.ContentAdminScreen
import com.mathmvp.riazi_yar.ui.screens.ParentGate
import com.mathmvp.riazi_yar.viewmodel.RiaziViewModel
import com.mathmvp.riazi_yar.viewmodel.UiState

object AppRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val PROFILES = "profiles"
    const val GRADES_OVERVIEW = "grades_overview"
    const val PLACEMENT_TEST = "placement_test"
    const val CHAPTERS = "chapters"
    const val LESSONS = "lessons/{chapter}"
    const val LESSON_INTRO = "lesson_intro/{lessonId}"
    const val CONCEPT_DISCOVERY = "concept_discovery/{lessonId}"
    const val WORKED_EXAMPLE = "worked_example/{lessonId}"
    const val LEARNING_ACTIVITY = "learning_activity/{lessonId}"
    const val INDEPENDENT_PRACTICE = "independent_practice/{lessonId}"
    const val REMEDIAL = "remedial/{lessonId}"
    const val ASSESSMENT = "assessment/{lessonId}"
    const val LESSON_COMPLETION = "lesson_completion/{lessonId}"
    const val CHAPTER_COMPLETION = "chapter_completion/{chapter}"
    const val PROGRESS_DASHBOARD = "progress_dashboard"
    const val MASTERY_DASHBOARD = "mastery_dashboard"
    const val REVIEW_QUEUE = "review_queue"
    const val ACHIEVEMENTS = "achievements"
    const val PARENT_DASHBOARD = "parent_dashboard"
    const val PARENT_SETTINGS = "parent_settings"
    const val CONTENT_ADMIN = "content_admin"
    const val AUDIO_SETTINGS = "audio_settings"
    const val ACCESSIBILITY_SETTINGS = "accessibility_settings"
    const val ABOUT = "about"
    const val HELP = "help"
}

@Composable
private fun ErrorRetryCard(message: String, onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.titleMedium)
            Button(onClick = onRetry, modifier = Modifier.heightIn(min = 52.dp)) {
                Text("🔄 تلاش مجدد")
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: RiaziViewModel, audioEngine: AudioEngine) {
    val nav = rememberNavController()
    val manifestState by viewModel.manifestState.collectAsState()
    val gradesStructureState by viewModel.gradesStructureState.collectAsState()
    val profiles by viewModel.profiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val masteryList by viewModel.masteryList.collectAsState()
    val progressList by viewModel.lessonProgressList.collectAsState()
    val dueReviews by viewModel.dueReviews.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val nextSuggestion by viewModel.nextLessonSuggestion.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val ttsStatus by audioEngine.status.collectAsState()

    val studentName = StudentNames.display(activeProfile.name, activeProfile.profileId)

    LaunchedEffect(settings) {
        audioEngine.ttsEnabled = settings.ttsEnabled
        audioEngine.speechRate = settings.speechRate
    }

    NavHost(navController = nav, startDestination = AppRoutes.SPLASH) {
        composable(AppRoutes.SPLASH) {
            when (val st = manifestState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("در حال بارگذاری ریاضی‌یار هانا (نسخه ۳.۰.۰)...")
                    }
                }
                is UiState.Error -> {
                    ErrorRetryCard(st.message, onRetry = { viewModel.retryLoadManifest() })
                }
                is UiState.Success -> {
                    LaunchedEffect(st) {
                        nav.navigate(AppRoutes.HOME) { popUpTo(AppRoutes.SPLASH) { inclusive = true } }
                    }
                }
            }
        }

        composable(AppRoutes.HOME) {
            val totalLessonsCount = (manifestState as? UiState.Success)?.data?.lessons?.size ?: 39
            val completedLessonsCount = progressList.count { it.completed }
            val totalStars = progressList.sumOf { it.starsEarned }

            LazyColumn(modifier = Modifier.testTag("home_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        text = "Hana Math — ریاضی‌یار هانا (نسخه ۳.۰.۰)",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    HanaMascotCard(
                        pose = HanaPose.HAPPY_WELCOME,
                        headlineFa = "سلام ${StudentNames.withHonorific(studentName, "عزیز")}! خوش آمدی 🌸",
                        messageFa = "پیشرفت $studentName: ${completedLessonsCount.toFa()} از ${totalLessonsCount.toFa()} درس پایه اول | ⭐ ${totalStars.toFa()} ستاره",
                        onSpeakClick = { audioEngine.speakWelcome(studentName) }
                    )
                }

                item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("👤 دانش‌آموز فعال: $studentName", style = MaterialTheme.typography.titleMedium)
                                Text("تعداد پروفایل‌ها: ${profiles.size.coerceAtLeast(1).toFa()} | پایه ${activeProfile.selectedGrade.toFa()} - ترم ${activeProfile.selectedTerm.toFa()}")
                            }
                            Button(
                                onClick = { nav.navigate(AppRoutes.PROFILES) },
                                modifier = Modifier.testTag("btn_manage_profiles")
                            ) {
                                Text("پروفایل و تغییر نام")
                            }
                        }
                    }
                }

                if (ttsStatus == TtsEngineStatus.FALLBACK_TEXT_ONLY || ttsStatus == TtsEngineStatus.ERROR_UNAVAILABLE) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) {
                            Text(
                                text = "ℹ️ موتور خوانش صوتی فارسی (TTS) روی این دستگاه فعال نیست؛ راهنمای متنی، دیداری و رونویسی استاندارد فعال است.",
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (nextSuggestion != null) {
                    item {
                        ElevatedCard(
                            onClick = { nav.navigate("lesson_intro/${nextSuggestion!!.lessonId}") },
                            modifier = Modifier.fillMaxWidth().testTag("card_next_suggestion")
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("🚀 پیشنهاد هوشمند بعدی برای $studentName:", color = Color(0xFF1565C0), style = MaterialTheme.typography.labelLarge)
                                Text("${nextSuggestion!!.lessonId}: ${nextSuggestion!!.titleFa}", style = MaterialTheme.typography.titleMedium)
                                Text(nextSuggestion!!.reasonFa, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { nav.navigate(AppRoutes.CHAPTERS) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_start_learning")
                    ) { Text("شروع یادگیری (۸ فصل / ${totalLessonsCount.toFa()} درس)") }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { nav.navigate(AppRoutes.GRADES_OVERVIEW) },
                            modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("btn_grades_overview")
                        ) { Text("پایه‌های ۱ تا ۶ (۱۸ ترم)") }
                        OutlinedButton(
                            onClick = { nav.navigate(AppRoutes.PLACEMENT_TEST) },
                            modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("btn_placement_test")
                        ) { Text("آزمون تعیین سطح") }
                    }
                }

                item {
                    Button(
                        onClick = { nav.navigate(AppRoutes.REVIEW_QUEUE) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("صف مرور هوشمند امروز (${dueReviews.size.toFa()})") }
                }
                item {
                    Button(
                        onClick = { nav.navigate(AppRoutes.PROGRESS_DASHBOARD) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("کارنامه پیشرفت درس‌ها ($studentName)") }
                }
                item {
                    Button(
                        onClick = { nav.navigate(AppRoutes.MASTERY_DASHBOARD) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("داشبورد تسلط مهارت‌ها (SM-2)") }
                }
                item {
                    Button(
                        onClick = { nav.navigate(AppRoutes.ACHIEVEMENTS) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("دستاوردها (${achievements.size.toFa()})") }
                }
                item {
                    OutlinedButton(
                        onClick = { nav.navigate(AppRoutes.PARENT_DASHBOARD) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("داشبورد والدین و مربی 🔒") }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { nav.navigate(AppRoutes.AUDIO_SETTINGS) }, modifier = Modifier.weight(1f).heightIn(min = 50.dp)) { Text("تنظیمات صدا") }
                        OutlinedButton(onClick = { nav.navigate(AppRoutes.ACCESSIBILITY_SETTINGS) }, modifier = Modifier.weight(1f).heightIn(min = 50.dp)) { Text("دسترس‌پذیری") }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { nav.navigate(AppRoutes.HELP) }) { Text("راهنمای یادگیری") }
                        TextButton(onClick = { nav.navigate(AppRoutes.ABOUT) }) { Text("درباره و حریم خصوصی") }
                    }
                }
            }
        }

        composable(AppRoutes.PROFILES) {
            var editedName by rememberSaveable(activeProfile.profileId) { mutableStateOf(activeProfile.name) }
            var newProfileName by rememberSaveable { mutableStateOf("") }
            val focusManager = LocalFocusManager.current

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("profiles_list")
            ) {
                item {
                    Text("مدیریت پروفایل‌های دانش‌آموز", style = MaterialTheme.typography.headlineSmall)
                    HanaMascotCard(
                        pose = HanaPose.EXPLAINING,
                        headlineFa = "پروفایل اختصاصی هر دانش‌آموز",
                        messageFa = "پیشرفت، ستاره‌ها و پاسخ‌های هر دانش‌آموز کاملاً جداگانه ذخیره می‌شود."
                    )
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ویرایش نام پروفایل فعال فعلی ($studentName):", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = editedName,
                                onValueChange = { editedName = it },
                                label = { Text("نام دانش‌آموز (فارسی یا انگلیسی)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("input_edit_profile_name")
                            )
                            Button(
                                onClick = {
                                    viewModel.updateActiveProfileName(editedName)
                                    audioEngine.speakWelcome(StudentNames.display(editedName))
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_save_profile_name")
                            ) {
                                Text("ذخیره نام جدید")
                            }
                        }
                    }
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("افزودن دانش‌آموز جدید:", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = newProfileName,
                                onValueChange = { newProfileName = it },
                                label = { Text("نام دانش‌آموز جدید") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("input_new_profile_name")
                            )
                            Button(
                                onClick = {
                                    if (newProfileName.isNotBlank()) {
                                        viewModel.createAndSwitchProfile(newProfileName)
                                        newProfileName = ""
                                    }
                                    // Close the soft keyboard so the profile list and the back button are visible on small phones.
                                    focusManager.clearFocus()
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_create_profile")
                            ) {
                                Text("➕ ساخت پروفایل مستقل و انتخاب آن")
                            }
                        }
                    }
                }

                item { Text("فهرست پروفایل‌های ذخیره‌شده:", style = MaterialTheme.typography.titleMedium) }
                items(profiles) { prof ->
                    val isSelected = prof.profileId == activeProfile.profileId
                    ElevatedCard(
                        onClick = { viewModel.switchProfile(prof.profileId) },
                        modifier = Modifier.fillMaxWidth().testTag("profile_item_${prof.profileId}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(prof.name, style = MaterialTheme.typography.titleMedium)
                                Text("پایه ${prof.selectedGrade.toFa()} | ترم ${prof.selectedTerm.toFa()}")
                            }
                            Text(if (isSelected) "✅ فعال" else "انتخاب")
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = { nav.navigate(AppRoutes.HOME) }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_back_home")) {
                        Text("بازگشت به صفحه اصلی")
                    }
                }
            }
        }

        composable(AppRoutes.GRADES_OVERVIEW) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("ساختار آموزشی پایه‌های اول تا ششم (۱۸ ترم)", style = MaterialTheme.typography.headlineSmall)
                    Text("شفافیت وضعیت: پایه اول (۳ ترم / ۳۹ درس) کاملاً تکمیل و ممیزی شده است؛ پایه‌های دوم تا ششم در مرحله زیرساخت ناوبری هستند و درس ساختگی نمایش داده نمی‌شود.")
                }
                when (val gst = gradesStructureState) {
                    is UiState.Loading -> item { Text("در حال بارگذاری ساختار ۱۸ ترمی...") }
                    is UiState.Error -> item { Text(gst.message, color = MaterialTheme.colorScheme.error) }
                    is UiState.Success -> {
                        items(gst.data.grades) { g ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val badge = if (g.isPlayable) "✅ محتوای کامل و ممیزی‌شده (${g.totalLessons.toFa()} درس)"
                                    else "🏗️ زیرساخت آماده — محتوا در نقشه راه"
                                    Text("${g.titleFa} — $badge", style = MaterialTheme.typography.titleMedium)
                                    if (g.honestStatusNoteFa.isNotBlank()) {
                                        Text(g.honestStatusNoteFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                                    }
                                    g.terms.forEach { t ->
                                        Text("• ${t.titleFa} [ترم کل ${t.globalTermIndex.toFa()} از ۱۸]")
                                    }
                                    if (g.isPlayable) {
                                        Button(
                                            onClick = { nav.navigate(AppRoutes.CHAPTERS) },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                        ) { Text("ورود به درس‌های پایه اول") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.PLACEMENT_TEST) {
            val diagQuestions = remember { PlacementDiagnosticEngine.buildDiagnosticQuestions() }
            var qIdx by rememberSaveable { mutableIntStateOf(0) }
            var results by rememberSaveable { mutableStateOf(listOf<Boolean>()) }

            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (qIdx >= diagQuestions.size) {
                    val rec = PlacementDiagnosticEngine.evaluatePlacement(results, studentName)
                    item {
                        HanaMascotCard(
                            pose = HanaPose.CELEBRATING,
                            headlineFa = "نتیجه آزمون تعیین سطح $studentName",
                            messageFa = rec.summaryFa,
                            onSpeakClick = { audioEngine.speak(rec.summaryFa, studentName) }
                        )
                    }
                    item {
                        Text("پاسخ صحیح: ${rec.scoreOutOfSix.toFa()} از ${diagQuestions.size.toFa()} | ترم پیشنهادی: ترم ${rec.recommendedTerm.toFa()}")
                        Button(
                            onClick = {
                                viewModel.savePlacementOutcome(rec)
                                nav.navigate("lesson_intro/${rec.recommendedLessonId}")
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                        ) {
                            Text("شروع از درس پیشنهادی (${rec.recommendedLessonId}) ➡️")
                        }
                    }
                } else {
                    val q = diagQuestions[qIdx]
                    item {
                        HanaMascotCard(
                            pose = HanaPose.THINKING,
                            headlineFa = "آزمون تعیین سطح (${(qIdx + 1).toFa()} از ${diagQuestions.size.toFa()})",
                            messageFa = PersianMathFormatter.formatForUi(q.promptFa, studentName),
                            onSpeakClick = { audioEngine.speakQuestion(q.promptFa, studentName) }
                        )
                    }
                    items(q.options) { opt ->
                        OutlinedButton(
                            onClick = {
                                val ok = InteractionValidator.validateOptionSelection(opt, q.correctAnswer).isCorrect
                                results = results + ok
                                qIdx++
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Text(PersianMathFormatter.formatForUi(opt.labelFa, studentName))
                        }
                    }
                }
            }
        }

        composable(AppRoutes.CHAPTERS) {
            val lessonsAll = (manifestState as? UiState.Success)?.data?.lessons.orEmpty()
            val chapters = lessonsAll.map { it.chapterNumber }.distinct().sorted()
            LazyColumn(modifier = Modifier.testTag("chapters_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text("انتخاب فصل", style = MaterialTheme.typography.headlineSmall)
                    Text("پایه اول ابتدایی — ۳ ترم و ۸ فصل (${lessonsAll.size.toFa()} درس ممیزی‌شده)")
                }
                items(chapters) { ch ->
                    val chLessons = lessonsAll.filter { it.chapterNumber == ch }
                    val termNum = chLessons.firstOrNull()?.termNumber ?: 1
                    val doneCount = chLessons.count { entry -> progressList.any { it.lessonId == entry.lessonId && it.completed } }
                    ElevatedCard(
                        onClick = { nav.navigate("lessons/$ch") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).testTag("chapter_card_$ch")
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ترم ${termNum.toFa()} — فصل ${ch.toFa()} (${chLessons.size.toFa()} درس)", style = MaterialTheme.typography.titleMedium)
                            Text("تکمیل‌شده برای $studentName: ${doneCount.toFa()} از ${chLessons.size.toFa()} درس")
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LESSONS) { bs ->
            val ch = bs.arguments?.getString("chapter")?.toIntOrNull() ?: 1
            val lessons = (manifestState as? UiState.Success)?.data?.lessons?.filter { it.chapterNumber == ch }.orEmpty()
            LazyColumn(modifier = Modifier.testTag("lessons_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("درس‌های فصل ${ch.toFa()}", style = MaterialTheme.typography.headlineSmall) }
                items(lessons) { l ->
                    val prog = progressList.find { it.lessonId == l.lessonId }
                    val statusBadge = when {
                        prog?.completed == true -> "✅ تکمیل‌شده (${"⭐".repeat(prog.starsEarned)})"
                        (prog?.practiceAnsweredCount ?: 0) > 0 -> "⏳ در حال یادگیری (${prog?.practiceAnsweredCount?.toFa()} تمرین)"
                        else -> "🆕 آماده شروع"
                    }
                    ElevatedCard(
                        onClick = { nav.navigate("lesson_intro/${l.lessonId}") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).testTag("lesson_card_${l.lessonId}")
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = PersianMathFormatter.formatForUi("درس ${l.lessonNumber.toFa()}: ${l.titleFa}", studentName),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(statusBadge)
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LESSON_INTRO) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
            var reloadTrigger by rememberSaveable(lid) { mutableIntStateOf(0) }
            LaunchedEffect(lid, reloadTrigger) {
                lessonState = UiState.Loading
                lessonState = viewModel.loadLessonState(lid)
            }
            when (val st = lessonState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری درس...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = { reloadTrigger++ })
                is UiState.Success -> {
                    val l = st.data
                    val totalQ = l.independentPracticeQuestions.size
                    val prog = progressList.find { it.lessonId == lid }
                    LazyColumn(modifier = Modifier.testTag("lesson_intro_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            HanaMascotCard(
                                pose = HanaPose.EXPLAINING,
                                headlineFa = PersianMathFormatter.formatForUi(l.titleFa, studentName),
                                messageFa = PersianMathFormatter.formatForUi(l.warmUpStoryFa.ifBlank { l.lessonSummary.visualTakeaway }, studentName),
                                onSpeakClick = { audioEngine.speakLessonInstruction(l.titleFa, l.lessonSummary.visualTakeaway, studentName) }
                            )
                        }
                        item { LessonVideoCard(lessonId = lid) }
                        item {
                            AudioControlBar(
                                audioEngine = audioEngine,
                                primaryTextFa = "${l.titleFa}. ${l.lessonSummary.visualTakeaway}",
                                studentName = studentName
                            )
                        }
                        item {
                            LessonVisualModelView(
                                visualModelType = l.visualModelType,
                                lessonNumber = l.lessonNumber,
                                titleFa = l.titleFa
                            )
                        }
                        if (l.learningObjectivesFa.isNotEmpty()) {
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("🎯 هدف‌های یادگیری این درس:", style = MaterialTheme.typography.titleMedium)
                                        l.learningObjectivesFa.forEach { obj ->
                                            Text("• ${PersianMathFormatter.formatForUi(obj, studentName)}")
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { nav.navigate("concept_discovery/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) { Text("۱. شروع داستان و کشف مفهوم دیداری") }
                        }
                        item {
                            Button(
                                onClick = { nav.navigate("worked_example/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) { Text("۲. مثال‌های حل‌شده گام‌به‌گام (${l.workedExamples.size.toFa()})") }
                        }
                        item {
                            Button(
                                onClick = { nav.navigate("learning_activity/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) { Text("۳. فعالیت هدایت‌شده تعاملی (${l.guidedActivities.size.toFa()} گام)") }
                        }
                        item {
                            Button(
                                onClick = { nav.navigate("independent_practice/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("btn_enter_practice")
                            ) {
                                val doneQ = prog?.practiceAnsweredCount ?: 0
                                Text("۴. تمرین مستقل (${doneQ.toFa()} از ${totalQ.toFa()} سؤال)")
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { nav.navigate("remedial/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("۵. مسیر جبرانی هدفمند") }
                        }
                        item {
                            OutlinedButton(
                                onClick = { nav.navigate("assessment/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("۶. سنجش پایانی درس") }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.CONCEPT_DISCOVERY) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
            LaunchedEffect(lid) { lessonState = viewModel.loadLessonState(lid) }
            when (val st = lessonState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری بخش کشف مفهوم...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val l = st.data
                    var activeStep by rememberSaveable(lid) { mutableIntStateOf(0) }
                    val steps = l.conceptDiscovery.discoveryStepsFa.ifEmpty { l.lessonSummary.keyConcepts }
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            HanaMascotCard(
                                pose = HanaPose.SURPRISED,
                                headlineFa = "کشف مفهوم — ${l.titleFa}",
                                messageFa = PersianMathFormatter.formatForUi(l.conceptDiscovery.storyPromptFa.ifBlank { l.warmUpStoryFa }, studentName),
                                onSpeakClick = { audioEngine.speak(l.warmUpStoryFa, studentName) }
                            )
                        }
                        item {
                            LessonVisualModelView(
                                visualModelType = l.visualModelType,
                                lessonNumber = l.lessonNumber,
                                titleFa = l.titleFa
                            )
                        }
                        items(steps.take(activeStep + 1)) { stepText ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Text("🔍 ${PersianMathFormatter.formatForUi(stepText, studentName)}", modifier = Modifier.padding(12.dp))
                            }
                        }
                        item {
                            if (activeStep < steps.lastIndex) {
                                Button(
                                    onClick = { activeStep++ },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                ) { Text("گام بعدی کشف مفهوم (${(activeStep + 1).toFa()} از ${steps.size.toFa()})") }
                            } else {
                                Button(
                                    onClick = { nav.navigate("worked_example/$lid") },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                ) { Text("ادامه به مثال‌های حل‌شده ➡️") }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.WORKED_EXAMPLE) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
            LaunchedEffect(lid) { lessonState = viewModel.loadLessonState(lid) }
            when (val st = lessonState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری مثال‌های حل‌شده...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val l = st.data
                    var exIndex by rememberSaveable(lid) { mutableIntStateOf(0) }
                    val examples = l.workedExamples
                    if (examples.isEmpty()) {
                        ErrorRetryCard("هیچ مثال حل‌شده‌ای برای این درس ثبت نشده است.") { nav.popBackStack() }
                    } else {
                        val ex = examples[exIndex.coerceIn(0, examples.lastIndex)]
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.EXPLAINING,
                                    headlineFa = "مثال حل‌شده ${(exIndex + 1).toFa()} از ${examples.size.toFa()}",
                                    messageFa = PersianMathFormatter.formatForUi(ex.promptFa, studentName),
                                    onSpeakClick = { audioEngine.speakQuestion(ex.promptFa, studentName) }
                                )
                            }
                            item {
                                LessonVisualModelView(
                                    visualModelType = l.visualModelType,
                                    lessonNumber = l.lessonNumber,
                                    titleFa = l.titleFa
                                )
                            }
                            items(ex.stepsFa) { step ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text(PersianMathFormatter.formatForUi(step, studentName), modifier = Modifier.padding(12.dp))
                                }
                            }
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                    Text(
                                        text = "✅ پاسخ نهایی: ${PersianMathFormatter.formatForUi(ex.finalAnswer, studentName)}",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                            item {
                                if (exIndex < examples.lastIndex) {
                                    Button(
                                        onClick = { exIndex++ },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                    ) { Text("مشاهده مثال بعدی") }
                                } else {
                                    Button(
                                        onClick = {
                                            viewModel.markExamplesViewed(lid, l.independentPracticeQuestions.size)
                                            nav.navigate("learning_activity/$lid")
                                        },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                    ) { Text("ورود به فعالیت هدایت‌شده تعاملی ➡️") }
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LEARNING_ACTIVITY) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
            LaunchedEffect(lid) { lessonState = viewModel.loadLessonState(lid) }
            var guidedIdx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var guidedFeedback by rememberSaveable(lid) { mutableStateOf("") }
            var lastOk by rememberSaveable(lid) { mutableStateOf<Boolean?>(null) }

            when (val st = lessonState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری فعالیت هدایت‌شده...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val l = st.data
                    val guidedList = l.guidedActivities.ifEmpty { l.independentPracticeQuestions.take(3) }
                    val gq = guidedList[guidedIdx.coerceIn(0, guidedList.lastIndex)]
                    val pose = when (lastOk) {
                        true -> HanaPose.CELEBRATING
                        false -> HanaPose.GUIDING_ERROR
                        null -> HanaPose.MANIPULATIVES
                    }
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            HanaMascotCard(
                                pose = pose,
                                headlineFa = "فعالیت هدایت‌شده (${(guidedIdx + 1).toFa()} از ${guidedList.size.toFa()})",
                                messageFa = PersianMathFormatter.formatForUi(gq.promptFa, studentName),
                                onSpeakClick = { audioEngine.speakQuestion(gq.promptFa, studentName) }
                            )
                        }
                        item {
                            AudioControlBar(
                                audioEngine = audioEngine,
                                primaryTextFa = gq.promptFa,
                                studentName = studentName,
                                options = gq.options
                            )
                        }
                        item {
                            InteractionRouter(
                                question = gq,
                                studentName = studentName,
                                onSpeakText = { txt -> audioEngine.speakHint(txt, studentName) }
                            ) { outcome, hints ->
                                viewModel.submitAnswer(
                                    lessonId = lid,
                                    skillCode = gq.skillCode,
                                    questionId = gq.questionId,
                                    interactionType = gq.interactionType,
                                    isCorrect = outcome.isCorrect,
                                    misconceptionCode = outcome.misconceptionCode,
                                    hintsUsed = hints,
                                    isIndependentPractice = false
                                )
                                lastOk = outcome.isCorrect
                                if (outcome.isCorrect) {
                                    guidedFeedback = PersianMathFormatter.formatForUi(gq.feedbackPolicy.successMessageFa, studentName)
                                    audioEngine.speakFeedback(true, gq.feedbackPolicy.successMessageFa, studentName)
                                    if (guidedIdx < guidedList.lastIndex) {
                                        guidedIdx++
                                    } else {
                                        viewModel.markGuidedActivityCompleted(lid, l.independentPracticeQuestions.size)
                                        nav.navigate("independent_practice/$lid")
                                    }
                                } else {
                                    guidedFeedback = PersianMathFormatter.formatForUi(gq.feedbackPolicy.hintOnFirstErrorFa, studentName)
                                    audioEngine.speakFeedback(false, gq.feedbackPolicy.hintOnFirstErrorFa, studentName)
                                }
                            }
                        }
                        if (guidedFeedback.isNotBlank()) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                                    Text(guidedFeedback, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.INDEPENDENT_PRACTICE) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
            var idx by rememberSaveable(lid, activeProfile.profileId) { mutableIntStateOf(0) }
            var initializedFromDb by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf(false) }
            var feedback by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf("") }
            var consecutiveWrongOnCurrent by rememberSaveable(lid, activeProfile.profileId) { mutableIntStateOf(0) }
            var lastWasCorrect by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf<Boolean?>(null) }

            LaunchedEffect(lid, activeProfile.profileId) {
                val loaded = viewModel.loadLessonState(lid)
                lessonState = loaded
                if (loaded is UiState.Success && !initializedFromDb) {
                    val savedProg = viewModel.getOrInitLessonProgress(lid, loaded.data.independentPracticeQuestions.size)
                    idx = savedProg.currentQuestionIndex.coerceIn(0, loaded.data.independentPracticeQuestions.lastIndex)
                    initializedFromDb = true
                }
            }

            when (val st = lessonState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری تمرین‌های مستقل...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val l = st.data
                    val questions = l.independentPracticeQuestions
                    val totalQuestions = questions.size
                    val safeIdx = idx.coerceIn(0, questions.lastIndex)
                    val q = questions[safeIdx]
                    val practicePose = when {
                        lastWasCorrect == true -> HanaPose.CELEBRATING
                        consecutiveWrongOnCurrent >= 2 -> HanaPose.TRY_AGAIN
                        consecutiveWrongOnCurrent == 1 -> HanaPose.GUIDING_ERROR
                        q.interactionType in listOf("drag_and_drop_count", "tally_mark_builder") -> HanaPose.COUNTING
                        else -> HanaPose.SOLVING
                    }

                    LazyColumn(modifier = Modifier.testTag("independent_practice_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            LinearProgressIndicator(
                                progress = { (safeIdx + 1).toFloat() / totalQuestions.toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HanaMascotCard(
                                pose = practicePose,
                                headlineFa = "تمرین مستقل ${(safeIdx + 1).toFa()} از ${totalQuestions.toFa()} ($studentName)",
                                messageFa = PersianMathFormatter.formatForUi(q.promptFa, studentName),
                                onSpeakClick = { audioEngine.speakQuestion(q.promptFa, studentName) }
                            )
                        }
                        item {
                            AudioControlBar(
                                audioEngine = audioEngine,
                                primaryTextFa = q.promptFa,
                                studentName = studentName,
                                options = q.options
                            )
                        }
                        item {
                            InteractionRouter(
                                question = q,
                                studentName = studentName,
                                onSpeakText = { txt -> audioEngine.speakHint(txt, studentName) }
                            ) { outcome, hints ->
                                viewModel.submitAnswer(
                                    lessonId = lid,
                                    skillCode = q.skillCode,
                                    questionId = q.questionId,
                                    interactionType = q.interactionType,
                                    isCorrect = outcome.isCorrect,
                                    misconceptionCode = outcome.misconceptionCode,
                                    hintsUsed = hints,
                                    questionIndex = safeIdx,
                                    totalQuestions = totalQuestions,
                                    isIndependentPractice = true
                                )
                                lastWasCorrect = outcome.isCorrect
                                if (outcome.isCorrect) {
                                    consecutiveWrongOnCurrent = 0
                                    feedback = PersianMathFormatter.formatForUi(q.feedbackPolicy.successMessageFa, studentName)
                                    audioEngine.speakFeedback(true, q.feedbackPolicy.successMessageFa, studentName)
                                    if (safeIdx < questions.lastIndex) {
                                        idx = safeIdx + 1
                                    } else {
                                        nav.navigate("assessment/$lid")
                                    }
                                } else {
                                    consecutiveWrongOnCurrent++
                                    val rawHint = if (consecutiveWrongOnCurrent >= 2 && q.feedbackPolicy.scaffoldedHintFa.isNotBlank()) {
                                        q.feedbackPolicy.scaffoldedHintFa
                                    } else {
                                        q.feedbackPolicy.hintOnFirstErrorFa
                                    }
                                    feedback = PersianMathFormatter.formatForUi(rawHint, studentName)
                                    audioEngine.speakFeedback(false, rawHint, studentName)
                                }
                            }
                        }
                        if (feedback.isNotEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (lastWasCorrect == true) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)
                                    ),
                                    modifier = Modifier.testTag("practice_feedback_card")
                                ) {
                                    Text(feedback, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                        if (consecutiveWrongOnCurrent >= 2) {
                            item {
                                OutlinedButton(
                                    onClick = { nav.navigate("remedial/$lid") },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                ) {
                                    Text("🛠️ ورود به تمرین جبرانی با راهنمایی هانا")
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.REMEDIAL) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var remState by remember(lid) { mutableStateOf<UiState<RemedialBank>>(UiState.Loading) }
            var remIdx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var remFeedback by rememberSaveable(lid) { mutableStateOf("") }
            var remCompleted by rememberSaveable(lid) { mutableStateOf(false) }

            LaunchedEffect(lid) {
                val lState = viewModel.loadLessonState(lid)
                remState = when (lState) {
                    is UiState.Success -> viewModel.loadRemedialState(lState.data)
                    is UiState.Error -> UiState.Error(lState.message)
                    is UiState.Loading -> UiState.Loading
                }
            }

            when (val st = remState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری مسیر جبرانی...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val bank = st.data
                    val totalRem = bank.questions.size
                    if (remCompleted) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HanaMascotCard(
                                pose = HanaPose.CELEBRATING,
                                headlineFa = "آفرین ${StudentNames.withHonorific(studentName, "جان")}!",
                                messageFa = "مسیر جبرانی (${totalRem.toFa()} سؤال) با موفقیت کامل شد."
                            )
                            Button(
                                onClick = { nav.navigate("independent_practice/$lid") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) { Text("بازگشت به ادامه تمرین مستقل") }
                        }
                    } else {
                        val rq = bank.questions[remIdx.coerceIn(0, bank.questions.lastIndex)]
                        val pq = rq.toPracticeQuestion()
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.TRY_AGAIN,
                                    headlineFa = "تمرین جبرانی (${(remIdx + 1).toFa()} از ${totalRem.toFa()})",
                                    messageFa = PersianMathFormatter.formatForUi(rq.promptFa, studentName),
                                    onSpeakClick = { audioEngine.speakQuestion(rq.promptFa, studentName) }
                                )
                            }
                            item {
                                AudioControlBar(audioEngine, rq.promptFa, studentName, rq.options)
                            }
                            item {
                                InteractionRouter(pq, studentName, { audioEngine.speakHint(it, studentName) }) { outcome, hints ->
                                    viewModel.submitAnswer(
                                        lessonId = lid,
                                        skillCode = rq.skillCode,
                                        questionId = rq.questionId,
                                        interactionType = rq.interactionType,
                                        isCorrect = outcome.isCorrect,
                                        misconceptionCode = if (outcome.isCorrect) null else rq.targetMisconceptionCode,
                                        hintsUsed = hints,
                                        isIndependentPractice = false
                                    )
                                    if (outcome.isCorrect) {
                                        remFeedback = PersianMathFormatter.formatForUi(rq.feedbackPolicy.successMessageFa, studentName)
                                        audioEngine.speakFeedback(true, rq.feedbackPolicy.successMessageFa, studentName)
                                        if (remIdx < bank.questions.lastIndex) remIdx++ else remCompleted = true
                                    } else {
                                        val h = rq.feedbackPolicy.scaffoldedHintFa.ifBlank { rq.feedbackPolicy.hintOnFirstErrorFa }
                                        remFeedback = PersianMathFormatter.formatForUi(h, studentName)
                                        audioEngine.speakFeedback(false, h, studentName)
                                    }
                                }
                            }
                            if (remFeedback.isNotBlank()) {
                                item {
                                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) {
                                        Text(remFeedback, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.ASSESSMENT) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            var lessonObj by remember(lid) { mutableStateOf<LessonContentV2?>(null) }
            var asmState by remember(lid) { mutableStateOf<UiState<AssessmentBank>>(UiState.Loading) }
            var idx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var correctCount by rememberSaveable(lid) { mutableIntStateOf(0) }
            var submitted by rememberSaveable(lid) { mutableStateOf(false) }

            LaunchedEffect(lid) {
                val lState = viewModel.loadLessonState(lid)
                if (lState is UiState.Success) {
                    lessonObj = lState.data
                    asmState = viewModel.loadAssessmentState(lState.data)
                } else if (lState is UiState.Error) {
                    asmState = UiState.Error(lState.message)
                }
            }

            when (val st = asmState) {
                is UiState.Loading -> Box(Modifier.padding(24.dp)) { Text("در حال بارگذاری سنجش پایانی...") }
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = {})
                is UiState.Success -> {
                    val a = st.data
                    val totalQ = a.questions.size
                    val thresholdPct = a.passingScorePercent
                    val scorePct = if (totalQ > 0) ((correctCount * 100f) / totalQ.toFloat()).toInt() else 0
                    val passed = scorePct >= thresholdPct

                    if (submitted) {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                HanaMascotCard(
                                    pose = if (passed) HanaPose.CELEBRATING else HanaPose.TRY_AGAIN,
                                    headlineFa = if (passed) "🎉 آفرین $studentName! قبول شدی (${scorePct.toFa()}٪)" else "💡 تلاش دوباره برای $studentName (${scorePct.toFa()}٪)",
                                    messageFa = "پاسخ صحیح: ${correctCount.toFa()} از ${totalQ.toFa()} سؤال (حد نصاب قبولی: ${thresholdPct.toFa()}٪)"
                                )
                            }
                            items(a.questions) { rq ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(PersianMathFormatter.formatForUi(rq.promptFa, studentName), style = MaterialTheme.typography.bodyMedium)
                                        Text("توضیح پاسخ: ${PersianMathFormatter.formatForUi(rq.feedbackPolicy.postSubmitFeedbackFa, studentName)}", color = Color(0xFF2E7D32))
                                    }
                                }
                            }
                            item {
                                if (passed) {
                                    Button(
                                        onClick = { nav.navigate("lesson_completion/$lid") },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                    ) { Text("مشاهده لوح پایان درس ➡️") }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { idx = 0; correctCount = 0; submitted = false },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                        ) { Text("🔄 تلاش دوباره در سنجش پایانی") }
                                        OutlinedButton(
                                            onClick = { nav.navigate("remedial/$lid") },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                        ) { Text("ورود به تمرین جبرانی پیش از آزمون مجدد") }
                                    }
                                }
                            }
                        }
                    } else {
                        val q = a.questions[idx.coerceIn(0, a.questions.lastIndex)]
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.SOLVING,
                                    headlineFa = "سنجش پایانی (${(idx + 1).toFa()} از ${totalQ.toFa()})",
                                    messageFa = PersianMathFormatter.formatForUi(q.promptFa, studentName),
                                    onSpeakClick = { audioEngine.speakQuestion(q.promptFa, studentName) }
                                )
                            }
                            item { AudioControlBar(audioEngine, q.promptFa, studentName, q.options) }
                            item {
                                InteractionRouter(q, studentName) { outcome, hints ->
                                    val updatedCorrect = if (outcome.isCorrect) correctCount + 1 else correctCount
                                    correctCount = updatedCorrect
                                    viewModel.submitAnswer(
                                        lessonId = lid,
                                        skillCode = q.skillCode,
                                        questionId = q.questionId,
                                        interactionType = q.interactionType,
                                        isCorrect = outcome.isCorrect,
                                        misconceptionCode = outcome.misconceptionCode,
                                        hintsUsed = hints,
                                        isIndependentPractice = false
                                    )
                                    if (idx < a.questions.lastIndex) {
                                        idx++
                                    } else {
                                        val practiceTotal = lessonObj?.independentPracticeQuestions?.size ?: 30
                                        viewModel.recordAssessmentAndEvaluateCompletion(
                                            lessonId = lid,
                                            totalPracticeQuestions = practiceTotal,
                                            assessmentCorrectCount = updatedCorrect,
                                            assessmentTotalCount = totalQ,
                                            passingThresholdPercent = thresholdPct
                                        )
                                        submitted = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LESSON_COMPLETION) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val prog = progressList.find { it.lessonId == lid }
            val stars = prog?.starsEarned ?: 0
            val scorePct = prog?.assessmentScorePercent ?: 0
            val fullyCompleted = prog?.completed == true

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HanaMascotCard(
                    pose = if (fullyCompleted) HanaPose.CELEBRATING else HanaPose.EXPLAINING,
                    headlineFa = if (fullyCompleted) "🎉 تبریک $studentName! درس $lid کامل شد." else "📋 وضعیت پیشرفت $studentName در درس $lid",
                    messageFa = "ستاره‌ها: ${if (stars > 0) "⭐".repeat(stars) else "بدون ستاره"} | سنجش: ${scorePct.toFa()}٪ | تمرین: ${(prog?.practiceAnsweredCount ?: 0).toFa()}"
                )
                Button(onClick = { nav.navigate(AppRoutes.HOME) }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text("بازگشت به خانه")
                }
            }
        }

        composable(AppRoutes.CHAPTER_COMPLETION) { bs ->
            val ch = bs.arguments?.getString("chapter") ?: "1"
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HanaMascotCard(
                    pose = HanaPose.CELEBRATING,
                    headlineFa = "🏆 پایان فصل ${ch.toFa()} برای $studentName",
                    messageFa = "گام‌به‌گام به تسلط کامل نزدیک‌تر می‌شوی!"
                )
                Button(onClick = { nav.navigate(AppRoutes.HOME) }, modifier = Modifier.heightIn(min = 54.dp)) { Text("بازگشت به خانه") }
            }
        }

        composable(AppRoutes.PROGRESS_DASHBOARD) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("کارنامه پیشرفت درس‌ها — $studentName", style = MaterialTheme.typography.headlineSmall) }
                if (progressList.isEmpty()) {
                    item { Text("هنوز هیچ درسی برای پروفایل «$studentName» شروع نشده است.") }
                }
                items(progressList) { p ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${p.lessonId} — ${if (p.completed) "✅ تکمیل‌شده" else "⏳ در جریان"}")
                            Text("تمرین: ${p.practiceAnsweredCount.toFa()}/${p.totalQuestionsCount.toFa()} | سنجش: ${p.assessmentScorePercent.toFa()}٪ | ستاره: ${p.starsEarned.toFa()}")
                        }
                    }
                }
            }
        }

        composable(AppRoutes.MASTERY_DASHBOARD) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("داشبورد تسلط مهارت‌ها ($studentName — SM-2)", style = MaterialTheme.typography.headlineSmall) }
                if (masteryList.isEmpty()) {
                    item { Text("هنوز تلاشی برای پروفایل «$studentName» ثبت نشده است.") }
                }
                items(masteryList) { m ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${m.skillId} | تسلط: ${(m.masteryScore * 100).toInt().toFa()}٪")
                            Text("سطح: ${m.difficultyLevel} | تکرار موفق: ${m.repetitionCount.toFa()} | مرور بعدی: ${m.reviewIntervalDays.toFa()} روز")
                        }
                    }
                }
            }
        }

        composable(AppRoutes.REVIEW_QUEUE) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("صف مرور هوشمند $studentName (${dueReviews.size.toFa()})", style = MaterialTheme.typography.headlineSmall) }
                if (dueReviews.isEmpty()) {
                    item { Text("هیچ مرور سررسیدشده‌ای برای امروز وجود ندارد.") }
                }
                items(dueReviews) { r ->
                    ElevatedCard(
                        onClick = { nav.navigate("lesson_intro/${r.lessonId}") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("درس ${r.lessonId} (${r.skillId})", style = MaterialTheme.typography.titleMedium)
                            Text(r.priorityReasonFa)
                        }
                    }
                }
            }
        }

        composable(AppRoutes.ACHIEVEMENTS) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("دستاوردهای $studentName (${achievements.size.toFa()})", style = MaterialTheme.typography.headlineSmall) }
                if (achievements.isEmpty()) {
                    item { Text("با تکمیل واقعی درس‌ها و کسب تسلط، دستاوردهای جدید باز می‌شوند.") }
                }
                items(achievements) { a -> Text("⭐ ${a.titleFa}") }
            }
        }

        composable(AppRoutes.PARENT_DASHBOARD) {
            ParentGate {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("داشبورد تحلیلی والدین و مربی ($studentName)", style = MaterialTheme.typography.headlineSmall)
                        Text("تمام داده‌ها ۱۰۰٪ محلی روی همین دستگاه و به تفکیک هر پروفایل ذخیره شده‌اند.")
                    }
                    item {
                        OutlinedButton(onClick = { nav.navigate(AppRoutes.PARENT_SETTINGS) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                            Text("تنظیمات و مدیریت داده پروفایل فعلی")
                        }
                    }
                    item {
                        OutlinedButton(onClick = { nav.navigate(AppRoutes.CONTENT_ADMIN) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_content_admin")) {
                            Text("پنل مالک: مدیریت محتوا و فیلم‌ها")
                        }
                    }
                    items(masteryList) { m ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("مهارت ${m.skillId} (${m.lessonId}) — تسلط: ${(m.masteryScore * 100).toInt().toFa()}٪")
                                Text("درست: ${m.correctCount.toFa()} | نادرست: ${m.wrongCount.toFa()} | راهنما: ${m.hintsUsedTotal.toFa()}")
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.CONTENT_ADMIN) {
            ParentGate {
                ContentAdminScreen(onBack = { nav.popBackStack() })
            }
        }

        composable(AppRoutes.PARENT_SETTINGS) {
            ParentGate {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("مدیریت داده پروفایل «$studentName»", style = MaterialTheme.typography.headlineSmall)
                    Button(
                        onClick = { viewModel.resetAllChildProgress() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("پاک کردن پیشرفت فقط برای پروفایل «$studentName»") }
                    OutlinedButton(onClick = { nav.navigate(AppRoutes.HOME) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text("بازگشت")
                    }
                }
            }
        }

        composable(AppRoutes.AUDIO_SETTINGS) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("تنظیمات صدای فارسی", style = MaterialTheme.typography.headlineSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("خوانش صوتی فارسی (TTS)")
                    Switch(
                        checked = settings.ttsEnabled,
                        onCheckedChange = { viewModel.updateSettings(settings.copy(ttsEnabled = it)) }
                    )
                }
                Text("سرعت گفتار: ${PersianMathFormatter.formatForUi(String.format("%.1f", settings.speechRate))}")
                Slider(
                    value = settings.speechRate,
                    onValueChange = { viewModel.updateSettings(settings.copy(speechRate = it)) },
                    valueRange = 0.6f..1.3f
                )
                Button(
                    onClick = { audioEngine.speak("سلام $studentName! حاصل 13 - 6 = 7 است.", studentName) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("🔊 آزمایش پخش صدای فارسی و فرمول ریاضی") }
            }
        }

        composable(AppRoutes.ACCESSIBILITY_SETTINGS) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("دسترس‌پذیری", style = MaterialTheme.typography.headlineSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("کاهش انیمیشن‌ها")
                    Switch(
                        checked = settings.reduceMotion,
                        onCheckedChange = { viewModel.updateSettings(settings.copy(reduceMotion = it)) }
                    )
                }
            }
        }

        composable(AppRoutes.HELP) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("راهنمای یادگیری با هانا", style = MaterialTheme.typography.headlineSmall)
                Text("۱. ابتدا با مدل دیداری زنده مفهوم را لمس کن.\n۲. سه مثال حل‌شده را ببین.\n۳. فعالیت هدایت‌شده و تمرین مستقل را با ابزارهای تعاملی انجام بده.\n۴. در سنجش پایانی ستاره‌هایت را بگیر!")
            }
        }

        composable(AppRoutes.ABOUT) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hana Math — ریاضی‌یار هانا (نسخه ۳.۰.۰)", style = MaterialTheme.typography.headlineSmall)
                Text("معماری ۱۰۰٪ آفلاین، بدون هیچ مجوز اینترنت یا ردیابی، طراحی‌شده برای امنیت و یادگیری عمیق کودکان.")
            }
        }
    }
}
