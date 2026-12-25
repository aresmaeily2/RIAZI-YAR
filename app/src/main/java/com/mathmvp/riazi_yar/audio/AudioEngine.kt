package com.mathmvp.riazi_yar.audio

import com.mathmvp.riazi_yar.core.StudentNames
import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.mathmvp.riazi_yar.content.QuestionOption
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class TtsEngineStatus {
    INITIALIZING,
    READY_FA,
    FALLBACK_TEXT_ONLY,
    ERROR_UNAVAILABLE
}

enum class AudioPlaybackState {
    IDLE,
    SPEAKING,
    PAUSED,
    STOPPED,
    ERROR
}

/** What the owner sees on the sound-settings screen (why Hana is or is not speaking on this phone). */
data class AudioDiagnostics(
    val status: TtsEngineStatus = TtsEngineStatus.INITIALIZING,
    val engines: List<String> = emptyList(),
    val selectedEngine: String? = null,
    val persianVoice: String? = null,
    val bundledClips: Int = 0,
    val lastError: String? = null
) {
    val enginesLabel: String get() = engines.joinToString("، ")
    val statusFa: String get() = when (status) {
        TtsEngineStatus.INITIALIZING -> "در حال راه‌اندازی موتور صدا…"
        TtsEngineStatus.READY_FA -> "✅ صدای فارسی آماده است"
        TtsEngineStatus.FALLBACK_TEXT_ONLY -> "🔇 موتور صدا هست ولی زبان فارسی ندارد (متن نمایش داده می‌شود)"
        TtsEngineStatus.ERROR_UNAVAILABLE -> "🔇 هیچ موتور «متن به گفتار» روی گوشی در دسترس نیست"
    }
}

interface TtsBackend {
    val isPersianSupported: Boolean
    val engineStatus: TtsEngineStatus
    fun setSpeechRate(rate: Float)
    fun speakQueue(chunks: List<String>, startIndex: Int, onChunkStarted: (Int) -> Unit, onAllCompleted: () -> Unit, onError: (String) -> Unit): Boolean
    fun stopNow()
    fun shutdown()
}

/**
 * Android TextToSpeech backend.
 *
 * Root causes fixed 2026-12-25 (owner: «voices don't play»):
 *  1. targetSdk ≥ 30 needs `<queries><intent action TTS_SERVICE/></queries>` in the manifest, otherwise
 *     Android 11+ hides every TTS engine from the app and init fails (manifest fixed).
 *  2. Most phones' default engine (Google / Samsung) has NO Persian voice; we now look through the voices of
 *     the default engine AND every other installed engine (eSpeak NG, etc.) and pick an installed Persian one.
 *  3. Speech goes to the media stream (USAGE_MEDIA / CONTENT_TYPE_SPEECH) so the normal volume keys control it.
 */
