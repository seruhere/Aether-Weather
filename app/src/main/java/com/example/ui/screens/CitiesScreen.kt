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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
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
import com.example.ui.components.StaggeredGlassEntrance
import com.example.ui.components.VolumetricWeatherArtwork
import com.example.ui.components.frostedGlassSurface
import com.example.ui.components.liquidClickable
import com.example.ui.theme.LocalLiquidTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusDangerRed

@Composable
fun CitiesScreen(
    uiState: WeatherUiState,
    onSearchQueryChange: (String) -> Unit,
    onAddCity: (GeocodingCity) -> Unit,
    onSelectCity: (SavedCityEntity) -> Unit,
    onSetWidgetPrimary: (SavedCityEntity) -> Unit,
    onToggleSaveCity: (SavedCityEntity) -> Unit,
    onDeleteCity: (SavedCityEntity) -> Unit,
    onRequestGpsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidTokens.current
    val activeCondition = uiState.snapshot?.conditionType
    val activeIsWindy = uiState.snapshot?.isWindy ?: false
    val bookmarkedCities = uiState.savedCities.filter { it.isSaved }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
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
                        text = "Search any city, village, area, or PIN / ZIP code — save favorite locations below",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                }
            }

            if (uiState.locationPermissionDeniedNeedsManual || uiState.savedCities.isEmpty()) {
                item(key = "manual_location_prompt") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frostedGlassSurface(
                                cornerRadius = 18.dp,
                                opacity = uiState.preferences.glassOpacity,
                                tint = uiState.preferences.glassTint,
                                condition = activeCondition,
                                isWindy = activeIsWindy,
                                dynamicWeatherAppearance = uiState.preferences.dynamicWeatherAppearance,
                                elevated = true
                            )
                            .border(
                                1.dp,
                                tokens.accentHighlight.copy(alpha = 0.65f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("manual_location_prompt"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (uiState.locationPermissionDeniedNeedsManual) {
                                "Location permission was denied. Please enter your city, village, or PIN code below to view its weather."
                            } else {
                                "Enter your city, village, or PIN code below, or allow GPS location."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = tokens.primaryText
                        )
                    }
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
                                    isWindy = activeIsWindy,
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
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = geo.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = tokens.primaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (geo.postalCode.isNotBlank()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(tokens.accentHighlight.copy(alpha = 0.20f))
                                                            .border(
                                                                0.6.dp,
                                                                tokens.accentHighlight.copy(alpha = 0.65f),
                                                                RoundedCornerShape(6.dp)
                                                            )
                                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                                    ) {
                                                        Text(
                                                            text = geo.postalCode,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 9.5.sp
                                                            ),
                                                            color = tokens.accentHighlight,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                            val metaText = listOf(geo.localityType, geo.subtitle)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • ")
                                            if (metaText.isNotBlank()) {
                                                Text(
                                                    text = metaText,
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
                            isWindy = activeIsWindy,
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

            // Active / All Cities List (each city has Save alongside Delete)
            item(key = "all_cities_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Your Locations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.primaryText
                    )
                    Text(
                        text = "${uiState.savedCities.size} total",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondaryText
                    )
                }
            }

            items(uiState.savedCities, key = { "all_${it.id}" }) { city ->
                StaggeredGlassEntrance(index = 1) {
                    CityWeatherRowCard(
                        city = city,
                        uiState = uiState,
                        activeCondition = activeCondition,
                        activeIsWindy = activeIsWindy,
                        onSelectCity = { onSelectCity(city) },
                        onSetWidgetPrimary = { onSetWidgetPrimary(city) },
                        onToggleSaveCity = { onToggleSaveCity(city) },
                        onDeleteCity = { onDeleteCity(city) },
                        tagPrefix = "city_card"
                    )
                }
            }

            // Dedicated Saved Cities Section Below
            item(key = "saved_cities_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 2.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = tokens.accentHighlight,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = stringResource(R.string.cities_saved_section_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = tokens.primaryText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.accentHighlight.copy(alpha = 0.18f))
                            .border(0.7.dp, tokens.accentHighlight.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${bookmarkedCities.size} saved",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.accentHighlight
                        )
                    }
                }
            }

            if (bookmarkedCities.isEmpty()) {
                item(key = "saved_cities_empty") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frostedGlassSurface(
                                cornerRadius = 20.dp,
                                opacity = uiState.preferences.glassOpacity,
                                tint = uiState.preferences.glassTint,
                                condition = activeCondition,
                                isWindy = activeIsWindy,
                                dynamicWeatherAppearance = uiState.preferences.dynamicWeatherAppearance
                            )
                            .padding(16.dp)
                            .testTag("saved_cities_empty_state"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tokens.pillBackground)
                                .border(0.8.dp, tokens.pillBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = tokens.accentHighlight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.cities_saved_empty_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.primaryText
                            )
                            Text(
                                text = stringResource(R.string.cities_saved_empty_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.secondaryText
                            )
                        }
                    }
                }
            } else {
                items(bookmarkedCities, key = { "saved_${it.id}" }) { city ->
                    CityWeatherRowCard(
                        city = city,
                        uiState = uiState,
                        activeCondition = activeCondition,
                        activeIsWindy = activeIsWindy,
                        onSelectCity = { onSelectCity(city) },
                        onSetWidgetPrimary = { onSetWidgetPrimary(city) },
                        onToggleSaveCity = { onToggleSaveCity(city) },
                        onDeleteCity = { onDeleteCity(city) },
                        tagPrefix = "bookmarked_city_card"
                    )
                }
            }
        }
    }
}

