package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SavedCityEntity
import com.example.model.GeocodingCity
import com.example.model.WeatherFormatters
import com.example.ui.WeatherUiState
import com.example.ui.components.VolumetricWeatherArtwork
import com.example.ui.components.frostedGlassSurface
import com.example.ui.components.liquidClickable
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily

@Composable
fun CitiesScreen(
    uiState: WeatherUiState,
    onSearchQueryChange: (String) -> Unit,
    onAddCity: (GeocodingCity) -> Unit,
    onSelectCity: (SavedCityEntity) -> Unit,
    onSetWidgetPrimary: (SavedCityEntity) -> Unit,
    onDeleteCity: (SavedCityEntity) -> Unit,
    onRequestGpsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val activeCondition = uiState.snapshot?.conditionType

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.cities_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = tokens.primaryText
                    )
                    Text(
                        text = "Manage saved locations & pick which city drives your Home Screen Widget",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                }
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.cities_search_hint),
                            color = tokens.secondaryText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = tokens.accentHighlight
                        )
                    },
                    trailingIcon = {
                        if (uiState.isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = tokens.accentHighlight,
                                strokeWidth = 2.dp
                            )
                        } else if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = tokens.primaryText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = tokens.pillBackground,
                        unfocusedContainerColor = tokens.pillBackground,
                        focusedBorderColor = tokens.accentHighlight,
                        unfocusedBorderColor = tokens.pillBorder,
                        focusedTextColor = tokens.primaryText,
                        unfocusedTextColor = tokens.primaryText,
                        cursorColor = tokens.accentHighlight
                    )
                )
            }

            if (uiState.searchQuery.trim().length >= 2) {
                if (uiState.searchResults.isNotEmpty()) {
                    item(key = "search_results_card") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frostedGlassSurface(
                                    cornerRadius = 20.dp,
                                    opacity = uiState.preferences.glassOpacity,
                                    tint = uiState.preferences.glassTint,
                                    condition = activeCondition,
                                    dynamicWeatherAppearance = uiState.preferences.dynamicWeatherAppearance,
                                    elevated = true
                                )
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.searchResults.forEach { geo ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidClickable(cornerRadius = 14.dp) { onAddCity(geo) }
                                        .heightIn(min = 52.dp)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = tokens.accentHighlight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = geo.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = tokens.primaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (geo.subtitle.isNotBlank()) {
                                                Text(
                                                    text = geo.subtitle,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = tokens.secondaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(tokens.accentHighlight.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add ${geo.name}",
                                            tint = tokens.accentHighlight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!uiState.isSearching) {
                    item(key = "no_search_results") {
                        Text(
                            text = stringResource(R.string.cities_no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.secondaryText,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }

            item(key = "gps_card") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidClickable(cornerRadius = 20.dp, onClick = onRequestGpsClick)
                        .frostedGlassSurface(
                            cornerRadius = 20.dp,
                            opacity = uiState.preferences.glassOpacity,
                            tint = uiState.preferences.glassTint,
                            condition = activeCondition,
                            dynamicWeatherAppearance = uiState.preferences.dynamicWeatherAppearance,
                            elevated = true
                        )
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("cities_gps_card"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(tokens.accentHighlight.copy(alpha = 0.22f))
                            .border(1.dp, tokens.accentHighlight.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = tokens.accentHighlight,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = tokens.accentHighlight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.cities_use_gps),
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.primaryText
                        )
                        Text(
                            text = stringResource(R.string.cities_gps_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.secondaryText
                        )
                    }
                }
            }

            items(uiState.savedCities, key = { it.id }) { city ->
                val isSelected = city.id == uiState.preferences.activeCityId
                val cached = uiState.citySnapshots[city.id]

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidClickable(cornerRadius = 22.dp) { onSelectCity(city) }
                        .frostedGlassSurface(
                            cornerRadius = 22.dp,
                            opacity = uiState.preferences.glassOpacity,
                            tint = uiState.preferences.glassTint,
                            condition = cached?.conditionType ?: activeCondition,
                            dynamicWeatherAppearance = uiState.preferences.dynamicWeatherAppearance,
                            elevated = isSelected
                        )
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    1.2.dp,
                                    tokens.accentHighlight.copy(alpha = 0.78f),
                                    RoundedCornerShape(22.dp)
                                )
                            } else Modifier
                        )
                        .padding(16.dp)
                        .testTag("saved_city_card_${city.id}"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (city.isCurrentLocation) {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = null,
                                        tint = tokens.accentHighlight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = if (city.region.isNotBlank()) "${city.name}, ${city.region}" else city.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = tokens.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = cached?.conditionLabel ?: city.country,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (cached != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VolumetricWeatherArtwork(
                                    condition = cached.conditionType,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = WeatherFormatters.formatPrimaryTemp(
                                        cached.currentTempF,
                                        uiState.preferences.unitMode
                                    ),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 26.sp
                                    ),
                                    color = tokens.primaryText
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (city.isWidgetPrimary) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tokens.accentHighlight.copy(alpha = 0.22f))
                                    .border(0.8.dp, tokens.accentHighlight.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    tint = tokens.accentHighlight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.cities_widget_badge),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.accentHighlight
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .liquidClickable(cornerRadius = 10.dp) { onSetWidgetPrimary(city) }
                                    .background(tokens.pillBackground)
                                    .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(10.dp))
                                    .heightIn(min = 38.dp)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    tint = tokens.secondaryText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.cities_set_widget),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.primaryText
                                )
                            }
                        }

                        if (uiState.savedCities.size > 1) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .liquidClickable(cornerRadius = 22.dp) { onDeleteCity(city) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove ${city.name}",
                                    tint = tokens.mutedText
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(1.dp))
                        }
                    }
                }
            }
        }
    }
}
