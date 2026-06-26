package com.drcmind.nearbyapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoursquareResponse(
    val results: List<PlaceDto>
)

@Serializable
data class PlaceDto(
    @SerialName("fsq_id") val id: String,
    val name: String,
    val categories: List<CategoryDto>,
    val geocodes: GeocodesDto,
    val location: LocationDto
)

@Serializable
data class CategoryDto(
    val id: Int,
    val name: String,
    val icon: IconDto
)

@Serializable
data class IconDto(
    val prefix: String,
    val suffix: String
)

@Serializable
data class GeocodesDto(
    val main: LatLngDto
)

@Serializable
data class LatLngDto(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class LocationDto(
    val address: String? = null,
    val locality: String? = null
)