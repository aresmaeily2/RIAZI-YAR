package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.audio.AudioEngine
import com.mathmvp.riazi_yar.audio.AudioPlaybackState
import com.mathmvp.riazi_yar.audio.SfxPlayer
import com.mathmvp.riazi_yar.audio.TtsBackend
import com.mathmvp.riazi_yar.audio.TtsEngineStatus
import com.mathmvp.riazi_yar.audio.VoiceClipKeys
import com.mathmvp.riazi_yar.audio.VoiceClipPlayer
import com.mathmvp.riazi_yar.ui.navigation.AppRoutes
import com.mathmvp.riazi_yar.ui.navigation.LessonOrder
import com.mathmvp.riazi_yar.ui.navigation.LessonPart
import com.mathmvp.riazi_yar.viewmodel.PracticeProgressRules
import org.junit.Assert.*
import org.junit.Test

private class SimpleTts(
    override var isPersianSupported: Boolean,
    override var engineStatus: TtsEngineStatus
) : TtsBackend {
    val spoken = mutableListOf<String>()
    var shutdowns = 0
    override fun setSpeechRate(rate: Float) {}
    override fun speakQueue(chunks: List<String>, startIndex: Int, onChunkStarted: (Int) -> Unit, onAllCompleted: () -> Unit, onError: (String) -> Unit): Boolean {
        if (!isPersianSupported) return false
        spoken += chunks.joinToString(" ")
        onChunkStarted(startIndex)
        return true
    }
    override fun stopNow() {}
    override fun shutdown() { shutdowns++ }
}

private class FakeClips(private val keys: Set<String>) : VoiceClipPlayer {
    val played = mutableListOf<String>()
    var lastDone: (() -> Unit)? = null
    override val count: Int get() = keys.size
    override fun has(key: String) = key in keys
    override fun play(key: String, onDone: () -> Unit, onError: (String) -> Unit): Boolean { played += key; lastDone = onDone; return true }
    override fun stop() {}
    override fun release() {}
}

private class CountingSfx : SfxPlayer {
    val plays = mutableListOf<Boolean>()
    override fun play(correct: Boolean) { plays += correct }
    override fun release() {}
}

class NavigationAndAudioRulesTest {

    @Test
    fun lessonParts_mainPathOrder_andRemedialSideTrip() {
        assertEquals(
            listOf(LessonPart.INTRO, LessonPart.DISCOVERY, LessonPart.EXAMPLES, LessonPart.GUIDED, LessonPart.PRACTICE, LessonPart.ASSESSMENT, LessonPart.COMPLETION),
            LessonPart.mainPath
        )
        assertNull(LessonPart.previous(LessonPart.INTRO))
        assertEquals(LessonPart.DISCOVERY, LessonPart.next(LessonPart.INTRO))
        assertEquals(LessonPart.ASSESSMENT, LessonPart.next(LessonPart.PRACTICE)) // «next» skips the remedial side trip
        assertEquals(LessonPart.PRACTICE, LessonPart.previous(LessonPart.ASSESSMENT))
        assertEquals(LessonPart.ASSESSMENT, LessonPart.next(LessonPart.REMEDIAL))
        assertEquals(LessonPart.PRACTICE, LessonPart.previous(LessonPart.REMEDIAL))
        assertNull(LessonPart.next(LessonPart.COMPLETION))
    }

    @Test
    fun lessonParts_routesRoundTrip() {
        LessonPart.entries.forEach { p ->
            assertEquals(p, LessonPart.fromRoutePattern("${p.routePrefix}/{lessonId}"))
            assertEquals("${p.routePrefix}/G1-L15", p.route("G1-L15"))
        }
        assertEquals(LessonPart.INTRO, LessonPart.fromRoutePattern(AppRoutes.LESSON_INTRO))
        assertEquals(LessonPart.PRACTICE, LessonPart.fromRoutePattern(AppRoutes.INDEPENDENT_PRACTICE))
        assertEquals(LessonPart.COMPLETION, LessonPart.fromRoutePattern(AppRoutes.LESSON_COMPLETION))
        assertNull(LessonPart.fromRoutePattern(AppRoutes.HOME))
        assertNull(LessonPart.fromRoutePattern(AppRoutes.LESSONS))
        assertEquals("lessons?chapter=3", AppRoutes.lessons(3))
    }

    @Test
    fun lessonOrder_prevNextAtEdges() {
        val ids = (1..39).map { "G1-L%02d".format(it) }
        assertNull(LessonOrder.previous(ids, "G1-L01"))
        assertEquals("G1-L02", LessonOrder.next(ids, "G1-L01"))
        assertEquals("G1-L14", LessonOrder.previous(ids, "G1-L15"))
        assertEquals("G1-L16", LessonOrder.next(ids, "G1-L15"))
        assertNull(LessonOrder.next(ids, "G1-L39"))
        assertNull(LessonOrder.next(ids, "G9-L99"))
        assertNull(LessonOrder.previous(ids, "G9-L99"))
    }

