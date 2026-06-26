package com.drcmind.nearbyapp.data.mapper

import com.drcmind.nearbyapp.data.remote.dto.OverpassElement
import com.drcmind.nearbyapp.data.remote.dto.PlaceDto
import com.drcmind.nearbyapp.domain.model.Place

fun PlaceDto.toPlace(): Place {
    val category = categories.firstOrNull()
    return Place(
        id = id,
        name = name,
        category = category?.name ?: "Unknown",
        iconUrl = category?.icon?.let { "${it.prefix}bg_64${it.suffix}" },
        latitude = geocodes.main.latitude,
        longitude = geocodes.main.longitude,
        address = location.address
    )
}

fun OverpassElement.toPlace(): Place {
    return Place(
        id = id.toString(),
        name = tags?.get("name") ?: "Unnamed Place",
        category = tags?.get("amenity") ?: "POI",
        iconUrl = null,
        latitude = lat,
        longitude = lon,
        address = tags?.get("addr:street")?.let { street ->
            val houseNumber = tags["addr:housenumber"] ?: ""
            "$houseNumber $street".trim()
        }
    )
}