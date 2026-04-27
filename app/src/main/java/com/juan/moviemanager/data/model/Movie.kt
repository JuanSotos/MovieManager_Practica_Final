package com.juan.moviemanager.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class MovieResponse(
    val results: List<Movie>
)

data class Movie(
    var title: String,
    var overview: String,
    @SerializedName("poster_path") var posterPath: String?,
    @SerializedName("backdrop_path") var backdropPath: String?,
    @SerializedName("vote_average") var voteAverage: Double,
    @SerializedName("release_date") var releaseDate: String?,
    @SerializedName("original_language") var originalLanguage: String?,
    var id: Int
) : Serializable {
    fun getPosterUrl(): String = "https://image.tmdb.org/t/p/w500$posterPath"
    fun getBackdropUrl(): String = "https://image.tmdb.org/t/p/w780$backdropPath"
}
