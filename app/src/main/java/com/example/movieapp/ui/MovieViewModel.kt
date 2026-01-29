package com.example.movieapp.ui

import androidx.lifecycle.*
import com.example.movieapp.data.MovieRepositoryImpl
import com.example.movieapp.data.RetrofitClient
import com.example.movieapp.domain.Movie
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {

    private val repo = MovieRepositoryImpl(RetrofitClient.api)

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    fun loadMovies() {
        viewModelScope.launch {
            try {
                _movies.value = repo.getMovies()
            } catch (e: Exception) { /* Gestionare erori */ }
        }
    }

    fun deleteMovie(id: Int) {
        viewModelScope.launch {
            repo.deleteMovie(id)
            loadMovies()
        }
    }

    fun updateMovie(id: Int, movie: Movie) {
        viewModelScope.launch {
            repo.updateMovie(id, movie)
            loadMovies()
        }
    }

    fun addMovie(movie: Movie) {
        viewModelScope.launch {
            repo.addMovie(movie)
            loadMovies()
        }
    }
}