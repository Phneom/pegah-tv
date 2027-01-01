package com.pegah.tv.data.meta

import com.pegah.tv.data.model.Ratings
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Enriquecimento de metadados:
 *  - TMDB: sinopse, capa, nota do público e CHAVE do trailer no YouTube (trailer = modelo 2).
 *  - OMDb: notas do IMDb e do Rotten Tomatoes (quando o título tiver).
 * As chaves são GRATUITAS e ficam guardadas no app (tela Fontes), nunca no código.
 */
interface TmdbApi {
    // https://api.themoviedb.org/3/search/multi?query=...&language=pt-BR&api_key=KEY
    suspend fun searchMulti(query: String, apiKey: String, language: String = "pt-BR"): TmdbSearch
    // https://api.themoviedb.org/3/{movie|tv}/{id}/videos  -> pega o trailer do YouTube
    suspend fun videos(type: String, id: Int, apiKey: String): TmdbVideos
}

interface OmdbApi {
    // https://www.omdbapi.com/?t=TITULO&y=ANO&apikey=KEY
    suspend fun byTitle(title: String, year: Int?, apiKey: String): OmdbResult
}

@Serializable data class TmdbSearch(val results: List<TmdbItem> = emptyList())
@Serializable data class TmdbItem(
    val id: Int,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
)
@Serializable data class TmdbVideos(val results: List<TmdbVideo> = emptyList())
@Serializable data class TmdbVideo(
    val key: String, val site: String, val type: String, val official: Boolean = false,
)
@Serializable data class OmdbResult(
    @SerialName("imdbRating") val imdbRating: String? = null,
    @SerialName("Ratings") val ratings: List<OmdbRating> = emptyList(),
)
@Serializable data class OmdbRating(
    @SerialName("Source") val source: String,
    @SerialName("Value") val value: String,
)

object Meta {
    fun firstYoutubeTrailer(v: TmdbVideos): String? =
        v.results.firstOrNull { it.site == "YouTube" && it.type == "Trailer" && it.official }?.key
            ?: v.results.firstOrNull { it.site == "YouTube" && it.type == "Trailer" }?.key

    fun ratings(tmdb: Double?, omdb: OmdbResult?): Ratings {
        val imdb = omdb?.imdbRating?.toDoubleOrNull()
        val rotten = omdb?.ratings
            ?.firstOrNull { it.source.contains("Rotten", true) }
            ?.value?.removeSuffix("%")?.trim()?.toIntOrNull()
        return Ratings(tmdb = tmdb, imdb = imdb, rottenCritics = rotten)
    }

    fun posterUrl(path: String?, size: String = "w342") =
        path?.let { "https://image.tmdb.org/t/p/$size$it" }
}
