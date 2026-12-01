package com.upb.pokeapi.model

data class PokemonResumen(
    val id: Int,
    val nombre: String,
    val imagenUrl: String
)

data class Favorito(
    val pokemon: PokemonResumen,
    val nota: String?
)

data class Estadistica(
    val nombre: String,
    val valor: Int
)

data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val altura: Int,
    val peso: Int,
    val tipos: List<String>,
    val estadisticas: List<Estadistica>
) {
    fun aResumen(): PokemonResumen = PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)
}
