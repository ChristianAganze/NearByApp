package com.drcmind.nearbyapp.domain.model

data class Place(
    val id: String,
    val name: String,
    val category: String,
    val iconUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val address: String?,
    val distance: Double? = null
)