class AndroidTtsBackend(
    context: Context,
    private val onStatusChanged: (TtsEngineStatus) -> Unit,
    private val onDiagnostics: (engines: List<String>, selected: String?, voice: String?, error: String?) -> Unit = { _, _, _, _ -> }
) : TtsBackend {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private val enginesToTry = ArrayDeque<String?>()
    private var installedEngines: List<String> = emptyList()
    private var currentEngine: String? = null

    override var isPersianSupported: Boolean = false
        private set

    override var engineStatus: TtsEngineStatus = TtsEngineStatus.INITIALIZING
        private set

    private var rate: Float = 0.9f

    init {
        enginesToTry.add(null) // null = system default engine first
        startNext()
    }

    private fun startNext() {
        if (enginesToTry.isEmpty()) {
            finish(if (installedEngines.isEmpty() && tts == null) TtsEngineStatus.ERROR_UNAVAILABLE else TtsEngineStatus.FALLBACK_TEXT_ONLY, null)
            return
        }
        val pkg = enginesToTry.removeFirst()
        currentEngine = pkg
        var ref: TextToSpeech? = null
        var early: Int? = null
        // Some Android versions call onInit synchronously from the constructor (e.g. no engine at all).
        val listener = TextToSpeech.OnInitListener { st ->
            val e = ref
            if (e == null) early = st else onInit(e, st)
        }
        val created = runCatching {
            if (pkg == null) TextToSpeech(appContext, listener) else TextToSpeech(appContext, listener, pkg)
        }.getOrNull()
        if (created == null) {
            Log.w(TAG, "TextToSpeech constructor failed for engine=$pkg")
            startNext()
            return
        }
        ref = created
        tts = created
        early?.let { onInit(created, it) }
    }

    private fun onInit(engine: TextToSpeech, initStatus: Int) {
        if (engine !== tts) return
        if (installedEngines.isEmpty()) {
            installedEngines = runCatching { engine.engines.map { it.name } }.getOrDefault(emptyList())
            val default = runCatching { engine.defaultEngine }.getOrNull()
            // Queue every other installed engine as a fallback in case the default has no Persian.
            installedEngines.filter { it != default }.forEach { enginesToTry.add(it) }
        }
        val engineName = currentEngine ?: runCatching { engine.defaultEngine }.getOrNull()
        if (initStatus != TextToSpeech.SUCCESS) {
            Log.w(TAG, "TTS init failed engine=$engineName status=$initStatus")
            runCatching { engine.shutdown() }
            tts = null
            startNext()
            return
        }
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
        val voiceName = selectPersian(engine)
        if (voiceName != null) {
            isPersianSupported = true
            engine.setSpeechRate(rate)
            Log.i(TAG, "Persian TTS ready engine=$engineName voice=$voiceName")
            onDiagnostics(installedEngines, engineName, voiceName, null)
            finish(TtsEngineStatus.READY_FA, engineName)
        } else if (enginesToTry.isNotEmpty()) {
            Log.i(TAG, "engine=$engineName has no Persian voice, trying next engine")
            runCatching { engine.shutdown() }
            tts = null
            startNext()
        } else {
            // Keep this engine alive (no Persian) so status is accurate; speech falls back to on-screen text.
            Log.i(TAG, "no installed TTS engine has a Persian voice; engines=$installedEngines")
            onDiagnostics(installedEngines, engineName, null, "هیچ موتور نصب‌شده‌ای صدای فارسی ندارد")
            finish(TtsEngineStatus.FALLBACK_TEXT_ONLY, engineName)
        }
    }

    /** Returns the chosen Persian voice/locale name, or null when the engine can't speak Persian offline. */
    private fun selectPersian(engine: TextToSpeech): String? {
        val voices: Set<Voice> = runCatching { engine.voices ?: emptySet() }.getOrDefault(emptySet())
        val fa = voices.filter { v ->
            v.locale.language in PERSIAN_CODES &&
                !v.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }.sortedWith(compareBy<Voice>({ it.isNetworkConnectionRequired }, { -it.quality }))
        for (v in fa) {
            if (runCatching { engine.setVoice(v) }.getOrDefault(TextToSpeech.ERROR) == TextToSpeech.SUCCESS) return v.name
        }
        for (loc in listOf(Locale("fa", "IR"), Locale("fa"), Locale("pes"))) {
            val r = runCatching { engine.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED && r != TextToSpeech.ERROR) return loc.toLanguageTag()
        }
        return null
    }

    private fun finish(status: TtsEngineStatus, engineName: String?) {
        engineStatus = status
        if (status != TtsEngineStatus.READY_FA) {
            onDiagnostics(
                installedEngines, engineName, null,
                if (status == TtsEngineStatus.ERROR_UNAVAILABLE) "موتور متن به گفتار پیدا نشد یا راه‌اندازی نشد" else "صدای فارسی نصب نیست"
            )
        }
        onStatusChanged(status)
    }

    override fun setSpeechRate(rate: Float) {
        this.rate = rate
        runCatching { tts?.setSpeechRate(rate) }
    }

    override fun speakQueue(
        chunks: List<String>,
        startIndex: Int,
        onChunkStarted: (Int) -> Unit,
        onAllCompleted: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        val engine = tts ?: return false
        if (!isPersianSupported || chunks.isEmpty() || startIndex !in chunks.indices) return false

        val lastIdx = chunks.lastIndex
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val idx = utteranceId?.removePrefix("hana_utt_")?.toIntOrNull()
                if (idx != null) onChunkStarted(idx)
            }

            override fun onDone(utteranceId: String?) {
                val idx = utteranceId?.removePrefix("hana_utt_")?.toIntOrNull()
                if (idx == lastIdx) onAllCompleted()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onError("خطا در پخش صوت فارسی ($utteranceId)")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onError("خطا در موتور صوتی فارسی (کد $errorCode)")
            }
        })

        runCatching { engine.stop() }
        for (i in startIndex..lastIdx) {
            val mode = if (i == startIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val res = runCatching { engine.speak(chunks[i], mode, null, "hana_utt_$i") }.getOrDefault(TextToSpeech.ERROR)
            if (res == TextToSpeech.ERROR) {
                onError("خطا در ارسال متن به موتور صوتی")
                return false
            }
        }
        return true
    }

    override fun stopNow() {
        runCatching { tts?.stop() }
    }

    override fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        enginesToTry.clear()
    }

    companion object {
        private const val TAG = "RiaziAudio"
        val PERSIAN_CODES = setOf("fa", "per", "fas", "pes")
    }
}

