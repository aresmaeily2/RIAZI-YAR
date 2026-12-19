package com.mathmvp.riazi_yar.media

import android.content.Context
import android.net.Uri
import com.mathmvp.riazi_yar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipInputStream
import javax.net.ssl.HttpsURLConnection

data class SyncStatus(
    val edition: String = if (BuildConfig.MEDIA_ONLINE) "online" else "offline",
    val state: String = "idle",
    val installedVersion: String? = null,
    val remoteVersion: String? = null,
    val lastCheckEpochMs: Long = 0,
    val filesDone: Int = 0,
    val filesTotal: Int = 0,
    val bytesDone: Long = 0,
    val lastError: String? = null,
    val videos: Map<String, String> = emptyMap()
)

data class HealthReport(val checked: Int, val ok: Int, val repaired: List<String>, val missing: List<String>)

/**
 * Content management for both editions.
 *
 * offline: the APK is the only source. Nothing here opens a network connection (the offline manifest has no INTERNET
 *          permission at all). Videos are copied from APK assets to app storage for playback and verified by SHA-256.
 * online : Version Manifest from the repository; delta update (only entries whose SHA-256 changed); staged video
 *          download per lesson; resume (HTTP Range) + retry with back-off; HTTPS-only to an allow-listed host with the
 *          platform's certificate validation; every file is hash-checked before it replaces the cached copy;
 *          obsolete/corrupt files are deleted; errors are written to a bounded log.
 */
class ContentSync private constructor(private val context: Context) {

