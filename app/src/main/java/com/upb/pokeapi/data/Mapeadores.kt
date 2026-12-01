package com.upb.pokeapi.data

import com.upb.pokeapi.data.local.FavoritoEntity
import com.upb.pokeapi.data.local.PokemonCacheEntity
import com.upb.pokeapi.data.local.PokemonDetalleCacheEntity
import com.upb.pokeapi.data.remote.DetalleDto
import com.upb.pokeapi.data.remote.ItemListaDto
import com.upb.pokeapi.model.Estadistica
import com.upb.pokeapi.model.Favorito
import com.upb.pokeapi.model.PokemonDetalle
import com.upb.pokeapi.model.PokemonResumen

private fun urlImagen(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

fun ItemListaDto.aResumen(): PokemonResumen {
    val id = url.trimEnd('/').substringAfterLast('/').toInt()
    return PokemonResumen(id = id, nombre = name, imagenUrl = urlImagen(id))
}

fun DetalleDto.aDetalle(): PokemonDetalle =
    PokemonDetalle(
        id = id,
        nombre = name,
        imagenUrl = urlImagen(id),
        altura = height,
        peso = weight,
        tipos = types.map { it.type.name },
        estadisticas = stats.map { Estadistica(nombre = it.stat.name, valor = it.baseStat) }
    )

fun FavoritoEntity.aResumen(): PokemonResumen =
    PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun FavoritoEntity.aFavorito(): Favorito =
    Favorito(pokemon = aResumen(), nota = nota)

fun PokemonResumen.aEntidad(): FavoritoEntity =
    FavoritoEntity(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonCacheEntity.aResumen(): PokemonResumen =
    PokemonResumen(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonResumen.aEntidadCache(): PokemonCacheEntity =
    PokemonCacheEntity(id = id, nombre = nombre, imagenUrl = imagenUrl)

fun PokemonDetalle.aEntidadCache(): PokemonDetalleCacheEntity =
    PokemonDetalleCacheEntity(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        altura = altura,
        peso = peso,
        tipos = tipos.joinToString(","),
        estadisticas = estadisticas.joinToString(",") { "${it.nombre}:${it.valor}" }
    )

fun PokemonDetalleCacheEntity.aDetalle(): PokemonDetalle =
    PokemonDetalle(
        id = id,
        nombre = nombre,
        imagenUrl = imagenUrl,
        altura = altura,
        peso = peso,
        tipos = if (tipos.isEmpty()) emptyList() else tipos.split(","),
        estadisticas = if (estadisticas.isEmpty()) emptyList() else estadisticas.split(",").map {
            val partes = it.split(":")
            Estadistica(nombre = partes[0], valor = partes[1].toInt())
        }
    )
