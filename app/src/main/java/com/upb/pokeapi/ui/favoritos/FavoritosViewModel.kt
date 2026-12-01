package com.upb.pokeapi.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.pokeapi.data.FavoritosRepository
import com.upb.pokeapi.data.local.PokemonDatabase
import com.upb.pokeapi.model.Favorito
import com.upb.pokeapi.model.PokemonResumen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<Favorito> = emptyList(),
    val cargando: Boolean = true,
    val porNombre: Boolean = false
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val favoritosRepositorio =
        FavoritosRepository(PokemonDatabase.obtener(application).favoritoDao())

    private val porNombre = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FavoritosUiState> = porNombre
        .flatMapLatest { ordenar ->
            favoritosRepositorio.observarFavoritos(ordenar).map { lista ->
                FavoritosUiState(favoritos = lista, cargando = false, porNombre = ordenar)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun alternarOrden() {
        porNombre.update { !it }
    }

    fun quitar(pokemon: PokemonResumen) {
        viewModelScope.launch { favoritosRepositorio.quitar(pokemon.id) }
    }
}
