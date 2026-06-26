package com.drcmind.nearbyapp.data.repository

import com.drcmind.nearbyapp.data.mapper.toPlace
import com.drcmind.nearbyapp.data.remote.NearbyApiService
import com.drcmind.nearbyapp.domain.model.Place
import com.drcmind.nearbyapp.domain.repository.NearbyRepository

class NearbyRepositoryImpl(
    private val apiService: NearbyApiService
) : NearbyRepository {

    override suspend fun getNearbyPlaces(
        lat: Double,
        lng: Double,
        radius: Int,
        categories: String?
    ): Result<List<Place>> {
        return try {
            val amenityFilter = categories ?: "restaurant|museum|cafe|bar|park"
            val overpassQuery = "[out:json][timeout:25];node(around:$radius,$lat,$lng)[\"amenity\"~\"$amenityFilter\"];out body;"
            
            val response = apiService.getNearbyPlaces(overpassQuery)
            
            val places = response.elements.map { it.toPlace() }
            Result.success(places)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}