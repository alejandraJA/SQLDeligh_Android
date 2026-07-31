package com.example.sqldelighandroid.ui.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sqldelighandroid.domain.Movie
import com.example.sqldelighandroid.domain.UiState
import com.example.sqldelighandroid.ui.theme.SQLDelighAndroidTheme

@Composable
fun MoviesRoute(
    viewModel: MoviesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MoviesScreen(
        state = state,
        onRefresh = viewModel::refresh,
        onCheckedChange = viewModel::updateMovieChecked
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(
    state: UiState<List<Movie>>,
    onRefresh: () -> Unit,
    onCheckedChange: (Movie, Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movies") },
                actions = {
                    Button(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val movies = when (state) {
                is UiState.Error -> state.data.orEmpty()
                is UiState.Loading -> state.data.orEmpty()
                is UiState.Success -> state.data
            }

            if (movies.isEmpty()) {
                EmptyState(
                    state = state,
                    onRefresh = onRefresh,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                MovieList(
                    movies = movies,
                    isRefreshing = state is UiState.Loading,
                    errorMessage = (state as? UiState.Error)?.message,
                    onCheckedChange = onCheckedChange
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    state: UiState<List<Movie>>,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state is UiState.Loading) {
            CircularProgressIndicator()
            Text("Cargando peliculas")
        } else {
            Text(
                text = (state as? UiState.Error)?.message ?: "No hay peliculas guardadas",
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onRefresh) {
                Text("Intentar otra vez")
            }
        }
    }
}

@Composable
private fun MovieList(
    movies: List<Movie>,
    isRefreshing: Boolean,
    errorMessage: String?,
    onCheckedChange: (Movie, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isRefreshing || errorMessage != null) {
            item {
                StatusCard(isRefreshing = isRefreshing, errorMessage = errorMessage)
            }
        }

        items(items = movies, key = { it.id }) { movie ->
            MovieRow(movie = movie, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun StatusCard(
    isRefreshing: Boolean,
    errorMessage: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isRefreshing) {
                CircularProgressIndicator()
            }
            Text(errorMessage ?: "Actualizando cache local")
        }
    }
}

@Composable
private fun MovieRow(
    movie: Movie,
    onCheckedChange: (Movie, Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = {
                Text(
                    text = movie.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Column {
                    Text(
                        text = movie.overview.ifBlank { "Sin descripcion" },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${movie.releaseDate.ifBlank { "Sin fecha" }} - ${movie.voteAverage}/10",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },
            trailingContent = {
                Checkbox(
                    checked = movie.checked,
                    onCheckedChange = { checked -> onCheckedChange(movie, checked) }
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoviesScreenPreview() {
    SQLDelighAndroidTheme {
        MoviesScreen(
            state = UiState.Success(
                listOf(
                    Movie(
                        id = 1,
                        title = "Example Movie",
                        overview = "A simple movie loaded from a local SQLDelight cache.",
                        posterPath = null,
                        releaseDate = "2026-07-31",
                        voteAverage = 7.8,
                        checked = false
                    )
                )
            ),
            onRefresh = {},
            onCheckedChange = { _, _ -> }
        )
    }
}
