package com.pegah.tv.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Player nativo (ExoPlayer/Media3). É o ÚNICO player do conteúdo ao vivo e VOD:
 * aguenta HLS (.m3u8), TS e DASH. É o mesmo usado no modo dividido e em tela cheia.
 * O trailer NÃO passa por aqui — ver TrailerPlayer (modelo 2, leve e sob demanda).
 */
@Composable
fun VideoPlayer(
    streamUrl: String,
    modifier: Modifier = Modifier,
    useController: Boolean = true,
    playWhenReady: Boolean = true,
) {
    val context = LocalContext.current
    val player = remember(streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(streamUrl))
            this.playWhenReady = playWhenReady
            prepare()
        }
    }
    DisposableEffect(streamUrl) {
        onDispose { player.release() }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                this.useController = useController
            }
        },
    )
}