    companion object {
        @Volatile private var INSTANCE: ContentSync? = null
        fun get(context: Context): ContentSync =
            INSTANCE ?: synchronized(this) { INSTANCE ?: ContentSync(context.applicationContext).also { INSTANCE = it } }

        const val MANIFEST_REPO_PATH = "app/src/main/assets/content_manifest.json"
        const val MANIFEST_ASSET = "content_manifest.json"
        private const val MAX_ATTEMPTS = 3
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val LOG_MAX_BYTES = 200_000L
        private val VIDEO_ID = Regex("^G\\d+-L\\d{2}$")

        fun sha256(file: File): String = file.inputStream().use { sha256(it) }
        fun sha256(input: InputStream): String {
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(64 * 1024)
            while (true) { val n = input.read(buf); if (n < 0) break; md.update(buf, 0, n) }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        fun isAllowedUrl(url: String): Boolean = ManifestRules.isAllowedUrl(url)
    }

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val mutex = Mutex()
    val isOnline: Boolean get() = BuildConfig.MEDIA_ONLINE
    val root: File get() = File(context.filesDir, "repo_cache").apply { mkdirs() }
    private val indexFile get() = File(root, "installed.json")
    private val versionFile get() = File(root, "content_version.txt")
    private val remoteManifestFile get() = File(root, "remote_manifest.json")
    val logFile: File get() = File(root, "sync_log.txt")

    private val _status = MutableStateFlow(SyncStatus())
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    private val baseUrls: List<String>
        get() = BuildConfig.MEDIA_BASE_URLS.split('|').map { it.trim() }.filter { it.isNotEmpty() && isAllowedUrl(it) }

    // ---------- index & log ----------
    private fun readIndex(): MutableMap<String, String> = runCatching {
        json.decodeFromString<Map<String, String>>(indexFile.readText()).toMutableMap()
    }.getOrDefault(mutableMapOf())

    private fun writeIndex(map: Map<String, String>) {
        val tmp = File(root, "installed.json.tmp")
        tmp.writeText(json.encodeToString(map)); tmp.renameTo(indexFile)
    }

    fun log(msg: String) {
        runCatching {
            if (logFile.length() > LOG_MAX_BYTES) logFile.writeText(logFile.readLines().takeLast(200).joinToString("\n") + "\n")
            val ts = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(Date())
            logFile.appendText("$ts $msg\n")
        }
    }

    private fun fail(msg: String) { log("ERROR $msg"); _status.update { it.copy(lastError = msg) } }

    // ---------- manifests ----------
    fun bundledManifest(): RepoManifest? = runCatching {
        json.decodeFromString<RepoManifest>(context.assets.open(MANIFEST_ASSET).bufferedReader().use { it.readText() })
    }.getOrNull()

    fun installedVersion(): String? =
        versionFile.takeIf { it.exists() }?.readText()?.trim() ?: bundledManifest()?.contentVersion

    private fun cachedRemoteManifest(): RepoManifest? = runCatching {
        json.decodeFromString<RepoManifest>(remoteManifestFile.readText())
    }.getOrNull()

    /** Effective manifest: last verified remote one (online) or the bundled one. */
    fun effectiveManifest(): RepoManifest? = (if (isOnline) cachedRemoteManifest() else null) ?: bundledManifest()

    private suspend fun fetchRemoteManifest(): RepoManifest? {
        for (base in baseUrls) {
            val tmp = File(root, "manifest.download")
            tmp.delete()
            if (!httpDownload(base.trimEnd('/') + "/" + MANIFEST_REPO_PATH, tmp, expectedSize = null)) continue
            val m = runCatching { json.decodeFromString<RepoManifest>(tmp.readText()) }.getOrNull()
            if (m == null) { fail("manifest parse failed from $base"); continue }
            val errors = ManifestRules.validate(m)
            if (errors.isNotEmpty()) { fail("manifest rejected: ${errors.take(3)}"); continue }
            if (m.minAppVersionCode > BuildConfig.VERSION_CODE) { fail("content ${m.contentVersion} needs a newer app"); return null }
            tmp.renameTo(remoteManifestFile)
            return m
        }
        return null
    }

    // ---------- public API ----------
    /**
     * Online: check the repository for a newer content version and install changed content files (delta).
     * Videos are not downloaded here (staged per lesson); outdated cached videos are invalidated.
     */
    suspend fun checkForUpdates(force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        if (!isOnline) return@withContext false
        mutex.withLock {
            _status.update { it.copy(state = "checking", lastError = null, installedVersion = installedVersion()) }
            val remote = fetchRemoteManifest()
            if (remote == null) {
                _status.update { it.copy(state = "offline_cache", lastCheckEpochMs = System.currentTimeMillis()) }
                return@withLock false
            }
            val index = readIndex()
            if (force) index.clear()
            ManifestRules.obsolete(remote, index).forEach { local -> File(root, local).delete(); index.remove(local); log("removed obsolete $local") }
            // A cached video whose hash changed is invalidated now and re-downloaded when its lesson is opened.
            remote.files.filter { it.kind == "video" && index.containsKey(it.local) && index[it.local] != it.sha256 }.forEach {
                File(root, it.local).delete(); index.remove(it.local); log("invalidated ${it.local}")
            }
            val todo = remote.files.filter { it.kind == "content" && index[it.local] != it.sha256 }
            _status.update { it.copy(state = "downloading", remoteVersion = remote.contentVersion, filesDone = 0, filesTotal = todo.size, bytesDone = 0) }
            var ok = true
            for (e in todo) {
                if (installEntry(e)) {
                    index[e.local] = e.sha256
                    _status.update { s -> s.copy(filesDone = s.filesDone + 1, bytesDone = s.bytesDone + e.size) }
                } else ok = false
            }
            writeIndex(index)
            if (ok) versionFile.writeText(remote.contentVersion)
            log("check done: remote=${remote.contentVersion} changed=${todo.size} ok=$ok")
            _status.update { it.copy(state = if (ok) "up_to_date" else "partial", installedVersion = installedVersion(), lastCheckEpochMs = System.currentTimeMillis()) }
            ok
        }
    }

    /** Verified content file from the online cache (null → caller uses the bundled asset). */
    fun cachedContent(relPath: String): String? {
        if (!isOnline) return null
        val local = "content_v2/$relPath"
        val expected = readIndex()[local] ?: return null
        val f = File(root, local)
        return if (f.isFile && f.length() > 0) f.readText().takeIf { expected.isNotEmpty() } else null
    }

    /** Local playable file for a lesson film (offline: from APK; online: staged download). */
    suspend fun ensureVideo(lessonId: String): File? = withContext(Dispatchers.IO) {
        if (!VIDEO_ID.matches(lessonId)) return@withContext null
        val entry = effectiveManifest()?.files?.firstOrNull { it.kind == "video" && it.lesson == lessonId }
        val local = "video/$lessonId.mp4"
        val out = File(root, local)
        val index = readIndex()
        if (out.isFile && entry != null && index[local] == entry.sha256 && out.length() == entry.size) return@withContext out
        setVideo(lessonId, "downloading")
        val ok = if (isOnline) {
            entry != null && installEntry(entry)
        } else {
            copyAssetVerified("video/$lessonId.mp4", out, entry?.sha256)
        }
        if (ok) {
            mutex.withLock { readIndex().also { it[local] = entry?.sha256 ?: sha256(out); writeIndex(it) } }
            setVideo(lessonId, "ready"); out
        } else {
            setVideo(lessonId, "failed"); null
        }
    }

    suspend fun downloadAllVideos(): Int = withContext(Dispatchers.IO) {
        val ids = effectiveManifest()?.files?.filter { it.kind == "video" }?.mapNotNull { it.lesson } ?: emptyList()
        _status.update { it.copy(state = "downloading_videos", filesDone = 0, filesTotal = ids.size) }
        var n = 0
        for (id in ids) { if (ensureVideo(id) != null) n++; _status.update { it.copy(filesDone = it.filesDone + 1) } }
        _status.update { it.copy(state = "idle") }
        n
    }

    /** Deletes every cached/downloaded file (bundled content stays available). */
    suspend fun clearCache() = withContext(Dispatchers.IO) {
        mutex.withLock {
            root.deleteRecursively(); root.mkdirs()
            log("cache cleared by owner")
            _status.value = SyncStatus(installedVersion = installedVersion())
        }
    }

    /** Re-hashes every cached file; corrupt or orphan files and stale partial downloads are deleted. */
    suspend fun healthCheck(): HealthReport = withContext(Dispatchers.IO) {
        mutex.withLock {
            val index = readIndex()
            val repaired = mutableListOf<String>()
            var ok = 0
            for ((local, hash) in index.toMap()) {
                val f = File(root, local)
                if (f.isFile && sha256(f) == hash) ok++ else { f.delete(); index.remove(local); repaired += local }
            }
            root.walkTopDown().filter { it.isFile && it.name.endsWith(".part") && System.currentTimeMillis() - it.lastModified() > 7L * 86_400_000 }
                .forEach { it.delete(); repaired += it.name }
            writeIndex(index)
            // Bundled assets (offline edition and content fallback) must match the bundled manifest.
            val missing = mutableListOf<String>()
            bundledManifest()?.files?.forEach { e ->
                if (e.kind == "content" || !isOnline) {
                    val good = runCatching { context.assets.open(e.local).use { sha256(it) } == e.sha256 }.getOrDefault(false)
                    if (!good) missing += e.local
                }
            }
            if (repaired.isNotEmpty()) log("health: repaired ${repaired.size}")
            if (missing.isNotEmpty()) log("health: bundled mismatch ${missing.take(5)}")
            HealthReport(checked = index.size + repaired.size, ok = ok, repaired = repaired, missing = missing)
        }
    }

    /** Owner import: a .zip containing content_manifest.json plus the files it lists; every file is hash-verified. */
    suspend fun importContent(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val staging = File(root, "import_staging").apply { deleteRecursively(); mkdirs() }
            var manifest: RepoManifest? = null
            context.contentResolver.openInputStream(uri).use { raw ->
                ZipInputStream(requireNotNull(raw) { "cannot open file" }).use { zip ->
                    while (true) {
                        val ze = zip.nextEntry ?: break
                        val name = ze.name.trimStart('/')
                        if (ze.isDirectory) continue
                        require(!name.contains("..")) { "unsafe entry $name" }
                        if (name == MANIFEST_ASSET) {
                            manifest = json.decodeFromString<RepoManifest>(zip.readBytes().toString(Charsets.UTF_8))
                        } else {
                            val dest = File(staging, name); dest.parentFile?.mkdirs()
                            var total = 0L
                            FileOutputStream(dest).use { o ->
                                val buf = ByteArray(64 * 1024)
                                while (true) {
                                    val n = zip.read(buf); if (n < 0) break
                                    total += n; require(total <= ManifestRules.MAX_FILE_BYTES) { "entry too large $name" }
                                    o.write(buf, 0, n)
                                }
                            }
                        }
                    }
                }
            }
            val m = requireNotNull(manifest) { "content_manifest.json missing in zip" }
            val errors = ManifestRules.validate(m)
            require(errors.isEmpty()) { "manifest rejected: ${errors.take(3)}" }
            var installed = 0
            mutex.withLock {
                val index = readIndex()
                for (e in m.files) {
                    val f = File(staging, e.local)
                    if (!f.isFile) continue
                    require(f.length() == e.size && sha256(f) == e.sha256) { "hash mismatch ${e.local}" }
                    val dest = File(root, e.local); dest.parentFile?.mkdirs()
                    require(f.renameTo(dest) || f.copyTo(dest, overwrite = true).exists())
                    index[e.local] = e.sha256; installed++
                }
                writeIndex(index)
                File(root, "remote_manifest.json.tmp").apply { writeText(json.encodeToString(m)); renameTo(remoteManifestFile) }
                versionFile.writeText(m.contentVersion)
            }
            staging.deleteRecursively()
            log("import: ${m.contentVersion} files=$installed")
            _status.update { it.copy(installedVersion = installedVersion()) }
            installed
        }.onFailure { fail("import failed: ${it.message}") }
    }

