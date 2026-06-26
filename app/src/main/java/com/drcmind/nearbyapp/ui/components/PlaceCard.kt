package com.drcmind.nearbyapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drcmind.nearbyapp.domain.model.Place
import kotlin.math.roundToInt

import androidx.compose.ui.res.stringResource
import com.drcmind.nearbyapp.R

@Composable
fun PlaceCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryLabel = when(place.category) {
        "restaurant" -> stringResource(R.string.category_restaurant)
        "museum" -> stringResource(R.string.category_museum)
        "cafe" -> stringResource(R.string.category_cafe)
        "bar" -> stringResource(R.string.category_bar)
        "park" -> stringResource(R.string.category_park)
        else -> place.category.replaceFirstChar { it.uppercase() }
    }

    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = if (place.name == "Unnamed Place") stringResource(R.string.unnamed_place) else place.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SuggestionChip(
                    onClick = { },
                    label = { Text(categoryLabel) }
                )
                
                place.distance?.let { dist ->
                    val distanceText = if (dist < 1.0) {
                        "${(dist * 1000).roundToInt()} m"
                    } else {
                        "%.1f km".format(java.util.Locale.FRANCE, dist)
                    }
                    Text(
                        text = distanceText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            place.address?.let { addr ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = addr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
