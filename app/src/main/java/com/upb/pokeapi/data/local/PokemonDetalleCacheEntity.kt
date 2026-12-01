package com.upb.pokeapi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_detalle_cache")
data class PokemonDetalleCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val altura: Int,
    val peso: Int,
    val tipos: String,
    val estadisticas: String
)
