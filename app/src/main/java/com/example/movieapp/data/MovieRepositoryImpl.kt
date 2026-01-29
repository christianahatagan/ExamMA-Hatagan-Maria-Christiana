package com.example.movieapp.data

import com.example.movieapp.domain.Movie
import com.example.movieapp.domain.MovieRepository

class MovieRepositoryImpl(private val api: MovieApi) : MovieRepository {
    override suspend fun getMovies(): List<Movie> = api.getMovies()
    override suspend fun addMovie(movie: Movie): Movie = api.addMovie(movie)

    override suspend fun deleteMovie(id: Int) {
        api.deleteMovie(id)
    }

    override suspend fun updateMovie(id: Int, movie: Movie): Movie {
        return api.updateMovie(id, movie)
    }
}