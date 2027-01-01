package com.pegah.tv.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pegah.tv.data.model.MediaItem
import com.pegah.tv.data.model.MediaKind
import com.pegah.tv.data.model.Source
import com.pegah.tv.data.playlist.M3uParser
import com.pegah.tv.data.playlist.XtLive
import com.pegah.tv.data.playlist.XtVod
import com.pegah.tv.data.playlist.Xtream
import com.pegah.tv.data.store.SettingsStore
import com.pegah.tv.player.STREAM_UA
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Estado do app. Fontes no estilo Saimo: link de Canais + link de Filmes/Séries (M3U ou .dev),
 * OU conta Xtream. Baixa, lê e separa por tipo para as telas (TV, Filmes, Séries, Animes).
 */
class PegahViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        // manda User-Agent como o Saimo faz — muitos provedores fecham a conexão sem isso
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", STREAM_UA).build())
        }
        .build()
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // campos editáveis na tela Fontes
    var m3uUrl by mutableStateOf("")
    var canaisUrl by mutableStateOf("")
    var vodUrl by mutableStateOf("")
    var xtHost by mutableStateOf("")
    var xtUser by mutableStateOf("")
    var xtPass by mutableStateOf("")
    var tmdbKey by mutableStateOf("")
    var omdbKey by mutableStateOf("")

    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var items by mutableStateOf<List<MediaItem>>(emptyList()); private set

    val liveChannels: List<MediaItem> get() = items.filter { it.kind == MediaKind.LIVE }
    val movies: List<MediaItem> get() = items.filter { it.kind == MediaKind.MOVIE }
    val series: List<MediaItem> get() = items.filter { it.kind == MediaKind.SERIES }
    val animes: List<MediaItem> get() = series.filter {
        (it.group ?: "").contains("anime", true) || it.title.contains("anime", true)
    }

    init {
        viewModelScope.launch {
            m3uUrl = store.m3uUrl.first()
            canaisUrl = store.canaisUrl.first(); vodUrl = store.vodUrl.first()
            xtHost = store.xtHost.first(); xtUser = store.xtUser.first(); xtPass = store.xtPass.first()
            tmdbKey = store.tmdbKey.first(); omdbKey = store.omdbKey.first()
            if (hasSource()) load()
        }
    }

    private fun hasSource() = xtHost.isNotBlank() || m3uUrl.isNotBlank() || canaisUrl.isNotBlank() || vodUrl.isNotBlank()

    fun saveAndLoad() {
        viewModelScope.launch {
            store.save(m3uUrl.trim(), canaisUrl.trim(), vodUrl.trim(), xtHost.trim(), xtUser.trim(), xtPass.trim(), tmdbKey.trim(), omdbKey.trim())
            load()
        }
    }

    private suspend fun httpGet(url: String): String = withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
    }

    private suspend fun load() {
        loading = true; error = null
        val out = mutableListOf<MediaItem>()
        val problems = mutableListOf<String>()
        try {
            if (xtHost.isNotBlank() && xtUser.isNotBlank() && xtPass.isNotBlank()) {
                val s = Source.Xtream("xt", "Xtream", xtHost.trim().trimEnd('/'), xtUser.trim(), xtPass.trim())
                runCatching {
                    val live = json.decodeFromString<List<XtLive>>(httpGet(Xtream.liveStreamsUrl(s)))
                    out += live.map { Xtream.toLive(s, it) }
                }.onFailure { problems += "canais Xtream: ${it.message}" }
                runCatching {
                    val vod = json.decodeFromString<List<XtVod>>(httpGet(Xtream.vodStreamsUrl(s)))
                    out += vod.map { Xtream.toMovie(s, it) }
                }.onFailure { problems += "filmes Xtream: ${it.message}" }
            } else {
                if (m3uUrl.isNotBlank()) runCatching {
                    out += M3uParser.parse("m3u", httpGet(m3uUrl.trim())).map {
                        if (it.kind == MediaKind.UNKNOWN) it.copy(kind = MediaKind.LIVE) else it
                    }
                }.onFailure { problems += "M3U: ${it.message}" }
                if (canaisUrl.isNotBlank()) runCatching {
                    out += M3uParser.parse("canais", httpGet(canaisUrl.trim())).map { it.copy(kind = MediaKind.LIVE) }
                }.onFailure { problems += "canais: ${it.message}" }
                if (vodUrl.isNotBlank()) runCatching {
                    out += M3uParser.parse("vod", httpGet(vodUrl.trim())).map {
                        if (it.kind == MediaKind.UNKNOWN) it.copy(kind = MediaKind.MOVIE) else it
                    }
                }.onFailure { problems += "filmes/séries: ${it.message}" }
            }
            items = out
            error = when {
                out.isEmpty() && problems.isEmpty() -> "Nada carregado. Confira os links em Fontes."
                out.isEmpty() -> "Não consegui carregar: ${problems.joinToString("; ")}"
                problems.isNotEmpty() -> "Parte carregou. Avisos: ${problems.joinToString("; ")}"
                else -> null
            }
        } catch (e: Exception) {
            error = "Falha ao carregar: ${e.message}"; items = emptyList()
        } finally {
            loading = false
        }
    }
}
