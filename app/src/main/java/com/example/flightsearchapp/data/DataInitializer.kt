package com.example.flightsearchapp.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object DataInitializer {

    fun populateDatabase(database: FlightSearchDatabase) {
        val dao = database.airportDao()

        CoroutineScope(Dispatchers.IO).launch {
            val existingAirports = dao.searchAirports("").first()

            if (existingAirports.isNotEmpty()) return@launch

            val airports = listOf(
                Airport(1, "DTW", "Detroit Metropolitan Airport", 35000000),
                Airport(2, "MCO", "Orlando International Airport", 50000000),
                Airport(3, "LAX", "Los Angeles International Airport", 88000000),
                Airport(4, "JFK", "John F. Kennedy International Airport", 62000000),
                Airport(5, "ORD", "Chicago O'Hare International Airport", 79000000),
                Airport(6, "ATL", "Hartsfield–Jackson Atlanta International Airport", 93000000),
                Airport(7, "TPA", "Tampa International Airport", 23000000)
            )

            airports.forEach { airport ->
                dao.insertAirport(airport)
            }
        }
    }
}