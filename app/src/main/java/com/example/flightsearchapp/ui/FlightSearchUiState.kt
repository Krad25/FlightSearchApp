package com.example.flightsearchapp.ui

import com.example.flightsearchapp.data.Airport
import com.example.flightsearchapp.data.Favorite

data class FlightSearchUiState(
    val searchQuery: String = "",
    val suggestions: List<Airport> = emptyList(),
    val selectedAirport: Airport? = null,
    val destinationAirports: List<Airport> = emptyList(),
    val favorites: List<Favorite> = emptyList()
)