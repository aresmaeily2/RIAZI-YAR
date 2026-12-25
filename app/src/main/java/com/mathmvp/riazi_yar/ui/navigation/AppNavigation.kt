package com.mathmvp.riazi_yar.ui.navigation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.tts.TextToSpeech
import com.mathmvp.riazi_yar.core.StudentNames
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.mathmvp.riazi_yar.adaptive.PlacementDiagnosticEngine
import com.mathmvp.riazi_yar.audio.AudioEngine
import com.mathmvp.riazi_yar.audio.TtsEngineStatus
import com.mathmvp.riazi_yar.content.AssessmentBank
import com.mathmvp.riazi_yar.content.LessonContentV2
import com.mathmvp.riazi_yar.content.ManifestLessonEntry
import com.mathmvp.riazi_yar.content.RemedialBank
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.PersianUtils.toFa
import com.mathmvp.riazi_yar.ui.components.AudioControlBar
import com.mathmvp.riazi_yar.ui.components.BigTile
import com.mathmvp.riazi_yar.ui.components.HanaInk
import com.mathmvp.riazi_yar.ui.components.HanaMascotCard
import com.mathmvp.riazi_yar.ui.components.HanaPose
import com.mathmvp.riazi_yar.ui.components.HanaTopBar
import com.mathmvp.riazi_yar.ui.components.LessonBottomBar
import com.mathmvp.riazi_yar.ui.components.LessonPartChips
import com.mathmvp.riazi_yar.ui.components.LessonVideoCard
import com.mathmvp.riazi_yar.ui.components.LessonVisualModelView
import com.mathmvp.riazi_yar.ui.components.StepNavigator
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
    const val LESSONS = "lessons?chapter={chapter}"
    const val LESSON_INTRO = "lesson_intro/{lessonId}"
    const val CONCEPT_DISCOVERY = "concept_discovery/{lessonId}"
    const val WORKED_EXAMPLE = "worked_example/{lessonId}"
    const val LEARNING_ACTIVITY = "learning_activity/{lessonId}"
    const val INDEPENDENT_PRACTICE = "independent_practice/{lessonId}"
    const val REMEDIAL = "remedial/{lessonId}"
    const val ASSESSMENT = "assessment/{lessonId}"
    const val LESSON_COMPLETION = "lesson_completion/{lessonId}"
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

    fun lessons(chapter: Int = 0) = "lessons?chapter=$chapter"

    /** Short child-friendly title for the top bar of each screen. */
    fun titleFor(pattern: String?): String = when (pattern) {
        HOME -> "ریاضی‌یار هانا"
        PROFILES -> "پروفایل‌ها"
        GRADES_OVERVIEW -> "پایه‌های ۱ تا ۶"
        PLACEMENT_TEST -> "آزمون تعیین سطح"
        LESSONS -> "همهٔ درس‌ها"
        PROGRESS_DASHBOARD -> "کارنامه"
        MASTERY_DASHBOARD -> "تسلط مهارت‌ها"
        REVIEW_QUEUE -> "مرور امروز"
        ACHIEVEMENTS -> "جایزه‌های من"
        PARENT_DASHBOARD -> "بخش والدین"
        PARENT_SETTINGS -> "داده‌های پروفایل"
        CONTENT_ADMIN -> "پنل مالک"
        AUDIO_SETTINGS -> "صدا"
        ACCESSIBILITY_SETTINGS -> "دسترس‌پذیری"
        ABOUT -> "درباره"
        HELP -> "راهنما"
        else -> "ریاضی‌یار هانا"
    }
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
private fun LoadingBox(text: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text(text, textAlign = TextAlign.Center)
        }
    }
}

/** Lesson JSON loader with a working retry (the old part screens had a no-op «retry»). */
@Composable
private fun rememberLesson(viewModel: RiaziViewModel, lid: String): Pair<UiState<LessonContentV2>, () -> Unit> {
    var lessonState by remember(lid) { mutableStateOf<UiState<LessonContentV2>>(UiState.Loading) }
    var reload by remember(lid) { mutableIntStateOf(0) }
    LaunchedEffect(lid, reload) {
        lessonState = UiState.Loading
        lessonState = viewModel.loadLessonState(lid)
    }
    return lessonState to { reload++ }
}

/** Big «go on» button at the end of a part. */
@Composable
private fun ContinueButton(text: String, tag: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).testTag(tag)
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

@Composable
private fun EmptyPartCard(text: String, onNext: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))) {
            Text(text, modifier = Modifier.padding(16.dp))
        }
        ContinueButton("ادامه ⬅️", "btn_part_continue", onNext)
    }
}

