package com.mathmvp.riazi_yar

import com.mathmvp.riazi_yar.media.ManifestEntry
import com.mathmvp.riazi_yar.media.ManifestRules
import com.mathmvp.riazi_yar.media.RepoManifest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class ContentSyncRulesTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val h = "a".repeat(64)
    private fun e(local: String, kind: String = "content", path: String = "app/src/main/assets/$local", size: Long = 10) =
        ManifestEntry(kind = kind, local = local, path = path, size = size, sha256 = h)

    private fun assetsDir() = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.isDirectory }
    private fun srcDir() = listOf(File("src"), File("app/src")).first { File(it, "main").isDirectory }

    @Test fun httpsOnlyAndAllowListedHost() {
        assertTrue(ManifestRules.isAllowedUrl("https://raw.githubusercontent.com/aresmaeily2/RIAZI-YAR/master/x.json"))
        assertFalse(ManifestRules.isAllowedUrl("http://raw.githubusercontent.com/a/b"))
        assertFalse(ManifestRules.isAllowedUrl("https://evil.example.com/a"))
        assertFalse(ManifestRules.isAllowedUrl("https://user@raw.githubusercontent.com/a"))
        assertFalse(ManifestRules.isAllowedUrl("file:///etc/passwd"))
    }

    @Test fun maliciousEntriesRejected() {
        assertTrue(ManifestRules.isValid(e("content_v2/lessons/G1-L01_lesson.json")))
        assertFalse(ManifestRules.isValid(e("content_v2/../../shared_prefs/x.json")))
        assertFalse(ManifestRules.isValid(e("/data/x.json")))
        assertFalse(ManifestRules.isValid(e("content_v2/x.so")))
        assertFalse(ManifestRules.isValid(e("video/G1-L01.mp4", kind = "exe")))
        assertFalse(ManifestRules.isValid(e("video/G1-L01.mp4", kind = "video", size = ManifestRules.MAX_FILE_BYTES + 1)))
        assertFalse(ManifestRules.isValid(e("content_v2/a.json").copy(sha256 = "xyz")))
    }

    @Test fun deltaAndObsoleteComputation() {
        val m = RepoManifest(1, "v2", 30, listOf(e("content_v2/a.json"), e("content_v2/b.json").copy(sha256 = "b".repeat(64))))
        val installed = mapOf("content_v2/a.json" to h, "content_v2/b.json" to "c".repeat(64), "content_v2/old.json" to h)
        assertEquals(listOf("content_v2/b.json"), ManifestRules.changed(m, installed).map { it.local })
        assertEquals(setOf("content_v2/old.json"), ManifestRules.obsolete(m, installed))
        assertTrue(ManifestRules.validate(m).isEmpty())
        assertFalse(ManifestRules.validate(m.copy(schema = 9)).isEmpty())
    }

    @Test fun bundledManifestMatchesEveryFile() {
        val assets = assetsDir().absoluteFile
        val m = json.decodeFromString<RepoManifest>(File(assets, "content_manifest.json").readText())
        assertTrue(ManifestRules.validate(m).isEmpty())
        val repoRoot = assets.parentFile.parentFile.parentFile.parentFile
        val md = MessageDigest.getInstance("SHA-256")
        m.files.forEach { f ->
            val file = File(repoRoot, f.path)
            assertTrue("missing ${f.path}", file.isFile)
            assertEquals("size ${f.path}", f.size, file.length())
            assertEquals("sha ${f.path}", f.sha256, md.digest(file.readBytes()).joinToString("") { "%02x".format(it) })
        }
        assertEquals(39, m.files.count { it.kind == "video" })
        val onDisk = assets.resolve("content_v2").walkTopDown().count { it.isFile && it.name.endsWith(".json") }
        assertEquals(onDisk, m.files.count { it.kind == "content" })
    }

    @Test fun offlineEditionRequestsNoNetworkPermission() {
        val src = srcDir()
        assertFalse(File(src, "main/AndroidManifest.xml").readText().contains("uses-permission"))
        val offline = File(src, "offline/AndroidManifest.xml")
        assertTrue(!offline.exists() || !offline.readText().contains("INTERNET"))
        assertTrue(File(src, "online/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        val nsc = File(src, "main/res/xml/network_security_config.xml").readText()
        assertTrue(nsc.contains("cleartextTrafficPermitted=\"false\""))
    }
}
