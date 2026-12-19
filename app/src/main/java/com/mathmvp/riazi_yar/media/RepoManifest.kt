package com.mathmvp.riazi_yar.media

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Version Manifest (app/src/main/assets/content_manifest.json, built by tools/build_content_manifest.py). */
@Serializable
data class RepoManifest(
    val schema: Int,
    @SerialName("content_version") val contentVersion: String,
    @SerialName("min_app_version_code") val minAppVersionCode: Int = 0,
    val files: List<ManifestEntry>
)

@Serializable
data class ManifestEntry(
    val kind: String,
    val local: String,
    val path: String,
    val size: Long,
    val sha256: String,
    val lesson: String? = null
)

object ManifestRules {
    const val SUPPORTED_SCHEMA = 1
    val ALLOWED_HOSTS = setOf("raw.githubusercontent.com")

    /** Only HTTPS URLs on the allow-listed host are ever opened. */
    fun isAllowedUrl(url: String): Boolean = runCatching {
        val u = java.net.URL(url); u.protocol == "https" && u.host in ALLOWED_HOSTS && u.userInfo == null
    }.getOrDefault(false)
    const val MAX_FILE_BYTES = 60L * 1024 * 1024
    private val SAFE_PATH = Regex("^[A-Za-z0-9_\\-./]+$")
    private val SHA = Regex("^[0-9a-f]{64}$")

    /** Rejects anything that could escape the cache folder or is not a known kind (prevents malicious manifests). */
    fun isValid(e: ManifestEntry): Boolean =
        (e.kind == "content" || e.kind == "video") &&
            SAFE_PATH.matches(e.local) && SAFE_PATH.matches(e.path) &&
            !e.local.contains("..") && !e.path.contains("..") && !e.local.startsWith("/") &&
            ((e.kind == "content" && e.local.startsWith("content_v2/") && e.local.endsWith(".json")) ||
                (e.kind == "video" && e.local.startsWith("video/") && e.local.endsWith(".mp4"))) &&
            SHA.matches(e.sha256) && e.size in 1..MAX_FILE_BYTES

    fun validate(m: RepoManifest): List<String> {
        val errors = mutableListOf<String>()
        if (m.schema != SUPPORTED_SCHEMA) errors += "unsupported schema ${m.schema}"
        if (m.contentVersion.isBlank()) errors += "empty content_version"
        m.files.filterNot { isValid(it) }.forEach { errors += "invalid entry ${it.local}" }
        if (m.files.map { it.local }.toSet().size != m.files.size) errors += "duplicate entries"
        return errors
    }

    /** Delta: entries whose hash differs from what is installed. */
    fun changed(remote: RepoManifest, installed: Map<String, String>): List<ManifestEntry> =
        remote.files.filter { installed[it.local] != it.sha256 }

    /** Installed files no longer listed in the manifest (old cache to delete). */
    fun obsolete(remote: RepoManifest, installed: Map<String, String>): Set<String> =
        installed.keys - remote.files.map { it.local }.toSet()
}
