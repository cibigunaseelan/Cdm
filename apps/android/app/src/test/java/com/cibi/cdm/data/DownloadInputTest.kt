package com.cibi.cdm.data

import java.io.ByteArrayInputStream
import java.io.InputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DownloadInputTest {
    @Test
    fun deduplicatesPastedLinksWithoutChangingSignedValuesOrLineNumbers() {
        val signed = "HTTPS://example.org/item%20x.zip?Signature=a%2Bb&order=Z"
        val magnet = "magnet:?dn=example&xt=urn:btih:9"
        val result = DownloadInput.parse("  $signed\r\n\n$signed\n$magnet")
        assertEquals(listOf(signed, magnet), result.map(DownloadLink::value))
        assertEquals(listOf(1, 4), result.map(DownloadLink::line))
        assertEquals(listOf(DownloadLinkKind.WEB, DownloadLinkKind.MAGNET), result.map(DownloadLink::kind))
    }

    @Test
    fun rejectsInvalidLinesBeforeAnyLinkIsSubmitted() {
        for (invalid in listOf("https://", "https:///path", "file:///a.zip", "magnet:?dn=missing", "a note")) {
            val error = assertThrows(IllegalArgumentException::class.java) {
                DownloadInput.parse("https://example.org/file.zip\n$invalid")
            }
            assertEquals("Line 2: enter an http, https, or magnet link.", error.message)
        }
    }

    @Test
    fun boundsTheBatchAndKeepsSharedFilesSingle() {
        assertEquals(50, DownloadInput.parse((1..50).joinToString("\n") { "https://example.org/$it" }).size)
        assertThrows(IllegalArgumentException::class.java) {
            DownloadInput.parse((1..51).joinToString("\n") { "https://example.org/$it" })
        }
        assertThrows(IllegalArgumentException::class.java) { DownloadInput.parse("a".repeat(128_001)) }
        val shared = "content://my.provider/downloads/file.torrent"
        assertEquals(DownloadLinkKind.CONTENT, DownloadInput.parse(shared).single().kind)
        assertThrows(IllegalArgumentException::class.java) {
            DownloadInput.parse("$shared\nhttps://example.org/file.zip")
        }
    }

    @Test
    fun torrentReaderAcceptsExactLimitAndStopsAfterOneExtraByte() {
        val data = byteArrayOf(1, 2, 3, 4)
        assertArrayEquals(data, ByteArrayInputStream(data).readTorrentMetadata(limit = 4))
        val endless = object : InputStream() {
            var reads = 0

            override fun read(): Int {
                reads++
                return 255
            }
        }
        assertThrows(IllegalArgumentException::class.java) { endless.readTorrentMetadata(limit = 4) }
        assertEquals(5, endless.reads)
    }
}