@Composable
private fun CityWeatherRowCard(
    city: SavedCityEntity,
    uiState: WeatherUiState,
    activeCondition: com.example.model.WeatherConditionType?,
    activeIsWindy: Boolean,
    onSelectCity: () -> Unit,
    onSetWidgetPrimary: () -> Unit,
    onToggleSaveCity: () -> Unit,
    onDeleteCity: () -> Unit,
    tagPrefix: String
) {
    val tokens = LocalLiquidTokens.current
    val isSelected = city.id == uiState.preferences.activeCityId
    val cached = uiState.citySnapshots[city.id]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(cornerRadius = 22.dp, onClick = onSelectCity)
            .frostedGlassSurface(
                cornerRadius = 22.dp,
                opacity = uiState.preferences.glassOpacity,
                tint = uiState.preferences.glassTint,
                condition = cached?.conditionType ?: activeCondition,
                isWindy = cached?.isWindy ?: activeIsWindy,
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
            .testTag("${tagPrefix}_${city.id}"),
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
                        liveMotion = isSelected,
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
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (city.isWidgetPrimary) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(tokens.accentHighlight.copy(alpha = 0.22f))
                            .border(0.8.dp, tokens.accentHighlight.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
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
                            color = tokens.accentHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .liquidClickable(cornerRadius = 12.dp, onClick = onSetWidgetPrimary)
                            .background(tokens.pillBackground)
                            .border(0.8.dp, tokens.pillBorder, RoundedCornerShape(12.dp))
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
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
                            color = tokens.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right-side Action Controls: Save alongside Delete (both always visible!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .liquidClickable(cornerRadius = 12.dp, onClick = onToggleSaveCity)
                        .background(
                            if (city.isSaved) tokens.accentHighlight.copy(alpha = 0.22f)
                            else tokens.pillBackground
                        )
                        .border(
                            width = if (city.isSaved) 1.dp else 0.8.dp,
                            color = if (city.isSaved) tokens.accentHighlight else tokens.pillBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .testTag("${tagPrefix}_save_${city.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (city.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (city.isSaved) "Unsave ${city.name}" else "Save ${city.name}",
                        tint = if (city.isSaved) tokens.accentHighlight else tokens.primaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (city.isSaved) stringResource(R.string.cities_saved_label)
                        else stringResource(R.string.cities_save_action),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (city.isSaved) tokens.accentHighlight else tokens.primaryText,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .liquidClickable(cornerRadius = 14.dp, onClick = onDeleteCity)
                        .background(StatusDangerRed.copy(alpha = 0.14f))
                        .border(0.9.dp, StatusDangerRed.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .testTag("${tagPrefix}_delete_${city.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${city.name}",
                        tint = StatusDangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
