package com.example.flightsearchapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearchapp.FlightSearchApplication
import com.example.flightsearchapp.data.Airport
import com.example.flightsearchapp.data.Favorite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen() {
    val application = LocalContext.current.applicationContext as FlightSearchApplication
    val viewModel: FlightSearchViewModel = viewModel(
        factory = FlightSearchViewModel.provideFactory(application)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.selectedAirport != null) {
        viewModel.goBackToSearch()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flight Search") },
                navigationIcon = {
                    if (uiState.selectedAirport != null) {
                        IconButton(onClick = { viewModel.goBackToSearch() }) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                label = { Text("Enter airport name or IATA code") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.searchQuery.isBlank() -> {
                    FavoritesList(favorites = uiState.favorites)
                }

                uiState.selectedAirport == null && uiState.suggestions.isNotEmpty() -> {
                    SuggestionsList(
                        suggestions = uiState.suggestions,
                        onAirportSelected = viewModel::selectAirport
                    )
                }

                uiState.selectedAirport != null -> {
                    FlightsList(
                        departureAirport = uiState.selectedAirport!!,
                        destinations = uiState.destinationAirports,
                        favorites = uiState.favorites,
                        onFavoriteClick = viewModel::toggleFavorite
                    )
                }

                else -> {
                    Text(
                        text = "No results found.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun SuggestionsList(
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    LazyColumn {
        items(suggestions) { airport ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                onClick = { onAirportSelected(airport) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = airport.iata_code,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = airport.name,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Tap to select",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun FlightsList(
    departureAirport: Airport,
    destinations: List<Airport>,
    favorites: List<Favorite>,
    onFavoriteClick: (String) -> Unit
) {
    LazyColumn {
        items(destinations) { destination ->
            val isFavorite = favorites.any {
                it.departure_code == departureAirport.iata_code &&
                        it.destination_code == destination.iata_code
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Depart",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "${departureAirport.iata_code} - ${departureAirport.name}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Arrive",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "${destination.iata_code} - ${destination.name}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    IconButton(
                        onClick = { onFavoriteClick(destination.iata_code) }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = "Toggle favorite",
                            tint = if (isFavorite) {
                                Color(0xFFE53935)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesList(
    favorites: List<Favorite>
) {
    if (favorites.isEmpty()) {
        Text(
            text = "No favorite routes saved yet.",
            style = MaterialTheme.typography.bodyMedium
        )
        return
    }

    LazyColumn {
        items(favorites) { favorite ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Favorite Route",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "${favorite.departure_code} → ${favorite.destination_code}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}