class AudioEngine internal constructor(
    private var backend: TtsBackend?,
    private val clips: VoiceClipPlayer? = null,
    private val sfx: SfxPlayer? = null,
    private val backendFactory: ((AudioEngine) -> TtsBackend)? = null
) : DefaultLifecycleObserver {

    constructor(context: Context) : this(
        backend = null,
        clips = AssetVoiceClipPlayer(context.applicationContext),
        sfx = ToneSfxPlayer(),
        backendFactory = { owner -> owner.createAndroidBackend(context.applicationContext) }
    )

    private val _status = MutableStateFlow(backend?.engineStatus ?: TtsEngineStatus.INITIALIZING)
    val status: StateFlow<TtsEngineStatus> = _status.asStateFlow()

    private val _diagnostics = MutableStateFlow(AudioDiagnostics(status = _status.value, bundledClips = clips?.count ?: 0))
    val diagnostics: StateFlow<AudioDiagnostics> = _diagnostics.asStateFlow()

    private val _playbackState = MutableStateFlow(AudioPlaybackState.IDLE)
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private val _lastSpokenPreview = MutableStateFlow("")
    val lastSpokenPreview: StateFlow<String> = _lastSpokenPreview.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var currentChunks: List<String> = emptyList()
    private var currentChunkIndex: Int = 0
    private var currentClipKey: String? = null
    private var activeSequenceToken: Long = 0L

    /** Text asked for while the engine was still starting up; spoken as soon as Persian is ready. */
    private var pending: Pair<String, String>? = null
    private var pendingAt: Long = 0L

    init {
        if (backend == null) ensureBackend()
    }

    private fun createAndroidBackend(ctx: Context): TtsBackend =
        AndroidTtsBackend(
            ctx,
            onStatusChanged = { s -> onBackendStatus(s) },
            onDiagnostics = { engines, selected, voice, err ->
                _diagnostics.update { it.copy(engines = engines, selectedEngine = selected, persianVoice = voice, lastError = err) }
            }
        )

    private fun onBackendStatus(s: TtsEngineStatus) {
        _status.value = s
        _diagnostics.update { it.copy(status = s) }
        val p = pending
        pending = null
        if (s == TtsEngineStatus.READY_FA && p != null && (System.nanoTime() / 1_000_000L) - pendingAt < PENDING_WINDOW_MS) {
            speak(p.first, p.second)
        }
    }

    /** Recreates the TTS backend if it was released (e.g. after the activity was destroyed and reopened). */
    @Synchronized
    private fun ensureBackend(): TtsBackend? {
        backend?.let { return it }
        val f = backendFactory ?: return null
        _status.value = TtsEngineStatus.INITIALIZING
        val b = runCatching { f(this) }.getOrNull()
        backend = b
        if (b == null) {
            _status.value = TtsEngineStatus.ERROR_UNAVAILABLE
        } else if (b.engineStatus != TtsEngineStatus.INITIALIZING) {
            _status.value = b.engineStatus
        }
        _diagnostics.update { it.copy(status = _status.value) }
        return b
    }

    /** Owner «check again» button after installing a Persian voice. */
    fun reinitialize() {
        stop()
        backend?.shutdown()
        backend = null
        ensureBackend()
    }

    val isPersianAvailable: Boolean
        get() = backend?.isPersianSupported == true

    var ttsEnabled: Boolean = true
    var sfxEnabled: Boolean = true
    var speechRate: Float = 0.9f
        set(value) {
            field = value.coerceIn(0.5f, 1.5f)
            backend?.setSpeechRate(field)
        }

    fun splitIntoSentences(spokenPersian: String): List<String> =
        spokenPersian
            .split(Regex("""(?<=[.!؟؛\n])"""))
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .ifEmpty { if (spokenPersian.isNotBlank()) listOf(spokenPersian.trim()) else emptyList() }

    /** Short «correct» / «try again» chime (generated tone, no voice, works on every phone). */
    fun playResultSound(correct: Boolean) {
        if (!sfxEnabled) return
        runCatching { sfx?.play(correct) }
    }

    /**
     * Primary speech entry point: formats math in logical LTR Persian speech order,
     * substitutes active student name, prevents audio overlap via immediate flush,
     * and supports pause/resume/stop/repeat.
     * Order: bundled recorded clip (assets/voice) → Persian TTS → on-screen text (returns false).
     */
    @Synchronized
    fun speak(rawText: String, studentName: String = StudentNames.NEUTRAL): Boolean {
        if (!ttsEnabled || rawText.isBlank()) return false
        val spoken = PersianMathFormatter.toSpokenPersian(rawText, studentName)
        if (spoken.isBlank()) return false

        activeSequenceToken++
        val seqToken = activeSequenceToken
        backend?.stopNow()
        clips?.stop()
        currentClipKey = null

        val chunks = splitIntoSentences(spoken)
        currentChunks = chunks
        currentChunkIndex = 0
        _lastSpokenPreview.value = spoken
        _lastError.value = null

        // 1. A recorded clip for exactly this sentence (owner-approved voice), if bundled.
        val key = VoiceClipKeys.keyFor(spoken)
        if (clips != null && clips.has(key)) {
            currentClipKey = key
            _playbackState.value = AudioPlaybackState.SPEAKING
            val ok = clips.play(key,
                onDone = { if (seqToken == activeSequenceToken) _playbackState.value = AudioPlaybackState.IDLE },
                onError = { msg -> if (seqToken == activeSequenceToken) { _lastError.value = msg; _playbackState.value = AudioPlaybackState.ERROR } }
            )
            if (ok) return true
            currentClipKey = null
        }

        // 2. Persian text-to-speech.
        val b = backend ?: ensureBackend()
        if (b == null || !b.isPersianSupported) {
            val st = b?.engineStatus ?: TtsEngineStatus.ERROR_UNAVAILABLE
            _status.value = st
            if (st == TtsEngineStatus.INITIALIZING) {
                pending = rawText to studentName
                pendingAt = (System.nanoTime() / 1_000_000L)
            }
            _playbackState.value = AudioPlaybackState.IDLE
            return false
        }

        _playbackState.value = AudioPlaybackState.SPEAKING
        val started = b.speakQueue(
            chunks = chunks,
            startIndex = 0,
            onChunkStarted = { idx ->
                if (seqToken == activeSequenceToken) {
                    currentChunkIndex = idx
                    _playbackState.value = AudioPlaybackState.SPEAKING
                }
            },
            onAllCompleted = {
                if (seqToken == activeSequenceToken) {
                    _playbackState.value = AudioPlaybackState.IDLE
                }
            },
            onError = { msg ->
                if (seqToken == activeSequenceToken) {
                    _lastError.value = msg
                    _diagnostics.update { it.copy(lastError = msg) }
                    _playbackState.value = AudioPlaybackState.ERROR
                }
            }
        )
        if (!started) {
            _playbackState.value = AudioPlaybackState.ERROR
            _lastError.value = "موتور صوتی فارسی در دسترس نیست"
        }
        return started
    }

    fun speakWelcome(studentName: String): Boolean =
        speak("سلام ${StudentNames.withHonorific(studentName, "عزیز")}! به ریاضی‌یار هانا خوش آمدی. بیا با هم شاد و گام‌به‌گام ریاضی یاد بگیریم.", studentName)

    fun speakLessonInstruction(titleFa: String, summaryFa: String, studentName: String): Boolean =
        speak("${StudentNames.withHonorific(studentName, "جان")}، درس امروز «$titleFa» است. $summaryFa", studentName)

    fun speakQuestion(promptFa: String, studentName: String): Boolean =
        speak(promptFa, studentName)

    fun speakOptions(options: List<QuestionOption>, studentName: String): Boolean {
        if (options.isEmpty()) return false
        val joined = options.mapIndexed { idx, opt ->
            "گزینه ${idx + 1}: ${opt.labelFa}"
        }.joinToString(". ")
        return speak("گزینه‌های پاسخ برای $studentName: $joined", studentName)
    }

    fun speakHint(hintFa: String, studentName: String): Boolean =
        speak("راهنمایی برای $studentName: $hintFa", studentName)

    fun speakFeedback(isCorrect: Boolean, feedbackFa: String, studentName: String): Boolean {
        val prefix = if (isCorrect) "آفرین ${StudentNames.withHonorific(studentName, "جان")}!" else "${StudentNames.withHonorific(studentName, "عزیز")}، دقت کن:"
        val body = PersianMathFormatter.personalize(feedbackFa, studentName)
        val combined = if (body.contains(studentName)) body else "$prefix $body"
        return speak(combined, studentName)
    }

    @Synchronized
    fun pause(): Boolean {
        if (_playbackState.value != AudioPlaybackState.SPEAKING) return false
        activeSequenceToken++
        backend?.stopNow()
        clips?.stop()
        _playbackState.value = AudioPlaybackState.PAUSED
        return true
    }

    @Synchronized
    fun resume(): Boolean {
        if (_playbackState.value != AudioPlaybackState.PAUSED || currentChunks.isEmpty()) return false
        activeSequenceToken++
        val seqToken = activeSequenceToken
        currentClipKey?.let { key ->
            if (clips != null) {
                _playbackState.value = AudioPlaybackState.SPEAKING
                return clips.play(key,
                    onDone = { if (seqToken == activeSequenceToken) _playbackState.value = AudioPlaybackState.IDLE },
                    onError = { msg -> if (seqToken == activeSequenceToken) { _lastError.value = msg; _playbackState.value = AudioPlaybackState.ERROR } }
                )
            }
        }
        val b = backend ?: return false
        if (!b.isPersianSupported) return false
        val startIdx = currentChunkIndex.coerceIn(0, currentChunks.lastIndex)
        _playbackState.value = AudioPlaybackState.SPEAKING
        return b.speakQueue(
            chunks = currentChunks,
            startIndex = startIdx,
            onChunkStarted = { idx ->
                if (seqToken == activeSequenceToken) {
                    currentChunkIndex = idx
                    _playbackState.value = AudioPlaybackState.SPEAKING
                }
            },
            onAllCompleted = {
                if (seqToken == activeSequenceToken) {
                    _playbackState.value = AudioPlaybackState.IDLE
                }
            },
            onError = { msg ->
                if (seqToken == activeSequenceToken) {
                    _lastError.value = msg
                    _playbackState.value = AudioPlaybackState.ERROR
                }
            }
        )
    }

    @Synchronized
    fun repeatLast(): Boolean {
        if (currentChunks.isEmpty()) return false
        if (!ttsEnabled) return false
        activeSequenceToken++
        val seqToken = activeSequenceToken
        backend?.stopNow()
        clips?.stop()
        currentChunkIndex = 0
        currentClipKey?.let { key ->
            if (clips != null) {
                _playbackState.value = AudioPlaybackState.SPEAKING
                return clips.play(key,
                    onDone = { if (seqToken == activeSequenceToken) _playbackState.value = AudioPlaybackState.IDLE },
                    onError = { msg -> if (seqToken == activeSequenceToken) { _lastError.value = msg; _playbackState.value = AudioPlaybackState.ERROR } }
                )
            }
        }
        val b = backend ?: ensureBackend()
        if (b == null || !b.isPersianSupported) return false
        _playbackState.value = AudioPlaybackState.SPEAKING
        return b.speakQueue(
            chunks = currentChunks,
            startIndex = 0,
            onChunkStarted = { idx ->
                if (seqToken == activeSequenceToken) currentChunkIndex = idx
            },
            onAllCompleted = {
                if (seqToken == activeSequenceToken) _playbackState.value = AudioPlaybackState.IDLE
            },
            onError = { msg ->
                if (seqToken == activeSequenceToken) {
                    _lastError.value = msg
                    _playbackState.value = AudioPlaybackState.ERROR
                }
            }
        )
    }

    @Synchronized
    fun stop() {
        activeSequenceToken++
        pending = null
        backend?.stopNow()
        clips?.stop()
        if (_playbackState.value != AudioPlaybackState.IDLE) _playbackState.value = AudioPlaybackState.STOPPED
    }

    /** New screen: stop speaking and forget the last sentence, so no screen shows another screen's transcript. */
    @Synchronized
    fun resetForNewScreen() {
        stop()
        currentChunks = emptyList()
        currentClipKey = null
        _lastSpokenPreview.value = ""
        _lastError.value = null
        _playbackState.value = AudioPlaybackState.IDLE
    }

    override fun onPause(owner: LifecycleOwner) {
        pause()
    }

    /**
     * The engine lives in the Application (one per process) while MainActivity can be destroyed and recreated
     * (rotation, back from Home, theme change). Releasing TTS here left a dead engine for the next activity —
     * one of the reasons Hana went silent. Now we only stop speaking; the TTS connection stays for the process.
     */
    override fun onDestroy(owner: LifecycleOwner) {
        owner.lifecycle.removeObserver(this)
        stop()
    }

    fun release() {
        activeSequenceToken++
        backend?.shutdown()
        backend = null
        clips?.release()
        sfx?.release()
        _playbackState.value = AudioPlaybackState.STOPPED
    }

    companion object {
        private const val PENDING_WINDOW_MS = 6_000L
    }
}
