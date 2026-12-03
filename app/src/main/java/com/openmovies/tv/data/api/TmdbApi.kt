package com.openmovies.tv.data.api

import com.openmovies.tv.data.model.GenresResponse
import com.openmovies.tv.data.model.MediaDetail
import com.openmovies.tv.data.model.MediaListResponse
import com.openmovies.tv.data.model.SeasonDetail
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("trending/{mediaType}/{timeWindow}")
    suspend fun getTrending(
        @Path("mediaType") mediaType: String = "all",
        @Path("timeWindow") timeWindow: String = "week"
    ): MediaListResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("page") page: Int = 1): MediaListResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(@Query("page") page: Int = 1): MediaListResponse

    @GET("tv/popular")
    suspend fun getPopularTv(@Query("page") page: Int = 1): MediaListResponse

    @GET("tv/top_rated")
    suspend fun getTopRatedTv(@Query("page") page: Int = 1): MediaListResponse

    @GET("search/multi")
    suspend fun searchMulti(@Query("query") query: String): MediaListResponse

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String = "credits,videos,recommendations,similar"
    ): MediaDetail

    @GET("tv/{id}")
    suspend fun getTvDetails(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String = "credits,videos,recommendations,similar"
    ): MediaDetail

    @GET("tv/{id}/season/{seasonNumber}")
    suspend fun getTvSeason(
        @Path("id") id: Int,
        @Path("seasonNumber") seasonNumber: Int
    ): SeasonDetail

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): GenresResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(): GenresResponse

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int = 1
    ): MediaListResponse

    @GET("discover/movie")
    suspend fun discoverMoviesByProvider(
        @Query("with_watch_providers") withWatchProviders: String,
        @Query("watch_region") watchRegion: String = "US",
        @Query("page") page: Int = 1
    ): MediaListResponse

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("with_genres") withGenres: String? = null,
        @Query("with_original_language") withOriginalLanguage: String? = null,
        @Query("with_watch_providers") withWatchProviders: String? = null,
        @Query("watch_region") watchRegion: String? = null,
        @Query("page") page: Int = 1
    ): MediaListResponse
}
