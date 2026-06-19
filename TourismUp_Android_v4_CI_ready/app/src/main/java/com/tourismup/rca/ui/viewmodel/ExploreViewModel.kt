package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.ArtisanEntity
import com.tourismup.rca.data.local.entity.CircuitEntity
import com.tourismup.rca.data.local.entity.ProductEntity
import com.tourismup.rca.data.repository.TourismUpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: TourismUpRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _results = MutableStateFlow<SearchResults>(SearchResults())
    val results: StateFlow<SearchResults> = _results.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            combine(searchQuery, selectedCategory) { query, category ->
                Pair(query, category)
            }.collect { (query, category) ->
                performSearch(query, category)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    // CORRECTION : la version précédente imbriquait trois .collectLatest{} les uns
    // dans les autres (artisans { circuits { products { ... } } }). Cela fonctionne
    // techniquement (chaque flux interne est relancé à chaque émission de son
    // parent), mais c'est inefficace et source de races : un seul changement dans
    // "artisans" réabonne inutilement circuits ET products. Remplacé par combine(),
    // qui recombine les trois derniers résultats connus sans réabonnements en cascade.
    private fun performSearch(query: String, category: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val artisansFlow = if (query.isNotBlank()) {
                    repository.searchArtisans(query)
                } else {
                    repository.getArtisans(category)
                }
                val circuitsFlow = repository.getCircuits(category)
                val productsFlow = repository.getProducts(category = category)

                combine(artisansFlow, circuitsFlow, productsFlow) { artisanList, circuitList, productList ->
                    SearchResults(
                        artisans = artisanList,
                        circuits = circuitList,
                        products = productList
                    )
                }.collectLatest { combined ->
                    _results.value = combined
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    data class SearchResults(
        val artisans: List<ArtisanEntity> = emptyList(),
        val circuits: List<CircuitEntity> = emptyList(),
        val products: List<ProductEntity> = emptyList()
    )
}
