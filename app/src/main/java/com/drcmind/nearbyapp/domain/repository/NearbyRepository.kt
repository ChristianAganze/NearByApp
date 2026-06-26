package com.drcmind.nearbyapp.domain.repository

import com.drcmind.nearbyapp.domain.model.Place

interface NearbyRepository {
    suspend fun getNearbyPlaces(
        lat: Double,
        lng: Double,
        radius: Int = 5000,
        categories: String? = null
    ): Result<List<Place>>
}