package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.FavoritoDao
import com.upb.pokeapi.model.Favorito
import com.upb.pokeapi.model.PokemonResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosRepository(private val dao: FavoritoDao) {
    fun observarFavoritos(porNombre: Boolean): Flow<List<Favorito>> {
        val flujo = if (porNombre) dao.observarFavoritosPorNombre() else dao.observarFavoritos()
        return flujo.map { entidades -> entidades.map { it.aFavorito() } }
    }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun obtenerFavorito(id: Int): Favorito? = dao.obtenerPorId(id)?.aFavorito()

    suspend fun agregar(pokemon: PokemonResumen) = dao.insertar(pokemon.aEntidad())

    suspend fun guardarNota(id: Int, nota: String?) = dao.actualizarNota(id, nota)

    suspend fun quitar(id: Int) = dao.eliminarPorId(id)
}
