package com.pegah.tv.player

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Trailer — MODELO 2 (combinado): WebView do YouTube carregado SÓ aqui, ao abrir a tela,
 * e destruído ao sair. Fica FORA do player dividido, para não pesar no resto do app.
 *
 * Usa o player IFrame oficial do YouTube (incorporação permitida). Não baixa o vídeo.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TrailerPlayer(youtubeKey: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val html = """
        <!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1">
        <style>html,body{margin:0;background:#000;height:100%}iframe{border:0;width:100%;height:100%}</style>
        </head><body>
        <iframe src="https://www.youtube.com/embed/$youtubeKey?autoplay=1&playsinline=1&rel=0"
                allow="autoplay; encrypted-media; fullscreen" allowfullscreen></iframe>
        </body></html>
    """.trimIndent()

    // Mantém referência para destruir a WebView ao sair (libera memória).
    var webRef: WebView? = null
    DisposableEffect(youtubeKey) {
        onDispose {
            webRef?.apply { loadUrl("about:blank"); destroy() }
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                webRef = this
            }
        },
    )
}
