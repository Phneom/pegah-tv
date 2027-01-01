package com.pegah.tv.data.playlist

import com.pegah.tv.data.model.MediaItem
import com.pegah.tv.data.model.MediaKind

/**
 * Leitor de listas M3U / M3U8 (padrão #EXTM3U).
 * Lê os atributos mais comuns: tvg-id, tvg-logo, group-title e o nome após a vírgula.
 * Decide o tipo (LIVE/MOVIE/SERIES) pela extensão da URL e pelo nome do grupo.
 */
object M3uParser {

    private val attrRegex = Regex("""([\w-]+)="([^"]*)"""")

    fun parse(sourceId: String, content: String): List<MediaItem> {
        if (!content.trimStart().startsWith("#EXTM3U")) return emptyList()
        val items = mutableListOf<MediaItem>()
        val lines = content.lineSequence().iterator()
        var pendingName: String? = null
        var attrs: Map<String, String> = emptyMap()

        while (lines.hasNext()) {
            val raw = lines.next().trim()
            when {
                raw.startsWith("#EXTINF", ignoreCase = true) -> {
                    attrs = attrRegex.findAll(raw).associate { it.groupValues[1] to it.groupValues[2] }
                    pendingName = raw.substringAfterLast(',').trim().ifBlank { attrs["tvg-name"] ?: "" }
                }
                raw.isNotEmpty() && !raw.startsWith("#") -> {
                    val name = pendingName ?: attrs["tvg-name"] ?: continue
                    val group = attrs["group-title"]
                    items += MediaItem(
                        sourceId = sourceId,
                        streamId = attrs["tvg-id"]?.ifBlank { null } ?: raw.hashCode().toString(),
                        title = name,
                        kind = guessKind(raw, group),
                        group = group,
                        logo = attrs["tvg-logo"]?.ifBlank { null },
                        streamUrl = raw,
                        tvgId = attrs["tvg-id"]?.ifBlank { null },
                    )
                    pendingName = null
                    attrs = emptyMap()
                }
            }
        }
        return items
    }

    private fun guessKind(url: String, group: String?): MediaKind {
        val u = url.lowercase()
        val g = group?.lowercase().orEmpty()
        return when {
            u.contains(".m3u8") || u.contains("/live/") || g.contains("canal") ||
                g.contains("tv") || g.contains("esporte") -> MediaKind.LIVE
            g.contains("serie") || g.contains("série") || u.contains("/series/") ||
                u.contains("anime") -> MediaKind.SERIES
            u.endsWith(".mp4") || u.endsWith(".mkv") || g.contains("filme") ||
                u.contains("/movie/") -> MediaKind.MOVIE
            else -> MediaKind.UNKNOWN
        }
    }
}
