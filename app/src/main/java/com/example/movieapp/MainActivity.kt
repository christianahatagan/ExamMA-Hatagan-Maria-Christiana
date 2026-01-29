package com.example.movieapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.movieapp.domain.Movie
import com.example.movieapp.ui.MovieViewModel
import kotlinx.coroutines.launch

// 1. Definim rutele de navigare clar 🗺️
sealed class Screen {
    object List : Screen()
    object Add : Screen()
    data class Edit(val movie: Movie) : Screen()
}

class MainActivity : ComponentActivity() {
    private val viewModel: MovieViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.loadMovies()

        setContent {
            MaterialTheme {
                // Gestionăm ecranul curent printr-o stare globală în Activity
                var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }
                val movieList by viewModel.movies.observeAsState(initial = emptyList())
                val scope = rememberCoroutineScope()

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (val screen = currentScreen) {
                        is Screen.List -> {
                            MovieListScreen(
                                movies = movieList,
                                onDelete = { id ->
                                    viewModel.deleteMovie(id)
                                },
                                onNavigateToAdd = { currentScreen = Screen.Add },
                                onNavigateToEdit = { movie -> currentScreen = Screen.Edit(movie) }
                            )
                        }
                        is Screen.Add -> {
                            MovieFormScreen(
                                title = "Adaugă Film Nou 🎬",
                                onSave = { name, cat, desc ->
                                    scope.launch {
                                        try {
                                            viewModel.addMovie(Movie(null, name, cat, "", "", desc))
                                            currentScreen = Screen.List
                                        } catch (e: Exception) {
                                            Log.e("MovieApp", "Eroare la adaugare: ${e.message}")
                                        }
                                    }
                                },
                                onBack = { currentScreen = Screen.List }
                            )
                        }
                        is Screen.Edit -> {
                            MovieFormScreen(
                                title = "Editează Filmul ✏️",
                                initialMovie = screen.movie,
                                onSave = { name, cat, desc ->
                                    scope.launch {
                                        try {
                                            val updated = screen.movie.copy(name = name, category = cat, desc = desc)
                                            viewModel.updateMovie(screen.movie.id!!, updated)
                                            currentScreen = Screen.List
                                        } catch (e: Exception) {
                                            Log.e("MovieApp", "Eroare la update: ${e.message}")
                                        }
                                    }
                                },
                                onBack = { currentScreen = Screen.List }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    movies: List<Movie>,
    onDelete: (Int) -> Unit,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Movie) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Manager Filme 🍿") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        if (movies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Niciun film găsit în server ☁️")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(movies) { movie ->
                    MovieItem(
                        movie = movie,
                        onDelete = onDelete,
                        onEdit = { onNavigateToEdit(movie) }
                    )
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie, onDelete: (Int) -> Unit, onEdit: () -> Unit) {
    Card(modifier = Modifier.padding(8.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = movie.name, style = MaterialTheme.typography.headlineSmall)
            Text(text = "Categorie: ${movie.category}", style = MaterialTheme.typography.bodyMedium)
            Text(text = movie.desc, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(
                    onClick = { movie.id?.let { onDelete(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onEdit) { Text("Update") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieFormScreen(
    title: String,
    initialMovie: Movie? = null,
    onSave: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(initialMovie?.name ?: "") }
    var category by remember { mutableStateOf(initialMovie?.category ?: "") }
    var description by remember { mutableStateOf(initialMovie?.desc ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nume Film") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Categorie") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descriere") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSave(name, category, description) },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && category.isNotBlank()
            ) {
                Text("Salvează în Server ☁️")
            }
        }
    }
}