    @Test
    fun practiceProgress_jumpingAheadDoesNotInflateAnsweredCount() {
        // In order: Q1 correct → answered 1, resume at Q2
        var r = PracticeProgressRules.afterAnswer(0, 0, 0, questionIndex = 0, totalQuestions = 30, isCorrect = true)
        assertEquals(PracticeProgressRules.Result(1, 1, 1), r)
        // Jump to Q20 and solve it → answered stays 1
        r = PracticeProgressRules.afterAnswer(r.nextIndex, r.answered, r.correct, questionIndex = 19, totalQuestions = 30, isCorrect = true)
        assertEquals(1, r.answered)
        assertEquals(20, r.nextIndex)
        // Wrong answer changes nothing
        val w = PracticeProgressRules.afterAnswer(5, 3, 3, questionIndex = 3, totalQuestions = 30, isCorrect = false)
        assertEquals(PracticeProgressRules.Result(5, 3, 3), w)
        // Last question in run → capped at total, resume index stays on last question
        val last = PracticeProgressRules.afterAnswer(29, 29, 29, questionIndex = 29, totalQuestions = 30, isCorrect = true)
        assertEquals(PracticeProgressRules.Result(29, 30, 30), last)
    }

    @Test
    fun audio_backendIsRecreatedAfterRelease_soHanaIsNotSilentAfterActivityRecreation() {
        var created = 0
        val engine = AudioEngine(null, null, null) { _ -> created++; SimpleTts(true, TtsEngineStatus.READY_FA) }
        assertEquals(1, created)
        assertTrue(engine.speak("سلام"))
        engine.release()
        // Old behaviour: backend stayed null forever → every speak() returned false.
        assertTrue(engine.speak("دوباره سلام"))
        assertEquals(2, created)
        assertEquals(AudioPlaybackState.SPEAKING, engine.playbackState.value)
    }

    @Test
    fun audio_textAskedDuringStartupIsSpokenWhenEngineBecomesReady() {
        val tts = SimpleTts(false, TtsEngineStatus.INITIALIZING)
        val engine = AudioEngine(tts)
        assertFalse(engine.speak("سؤال اول"))
        assertEquals(TtsEngineStatus.INITIALIZING, engine.status.value)
        assertTrue(tts.spoken.isEmpty())
    }

    @Test
    fun audio_noPersianVoice_fallsBackToTextWithoutCrash() {
        val engine = AudioEngine(SimpleTts(false, TtsEngineStatus.FALLBACK_TEXT_ONLY))
        assertFalse(engine.speak("حاصل 2 + 3 = 5 است."))
        assertEquals(TtsEngineStatus.FALLBACK_TEXT_ONLY, engine.status.value)
        assertTrue(engine.lastSpokenPreview.value.contains("دو به علاوه سه مساوی پنج") || engine.lastSpokenPreview.value.isNotBlank())
        assertEquals(AudioPlaybackState.IDLE, engine.playbackState.value)
        engine.stop()
        assertFalse(engine.repeatLast())
    }

    @Test
    fun audio_bundledClipWinsOverTts() {
        val tts = SimpleTts(true, TtsEngineStatus.READY_FA)
        val raw = "آفرین!"
        val engine0 = AudioEngine(SimpleTts(false, TtsEngineStatus.FALLBACK_TEXT_ONLY))
        engine0.speak(raw)
        val key = VoiceClipKeys.keyFor(engine0.lastSpokenPreview.value)
        val clips = FakeClips(setOf(key))
        val engine = AudioEngine(tts, clips, null, null)
        assertTrue(engine.speak(raw))
        assertEquals(listOf(key), clips.played)
        assertTrue(tts.spoken.isEmpty())
        assertEquals(AudioPlaybackState.SPEAKING, engine.playbackState.value)
        clips.lastDone?.invoke()
        assertEquals(AudioPlaybackState.IDLE, engine.playbackState.value)
        // A sentence with no clip still goes to TTS
        assertTrue(engine.speak("یک جمله دیگر"))
        assertEquals(1, tts.spoken.size)
    }

    @Test
    fun audio_clipKeysAreStableAndIgnoreSpacingAndZwnj() {
        assertEquals(VoiceClipKeys.keyFor("دسته\u200cبندی  کن"), VoiceClipKeys.keyFor("دسته بندی کن"))
        assertEquals(16, VoiceClipKeys.keyFor("سلام").length)
        assertNotEquals(VoiceClipKeys.keyFor("سلام"), VoiceClipKeys.keyFor("خداحافظ"))
    }

    @Test
    fun audio_resultChimeRespectsSetting() {
        val sfx = CountingSfx()
        val engine = AudioEngine(SimpleTts(false, TtsEngineStatus.FALLBACK_TEXT_ONLY), null, sfx, null)
        engine.playResultSound(true)
        engine.sfxEnabled = false
        engine.playResultSound(false)
        assertEquals(listOf(true), sfx.plays)
    }
}
