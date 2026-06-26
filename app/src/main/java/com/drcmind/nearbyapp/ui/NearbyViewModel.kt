package com.drcmind.nearbyapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drcmind.nearbyapp.domain.location.LocationTracker
import com.drcmind.nearbyapp.domain.repository.NearbyRepository
import com.drcmind.nearbyapp.domain.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NearbyViewModel(
    private val repository: NearbyRepository,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow<NearbyUiState>(NearbyUiState.Loading)
    val uiState: StateFlow<NearbyUiState> = _uiState.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    init {
        loadNearbyPlaces()
    }

    fun onCategorySelected(category: String?) {
        _selectedCategory.value = category
        loadNearbyPlaces()
    }

    fun loadNearbyPlaces() {
        viewModelScope.launch {
            _uiState.value = NearbyUiState.Loading
            
            val location = locationTracker.getCurrentLocation()
            if (location != null) {
                val result = repository.getNearbyPlaces(
                    lat = location.latitude,
                    lng = location.longitude,
                    categories = _selectedCategory.value
                )
                
                result.onSuccess { places ->
                    if (places.isEmpty()) {
                        _uiState.value = NearbyUiState.Empty
                    } else {
                        // Calculate distances and sort
                        val placesWithDistance = places.map { place ->
                            val distance = LocationUtils.calculateDistance(
                                location.latitude, location.longitude,
                                place.latitude, place.longitude
                            )
                            place.copy(distance = distance)
                        }.filter { (it.distance ?: 0.0) <= 5.0 } // 5km limit as per specs
                         .sortedBy { it.distance }

                        _uiState.value = NearbyUiState.Success(
                            places = placesWithDistance,
                            userLocation = location.latitude to location.longitude
                        )
                    }
                }.onFailure { error ->
                    android.util.Log.e("NearbyViewModel", "Error fetching places", error)
                    _uiState.value = NearbyUiState.Error(error.message ?: "Unknown error occurred")
                }
            } else {
                _uiState.value = NearbyUiState.Error("Could not retrieve location. Please check permissions.")
            }
        }
    }
}