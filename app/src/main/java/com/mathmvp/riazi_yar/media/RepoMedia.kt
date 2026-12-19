package com.mathmvp.riazi_yar.media

import android.content.Context
import com.mathmvp.riazi_yar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Where lesson media and content come from.
 *
 * offline flavour: every lesson video ships inside the APK (assets/video/G1-LXX.mp4).
 * online  flavour: videos and content JSON are fetched from the GitHub repository on first use,
 *                  then kept in app storage so they keep working without a connection.
 */
object RepoMedia {
    val isOnline: Boolean get() = BuildConfig.MEDIA_ONLINE

    /** Repository roots tried in order (release tag first, then branches). */
    val baseUrls: List<String>
        get() = BuildConfig.MEDIA_BASE_URLS.split('|').map { it.trim() }.filter { it.isNotEmpty() }

    fun videoRepoPath(lessonId: String) = "media/video/$lessonId.mp4"
    fun videoAssetPath(lessonId: String) = "video/$lessonId.mp4"

    private fun cacheDir(context: Context, sub: String) = File(context.filesDir, "repo_cache/$sub").apply { mkdirs() }

    /** Returns a local playable file for the lesson video, or null when it is not available. */
    suspend fun resolveVideo(context: Context, lessonId: String): File? = withContext(Dispatchers.IO) {
        if (!Regex("^G\\d+-L\\d{2}$").matches(lessonId)) return@withContext null
        val out = File(cacheDir(context, "video"), "$lessonId.mp4")
        if (out.exists() && out.length() > 1024) return@withContext out
        val ok = if (isOnline) {
            download(videoRepoPath(lessonId), out, connectTimeoutMs = 8000, readTimeoutMs = 30000)
        } else {
            copyAsset(context, videoAssetPath(lessonId), out)
        }
        if (ok) out else null
    }

    /** Content JSON from the repository (online flavour only); null when offline or unreachable. */
    suspend fun fetchContentText(context: Context, relPath: String): String? = withContext(Dispatchers.IO) {
        if (!isOnline) return@withContext null
        val safe = relPath.replace("..", "_")
        val cached = File(cacheDir(context, "content_v2"), safe.replace('/', '_'))
        val fresh = runCatching {
            download("app/src/main/assets/content_v2/$safe", cached, connectTimeoutMs = 3000, readTimeoutMs = 6000)
        }.getOrDefault(false)
        if ((fresh || cached.exists()) && cached.length() > 0) cached.readText() else null
    }

    private fun copyAsset(context: Context, assetPath: String, out: File): Boolean = try {
        val tmp = File(out.parentFile, out.name + ".part")
        context.assets.open(assetPath).use { input -> tmp.outputStream().use { input.copyTo(it) } }
        tmp.renameTo(out)
    } catch (_: FileNotFoundException) {
        false
    } catch (_: Exception) {
        false
    }

    private fun download(repoPath: String, out: File, connectTimeoutMs: Int, readTimeoutMs: Int): Boolean {
        for (base in baseUrls) {
            val tmp = File(out.parentFile, out.name + ".part")
            try {
                val conn = (URL(base.trimEnd('/') + "/" + repoPath).openConnection() as HttpURLConnection).apply {
                    connectTimeout = connectTimeoutMs
                    readTimeout = readTimeoutMs
                    instanceFollowRedirects = true
                }
                try {
                    if (conn.responseCode != 200) continue
                    conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
                } finally {
                    conn.disconnect()
                }
                if (tmp.length() > 0 && tmp.renameTo(out)) return true
            } catch (_: Exception) {
                tmp.delete()
            }
        }
        return false
    }
}
