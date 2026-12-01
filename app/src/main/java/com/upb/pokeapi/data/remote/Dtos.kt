package com.upb.pokeapi.data.remote

import com.google.gson.annotations.SerializedName

data class ListaRespuestaDto(
    val results: List<ItemListaDto>
)

data class ItemListaDto(
    val name: String,
    val url: String
)

data class DetalleDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TipoSlotDto>,
    val stats: List<EstadisticaDto>
)

data class TipoSlotDto(
    val type: NombreDto
)

data class EstadisticaDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NombreDto
)

data class NombreDto(
    val name: String
)
