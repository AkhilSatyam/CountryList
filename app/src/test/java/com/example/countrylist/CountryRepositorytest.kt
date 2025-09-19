package com.example.countrylist

import com.example.countrylist.data.model.Country
import com.example.countrylist.data.network.CountryApiService
import com.example.countrylist.data.repository.CountryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CountryRepositoryTest {

    private lateinit var apiService: CountryApiService
    private lateinit var repository: CountryRepository

    @Before
    fun setUp() {
        apiService = mockk()
        repository = CountryRepository(apiService)
    }

    @Test
    fun `getAllCountries returns country list from API`() = runTest {
        val mockCountries = listOf(
            Country("USA", "America", "US", "Washington"),
            Country("France", "Europe", "FR", "Paris")
        )

        coEvery { apiService.fetchCountries() } returns mockCountries

        val result = repository.getAllCountries()

        assertEquals(2, result.size)
        assertEquals("USA", result[0].name)
        assertEquals("France", result[1].name)
    }
}
