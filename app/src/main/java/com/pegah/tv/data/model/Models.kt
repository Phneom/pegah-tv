package com.pegah.tv.data.model

/** Tipo de conteúdo, usado para separar as telas (Esportes/Canais/Filmes/Séries/Animes). */
enum class MediaKind { LIVE, MOVIE, SERIES, UNKNOWN }

/** Uma fonte cadastrada pelo usuário (lista M3U, conta Xtream ou addon Stremio). */
sealed interface Source {
    val id: String
    val name: String

    data class M3u(
        override val id: String,
        override val name: String,
        val url: String,
        val epgUrl: String? = null,   // XMLTV opcional (guia de programação)
    ) : Source

    data class Xtream(
        override val id: String,
        override val name: String,
        val host: String,             // http://servidor:porta
        val username: String,
        val password: String,
    ) : Source

    data class StremioAddon(
        override val id: String,
        override val name: String,
        val manifestUrl: String,      // .../manifest.json
    ) : Source
}

/** Um item de vídeo genérico vindo de qualquer fonte. */
data class MediaItem(
    val sourceId: String,
    val streamId: String,            // id na fonte
    val title: String,
    val kind: MediaKind,
    val group: String? = null,       // categoria/grupo da lista (ex.: "Esportes", "Filmes")
    val logo: String? = null,
    val streamUrl: String,           // url tocável (ou construída no Xtream)
    val tvgId: String? = null,       // casa com o EPG
    val year: Int? = null,
    // metadados enriquecidos depois (TMDB/OMDb) — ficam nulos até buscar
    val tmdbId: Int? = null,
    val overview: String? = null,
    val rating: Ratings? = null,
    val backdrop: String? = null,
    val trailerYoutubeKey: String? = null,
)

/** Notas de crítica/público. Rotten pode vir nulo em títulos menores. */
data class Ratings(
    val tmdb: Double? = null,
    val imdb: Double? = null,
    val rottenCritics: Int? = null,   // 0..100
    val rottenAudience: Int? = null,  // 0..100
)

/** Programa do guia (EPG/XMLTV) de um canal. */
data class Program(
    val channelTvgId: String,
    val title: String,
    val start: Long,   // epoch millis
    val stop: Long,
)

/** Temporada/episódio de série (Xtream ou addon). */
data class Episode(
    val seriesId: String,
    val season: Int,
    val number: Int,
    val title: String,
    val streamUrl: String,
    val durationSecs: Int? = null,
    val introStart: Int? = null,   // p/ "pular abertura" quando a fonte informar
    val introEnd: Int? = null,
)
