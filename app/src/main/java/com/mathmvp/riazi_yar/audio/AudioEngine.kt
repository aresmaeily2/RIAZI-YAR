package com.mathmvp.riazi_yar.audio

import com.mathmvp.riazi_yar.core.StudentNames
import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.mathmvp.riazi_yar.content.QuestionOption
import com.mathmvp.riazi_yar.core.PersianMathFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

interface TtsBackend {
    val isPersianSupported: Boolean
    val engineStatus: TtsEngineStatus
    fun setSpeechRate(rate: Float)
    fun speakQueue(chunks: List<String>, startIndex: Int, onChunkStarted: (Int) -> Unit, onAllCompleted: () -> Unit, onError: (String) -> Unit): Boolean
    fun stopNow()
    fun shutdown()
}

class AndroidTtsBackend(
    context: Context,
    private val onStatusChanged: (TtsEngineStatus) -> Unit
) : TtsBackend, TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = runCatching {
        TextToSpeech(context.applicationContext, this)
    }.getOrNull()

    override var isPersianSupported: Boolean = false
        private set

    override var engineStatus: TtsEngineStatus =
        if (tts == null) TtsEngineStatus.ERROR_UNAVAILABLE else TtsEngineStatus.INITIALIZING
        private set

    private var rate: Float = 0.9f

    override fun onInit(initStatus: Int) {
        val engine = tts
        if (initStatus == TextToSpeech.SUCCESS && engine != null) {
            val faIr = engine.setLanguage(Locale("fa", "IR"))
            val faGeneric = if (faIr == TextToSpeech.LANG_MISSING_DATA || faIr == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale("fa"))
            } else faIr
            isPersianSupported = faGeneric != TextToSpeech.LANG_MISSING_DATA && faGeneric != TextToSpeech.LANG_NOT_SUPPORTED
            engine.setSpeechRate(rate)
            engineStatus = if (isPersianSupported) TtsEngineStatus.READY_FA else TtsEngineStatus.FALLBACK_TEXT_ONLY
        } else {
            isPersianSupported = false
            engineStatus = TtsEngineStatus.ERROR_UNAVAILABLE
        }
        onStatusChanged(engineStatus)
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

        // Always flush first chunk to guarantee ZERO overlap with previous speech
        runCatching { engine.stop() }
        for (i in startIndex..lastIdx) {
            val mode = if (i == startIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val res = engine.speak(chunks[i], mode, null, "hana_utt_$i")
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
    }
}

class AudioEngine internal constructor(
    private var backend: TtsBackend?
) : DefaultLifecycleObserver {

    constructor(context: Context) : this(null) {
        val androidBackend = AndroidTtsBackend(context) { newStatus ->
            _status.value = newStatus
        }
        backend = androidBackend
        _status.value = androidBackend.engineStatus
    }

    private val _status = MutableStateFlow(backend?.engineStatus ?: TtsEngineStatus.INITIALIZING)
    val status: StateFlow<TtsEngineStatus> = _status.asStateFlow()

    private val _playbackState = MutableStateFlow(AudioPlaybackState.IDLE)
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private val _lastSpokenPreview = MutableStateFlow("")
    val lastSpokenPreview: StateFlow<String> = _lastSpokenPreview.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var currentChunks: List<String> = emptyList()
    private var currentChunkIndex: Int = 0
    private var activeSequenceToken: Long = 0L

    val isPersianAvailable: Boolean
        get() = backend?.isPersianSupported == true

    var ttsEnabled: Boolean = true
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

    /**
     * Primary speech entry point: formats math in logical LTR Persian speech order,
     * substitutes active student name, prevents audio overlap via immediate flush,
     * and supports pause/resume/stop/repeat.
     */
    @Synchronized
    fun speak(rawText: String, studentName: String = StudentNames.NEUTRAL): Boolean {
        if (!ttsEnabled || rawText.isBlank()) return false
        val spoken = PersianMathFormatter.toSpokenPersian(rawText, studentName)
        if (spoken.isBlank()) return false

        // Prevent overlap: cancel previous sequence before starting new one
        activeSequenceToken++
        val seqToken = activeSequenceToken
        backend?.stopNow()

        val chunks = splitIntoSentences(spoken)
        currentChunks = chunks
        currentChunkIndex = 0
        _lastSpokenPreview.value = spoken
        _lastError.value = null

        val b = backend
        if (b == null || !b.isPersianSupported) {
            _status.value = b?.engineStatus ?: TtsEngineStatus.ERROR_UNAVAILABLE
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
        _playbackState.value = AudioPlaybackState.PAUSED
        return true
    }

    @Synchronized
    fun resume(): Boolean {
        if (_playbackState.value != AudioPlaybackState.PAUSED || currentChunks.isEmpty()) return false
        val b = backend ?: return false
        if (!b.isPersianSupported) return false
        activeSequenceToken++
        val seqToken = activeSequenceToken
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
        val b = backend
        if (!ttsEnabled) return false
        activeSequenceToken++
        val seqToken = activeSequenceToken
        b?.stopNow()
        currentChunkIndex = 0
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
        backend?.stopNow()
        _playbackState.value = AudioPlaybackState.STOPPED
    }

    override fun onPause(owner: LifecycleOwner) {
        pause()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        release()
    }

    fun release() {
        activeSequenceToken++
        backend?.shutdown()
        backend = null
        _playbackState.value = AudioPlaybackState.STOPPED
    }
}
