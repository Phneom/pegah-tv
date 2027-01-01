package com.pegah.tv.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Guarda no aparelho o que o usuário digita na tela Fontes, no estilo Saimo:
 * link de Canais e link de Filmes/Séries (M3U ou .dev), OU uma conta Xtream,
 * mais as chaves gratuitas TMDB/OMDb. Fica só neste aparelho.
 */
private val Context.dataStore by preferencesDataStore(name = "pegah_settings")

class SettingsStore(private val context: Context) {
    private object K {
        val M3U = stringPreferencesKey("m3u_url")
        val CANAIS = stringPreferencesKey("canais_url")
        val VOD = stringPreferencesKey("vod_url")
        val XT_HOST = stringPreferencesKey("xt_host")
        val XT_USER = stringPreferencesKey("xt_user")
        val XT_PASS = stringPreferencesKey("xt_pass")
        val TMDB = stringPreferencesKey("tmdb_key")
        val OMDB = stringPreferencesKey("omdb_key")
    }

    val m3uUrl: Flow<String> = context.dataStore.data.map { it[K.M3U] ?: "" }
    val canaisUrl: Flow<String> = context.dataStore.data.map { it[K.CANAIS] ?: "" }
    val vodUrl: Flow<String> = context.dataStore.data.map { it[K.VOD] ?: "" }
    val xtHost: Flow<String> = context.dataStore.data.map { it[K.XT_HOST] ?: "" }
    val xtUser: Flow<String> = context.dataStore.data.map { it[K.XT_USER] ?: "" }
    val xtPass: Flow<String> = context.dataStore.data.map { it[K.XT_PASS] ?: "" }
    val tmdbKey: Flow<String> = context.dataStore.data.map { it[K.TMDB] ?: "" }
    val omdbKey: Flow<String> = context.dataStore.data.map { it[K.OMDB] ?: "" }

    suspend fun save(
        m3u: String, canais: String, vod: String, xtHost: String, xtUser: String, xtPass: String,
        tmdb: String, omdb: String,
    ) = context.dataStore.edit {
        it[K.M3U] = m3u; it[K.CANAIS] = canais; it[K.VOD] = vod
        it[K.XT_HOST] = xtHost; it[K.XT_USER] = xtUser; it[K.XT_PASS] = xtPass
        it[K.TMDB] = tmdb; it[K.OMDB] = omdb
    }
}
