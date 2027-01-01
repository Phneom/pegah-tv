package com.pegah.tv.player

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import okhttp3.OkHttpClient

/** User-Agent que os servidores de IPTV costumam aceitar (muitos bloqueiam o padrão). */
const val STREAM_UA = "VLC/3.0.20 LibVLC/3.0.20"

/**
 * Player nativo (ExoPlayer/Media3). HLS (.m3u8), TS e DASH.
 * Agora envia User-Agent (como o Saimo faz), o que destrava provedores que fecham
 * a conexão para clientes "desconhecidos".
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    streamUrl: String,
    modifier: Modifier = Modifier,
    useController: Boolean = true,
    playWhenReady: Boolean = true,
) {
    val context = LocalContext.current
    val player = remember(streamUrl) {
        val dataSource = OkHttpDataSource.Factory(OkHttpClient()).setUserAgent(STREAM_UA)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSource))
            .build().apply {
                setMediaItem(MediaItem.fromUri(streamUrl))
                this.playWhenReady = playWhenReady
                prepare()
            }
    }
    DisposableEffect(streamUrl) { onDispose { player.release() } }
    AndroidView(
        modifier = modifier,
        factory = { ctx -> PlayerView(ctx).apply { this.player = player; this.useController = useController } },
    )
}
