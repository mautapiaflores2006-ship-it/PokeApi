package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.PokemonCacheDao
import com.upb.pokeapi.data.local.PokemonDetalleCacheDao
import com.upb.pokeapi.data.remote.PokeApiService
import com.upb.pokeapi.data.remote.RetrofitClient
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.model.PokemonResumen
import com.upb.pokeapi.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PokemonRepository(
    private val cacheDao: PokemonCacheDao,
    private val detalleDao: PokemonDetalleCacheDao,
    private val api: PokeApiService = RetrofitClient.api
) {
    fun observarPokemones(): Flow<List<PokemonResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayPokemonesGuardados(): Boolean = cacheDao.contar() > 0

    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val desplazamiento = cacheDao.contar()
        val nuevos = api.obtenerPokemones(limite, desplazamiento).results.map { it.aResumen() }
        cacheDao.insertarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    suspend fun actualizarCache(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = api.obtenerPokemones(limite, 0).results.map { it.aResumen() }
        cacheDao.reemplazarTodo(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    suspend fun obtenerPokemon(nombre: String): Resultado<PokemonDetalle> {
        val guardado = detalleDao.obtenerPorNombre(nombre)
        if (guardado != null) return Resultado.Exito(guardado.aDetalle())
        return llamarApi {
            val detalle = api.obtenerPokemon(nombre).aDetalle()
            detalleDao.insertar(detalle.aEntidadCache())
            detalle
        }
    }

    private suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(bloque())
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "Error de red")
        }
}
