package com.example.countrylist.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.countrylist.data.model.Country
import com.example.countrylist.data.repository.CountryRepository
import com.example.countrylist.util.NetworkResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CountryListViewModel(
    private val repository: CountryRepository
) : ViewModel() {

    private val _state = MutableStateFlow<NetworkResult<List<Country>>>(NetworkResult.Loading)
    val state: StateFlow<NetworkResult<List<Country>>> = _state

    private val _searchQuery = MutableStateFlow("")

    // Expose filtered list while keeping original order from JSON.
    val visibleCountries: StateFlow<List<Country>> =
        combine(_state, _searchQuery) { state, query ->
            val base = (state as? NetworkResult.Success)?.data.orEmpty()
            if (query.isBlank()) base else base.filter {
                val q = query.trim().lowercase()
                it.name.lowercase().contains(q) ||
                        it.region.lowercase().contains(q) ||
                        it.code.lowercase().contains(q) ||
                        it.capital.lowercase().contains(q)
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadCountries() {
        _state.value = NetworkResult.Loading
        viewModelScope.launch {
            try {
                val result = repository.getAllCountries()   // already preserves order
                _state.value = NetworkResult.Success(result)
            } catch (t: Throwable) {
                _state.value = NetworkResult.Error(t.message ?: "Unknown error")
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}
