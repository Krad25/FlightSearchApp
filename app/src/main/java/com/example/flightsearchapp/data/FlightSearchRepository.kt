package com.example.flightsearchapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FlightSearchRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) {
    fun searchAirports(query: String): Flow<List<Airport>> =
        airportDao.searchAirports(query)

    fun getAirportByCode(iataCode: String): Flow<Airport?> = flow {
        emit(airportDao.getAirportByCode(iataCode))
    }

    fun getDestinationAirports(departureCode: String): Flow<List<Airport>> =
        airportDao.getDestinationAirports(departureCode)

    fun getAllFavorites(): Flow<List<Favorite>> =
        favoriteDao.getAllFavorites()

    suspend fun isFavoriteRoute(
        departureCode: String,
        destinationCode: String
    ): Boolean = favoriteDao.isFavoriteRoute(departureCode, destinationCode)

    suspend fun insertFavorite(favorite: Favorite) {
        favoriteDao.insertFavorite(favorite)
    }

    suspend fun deleteFavoriteByRoute(
        departureCode: String,
        destinationCode: String
    ) {
        favoriteDao.deleteFavoriteByRoute(
            departureCode = departureCode,
            destinationCode = destinationCode
        )
    }
}