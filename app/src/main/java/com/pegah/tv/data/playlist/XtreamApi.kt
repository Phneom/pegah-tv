package com.pegah.tv.data.playlist

import com.pegah.tv.data.model.MediaItem
import com.pegah.tv.data.model.MediaKind
import com.pegah.tv.data.model.Source
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Cliente Xtream Codes (player_api.php). Muitas listas "pagas" usam esse padrão:
 * host + username + password. A URL tocável é construída a partir do stream_id.
 */
object Xtream {

    fun liveUrl(s: Source.Xtream, streamId: String, ext: String = "ts") =
        "${s.host}/live/${s.username}/${s.password}/$streamId.$ext"

    fun movieUrl(s: Source.Xtream, streamId: String, ext: String) =
        "${s.host}/movie/${s.username}/${s.password}/$streamId.$ext"

    fun seriesUrl(s: Source.Xtream, streamId: String, ext: String) =
        "${s.host}/series/${s.username}/${s.password}/$streamId.$ext"

    private fun api(s: Source.Xtream, action: String) =
        "${s.host}/player_api.php?username=${s.username}&password=${s.password}&action=$action"

    fun liveStreamsUrl(s: Source.Xtream) = api(s, "get_live_streams")
    fun vodStreamsUrl(s: Source.Xtream) = api(s, "get_vod_streams")
    fun seriesUrl(s: Source.Xtream) = api(s, "get_series")

    /** Converte a resposta do Xtream num MediaItem da nossa base. */
    fun toLive(s: Source.Xtream, dto: XtLive) = MediaItem(
        sourceId = s.id,
        streamId = dto.streamId.toString(),
        title = dto.name,
        kind = MediaKind.LIVE,
        group = dto.categoryId,
        logo = dto.streamIcon,
        streamUrl = liveUrl(s, dto.streamId.toString()),
        tvgId = dto.epgChannelId,
    )

    fun toMovie(s: Source.Xtream, dto: XtVod) = MediaItem(
        sourceId = s.id,
        streamId = dto.streamId.toString(),
        title = dto.name,
        kind = MediaKind.MOVIE,
        group = dto.categoryId,
        logo = dto.streamIcon,
        streamUrl = movieUrl(s, dto.streamId.toString(), dto.containerExtension ?: "mp4"),
    )
}

@Serializable
data class XtLive(
    @SerialName("stream_id") val streamId: Int,
    val name: String,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("epg_channel_id") val epgChannelId: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
)

@Serializable
data class XtVod(
    @SerialName("stream_id") val streamId: Int,
    val name: String,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("container_extension") val containerExtension: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
)
