package com.pegah.tv.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pegah.tv.data.model.MediaItem
import com.pegah.tv.data.model.MediaKind
import com.pegah.tv.data.playlist.M3uParser
import com.pegah.tv.data.store.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Estado do app: guarda a lista/chaves no aparelho (DataStore), baixa e lê a lista M3U
 * e separa os itens por tipo (TV ao vivo, filmes, séries) para as telas.
 */
class PegahViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    var m3uUrl by mutableStateOf("")
    var tmdbKey by mutableStateOf("")
    var omdbKey by mutableStateOf("")

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var items by mutableStateOf<List<MediaItem>>(emptyList())
        private set

    val liveChannels: List<MediaItem> get() = items.filter { it.kind == MediaKind.LIVE }
    val movies: List<MediaItem> get() = items.filter { it.kind == MediaKind.MOVIE }
    val series: List<MediaItem> get() = items.filter { it.kind == MediaKind.SERIES }

    init {
        viewModelScope.launch {
            m3uUrl = store.sourcesJson.first().let { if (it == "[]") "" else it }
            tmdbKey = store.tmdbKey.first()
            omdbKey = store.omdbKey.first()
            if (m3uUrl.isNotBlank()) load()
        }
    }

    fun saveAndLoad() {
        viewModelScope.launch {
            store.setSourcesJson(m3uUrl)
            store.setTmdbKey(tmdbKey)
            store.setOmdbKey(omdbKey)
            load()
        }
    }

    private suspend fun load() {
        val url = m3uUrl.trim()
        if (url.isBlank()) return
        loading = true; error = null
        try {
            val body = withContext(Dispatchers.IO) {
                http.newCall(Request.Builder().url(url).build()).execute().use { resp ->
                    if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code}")
                    resp.body?.string().orEmpty()
                }
            }
            val parsed = withContext(Dispatchers.Default) { M3uParser.parse("m3u", body) }
            items = parsed
            if (parsed.isEmpty()) error = "A lista foi baixada mas não tem itens legíveis (formato M3U?)."
        } catch (e: Exception) {
            error = "Não consegui carregar a lista: ${e.message}"
            items = emptyList()
        } finally {
            loading = false
        }
    }
}