@Composable
fun AppNavigation(viewModel: RiaziViewModel, audioEngine: AudioEngine) {
    val nav = rememberNavController()
    val hn = remember(nav) { HanaNavigator(nav) }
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
    val lessonsAll: List<ManifestLessonEntry> =
        (manifestState as? UiState.Success)?.data?.lessons.orEmpty().sortedBy { it.lessonNumber }
    val lessonIds = lessonsAll.map { it.lessonId }

    LaunchedEffect(settings) {
        audioEngine.ttsEnabled = settings.ttsEnabled
        audioEngine.speechRate = settings.speechRate
        audioEngine.sfxEnabled = settings.sfxEnabled
    }

    val backEntry by nav.currentBackStackEntryAsState()
    val routePattern = backEntry?.destination?.route
    val currentPart = LessonPart.fromRoutePattern(routePattern)
    val currentLessonId = if (currentPart != null) backEntry?.arguments?.getString("lessonId") else null
    val currentLesson = lessonsAll.firstOrNull { it.lessonId == currentLessonId }

    // Leaving a screen silences Hana, so speech never runs on over the next screen.
    LaunchedEffect(routePattern, currentLessonId) { audioEngine.resetForNewScreen() }

    val title = when {
        currentLesson != null -> PersianMathFormatter.formatForUi("درس ${currentLesson.lessonNumber.toFa()}: ${currentLesson.titleFa}", studentName)
        currentLessonId != null -> "درس"
        else -> AppRoutes.titleFor(routePattern)
    }
    val showChrome = routePattern != null && routePattern != AppRoutes.SPLASH

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showChrome) {
                Column {
                    HanaTopBar(
                        title = title,
                        showBack = routePattern != AppRoutes.HOME,
                        showHome = routePattern != AppRoutes.HOME,
                        onBack = { hn.back() },
                        onHome = { hn.goHome() }
                    )
                    if (currentPart != null && currentLessonId != null) {
                        LessonPartChips(current = currentPart) { p -> if (p != currentPart) hn.openPart(currentLessonId, p) }
                    }
                }
            }
        },
        bottomBar = {
            if (currentPart != null && currentLessonId != null) {
                val nextPart = LessonPart.next(currentPart)
                val prevPart = LessonPart.previous(currentPart)
                val nextLesson = LessonOrder.next(lessonIds, currentLessonId)
                val prevLesson = LessonOrder.previous(lessonIds, currentLessonId)
                LessonBottomBar(
                    hasPrevPart = prevPart != null,
                    hasNextPart = nextPart != null || nextLesson != null,
                    hasPrevLesson = prevLesson != null,
                    hasNextLesson = nextLesson != null,
                    nextPartLabel = nextPart?.labelFa ?: "درس بعد",
                    onPrevPart = { prevPart?.let { hn.openPart(currentLessonId, it) } },
                    onNextPart = {
                        when {
                            nextPart != null -> hn.openPart(currentLessonId, nextPart)
                            nextLesson != null -> hn.openLesson(nextLesson)
                        }
                    },
                    onPrevLesson = { prevLesson?.let { hn.openLesson(it) } },
                    onNextLesson = { nextLesson?.let { hn.openLesson(it) } }
                )
            }
        }
    ) { innerPadding ->
    NavHost(navController = nav, startDestination = AppRoutes.SPLASH, modifier = Modifier.padding(innerPadding).fillMaxSize()) {
        composable(AppRoutes.SPLASH) {
            when (val st = manifestState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری ریاضی‌یار هانا…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = { viewModel.retryLoadManifest() })
                is UiState.Success -> {
                    LaunchedEffect(st) {
                        nav.navigate(AppRoutes.HOME) { popUpTo(AppRoutes.SPLASH) { inclusive = true } }
                    }
                }
            }
        }

        composable(AppRoutes.HOME) {
            val totalLessonsCount = lessonsAll.size.takeIf { it > 0 } ?: 39
            val completedLessonsCount = progressList.count { it.completed }
            val totalStars = progressList.sumOf { it.starsEarned }
            val continueId = nextSuggestion?.lessonId ?: progressList.maxByOrNull { it.lastVisitedEpochMs }?.lessonId ?: lessonIds.firstOrNull()

            LazyColumn(modifier = Modifier.fillMaxSize().testTag("home_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    HanaMascotCard(
                        pose = HanaPose.HAPPY_WELCOME,
                        headlineFa = "سلام ${StudentNames.withHonorific(studentName, "عزیز")}! خوش آمدی 🌸",
                        messageFa = "${completedLessonsCount.toFa()} از ${totalLessonsCount.toFa()} درس تمام شده | ⭐ ${totalStars.toFa()} ستاره",
                        onSpeakClick = { audioEngine.speakWelcome(studentName) }
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        BigTile(
                            emoji = "📚", label = "درس‌ها", sub = "${totalLessonsCount.toFa()} درس",
                            color = Color(0xFF1E88E5), onClick = { hn.openLessons() },
                            modifier = Modifier.weight(1f).testTag("btn_start_learning")
                        )
                        BigTile(
                            emoji = "▶️", label = "ادامه بده",
                            sub = continueId?.let { id -> lessonsAll.firstOrNull { it.lessonId == id }?.let { "درس ${it.lessonNumber.toFa()}" } },
                            color = Color(0xFF2E7D32), onClick = { continueId?.let { hn.openLesson(it) } },
                            modifier = Modifier.weight(1f).testTag("card_next_suggestion")
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        BigTile(
                            emoji = "🔁", label = "مرور امروز", sub = dueReviews.size.toFa(),
                            color = Color(0xFF8E24AA), onClick = { hn.openFromHome(AppRoutes.REVIEW_QUEUE) },
                            modifier = Modifier.weight(1f).testTag("btn_review_queue")
                        )
                        BigTile(
                            emoji = "⭐", label = "جایزه‌ها", sub = achievements.size.toFa(),
                            color = Color(0xFFFB8C00), onClick = { hn.openFromHome(AppRoutes.ACHIEVEMENTS) },
                            modifier = Modifier.weight(1f).testTag("btn_achievements")
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        BigTile(
                            emoji = "📈", label = "کارنامه",
                            color = Color(0xFF00897B), onClick = { hn.openFromHome(AppRoutes.PROGRESS_DASHBOARD) },
                            modifier = Modifier.weight(1f).testTag("btn_progress")
                        )
                        BigTile(
                            emoji = "👤", label = "پروفایل", sub = studentName,
                            color = Color(0xFFE91E63), onClick = { hn.openFromHome(AppRoutes.PROFILES) },
                            modifier = Modifier.weight(1f).testTag("btn_manage_profiles")
                        )
                    }
                }
                if (ttsStatus == TtsEngineStatus.FALLBACK_TEXT_ONLY || ttsStatus == TtsEngineStatus.ERROR_UNAVAILABLE) {
                    item {
                        Card(
                            onClick = { hn.openFromHome(AppRoutes.AUDIO_SETTINGS) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                            modifier = Modifier.fillMaxWidth().testTag("home_tts_notice")
                        ) {
                            Text(
                                text = "🔇 صدای فارسی هانا روی این گوشی نصب نیست؛ متن‌ها روی صفحه نوشته می‌شوند. برای راهنمای نصب صدا اینجا را بزنید (والدین).",
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item {
                    Text("👨‍👩‍👧 برای بزرگترها", style = MaterialTheme.typography.titleMedium, color = HanaInk, modifier = Modifier.padding(top = 6.dp))
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { hn.openFromHome(AppRoutes.PARENT_DASHBOARD) },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("btn_parent_dashboard")
                        ) { Text("🔒 والدین و مالک") }
                        OutlinedButton(
                            onClick = { hn.openFromHome(AppRoutes.AUDIO_SETTINGS) },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("btn_audio_settings")
                        ) { Text("🔊 صدا") }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { hn.openFromHome(AppRoutes.PLACEMENT_TEST) },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("btn_placement_test")
                        ) { Text("آزمون تعیین سطح") }
                        OutlinedButton(
                            onClick = { hn.openFromHome(AppRoutes.GRADES_OVERVIEW) },
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("btn_grades_overview")
                        ) { Text("پایه‌های ۱ تا ۶") }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { hn.openFromHome(AppRoutes.MASTERY_DASHBOARD) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("تسلط مهارت‌ها") }
                        OutlinedButton(onClick = { hn.openFromHome(AppRoutes.ACCESSIBILITY_SETTINGS) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("دسترس‌پذیری") }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { hn.openFromHome(AppRoutes.HELP) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("راهنما") }
                        TextButton(onClick = { hn.openFromHome(AppRoutes.ABOUT) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("درباره و حریم خصوصی") }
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
                modifier = Modifier.fillMaxSize().testTag("profiles_list")
            ) {
                item {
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
                    OutlinedButton(onClick = { hn.goHome() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_back_home")) {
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
                                            onClick = { hn.openLessons() },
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
                                hn.openLesson(rec.recommendedLessonId)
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

        composable(
            AppRoutes.LESSONS,
            arguments = listOf(navArgument("chapter") { type = NavType.IntType; defaultValue = 0 })
        ) { bs ->
            val initialChapter = bs.arguments?.getInt("chapter") ?: 0
            var chapterFilter by rememberSaveable { mutableIntStateOf(initialChapter) }
            val chapters = lessonsAll.map { it.chapterNumber }.distinct().sorted()
            val shown = if (chapterFilter == 0) lessonsAll else lessonsAll.filter { it.chapterNumber == chapterFilter }
            Column(Modifier.fillMaxSize()) {
                // Chapter filter: «all» or one chapter.
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = chapterFilter == 0, onClick = { chapterFilter = 0 },
                        label = { Text("همه") }, modifier = Modifier.heightIn(min = 48.dp).testTag("chapter_chip_0")
                    )
                    chapters.forEach { ch ->
                        FilterChip(
                            selected = chapterFilter == ch, onClick = { chapterFilter = ch },
                            label = { Text("فصل ${ch.toFa()}") }, modifier = Modifier.heightIn(min = 48.dp).testTag("chapter_chip_$ch")
                        )
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize().testTag("lessons_list")
                ) {
                    shown.groupBy { it.chapterNumber }.forEach { (ch, chLessons) ->
                        item(key = "header_$ch", span = { GridItemSpan(maxLineSpan) }) {
                            val done = chLessons.count { e -> progressList.any { it.lessonId == e.lessonId && it.completed } }
                            Text(
                                "📖 فصل ${ch.toFa()} (ترم ${chLessons.first().termNumber.toFa()}) — ${done.toFa()} از ${chLessons.size.toFa()} ✅",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp).testTag("chapter_header_$ch")
                            )
                        }
                        items(chLessons, key = { it.lessonId }) { l ->
                            val prog = progressList.find { it.lessonId == l.lessonId }
                            LessonGridCard(
                                lesson = l,
                                studentName = studentName,
                                completed = prog?.completed == true,
                                stars = prog?.starsEarned ?: 0,
                                practiceDone = prog?.practiceAnsweredCount ?: 0,
                                practiceTotal = prog?.totalQuestionsCount ?: 0,
                                onClick = { hn.openLesson(l.lessonId) }
                            )
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LESSON_INTRO) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val (lessonState, reload) = rememberLesson(viewModel, lid)
            when (val st = lessonState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری درس…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = reload)
                is UiState.Success -> {
                    val l = st.data
                    val totalQ = l.independentPracticeQuestions.size
                    val prog = progressList.find { it.lessonId == lid }
                    LazyColumn(modifier = Modifier.fillMaxSize().testTag("lesson_intro_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            HanaMascotCard(
                                pose = HanaPose.EXPLAINING,
                                headlineFa = PersianMathFormatter.formatForUi(l.titleFa, studentName),
                                messageFa = PersianMathFormatter.formatForUi(l.warmUpStoryFa.ifBlank { l.lessonSummary.visualTakeaway }, studentName),
                                onSpeakClick = { audioEngine.speakLessonInstruction(l.titleFa, l.lessonSummary.visualTakeaway, studentName) }
                            )
                        }
                        item { LessonVideoCard(lessonId = lid, onPlay = { audioEngine.stop() }) }
                        item {
                            Text("بخش‌های این درس — هر کدام را خواستی بزن:", style = MaterialTheme.typography.titleMedium, color = HanaInk)
                        }
                        item {
                            val parts = LessonPart.entries.filter { it != LessonPart.INTRO }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                parts.chunked(2).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        row.forEach { p ->
                                            val sub = when (p) {
                                                LessonPart.EXAMPLES -> "${l.workedExamples.size.toFa()} مثال"
                                                LessonPart.GUIDED -> "${l.guidedActivities.size.coerceAtLeast(1).toFa()} گام"
                                                LessonPart.PRACTICE -> "${(prog?.practiceAnsweredCount ?: 0).toFa()} از ${totalQ.toFa()}"
                                                LessonPart.COMPLETION -> if (prog?.completed == true) "⭐".repeat(prog.starsEarned.coerceIn(0, 3)) else null
                                                else -> null
                                            }
                                            val tag = if (p == LessonPart.PRACTICE) "btn_enter_practice" else "btn_part_${p.name}"
                                            BigTile(
                                                emoji = p.emoji,
                                                label = p.labelFa,
                                                sub = sub,
                                                color = partColor(p),
                                                onClick = { hn.openPart(lid, p) },
                                                modifier = Modifier.weight(1f).testTag(tag)
                                            )
                                        }
                                        if (row.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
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
                                        Text("🎯 در این درس یاد می‌گیری:", style = MaterialTheme.typography.titleMedium)
                                        l.learningObjectivesFa.forEach { obj ->
                                            Text("• ${PersianMathFormatter.formatForUi(obj, studentName)}")
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            ContinueButton("▶ شروع درس: کشف", "btn_start_lesson") { hn.openPart(lid, LessonPart.DISCOVERY) }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.CONCEPT_DISCOVERY) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val (lessonState, reload) = rememberLesson(viewModel, lid)
            var activeStep by rememberSaveable(lid) { mutableIntStateOf(0) }
            when (val st = lessonState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری بخش کشف…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = reload)
                is UiState.Success -> {
                    val l = st.data
                    val steps = l.conceptDiscovery.discoveryStepsFa.ifEmpty { l.lessonSummary.keyConcepts }
                    val safeStep = activeStep.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
                    LazyColumn(modifier = Modifier.fillMaxSize().testTag("discovery_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            HanaMascotCard(
                                pose = HanaPose.SURPRISED,
                                headlineFa = "کشف کن!",
                                messageFa = PersianMathFormatter.formatForUi(l.conceptDiscovery.storyPromptFa.ifBlank { l.warmUpStoryFa }, studentName),
                                onSpeakClick = { audioEngine.speak(l.conceptDiscovery.storyPromptFa.ifBlank { l.warmUpStoryFa }, studentName) }
                            )
                        }
                        item {
                            LessonVisualModelView(
                                visualModelType = l.visualModelType,
                                lessonNumber = l.lessonNumber,
                                titleFa = l.titleFa
                            )
                        }
                        if (steps.isNotEmpty()) {
                            item { StepNavigator(current = safeStep, total = steps.size, label = "گام", onSelect = { activeStep = it.coerceIn(0, steps.lastIndex) }) }
                            items(steps.take(safeStep + 1)) { stepText ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("🔍 ${PersianMathFormatter.formatForUi(stepText, studentName)}", modifier = Modifier.weight(1f))
                                        TextButton(onClick = { audioEngine.speak(stepText, studentName) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("🔊") }
                                    }
                                }
                            }
                        }
                        item {
                            if (steps.isNotEmpty() && safeStep < steps.lastIndex) {
                                ContinueButton("گام بعدی ⬅️", "btn_discovery_next") { activeStep = safeStep + 1 }
                            } else {
                                ContinueButton("ادامه: مثال‌ها ⬅️", "btn_part_continue") { hn.openPart(lid, LessonPart.EXAMPLES) }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.WORKED_EXAMPLE) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val (lessonState, reload) = rememberLesson(viewModel, lid)
            var exIndex by rememberSaveable(lid) { mutableIntStateOf(0) }
            when (val st = lessonState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری مثال‌ها…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = reload)
                is UiState.Success -> {
                    val l = st.data
                    val examples = l.workedExamples
                    if (examples.isEmpty()) {
                        EmptyPartCard("این درس مثال حل‌شده ندارد.") { hn.openPart(lid, LessonPart.GUIDED) }
                    } else {
                        val safeIdx = exIndex.coerceIn(0, examples.lastIndex)
                        val ex = examples[safeIdx]
                        LaunchedEffect(lid, safeIdx) {
                            if (safeIdx == examples.lastIndex) viewModel.markExamplesViewed(lid, l.independentPracticeQuestions.size)
                        }
                        LazyColumn(modifier = Modifier.fillMaxSize().testTag("examples_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item { StepNavigator(current = safeIdx, total = examples.size, label = "مثال", onSelect = { exIndex = it.coerceIn(0, examples.lastIndex) }) }
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.EXPLAINING,
                                    headlineFa = "مثال ${(safeIdx + 1).toFa()}",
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
                                        text = "✅ پاسخ: ${PersianMathFormatter.formatForUi(ex.finalAnswer, studentName)}",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                            item {
                                if (safeIdx < examples.lastIndex) {
                                    ContinueButton("مثال بعدی ⬅️", "btn_example_next") { exIndex = safeIdx + 1 }
                                } else {
                                    ContinueButton("ادامه: با هم انجام بدهیم ⬅️", "btn_part_continue") { hn.openPart(lid, LessonPart.GUIDED) }
                                }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.LEARNING_ACTIVITY) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val (lessonState, reload) = rememberLesson(viewModel, lid)
            var guidedIdx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var guidedFeedback by rememberSaveable(lid) { mutableStateOf("") }
            var lastOk by rememberSaveable(lid) { mutableStateOf<Boolean?>(null) }

            when (val st = lessonState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری فعالیت…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = reload)
                is UiState.Success -> {
                    val l = st.data
                    val guidedList = l.guidedActivities.ifEmpty { l.independentPracticeQuestions.take(3) }
                    if (guidedList.isEmpty()) {
                        EmptyPartCard("این درس فعالیت هدایت‌شده ندارد.") { hn.openPart(lid, LessonPart.PRACTICE) }
                    } else {
                        val safeIdx = guidedIdx.coerceIn(0, guidedList.lastIndex)
                        val gq = guidedList[safeIdx]
                        fun goTo(i: Int) { guidedIdx = i.coerceIn(0, guidedList.lastIndex); guidedFeedback = ""; lastOk = null }
                        val pose = when (lastOk) {
                            true -> HanaPose.CELEBRATING
                            false -> HanaPose.GUIDING_ERROR
                            null -> HanaPose.MANIPULATIVES
                        }
                        LazyColumn(modifier = Modifier.fillMaxSize().testTag("guided_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item { StepNavigator(current = safeIdx, total = guidedList.size, label = "گام", onSelect = { goTo(it) }) }
                            item {
                                HanaMascotCard(
                                    pose = pose,
                                    headlineFa = "با هم انجام بدهیم",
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
                                    audioEngine.playResultSound(outcome.isCorrect)
                                    lastOk = outcome.isCorrect
                                    if (outcome.isCorrect) {
                                        guidedFeedback = PersianMathFormatter.formatForUi(gq.feedbackPolicy.successMessageFa, studentName)
                                        audioEngine.speakFeedback(true, gq.feedbackPolicy.successMessageFa, studentName)
                                        if (safeIdx < guidedList.lastIndex) {
                                            guidedIdx = safeIdx + 1
                                        } else {
                                            viewModel.markGuidedActivityCompleted(lid, l.independentPracticeQuestions.size)
                                        }
                                    } else {
                                        guidedFeedback = PersianMathFormatter.formatForUi(gq.feedbackPolicy.hintOnFirstErrorFa, studentName)
                                        audioEngine.speakFeedback(false, gq.feedbackPolicy.hintOnFirstErrorFa, studentName)
                                    }
                                }
                            }
                            if (guidedFeedback.isNotBlank()) {
                                item {
                                    Card(colors = CardDefaults.cardColors(containerColor = if (lastOk == true) Color(0xFFE8F5E9) else Color(0xFFE3F2FD)), modifier = Modifier.testTag("guided_feedback_card")) {
                                        Text(guidedFeedback, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }
                            if (safeIdx == guidedList.lastIndex && lastOk == true) {
                                item { ContinueButton("آفرین! ادامه: تمرین ⬅️", "btn_part_continue") { hn.openPart(lid, LessonPart.PRACTICE) } }
                            }
                        }
                    }
                }
            }
        }

        composable(AppRoutes.INDEPENDENT_PRACTICE) { bs ->
            val lid = bs.arguments?.getString("lessonId") ?: "G1-L01"
            val (lessonState, reload) = rememberLesson(viewModel, lid)
            var idx by rememberSaveable(lid, activeProfile.profileId) { mutableIntStateOf(0) }
            var initializedFromDb by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf(false) }
            var feedback by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf("") }
            var consecutiveWrongOnCurrent by rememberSaveable(lid, activeProfile.profileId) { mutableIntStateOf(0) }
            var lastWasCorrect by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf<Boolean?>(null) }
            var finished by rememberSaveable(lid, activeProfile.profileId) { mutableStateOf(false) }

            LaunchedEffect(lessonState, activeProfile.profileId) {
                val loaded = lessonState
                if (loaded is UiState.Success && !initializedFromDb) {
                    val savedProg = viewModel.getOrInitLessonProgress(lid, loaded.data.independentPracticeQuestions.size)
                    idx = savedProg.currentQuestionIndex.coerceIn(0, (loaded.data.independentPracticeQuestions.size - 1).coerceAtLeast(0))
                    initializedFromDb = true
                }
            }

            when (val st = lessonState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری تمرین‌ها…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = reload)
                is UiState.Success -> {
                    val l = st.data
                    val questions = l.independentPracticeQuestions
                    if (questions.isEmpty()) {
                        EmptyPartCard("این درس تمرین ندارد.") { hn.openPart(lid, LessonPart.ASSESSMENT) }
                        return@composable
                    }
                    val totalQuestions = questions.size
                    val safeIdx = idx.coerceIn(0, questions.lastIndex)
                    val q = questions[safeIdx]
                    fun goTo(i: Int) {
                        idx = i.coerceIn(0, questions.lastIndex); feedback = ""; consecutiveWrongOnCurrent = 0; lastWasCorrect = null; finished = false
                    }
                    val practicePose = when {
                        lastWasCorrect == true -> HanaPose.CELEBRATING
                        consecutiveWrongOnCurrent >= 2 -> HanaPose.TRY_AGAIN
                        consecutiveWrongOnCurrent == 1 -> HanaPose.GUIDING_ERROR
                        q.interactionType in listOf("drag_and_drop_count", "tally_mark_builder") -> HanaPose.COUNTING
                        else -> HanaPose.SOLVING
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize().testTag("independent_practice_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item { StepNavigator(current = safeIdx, total = totalQuestions, label = "تمرین", onSelect = { goTo(it) }) }
                        item {
                            HanaMascotCard(
                                pose = practicePose,
                                headlineFa = "تمرین ${(safeIdx + 1).toFa()}",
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
                                audioEngine.playResultSound(outcome.isCorrect)
                                lastWasCorrect = outcome.isCorrect
                                if (outcome.isCorrect) {
                                    consecutiveWrongOnCurrent = 0
                                    feedback = PersianMathFormatter.formatForUi(q.feedbackPolicy.successMessageFa, studentName)
                                    audioEngine.speakFeedback(true, q.feedbackPolicy.successMessageFa, studentName)
                                    if (safeIdx < questions.lastIndex) {
                                        idx = safeIdx + 1
                                    } else {
                                        finished = true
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
                        if (finished) {
                            item { ContinueButton("همهٔ تمرین‌ها تمام شد! برو به آزمون ⬅️", "btn_part_continue") { hn.openPart(lid, LessonPart.ASSESSMENT) } }
                        }
                        if (consecutiveWrongOnCurrent >= 2) {
                            item {
                                OutlinedButton(
                                    onClick = { hn.openPart(lid, LessonPart.REMEDIAL) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("btn_open_remedial")
                                ) {
                                    Text("🛟 کمک بیشتر از هانا")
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
            var reload by remember(lid) { mutableIntStateOf(0) }
            var remIdx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var remFeedback by rememberSaveable(lid) { mutableStateOf("") }
            var remCompleted by rememberSaveable(lid) { mutableStateOf(false) }

            LaunchedEffect(lid, reload) {
                remState = UiState.Loading
                val lState = viewModel.loadLessonState(lid)
                remState = when (lState) {
                    is UiState.Success -> viewModel.loadRemedialState(lState.data)
                    is UiState.Error -> UiState.Error(lState.message)
                    is UiState.Loading -> UiState.Loading
                }
            }

            when (val st = remState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری کمک بیشتر…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = { reload++ })
                is UiState.Success -> {
                    val bank = st.data
                    val totalRem = bank.questions.size
                    if (bank.questions.isEmpty()) {
                        EmptyPartCard("برای این درس تمرین کمکی ثبت نشده است.") { hn.openPart(lid, LessonPart.PRACTICE) }
                    } else if (remCompleted) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HanaMascotCard(
                                pose = HanaPose.CELEBRATING,
                                headlineFa = "آفرین ${StudentNames.withHonorific(studentName, "جان")}!",
                                messageFa = "${totalRem.toFa()} تمرین کمکی را درست حل کردی."
                            )
                            ContinueButton("برگرد به تمرین‌ها ⬅️", "btn_part_continue") { hn.openPart(lid, LessonPart.PRACTICE) }
                            OutlinedButton(onClick = { remCompleted = false; remIdx = 0; remFeedback = "" }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                Text("🔄 دوباره از اول")
                            }
                        }
                    } else {
                        val safeIdx = remIdx.coerceIn(0, bank.questions.lastIndex)
                        val rq = bank.questions[safeIdx]
                        val pq = rq.toPracticeQuestion()
                        LazyColumn(modifier = Modifier.fillMaxSize().testTag("remedial_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item { StepNavigator(current = safeIdx, total = totalRem, label = "کمک", onSelect = { remIdx = it.coerceIn(0, bank.questions.lastIndex); remFeedback = "" }) }
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.TRY_AGAIN,
                                    headlineFa = "با هم تمرین کنیم",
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
                                    audioEngine.playResultSound(outcome.isCorrect)
                                    if (outcome.isCorrect) {
                                        remFeedback = PersianMathFormatter.formatForUi(rq.feedbackPolicy.successMessageFa, studentName)
                                        audioEngine.speakFeedback(true, rq.feedbackPolicy.successMessageFa, studentName)
                                        if (safeIdx < bank.questions.lastIndex) remIdx = safeIdx + 1 else remCompleted = true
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
            var reload by remember(lid) { mutableIntStateOf(0) }
            var idx by rememberSaveable(lid) { mutableIntStateOf(0) }
            var correctCount by rememberSaveable(lid) { mutableIntStateOf(0) }
            var submitted by rememberSaveable(lid) { mutableStateOf(false) }

            LaunchedEffect(lid, reload) {
                asmState = UiState.Loading
                val lState = viewModel.loadLessonState(lid)
                if (lState is UiState.Success) {
                    lessonObj = lState.data
                    asmState = viewModel.loadAssessmentState(lState.data)
                } else if (lState is UiState.Error) {
                    asmState = UiState.Error(lState.message)
                }
            }

            when (val st = asmState) {
                is UiState.Loading -> LoadingBox("در حال بارگذاری آزمون…")
                is UiState.Error -> ErrorRetryCard(st.message, onRetry = { reload++ })
                is UiState.Success -> {
                    val a = st.data
                    val totalQ = a.questions.size
                    val thresholdPct = a.passingScorePercent
                    val scorePct = if (totalQ > 0) ((correctCount * 100f) / totalQ.toFloat()).toInt() else 0
                    val passed = scorePct >= thresholdPct

                    if (totalQ == 0) {
                        EmptyPartCard("برای این درس آزمون ثبت نشده است.") { hn.openPart(lid, LessonPart.COMPLETION) }
                    } else if (submitted) {
                        LazyColumn(modifier = Modifier.fillMaxSize().testTag("assessment_result_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                HanaMascotCard(
                                    pose = if (passed) HanaPose.CELEBRATING else HanaPose.TRY_AGAIN,
                                    headlineFa = if (passed) "🎉 آفرین $studentName! قبول شدی (${scorePct.toFa()}٪)" else "💡 یک بار دیگر تلاش کن، $studentName (${scorePct.toFa()}٪)",
                                    messageFa = "${correctCount.toFa()} از ${totalQ.toFa()} سؤال درست (برای قبولی ${thresholdPct.toFa()}٪ لازم است)"
                                )
                            }
                            item {
                                if (passed) {
                                    ContinueButton("بگیر جایزه‌ات را! 🏆", "btn_part_continue") { hn.openPart(lid, LessonPart.COMPLETION) }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ContinueButton("🔄 دوباره آزمون بده", "btn_assessment_retry") { idx = 0; correctCount = 0; submitted = false }
                                        OutlinedButton(
                                            onClick = { hn.openPart(lid, LessonPart.REMEDIAL) },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                                        ) { Text("🛟 اول با هانا تمرین کمکی کن") }
                                    }
                                }
                            }
                            items(a.questions) { rq ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(PersianMathFormatter.formatForUi(rq.promptFa, studentName), style = MaterialTheme.typography.bodyMedium)
                                        Text("توضیح: ${PersianMathFormatter.formatForUi(rq.feedbackPolicy.postSubmitFeedbackFa, studentName)}", color = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        }
                    } else {
                        val safeIdx = idx.coerceIn(0, a.questions.lastIndex)
                        val q = a.questions[safeIdx]
                        LazyColumn(modifier = Modifier.fillMaxSize().testTag("assessment_list"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                // The test is scored in order, so its pager shows progress but does not allow jumping.
                                LinearProgressIndicator(
                                    progress = { (safeIdx + 1).toFloat() / totalQ.toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
                                )
                            }
                            item {
                                HanaMascotCard(
                                    pose = HanaPose.SOLVING,
                                    headlineFa = "آزمون: سؤال ${(safeIdx + 1).toFa()} از ${totalQ.toFa()}",
                                    messageFa = PersianMathFormatter.formatForUi(q.promptFa, studentName),
                                    onSpeakClick = { audioEngine.speakQuestion(q.promptFa, studentName) }
                                )
                            }
                            item { AudioControlBar(audioEngine, q.promptFa, studentName, q.options) }
                            item {
                                InteractionRouter(q, studentName, { audioEngine.speakHint(it, studentName) }) { outcome, hints ->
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
                                    if (safeIdx < a.questions.lastIndex) {
                                        idx = safeIdx + 1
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
            val nextLesson = LessonOrder.next(lessonIds, lid)
            val lessonNo = lessonsAll.firstOrNull { it.lessonId == lid }?.lessonNumber ?: 0

            LazyColumn(Modifier.fillMaxSize().testTag("completion_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    HanaMascotCard(
                        pose = if (fullyCompleted) HanaPose.CELEBRATING else HanaPose.EXPLAINING,
                        headlineFa = if (fullyCompleted) "🎉 تبریک $studentName! درس ${lessonNo.toFa()} تمام شد." else "📋 درس ${lessonNo.toFa()} هنوز تمام نشده",
                        messageFa = "ستاره: ${if (stars > 0) "⭐".repeat(stars.coerceIn(0, 3)) else "هنوز نه"} | آزمون: ${scorePct.toFa()}٪ | تمرین: ${(prog?.practiceAnsweredCount ?: 0).toFa()}"
                    )
                }
                if (!fullyCompleted) {
                    item {
                        Text(
                            "برای گرفتن ستاره: مثال‌ها را ببین، تمرین‌ها را حل کن و در آزمون قبول شو.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                if (nextLesson != null) {
                    item { ContinueButton("درس بعدی ⏭", "btn_completion_next_lesson") { hn.openLesson(nextLesson) } }
                }
                item {
                    OutlinedButton(onClick = { hn.openLesson(lid) }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("🔁 این درس را دوباره ببین") }
                }
                item {
                    OutlinedButton(onClick = { hn.openLessons() }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("📚 همهٔ درس‌ها") }
                }
            }
        }

        composable(AppRoutes.PROGRESS_DASHBOARD) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Text("کارنامه پیشرفت درس‌ها — $studentName", style = MaterialTheme.typography.headlineSmall) }
                if (progressList.isEmpty()) {
                    item { Text("هنوز هیچ درسی برای پروفایل «$studentName» شروع نشده است.") }
                }
                items(progressList) { p ->
                    val lNo = lessonsAll.firstOrNull { it.lessonId == p.lessonId }
                    ElevatedCard(onClick = { hn.openLesson(p.lessonId) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${lNo?.let { "درس ${it.lessonNumber.toFa()}: ${it.titleFa}" } ?: p.lessonId} — ${if (p.completed) "✅ تکمیل‌شده" else "⏳ در جریان"}")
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
                        onClick = { hn.openLesson(r.lessonId) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(lessonsAll.firstOrNull { it.lessonId == r.lessonId }?.let { "درس ${it.lessonNumber.toFa()}: ${PersianMathFormatter.formatForUi(it.titleFa, studentName)}" } ?: r.lessonId, style = MaterialTheme.typography.titleMedium)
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
                items(achievements) { a ->
                    // Older achievements were stored as «… درس G1-L01 با 3 ستاره …»: show lesson numbers and Persian digits.
                    val pretty = Regex("G1-L(\\d{2})").replace(a.titleFa) { m -> m.groupValues[1].toInt().toFa() }
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Text("⭐ ${PersianMathFormatter.formatForUi(pretty, studentName)}", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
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
                ContentAdminScreen(onBack = { hn.back() })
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
                    OutlinedButton(onClick = { hn.back() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text("بازگشت")
                    }
                }
            }
        }

        composable(AppRoutes.AUDIO_SETTINGS) {
            val context = LocalContext.current
            val diag by audioEngine.diagnostics.collectAsState()
            LazyColumn(Modifier.fillMaxSize().testTag("audio_settings_list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("خواندن متن‌ها با صدای فارسی", modifier = Modifier.weight(1f))
                        Switch(
                            checked = settings.ttsEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(ttsEnabled = it)) }
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("صدای درست / نادرست (زنگ کوتاه)", modifier = Modifier.weight(1f))
                        Switch(
                            checked = settings.sfxEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(sfxEnabled = it)) }
                        )
                    }
                }
                item {
                    Text("سرعت گفتار: ${PersianMathFormatter.formatForUi(String.format(java.util.Locale.US, "%.1f", settings.speechRate))}")
                    Slider(
                        value = settings.speechRate,
                        onValueChange = { viewModel.updateSettings(settings.copy(speechRate = it)) },
                        valueRange = 0.6f..1.3f
                    )
                }
                item {
                    Button(
                        onClick = { audioEngine.speak("سلام $studentName! حاصل 13 - 6 = 7 است.", studentName) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_audio_test")
                    ) { Text("🔊 آزمایش صدای فارسی") }
                }
                item {
                    OutlinedButton(
                        onClick = { audioEngine.playResultSound(true) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("🔔 آزمایش زنگ «درست»") }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)), modifier = Modifier.fillMaxWidth().testTag("audio_diagnostics")) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("🛠️ وضعیت صدا (برای والدین و مالک)", style = MaterialTheme.typography.titleMedium)
                            Text("وضعیت: ${diag.statusFa}")
                            Text("موتورهای TTS نصب‌شده: ${diag.enginesLabel.ifBlank { "هیچ" }}")
                            Text("موتور انتخاب‌شده: ${diag.selectedEngine ?: "—"}")
                            Text("صدای فارسی: ${diag.persianVoice ?: "پیدا نشد"}")
                            Text("فایل‌های صوتی ضبط‌شده در برنامه: ${diag.bundledClips.toFa()}")
                            diag.lastError?.let { Text("آخرین خطا: $it", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
                if (ttsStatus != TtsEngineStatus.READY_FA) {
                    item {
                        Text(
                            "راه‌حل: یک موتور «متن به گفتار» که فارسی دارد نصب کنید (مثلاً eSpeak NG یا موتور فارسی دیگری)، بعد در تنظیمات اندروید ← «خروجی متن به گفتار» آن را موتور پیش‌فرض کنید و برنامه را دوباره باز کنید. فیلم‌های درس‌ها بدون این هم صدا دارند.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    val ok = runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
                                    if (!ok) runCatching { context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                            ) { Text("تنظیمات متن به گفتار") }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    } catch (_: ActivityNotFoundException) {
                                    } catch (_: SecurityException) {
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                            ) { Text("نصب داده صدا") }
                        }
                    }
                    item {
                        OutlinedButton(onClick = { audioEngine.reinitialize() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_audio_recheck")) {
                            Text("🔄 دوباره بررسی کن")
                        }
                    }
                }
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
                Text("۱. در «درس‌ها» شماره درس را بزن.\n۲. بالای صفحه بخش‌های درس هست: فیلم، کشف، مثال، با هم، تمرین، آزمون، جایزه. هر کدام را خواستی بزن.\n۳. پایین صفحه: «قبلی» و «بعدی» برای بخش‌ها، «درس قبل» و «درس بعد» برای درس‌ها.\n۴. داخل هر بخش با دایره‌های شماره‌دار به هر مثال یا تمرین برو.\n۵. دکمه «بازگشت» یک قدم به عقب می‌رود و دکمه خانه 🏠 به صفحه اول.\n۶. در آزمون پایانی ستاره‌هایت را بگیر!")
            }
        }

        composable(AppRoutes.ABOUT) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hana Math — ریاضی‌یار هانا (نسخه ۳.۰.۰)", style = MaterialTheme.typography.headlineSmall)
                Text("معماری ۱۰۰٪ آفلاین، بدون هیچ مجوز اینترنت یا ردیابی، طراحی‌شده برای امنیت و یادگیری عمیق کودکان.")
            }
        }    }
    }
}

private fun partColor(p: LessonPart): Color = when (p) {
    LessonPart.INTRO -> Color(0xFF5E35B1)
    LessonPart.DISCOVERY -> Color(0xFF1E88E5)
    LessonPart.EXAMPLES -> Color(0xFFF9A825)
    LessonPart.GUIDED -> Color(0xFF00897B)
    LessonPart.PRACTICE -> Color(0xFF43A047)
    LessonPart.REMEDIAL -> Color(0xFF6D4C41)
    LessonPart.ASSESSMENT -> Color(0xFFE53935)
    LessonPart.COMPLETION -> Color(0xFFFB8C00)
}

/** One lesson in the lesson grid: big number bubble, title, stars and progress. */
@Composable
private fun LessonGridCard(
    lesson: ManifestLessonEntry,
    studentName: String,
    completed: Boolean,
    stars: Int,
    practiceDone: Int,
    practiceTotal: Int,
    onClick: () -> Unit
) {
    val accent = when {
        completed -> Color(0xFF2E7D32)
        practiceDone > 0 -> Color(0xFFFB8C00)
        else -> Color(0xFF1E88E5)
    }
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp).testTag("lesson_card_${lesson.lessonId}")
    ) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(58.dp).clip(CircleShape).background(accent).border(3.dp, Color.White, CircleShape)
            ) {
                Text(lesson.lessonNumber.toFa(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(
                PersianMathFormatter.formatForUi(lesson.titleFa, studentName),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                color = HanaInk
            )
            Text(
                when {
                    completed -> "⭐".repeat(stars.coerceIn(1, 3))
                    practiceDone > 0 -> "⏳ ${practiceDone.toFa()} از ${practiceTotal.toFa()}"
                    else -> "🆕 شروع"
                },
                fontSize = 14.sp,
                color = accent
            )
            if (!completed && practiceTotal > 0 && practiceDone > 0) {
                LinearProgressIndicator(
                    progress = { (practiceDone.toFloat() / practiceTotal).coerceIn(0f, 1f) },
                    color = accent,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}