    fun exportReport(appVersion: String): String = buildString {
        val s = status.value
        val idx = readIndex()
        appendLine("Hana Math content report")
        appendLine("app_version=$appVersion edition=${s.edition}")
        appendLine("content_version_installed=${installedVersion()} bundled=${bundledManifest()?.contentVersion} remote=${s.remoteVersion}")
        appendLine("state=${s.state} last_check=${if (s.lastCheckEpochMs > 0) Date(s.lastCheckEpochMs) else "-"} last_error=${s.lastError ?: "-"}")
        appendLine("cached_files=${idx.size} cached_videos=${idx.keys.count { it.startsWith("video/") }} cache_bytes=${root.walkTopDown().filter { it.isFile }.sumOf { it.length() }}")
        appendLine("videos=${s.videos}")
        appendLine("---- log tail ----")
        if (logFile.exists()) logFile.readLines().takeLast(60).forEach { appendLine(it) }
    }

    // ---------- internals ----------
    private fun setVideo(id: String, st: String) = _status.update { it.copy(videos = it.videos + (id to st)) }

    private fun copyAssetVerified(asset: String, out: File, expected: String?): Boolean = runCatching {
        val tmp = File((out.parentFile ?: root).apply { mkdirs() }, out.name + ".part")
        context.assets.open(asset).use { i -> tmp.outputStream().use { i.copyTo(it) } }
        if (expected != null && sha256(tmp) != expected) { tmp.delete(); fail("bundled $asset hash mismatch"); false } else tmp.renameTo(out)
    }.getOrElse { fail("asset $asset: ${it.message}"); false }

