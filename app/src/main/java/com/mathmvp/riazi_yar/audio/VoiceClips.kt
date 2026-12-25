package com.mathmvp.riazi_yar.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Key of a recorded clip = first 16 hex chars of SHA-1 over the normalised spoken sentence
 * (the exact text the TTS would read, after math-to-words and with the neutral name «دوست من»).
 * `tools/voice/list_voice_lines.py` prints every line with its key, so an owner-approved recording can be
 * dropped in as `app/src/main/assets/voice/<key>.m4a|.mp3|.ogg` and Hana plays it instead of TTS.
 */
object VoiceClipKeys {
    fun normalize(spoken: String): String =
        spoken.replace('\u200c', ' ').replace(Regex("\\s+"), " ").trim()

    fun keyFor(spoken: String): String {
        val d = MessageDigest.getInstance("SHA-1").digest(normalize(spoken).toByteArray(Charsets.UTF_8))
        return d.joinToString("") { "%02x".format(it) }.take(16)
    }
}

interface VoiceClipPlayer {
    val count: Int
    fun has(key: String): Boolean
    fun play(key: String, onDone: () -> Unit, onError: (String) -> Unit): Boolean
    fun stop()
    fun release()
}

/** Plays recorded Persian clips bundled under assets/voice (none are bundled yet: see the audit doc). */
class AssetVoiceClipPlayer(private val context: Context) : VoiceClipPlayer {
    private val files: Map<String, String> = runCatching {
        context.assets.list("voice").orEmpty()
            .filter { it.substringAfterLast('.').lowercase() in setOf("m4a", "mp3", "ogg", "opus", "wav") }
            .associateBy { it.substringBeforeLast('.') }
    }.getOrDefault(emptyMap())
    private var player: MediaPlayer? = null

    override val count: Int get() = files.size
    override fun has(key: String): Boolean = files.containsKey(key)

    override fun play(key: String, onDone: () -> Unit, onError: (String) -> Unit): Boolean {
        val name = files[key] ?: return false
        stop()
        return runCatching {
            val afd = context.assets.openFd("voice/$name")
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
            )
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnCompletionListener { onDone(); it.release(); if (player === it) player = null }
            mp.setOnErrorListener { p, what, extra ->
                onError("خطای پخش فایل صوتی ($what/$extra)"); p.release(); if (player === p) player = null; true
            }
            mp.prepare()
            mp.start()
            player = mp
            true
        }.getOrElse { e ->
            Log.w("RiaziAudio", "clip $name failed: $e")
            onError("فایل صوتی پخش نشد")
            false
        }
    }

    override fun stop() {
        player?.let { runCatching { it.stop() }; runCatching { it.release() } }
        player = null
    }

    override fun release() = stop()
}

interface SfxPlayer {
    fun play(correct: Boolean)
    fun release()
}

/**
 * «Correct» (two rising notes) and «try again» (one soft low note) chimes synthesised in code:
 * no files, no voice, plays on every phone even when no Persian TTS is installed.
 */
class ToneSfxPlayer : SfxPlayer {
    private val rate = 22050
    private val correctPcm: ShortArray by lazy { notes(listOf(659.25 to 0.12, 987.77 to 0.22)) }
    private val wrongPcm: ShortArray by lazy { notes(listOf(329.63 to 0.25)) }
    private var track: AudioTrack? = null

    private fun notes(seq: List<Pair<Double, Double>>): ShortArray {
        val out = ArrayList<Short>()
        for ((f, dur) in seq) {
            val n = (rate * dur).toInt()
            for (i in 0 until n) {
                val t = i.toDouble() / rate
                val env = exp(-4.0 * t / dur) * minOf(1.0, i / (rate * 0.005))
                val v = 0.32 * env * (sin(2 * PI * f * t) + 0.25 * sin(4 * PI * f * t))
                out.add((v * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort())
            }
        }
        return out.toShortArray()
    }

    @Synchronized
    override fun play(correct: Boolean) {
        release()
        val pcm = if (correct) correctPcm else wrongPcm
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            )
            .setAudioFormat(
                AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        t.write(pcm, 0, pcm.size)
        t.play()
        track = t
    }

    @Synchronized
    override fun release() {
        track?.let { runCatching { it.stop() }; runCatching { it.release() } }
        track = null
    }
}
