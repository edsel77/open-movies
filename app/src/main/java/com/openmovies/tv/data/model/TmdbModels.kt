package com.openmovies.tv.data.model

import com.google.gson.annotations.SerializedName

data class MediaListResponse(
    val page: Int = 1,
    val results: List<MediaItem> = emptyList(),
    @SerializedName("total_pages") val totalPages: Int = 1
)

data class MediaItem(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("media_type") val mediaType: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0
) {
    val displayTitle: String
        get() = title ?: name ?: "Untitled"

    val displayYear: String
        get() = (releaseDate ?: firstAirDate)?.take(4).orEmpty()

    val isTv: Boolean
        get() = mediaType == "tv" || (title == null && name != null)

    fun posterUrl(size: String = "w342"): String? =
        posterPath?.let { "https://image.tmdb.org/t/p/$size$it" }

    fun backdropUrl(size: String = "w1280"): String? =
        backdropPath?.let { "https://image.tmdb.org/t/p/$size$it" }
}

data class MediaDetail(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    val runtime: Int? = null,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    val genres: List<Genre> = emptyList(),
    val credits: CreditsResponse? = null,
    val videos: VideosResponse? = null,
    val recommendations: MediaListResponse? = null,
    val similar: MediaListResponse? = null
) {
    val displayTitle: String
        get() = title ?: name ?: "Untitled"

    val displayYear: String
        get() = (releaseDate ?: firstAirDate)?.take(4).orEmpty()

    fun backdropUrl(size: String = "w1280"): String? =
        backdropPath?.let { "https://image.tmdb.org/t/p/$size$it" }

    fun posterUrl(size: String = "w500"): String? =
        posterPath?.let { "https://image.tmdb.org/t/p/$size$it" }
}

data class Genre(
    val id: Int,
    val name: String
)

data class GenresResponse(
    val genres: List<Genre> = emptyList()
)

data class CreditsResponse(
    val cast: List<CastMember> = emptyList()
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null
)

data class VideosResponse(
    val results: List<VideoResult> = emptyList()
)

data class VideoResult(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String
)

data class SeasonDetail(
    val id: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    val episodes: List<Episode> = emptyList()
)

data class Episode(
    val id: Int,
    val name: String,
    val overview: String? = null,
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("still_path") val stillPath: String? = null
) {
    fun stillUrl(size: String = "w300"): String? =
        stillPath?.let { "https://image.tmdb.org/t/p/$size$it" }
}
