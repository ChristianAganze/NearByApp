package com.drcmind.nearbyapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.drcmind.nearbyapp.R
import com.drcmind.nearbyapp.ui.components.CategoryFilterBar
import com.drcmind.nearbyapp.ui.components.NearbyContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyScreen(
    viewModel: NearbyViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    
    val categoryMap = mapOf(
        "restaurant" to stringResource(R.string.category_restaurant),
        "museum" to stringResource(R.string.category_museum),
        "cafe" to stringResource(R.string.category_cafe),
        "bar" to stringResource(R.string.category_bar),
        "park" to stringResource(R.string.category_park)
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { viewModel.loadNearbyPlaces() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CategoryFilterBar(
                categories = categoryMap,
                selectedCategory = selectedCategory,
                onCategorySelected = { viewModel.onCategorySelected(it) },
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = uiState) {
                    is NearbyUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is NearbyUiState.Success -> {
                        NearbyContent(
                            places = state.places,
                            userLocation = state.userLocation
                        )
                    }
                    is NearbyUiState.Empty -> {
                        Text(
                            text = stringResource(R.string.no_places_found),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is NearbyUiState.Error -> {
                        Text(
                            text = if (state.message.contains("location", ignoreCase = true)) 
                                stringResource(R.string.error_location) 
                            else state.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}


