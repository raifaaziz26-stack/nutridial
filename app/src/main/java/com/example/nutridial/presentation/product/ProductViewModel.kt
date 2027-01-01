package com.example.nutridial.presentation.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.presentation.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductUiState(
    val barcode: String,
    /** Null while the lookup is running. */
    val lookup: ProductLookup? = null
)

class ProductViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository
) : ViewModel() {
    private val barcode: String = checkNotNull(savedStateHandle[BARCODE_ARG])
    private val _uiState = MutableStateFlow(ProductUiState(barcode))
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (_uiState.value.lookup != null) load()
    }

    private fun load() {
        _uiState.value = ProductUiState(barcode)
        viewModelScope.launch {
            _uiState.value = ProductUiState(barcode, repository.findByBarcode(barcode))
        }
    }

    companion object {
        const val BARCODE_ARG = "barcode"

        val Factory = viewModelFactory {
            initializer {
                ProductViewModel(createSavedStateHandle(), appContainer.productRepository)
            }
        }
    }
}
