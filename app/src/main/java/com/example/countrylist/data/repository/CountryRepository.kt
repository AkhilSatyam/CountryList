package com.example.countrylist.data.repository

import com.example.countrylist.data.model.Country
import com.example.countrylist.data.network.CountryApiService

class CountryRepository(private val apiService: CountryApiService) {
    suspend fun getAllCountries(): List<Country> {
        return apiService.fetchCountries()
    }
}