    /** Download → verify size+SHA-256 → atomic replace. Tries every base URL, each with retries. */
    private suspend fun installEntry(e: ManifestEntry): Boolean {
        if (!ManifestRules.isValid(e)) { fail("refused entry ${e.local}"); return false }
        val out = File(root, e.local).apply { parentFile?.mkdirs() }
        val part = File(out.parentFile, out.name + ".part")
        for (base in baseUrls) {
            if (!httpDownload(base.trimEnd('/') + "/" + e.path, part, expectedSize = e.size)) continue
            if (part.length() == e.size && sha256(part) == e.sha256) {
                if (part.renameTo(out)) { log("installed ${e.local}"); return true }
            } else {
                fail("hash mismatch ${e.local} from $base"); part.delete()
            }
        }
        return false
    }

    /** HTTPS GET with resume (Range) and retry/back-off. Returns true when [dest] holds the complete body. */
    private suspend fun httpDownload(url: String, dest: File, expectedSize: Long?): Boolean {
        if (!isOnline || !isAllowedUrl(url)) { fail("blocked url $url"); return false }
        var attempt = 0
        while (attempt < MAX_ATTEMPTS) {
            attempt++
            try {
                val have = if (dest.exists()) dest.length() else 0L
                if (expectedSize != null && have == expectedSize) return true
                if (expectedSize != null && have > expectedSize) dest.delete()
                val conn = (URL(url).openConnection() as HttpsURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    instanceFollowRedirects = false // a redirect could leave the allow-listed host
                    useCaches = false
                    if (dest.exists() && dest.length() > 0) setRequestProperty("Range", "bytes=${dest.length()}-")
                }
                try {
                    val code = conn.responseCode
                    val append = code == 206
                    if (code != 200 && code != 206) {
                        if (code == 404) return false
                        throw IllegalStateException("HTTP $code")
                    }
                    if (!append) dest.delete()
                    var total = if (append) dest.length() else 0L
                    conn.inputStream.use { input ->
                        FileOutputStream(dest, append).use { o ->
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                val n = input.read(buf); if (n < 0) break
                                total += n
                                if (total > (expectedSize ?: ManifestRules.MAX_FILE_BYTES)) throw IllegalStateException("oversized body")
                                o.write(buf, 0, n)
                            }
                        }
                    }
                } finally { conn.disconnect() }
                if (expectedSize == null || dest.length() == expectedSize) return true
                throw IllegalStateException("incomplete ${dest.length()}/$expectedSize")
            } catch (t: Throwable) {
                log("retry $attempt/$MAX_ATTEMPTS $url: ${t.javaClass.simpleName} ${t.message}")
                if (t.message == "oversized body") dest.delete()
                if (attempt < MAX_ATTEMPTS) delay(1000L shl (attempt - 1))
            }
        }
        fail("download failed $url")
        return false
    }
}
