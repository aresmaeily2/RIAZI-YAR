package com.mathmvp.riazi_yar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every Grade-1 lesson has its film in the repository's media/ folder (bundled by the offline edition, fetched by the online one). */
class LessonMediaPackTest {
    private fun mediaDir(): File = listOf(File("../media/video"), File("media/video")).first { it.isDirectory }

    @Test
    fun allThirtyNineLessonFilmsPresentAndValidMp4() {
        val dir = mediaDir()
        val expected = (1..39).map { "G1-L%02d.mp4".format(it) }
        val missing = expected.filterNot { File(dir, it).isFile }
        assertTrue("missing films: $missing", missing.isEmpty())
        expected.forEach { name ->
            val f = File(dir, name)
            assertTrue("$name too small", f.length() > 500_000)
            assertTrue("$name over 6 MB", f.length() <= 6L * 1024 * 1024)
            val head = f.inputStream().use { s -> ByteArray(12).also { s.read(it) } }
            assertEquals("$name is not MP4", "ftyp", String(head, 4, 4, Charsets.US_ASCII))
        }
    }

    @Test
    fun manifestListsEveryFilmWithMatchingSha256() {
        val dir = mediaDir()
        val manifest = File(dir.parentFile, "MEDIA_VIDEOS.sha256")
        assertTrue("media/MEDIA_VIDEOS.sha256 missing", manifest.isFile)
        val lines = manifest.readLines().filter { it.isNotBlank() }
        assertEquals(39, lines.size)
        val md = java.security.MessageDigest.getInstance("SHA-256")
        lines.forEach { line ->
            val (hash, name) = line.trim().split(Regex("\\s+\\*?"), limit = 2)
            val actual = md.digest(File(dir, name).readBytes()).joinToString("") { "%02x".format(it) }
            assertEquals("sha mismatch for $name", hash, actual)
        }
    }
}
