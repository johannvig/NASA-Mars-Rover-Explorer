package com.example.movierecap.data.remote

import com.example.movierecap.data.remote.dto.MovieDto
import com.example.movierecap.data.remote.dto.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface MovieApiService {

    @GET("api/movies")
    suspend fun getAllMovies(): MovieResponse<List<MovieDto>>

    @GET("api/movies/{id}")
    suspend fun getMovieById(@Path("id") movieId: Int): MovieResponse<MovieDto>

}