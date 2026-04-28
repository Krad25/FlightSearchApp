package com.example.flightsearchapp

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.flightsearchapp.data.DataInitializer
import com.example.flightsearchapp.data.FlightSearchDatabase
import com.example.flightsearchapp.data.FlightSearchRepository
import com.example.flightsearchapp.data.UserPreferencesRepository

private const val USER_PREFERENCES_NAME = "user_preferences"

private val Context.dataStore by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

class FlightSearchApplication : Application() {

    lateinit var flightSearchRepository: FlightSearchRepository
        private set

    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val database = FlightSearchDatabase.getDatabase(this)

        flightSearchRepository = FlightSearchRepository(
            airportDao = database.airportDao(),
            favoriteDao = database.favoriteDao()
        )

        userPreferencesRepository = UserPreferencesRepository(dataStore)

        DataInitializer.populateDatabase(database)
    }
}