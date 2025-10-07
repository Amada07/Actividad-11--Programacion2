package com.umg.conectividadmovil.ui.state
import com.umg.conectividadmovil.data.model.Product
data class ProductUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val message: String? = null
)
