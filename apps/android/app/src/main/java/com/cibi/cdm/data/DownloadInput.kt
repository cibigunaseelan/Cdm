package com.cibi.cdm.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URI
import java.util.Locale

internal enum class DownloadLinkKind { WEB, MAGNET, CONTENT }

internal data class DownloadLink(val value: String, val kind: DownloadLinkKind, val line: Int)

internal object DownloadInput {
    private const val MAX_LINKS = 50
    private const val MAX_INPUT_LENGTH = 128_000

    /** Validate the whole paste before any work starts; keep original signed URLs intact. */
    fun parse(text: String): List<DownloadLink> {
        require(text.length <= MAX_INPUT_LENGTH) { "The pasted text is too long." }
        val lines = text.lineSequence().withIndex().filter { it.value.isNotBlank() }.take(MAX_LINKS + 1).toList()
        require(lines.isNotEmpty()) { "Enter a download link." }
        require(lines.size <= MAX_LINKS) { "Add up to 50 links at a time." }
        val links = lines.map { (index, raw) ->
            val value = raw.trim()
            val uri = runCatching { URI(value) }.getOrNull()
            val kind = when (uri?.scheme?.lowercase(Locale.ROOT)) {
                "http", "https" -> if (!uri.host.isNullOrEmpty()) DownloadLinkKind.WEB else null
                "magnet" -> if (uri.rawSchemeSpecificPart.startsWith("?xt=") ||
                    uri.rawSchemeSpecificPart.contains("&xt=")
                ) {
                    DownloadLinkKind.MAGNET
                } else {
                    null
                }
                "content" -> if (!uri.rawAuthority.isNullOrBlank()) DownloadLinkKind.CONTENT else null
                else -> null
            }
            requireNotNull(kind) { "Line ${index + 1}: enter an http, https, or magnet link." }
            require(kind != DownloadLinkKind.CONTENT || lines.size == 1) {
                "Open a shared torrent file by itself."
            }
            DownloadLink(value, kind, index + 1)
        }
        return links.distinctBy(DownloadLink::value)
    }
}

/** Consume at most limit + one byte; never allocate from untrusted provider size metadata. */
internal fun InputStream.readTorrentMetadata(limit: Int = 8 * 1024 * 1024): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    while (output.size() < limit) {
        val count = read(buffer, 0, minOf(buffer.size, limit - output.size()))
        if (count < 0) return output.toByteArray()
        if (count == 0) {
            val byte = read()
            if (byte < 0) return output.toByteArray()
            output.write(byte)
        } else {
            output.write(buffer, 0, count)
        }
    }
    require(read() < 0) { "Torrent file is larger than the 8 MB limit." }
    return output.toByteArray()
}
