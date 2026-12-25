package com.mathmvp.riazi_yar.ui.components

import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mathmvp.riazi_yar.media.ContentSync
import java.io.File

private sealed interface VideoState {
    data object Loading : VideoState
    data class Ready(val file: File) : VideoState
    data object Unavailable : VideoState
}

/** Lesson film (Hana explains the lesson). Plays from the APK (offline) or from the repository cache (online). */
@Composable
fun LessonVideoCard(lessonId: String, modifier: Modifier = Modifier, onPlay: () -> Unit = {}) {
    val context = LocalContext.current
    val sync = remember { ContentSync.get(context) }
    var attempt by remember(lessonId) { mutableIntStateOf(0) }
    var state by remember(lessonId) { mutableStateOf<VideoState>(VideoState.Loading) }
    LaunchedEffect(lessonId, attempt) {
        state = VideoState.Loading
        state = sync.ensureVideo(lessonId)?.let { VideoState.Ready(it) } ?: VideoState.Unavailable
    }
    Card(modifier = modifier.fillMaxWidth().testTag("lesson_video_card")) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🎬 فیلم درس با هانا", style = MaterialTheme.typography.titleMedium)
            when (val s = state) {
                is VideoState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(if (sync.isOnline) "در حال دریافت فیلم از مخزن…" else "در حال آماده‌سازی فیلم…")
                }
                is VideoState.Unavailable -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (sync.isOnline) "فیلم دریافت نشد. اینترنت را بررسی کن و دوباره امتحان کن."
                        else "فیلم این درس هنوز آماده نیست."
                    )
                    if (sync.isOnline) {
                        OutlinedButton(onClick = { attempt++ }, modifier = Modifier.testTag("lesson_video_retry")) { Text("دوباره امتحان کن") }
                    }
                }
                is VideoState.Ready -> LessonVideoPlayer(s.file, onPlay)
            }
        }
    }
}

@Composable
private fun LessonVideoPlayer(file: File, onPlay: () -> Unit) {
    var view by remember { mutableStateOf<VideoView?>(null) }
    var playing by remember { mutableStateOf(false) }
    AndroidView(
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).testTag("lesson_video"),
        factory = { ctx ->
            VideoView(ctx).apply {
                val controller = MediaController(ctx)
                controller.setAnchorView(this)
                setMediaController(controller)
                setVideoPath(file.absolutePath)
                setOnPreparedListener { seekTo(1) }
                setOnCompletionListener { playing = false }
                view = this
            }
        }
    )
    Button(
        onClick = {
            view?.let { v -> if (v.isPlaying) { v.pause(); playing = false } else { onPlay(); v.start(); playing = true } }
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("lesson_video_play")
    ) { Text(if (playing) "⏸ توقف فیلم" else "▶ پخش فیلم") }
    DisposableEffect(file) { onDispose { view?.stopPlayback() } }
}
