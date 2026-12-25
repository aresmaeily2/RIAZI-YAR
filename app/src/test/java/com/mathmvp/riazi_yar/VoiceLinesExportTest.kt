package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.audio.VoiceClipKeys
import com.mathmvp.riazi_yar.content.AssessmentBank
import com.mathmvp.riazi_yar.content.ContentManifest
import com.mathmvp.riazi_yar.content.LessonContentV2
import com.mathmvp.riazi_yar.content.RemedialBank
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import com.mathmvp.riazi_yar.core.StudentNames
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Writes app/build/voice/voice_lines.csv: every sentence Hana can read aloud (with the neutral name), its spoken
 * form and the clip key. A recorded, owner-approved voice file for a line goes to
 * app/src/main/assets/voice/<key>.m4a and is then played instead of text-to-speech.
 * Lines that contain the child's own name are personalised at run time and can never be pre-recorded.
 */
class VoiceLinesExportTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun contentDir(): File =
        listOf(File("src/main/assets/content_v2"), File("app/src/main/assets/content_v2")).first { it.exists() }

    @Test
    fun exportEveryReadAloudLine() {
        val dir = contentDir()
        val manifest = json.decodeFromString<ContentManifest>(File(dir, "CONTENT_MANIFEST.json").readText())
        val rows = LinkedHashMap<String, Triple<String, String, String>>() // key -> (kind, lesson, spoken)
        var personalised = 0
        fun add(kind: String, lesson: String, raw: String) {
            if (raw.isBlank()) return
            if (raw.contains("{{STUDENT_NAME}}")) personalised++
            val spoken = PersianMathFormatter.toSpokenPersian(raw, StudentNames.NEUTRAL)
            if (spoken.isBlank()) return
            rows.putIfAbsent(VoiceClipKeys.keyFor(spoken), Triple(kind, lesson, spoken))
        }
        for (e in manifest.lessons) {
            val l = json.decodeFromString<LessonContentV2>(File(dir, "lessons/${e.lessonId}_lesson.json").readText())
            add("story", e.lessonId, l.conceptDiscovery.storyPromptFa.ifBlank { l.warmUpStoryFa })
            l.conceptDiscovery.discoveryStepsFa.forEach { add("discovery_step", e.lessonId, it) }
            l.workedExamples.forEach { add("example", e.lessonId, it.promptFa) }
            (l.guidedActivities + l.independentPracticeQuestions).forEach { q ->
                add("question", e.lessonId, q.promptFa)
                add("hint", e.lessonId, q.feedbackPolicy.hintOnFirstErrorFa)
                add("hint2", e.lessonId, q.feedbackPolicy.scaffoldedHintFa)
            }
            json.decodeFromString<RemedialBank>(File(dir, l.remedialQuestionsRef).readText()).questions.forEach { add("remedial", e.lessonId, it.promptFa) }
            json.decodeFromString<AssessmentBank>(File(dir, l.assessmentQuestionsRef).readText()).questions.forEach { add("assessment", e.lessonId, it.promptFa) }
        }
        val out = File("build/voice").apply { mkdirs() }
        File(out, "voice_lines.csv").printWriter().use { w ->
            w.println("key,kind,lesson,spoken_fa")
            rows.forEach { (k, v) -> w.println("$k,${v.first},${v.second},\"${v.third.replace("\"", "\"\"")}\"") }
        }
        println("VOICE_LINES unique=${rows.size} personalised_templates=$personalised")
        assertTrue(rows.size > 1000)
    }
}
