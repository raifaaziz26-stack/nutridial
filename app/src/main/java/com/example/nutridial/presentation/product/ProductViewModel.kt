package com.example.nutridial.presentation.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.NutrientAnalysis
import com.example.nutridial.domain.model.Product
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import com.example.nutridial.domain.usecase.AnalyzeNutrition
import com.example.nutridial.domain.usecase.DetectPhosphateAdditives
import com.example.nutridial.presentation.common.appContainer
import java.time.LocalDateTime
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProductUiState(
    val barcode: String,
    /** Null while the lookup is running. */
    val lookup: ProductLookup? = null,
    val analyses: List<NutrientAnalysis> = emptyList(),
    val phosphateAdditives: List<String> = emptyList()
)

class ProductViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
    private val profileRepository: ProfileRepository,
    private val scanHistoryRepository: ScanHistoryRepository,
    private val analyzeNutrition: AnalyzeNutrition = AnalyzeNutrition(),
    private val detectPhosphates: DetectPhosphateAdditives = DetectPhosphateAdditives()
) : ViewModel() {
    private val barcode: String = checkNotNull(savedStateHandle[BARCODE_ARG])
    private val lookup = MutableStateFlow<ProductLookup?>(null)

    /** Follows the profile too, so changed limits are applied without another request. */
    val uiState: StateFlow<ProductUiState> =
        combine(lookup, profileRepository.profile) { lookup, profile ->
            val product = (lookup as? ProductLookup.Found)?.product
            if (product == null) {
                ProductUiState(barcode, lookup)
            } else {
                ProductUiState(
                    barcode = barcode,
                    lookup = lookup,
                    analyses = analyzeNutrition(
                        product.nutrients,
                        product.servingGrams,
                        profile.limits
                    ),
                    phosphateAdditives = detectPhosphates(product.ingredientsTexts)
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, ProductUiState(barcode))

    init {
        load()
    }

    fun retry() {
        if (lookup.value != null) load()
    }

    private fun load() {
        lookup.value = null
        viewModelScope.launch {
            val result = repository.findByBarcode(barcode)
            lookup.value = result
            if (result is ProductLookup.Found) saveToHistory(result.product)
        }
    }

    /** Saves each scan once, even if the system recreates this screen and loads it again. */
    private suspend fun saveToHistory(product: Product) {
        if (savedStateHandle.get<Boolean>(SAVED_KEY) == true) return
        savedStateHandle[SAVED_KEY] = true
        // Leaving the screen quickly should not lose the scan.
        withContext(NonCancellable) {
            scanHistoryRepository.save(
                ScanHistory(
                    barcode = product.barcode,
                    productName = product.name,
                    brand = product.brand,
                    servingSize = product.servingSize,
                    ingredientsTexts = product.ingredientsTexts,
                    phosphateKeywords = detectPhosphates(product.ingredientsTexts),
                    source = product.source,
                    scannedAt = LocalDateTime.now(),
                    analyses = analyzeNutrition(
                        product.nutrients,
                        product.servingGrams,
                        profileRepository.profile.first().limits
                    )
                )
            )
        }
    }

    companion object {
        const val BARCODE_ARG = "barcode"
        private const val SAVED_KEY = "savedToHistory"

        val Factory = viewModelFactory {
            initializer {
                ProductViewModel(
                    createSavedStateHandle(),
                    appContainer.productRepository,
                    appContainer.profileRepository,
                    appContainer.scanHistoryRepository
                )
            }
        }
    }
}
