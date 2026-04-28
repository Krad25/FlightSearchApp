package com.example.flightsearchapp.ui

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flightsearchapp.FlightSearchApplication
import com.example.flightsearchapp.data.Airport
import com.example.flightsearchapp.data.Favorite
import com.example.flightsearchapp.data.FlightSearchRepository
import com.example.flightsearchapp.data.UserPreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    application: FlightSearchApplication,
    private val flightSearchRepository: FlightSearchRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(FlightSearchUiState())
    val uiState: StateFlow<FlightSearchUiState> = _uiState.asStateFlow()

    private var suggestionsJob: Job? = null
    private var destinationsJob: Job? = null

    init {
        loadSavedSearchOnce()
        observeFavorites()
    }

    private fun loadSavedSearchOnce() {
        viewModelScope.launch {
            val savedQuery = userPreferencesRepository.searchQuery.first()
            if (savedQuery.isNotBlank()) {
                _uiState.value = _uiState.value.copy(searchQuery = savedQuery)
                loadSuggestions(savedQuery)
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            flightSearchRepository.getAllFavorites().collect { favorites ->
                _uiState.value = _uiState.value.copy(favorites = favorites)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            selectedAirport = null,
            destinationAirports = emptyList()
        )

        viewModelScope.launch {
            userPreferencesRepository.saveSearchQuery(query)
        }

        if (query.isBlank()) {
            clearSearchResults()
        } else {
            loadSuggestions(query)
        }
    }

    private fun loadSuggestions(query: String) {
        suggestionsJob?.cancel()
        suggestionsJob = viewModelScope.launch {
            flightSearchRepository.searchAirports(query).collect { airports ->
                _uiState.value = _uiState.value.copy(suggestions = airports)
            }
        }
    }

    fun selectAirport(airport: Airport) {
        _uiState.value = _uiState.value.copy(
            searchQuery = airport.iata_code,
            selectedAirport = airport,
            suggestions = emptyList()
        )

        viewModelScope.launch {
            userPreferencesRepository.saveSearchQuery(airport.iata_code)
        }

        loadDestinations(airport.iata_code)
    }

    private fun loadDestinations(departureCode: String) {
        destinationsJob?.cancel()
        destinationsJob = viewModelScope.launch {
            flightSearchRepository.getDestinationAirports(departureCode).collect { destinations ->
                _uiState.value = _uiState.value.copy(
                    destinationAirports = destinations
                )
            }
        }
    }

    fun addFavorite(destinationCode: String) {
        val departureCode = _uiState.value.selectedAirport?.iata_code ?: return

        viewModelScope.launch {
            val alreadyFavorite = flightSearchRepository.isFavoriteRoute(
                departureCode = departureCode,
                destinationCode = destinationCode
            )

            if (!alreadyFavorite) {
                flightSearchRepository.insertFavorite(
                    Favorite(
                        departure_code = departureCode,
                        destination_code = destinationCode
                    )
                )
            }
        }
    }

    fun toggleFavorite(destinationCode: String) {
        val departureCode = _uiState.value.selectedAirport?.iata_code ?: return

        viewModelScope.launch {
            val isFavorite = flightSearchRepository.isFavoriteRoute(
                departureCode = departureCode,
                destinationCode = destinationCode
            )

            if (isFavorite) {
                flightSearchRepository.deleteFavoriteByRoute(
                    departureCode = departureCode,
                    destinationCode = destinationCode
                )
            } else {
                flightSearchRepository.insertFavorite(
                    Favorite(
                        departure_code = departureCode,
                        destination_code = destinationCode
                    )
                )
            }
        }
    }

    fun goBackToSearch() {
        destinationsJob?.cancel()
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            suggestions = emptyList(),
            selectedAirport = null,
            destinationAirports = emptyList()
        )

        viewModelScope.launch {
            userPreferencesRepository.saveSearchQuery("")
        }
    }

    private fun clearSearchResults() {
        suggestionsJob?.cancel()
        destinationsJob?.cancel()

        _uiState.value = _uiState.value.copy(
            suggestions = emptyList(),
            selectedAirport = null,
            destinationAirports = emptyList()
        )
    }

    companion object {
        fun provideFactory(
            application: FlightSearchApplication
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
                    return FlightSearchViewModel(
                        application = application,
                        flightSearchRepository = application.flightSearchRepository,
                        userPreferencesRepository = application.userPreferencesRepository
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}