package com.example.flightsearchapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query(
        """
        SELECT * FROM airport
        WHERE name LIKE '%' || :query || '%'
        OR iata_code LIKE '%' || :query || '%'
        ORDER BY passengers DESC
        """
    )
    fun searchAirports(query: String): Flow<List<Airport>>

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code = :iataCode
        LIMIT 1
        """
    )
    suspend fun getAirportByCode(iataCode: String): Airport?

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code != :departureCode
        ORDER BY passengers DESC
        """
    )
    fun getDestinationAirports(departureCode: String): Flow<List<Airport>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAirport(airport: Airport)
}