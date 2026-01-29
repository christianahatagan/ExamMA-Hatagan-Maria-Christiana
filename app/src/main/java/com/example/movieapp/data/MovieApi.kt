package com.example.movieapp.data

import com.example.movieapp.domain.Movie
import retrofit2.http.*

interface MovieApi {
    @GET("movies")
    suspend fun getMovies(): List<Movie>

    @POST("movie")
    suspend fun addMovie(@Body movie: Movie): Movie

    @DELETE("movie/{id}")
    suspend fun deleteMovie(@Path("id") id: Int): retrofit2.Response<Unit>

    @PUT("movie/{id}")
    suspend fun updateMovie(@Path("id") id: Int, @Body movie: Movie): Movie
}