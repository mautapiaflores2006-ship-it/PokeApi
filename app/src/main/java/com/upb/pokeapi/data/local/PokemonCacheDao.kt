package com.upb.pokeapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PokemonCacheDao {
    @Query("SELECT * FROM pokemon_cache ORDER BY id ASC")
    abstract fun observarTodos(): Flow<List<PokemonCacheEntity>>

    @Query("SELECT COUNT(*) FROM pokemon_cache")
    abstract suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(pokemones: List<PokemonCacheEntity>)

    @Query("DELETE FROM pokemon_cache")
    abstract suspend fun borrarTodo()

    @Transaction
    open suspend fun reemplazarTodo(pokemones: List<PokemonCacheEntity>) {
        borrarTodo()
        insertarTodos(pokemones)
    }
}
