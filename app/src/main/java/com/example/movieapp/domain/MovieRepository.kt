package com.example.movieapp.domain

interface MovieRepository {
    suspend fun getMovies(): List<Movie>
    suspend fun addMovie(movie: Movie): Movie
    suspend fun deleteMovie(id: Int)
    suspend fun updateMovie(id: Int, movie: Movie): Movie
}