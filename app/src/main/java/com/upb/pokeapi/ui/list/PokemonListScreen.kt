package com.upb.pokeapi.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonClick: (String) -> Unit,
    onVerFavoritos: () -> Unit,
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorActualizar) {
        if (uiState.errorActualizar != null) {
            snackbarState.showSnackbar("No se pudo actualizar. Se conserva la lista guardada.")
            viewModel.avisoActualizarMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pokédex") },
                actions = {
                    IconButton(onClick = viewModel::actualizar, enabled = !uiState.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                    IconButton(onClick = onVerFavoritos) {
                        BadgedBox(
                            badge = {
                                if (uiState.favoritosIds.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.onPrimary,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text("${uiState.favoritosIds.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Ver favoritos")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (uiState.pokemones.isEmpty()) {
                if (uiState.error != null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No se pudo cargar: ${uiState.error}")
                        Button(onClick = viewModel::cargarMas) { Text("Reintentar") }
                    }
                } else {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            } else {
                PokemonListContent(
                    uiState = uiState,
                    onPokemonClick = onPokemonClick,
                    onFavoritoClick = viewModel::alternarFavorito,
                    onCargarMas = viewModel::cargarMas
                )
            }
        }
    }
}

@Composable
private fun PokemonListContent(
    uiState: PokemonListUiState,
    onPokemonClick: (String) -> Unit,
    onFavoritoClick: (PokemonResumen) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(uiState.pokemones, key = { it.id }) { pokemon ->
            PokemonCard(
                pokemon = pokemon,
                esFavorito = pokemon.id in uiState.favoritosIds,
                onClick = { onPokemonClick(pokemon.nombre) },
                onFavoritoClick = { onFavoritoClick(pokemon) }
            )
        }
        item(key = "pie", span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.cargando -> CircularProgressIndicator()
                    uiState.error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Sin conexión: ${uiState.error}")
                        Button(onClick = onCargarMas) { Text("Reintentar") }
                    }
                    uiState.hayMas -> LaunchedEffect(uiState.pokemones.size) { onCargarMas() }
                }
            }
        }
    }
}
