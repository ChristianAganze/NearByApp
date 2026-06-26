package com.drcmind.nearbyapp.ui

import com.drcmind.nearbyapp.domain.model.Place

sealed interface NearbyUiState {
    data object Loading : NearbyUiState
    data class Success(
        val places: List<Place>,
        val userLocation: Pair<Double, Double>? = null
    ) : NearbyUiState
    data class Error(val message: String) : NearbyUiState
    data object Empty : NearbyUiState
}