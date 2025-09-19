package com.example.countrylist

import com.example.countrylist.data.model.Country
import com.example.countrylist.data.repository.CountryRepository
import com.example.countrylist.ui.theme.viewmodel.CountryListViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountryListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: CountryRepository
    private lateinit var viewModel: CountryListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = CountryListViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadCountries should emit data and toggle loading state`() = runTest {
        val mockCountries = listOf(
            Country("USA", "America", "US", "Washington"),
            Country("France", "Europe", "FR", "Paris")
        )
        coEvery { repository.getAllCountries() } returns mockCountries

        val results = mutableListOf<List<Country>>()

        val job = launch {
            viewModel.filteredCountries
                .onEach { results.add(it) }
                .collect{}
        }

        viewModel.loadCountries()
        advanceUntilIdle()

        assertEquals(2, results.size) // 1st: empty, 2nd: loaded countries
        assertEquals(2, results[1].size)
        assertEquals("USA", results[1][0].name)

        job.cancel()
    }
}
