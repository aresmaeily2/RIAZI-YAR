package com.mathmvp.riazi_yar.ui.navigation

import androidx.navigation.NavHostController

/**
 * The parts of one lesson, in the order a child walks through them.
 * Each part is its own navigation route `<routePrefix>/{lessonId}`.
 * [inMainPath] = false parts (the remedial «help» path) can be opened from the part chips,
 * but «next part / previous part» skips over them.
 */
enum class LessonPart(
    val routePrefix: String,
    val labelFa: String,
    val emoji: String,
    val inMainPath: Boolean = true
) {
    INTRO("lesson_intro", "فیلم و شروع", "🎬"),
    DISCOVERY("concept_discovery", "کشف", "🔍"),
    EXAMPLES("worked_example", "مثال", "💡"),
    GUIDED("learning_activity", "با هم", "🤝"),
    PRACTICE("independent_practice", "تمرین", "✏️"),
    REMEDIAL("remedial", "کمک بیشتر", "🛟", inMainPath = false),
    ASSESSMENT("assessment", "آزمون", "📝"),
    COMPLETION("lesson_completion", "جایزه", "🏆");

    fun route(lessonId: String): String = "$routePrefix/$lessonId"

    companion object {
        val mainPath: List<LessonPart> = entries.filter { it.inMainPath }

        /** Route pattern (as NavBackStackEntry.destination.route reports it) → part. */
        fun fromRoutePattern(pattern: String?): LessonPart? =
            entries.firstOrNull { pattern == "${it.routePrefix}/{lessonId}" }

        fun next(part: LessonPart): LessonPart? = when (part) {
            REMEDIAL -> ASSESSMENT
            else -> mainPath.getOrNull(mainPath.indexOf(part) + 1)
        }

        fun previous(part: LessonPart): LessonPart? = when (part) {
            REMEDIAL -> PRACTICE
            else -> mainPath.getOrNull(mainPath.indexOf(part) - 1)
        }
    }
}

/** Pure lesson-order logic (unit-tested): which lesson comes before / after another. */
object LessonOrder {
    fun next(ids: List<String>, current: String): String? {
        val i = ids.indexOf(current)
        return if (i < 0) null else ids.getOrNull(i + 1)
    }

    fun previous(ids: List<String>, current: String): String? {
        val i = ids.indexOf(current)
        return if (i <= 0) null else ids.getOrNull(i - 1)
    }
}

/**
 * Every move in the app goes through here so the back stack always mirrors the screen hierarchy:
 * Home → Lessons → Lesson (part chooser + film) → Part.
 * Android system back and the on-screen back button therefore always go exactly one level up,
 * never into an old lesson or a duplicate home.
 */
class HanaNavigator(private val nav: NavHostController) {

    fun back() {
        if (!nav.popBackStack()) goHome()
    }

    fun goHome() {
        if (!nav.popBackStack(AppRoutes.HOME, inclusive = false)) {
            nav.navigate(AppRoutes.HOME) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
        }
    }

    /** Opens a top-level screen directly above Home (no chains of screens behind it). */
    fun openFromHome(route: String) {
        nav.navigate(route) {
            popUpTo(AppRoutes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun openLessons(chapter: Int = 0) {
        openFromHome(AppRoutes.lessons(chapter))
    }

    fun openLesson(lessonId: String) = openPart(lessonId, LessonPart.INTRO)

    fun openPart(lessonId: String, part: LessonPart) {
        // Rebuild Home → Lessons → Lesson(intro) → part. An existing lesson grid is kept (its chapter filter and
        // scroll position survive), everything above it is dropped.
        val hasGrid = runCatching { nav.getBackStackEntry(AppRoutes.LESSONS) }.isSuccess
        if (!hasGrid || !nav.popBackStack(AppRoutes.LESSONS, inclusive = false)) {
            nav.navigate(AppRoutes.lessons(0)) {
                popUpTo(AppRoutes.HOME) { inclusive = false }
                launchSingleTop = true
            }
        }
        nav.navigate(LessonPart.INTRO.route(lessonId))
        if (part != LessonPart.INTRO) nav.navigate(part.route(lessonId))
    }
}
