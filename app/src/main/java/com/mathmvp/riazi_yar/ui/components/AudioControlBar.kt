package com.mathmvp.riazi_yar.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mathmvp.riazi_yar.audio.AudioEngine
import com.mathmvp.riazi_yar.audio.AudioPlaybackState
import com.mathmvp.riazi_yar.audio.TtsEngineStatus
import com.mathmvp.riazi_yar.content.QuestionOption

@Composable
fun AudioControlBar(
    audioEngine: AudioEngine,
    primaryTextFa: String,
    studentName: String,
    options: List<QuestionOption> = emptyList(),
    modifier: Modifier = Modifier
) {
    val ttsStatus by audioEngine.status.collectAsState()
    val playState by audioEngine.playbackState.collectAsState()
    val lastSpoken by audioEngine.lastSpokenPreview.collectAsState()
    val lastErr by audioEngine.lastError.collectAsState()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
        modifier = modifier.fillMaxWidth().testTag("audio_control_bar")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                val statusLabel = when {
                    lastErr != null -> "⚠️ $lastErr"
                    ttsStatus == TtsEngineStatus.FALLBACK_TEXT_ONLY || ttsStatus == TtsEngineStatus.ERROR_UNAVAILABLE ->
                        "🔇 صدای فارسی روی این گوشی نصب نیست؛ متن را بخوان یا از بزرگترها کمک بگیر"
                    playState == AudioPlaybackState.SPEAKING -> "🔊 در حال خواندن برای $studentName..."
                    playState == AudioPlaybackState.PAUSED -> "⏸️ مکث"
                    ttsStatus == TtsEngineStatus.INITIALIZING -> "⏳ صدای هانا در حال آماده شدن…"
                    else -> "🎧 برای شنیدن، «پخش» را بزن"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF1A237E)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { audioEngine.speakQuestion(primaryTextFa, studentName) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.2f).heightIn(min = 48.dp).testTag("audio_btn_play")
                ) {
                    Text("▶️ پخش")
                }

                if (playState == AudioPlaybackState.PAUSED) {
                    OutlinedButton(
                        onClick = { audioEngine.resume() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("audio_btn_resume")
                    ) {
                        Text("⏯️ ادامه")
                    }
                } else {
                    OutlinedButton(
                        onClick = { audioEngine.pause() },
                        enabled = playState == AudioPlaybackState.SPEAKING,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("audio_btn_pause")
                    ) {
                        Text("⏸️ مکث")
                    }
                }

                OutlinedButton(
                    onClick = { audioEngine.stop() },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("audio_btn_stop")
                ) {
                    Text("⏹️ توقف")
                }

                OutlinedButton(
                    onClick = {
                        if (lastSpoken.isNotBlank()) audioEngine.repeatLast()
                        else audioEngine.speakQuestion(primaryTextFa, studentName)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("audio_btn_repeat")
                ) {
                    Text("🔁 تکرار")
                }
            }

            if (options.isNotEmpty()) {
                OutlinedButton(
                    onClick = { audioEngine.speakOptions(options, studentName) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("audio_btn_options")
                ) {
                    Text("🔢 خواندن گزینه‌ها")
                }
            }

            if (lastSpoken.isNotBlank() && (ttsStatus == TtsEngineStatus.FALLBACK_TEXT_ONLY || ttsStatus == TtsEngineStatus.ERROR_UNAVAILABLE)) {
                Text(
                    text = "متن استاندارد خوانش صوتی: «$lastSpoken»",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF37474F),
                    modifier = Modifier.testTag("audio_fallback_transcript")
                )
            }
        }
    }
}
