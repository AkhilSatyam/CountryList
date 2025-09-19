package com.example.countrylist

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.countrylist.data.network.RetrofitClient
import com.example.countrylist.data.repository.CountryRepository
import com.example.countrylist.databinding.ActivityMainBinding
import com.example.countrylist.ui.theme.adapter.CountryListAdapter
import com.example.countrylist.ui.theme.viewmodel.CountryListViewModel
import com.example.countrylist.util.NetworkResult
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: CountryListViewModel by viewModels {
        // simple factory to pass repository without DI frameworks
        val repo = CountryRepository(RetrofitClient.apiService)
        object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return CountryListViewModel(repo) as T
            }
        }
    }

    private val adapter = CountryListAdapter()
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.retryButton.setOnClickListener { viewModel.loadCountries() }

        // Search
        binding.searchView.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.onSearchQueryChanged(newText.orEmpty())
                return true
            }
        })

        // Render state
        scope.launch {
            viewModel.state.collectLatest { state ->
                binding.progressBar.visibility =
                    if (state is NetworkResult.Loading) View.VISIBLE else View.GONE
                val isError = state is NetworkResult.Error
                binding.errorText.visibility = if (isError) View.VISIBLE else View.GONE
                binding.retryButton.visibility = if (isError) View.VISIBLE else View.GONE
                if (state is NetworkResult.Error) {
                    val msg = state.message.ifBlank { getString(R.string.error_generic) }
                    binding.errorText.text = msg
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
        scope.launch {
            viewModel.visibleCountries.collectLatest { list ->
                adapter.submitList(list)
            }
        }

        viewModel.loadCountries()
    }
}
