package com.pegah.tv.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Guarda no aparelho o que o usuário digita na tela Fontes:
 * endereços das listas, conta Xtream e as chaves gratuitas (TMDB/OMDb).
 * Fica só neste aparelho — nada vai para servidor nosso (não existe servidor nosso).
 */
private val Context.dataStore by preferencesDataStore(name = "pegah_settings")

class SettingsStore(private val context: Context) {
    companion object {
        val SOURCES_JSON = stringPreferencesKey("sources_json") // lista de fontes serializada
        val TMDB_KEY = stringPreferencesKey("tmdb_key")
        val OMDB_KEY = stringPreferencesKey("omdb_key")
    }

    val tmdbKey: Flow<String> = context.dataStore.data.map { it[TMDB_KEY] ?: "" }
    val omdbKey: Flow<String> = context.dataStore.data.map { it[OMDB_KEY] ?: "" }
    val sourcesJson: Flow<String> = context.dataStore.data.map { it[SOURCES_JSON] ?: "[]" }

    suspend fun setTmdbKey(v: String) = context.dataStore.edit { it[TMDB_KEY] = v }
    suspend fun setOmdbKey(v: String) = context.dataStore.edit { it[OMDB_KEY] = v }
    suspend fun setSourcesJson(v: String) = context.dataStore.edit { it[SOURCES_JSON] = v }
}
