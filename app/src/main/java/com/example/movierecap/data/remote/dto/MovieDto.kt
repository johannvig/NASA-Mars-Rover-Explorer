package com.example.movierecap.data.remote.dto

import com.example.movierecap.data.model.Movie
import com.google.gson.annotations.SerializedName

data class MovieDto(
    @SerializedName("id") val id : Int,
    @SerializedName("title") val title: String,
    @SerializedName("director") val director: String,
    @SerializedName("imdbRating") val rating: Float,
    @SerializedName("poster") val poster: String
)

data class MovieResponse<T>(
    @SerializedName("data") val data: T
)

fun MovieDto.toMovie() : Movie {
    return Movie(
        id = id,
        title = title,
        author = director,
        rate = rating / 2,
        posterUrl = poster
    )
}
