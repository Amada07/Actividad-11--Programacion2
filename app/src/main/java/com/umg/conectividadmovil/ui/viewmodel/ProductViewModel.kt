package com.umg.conectividadmovil.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umg.conectividadmovil.data.model.ProductRequest
import com.umg.conectividadmovil.data.repository.ProductRepository
import com.umg.conectividadmovil.ui.state.ProductUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class ProductViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _uiState = MutableStateFlow(ProductUiState())


    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {

        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)

            runCatching {
                val response = repository.listAll()
                if (response.isSuccessful) {
                    response.body()?.let { products ->
                        _uiState.value = _uiState.value.copy(
                            products = products,
                            message = "Productos cargados: ${products.size}"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "Error: ${response.code()} - ${response.message()}"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    message = "Error de red: ${exception.message}"
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun searchByName(name: String) {
        if (name.isBlank()) {
            loadAll()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)

            runCatching {
                val response = repository.search(name)
                if (response.isSuccessful) {
                    response.body()?.let { products ->
                        _uiState.value = _uiState.value.copy(
                            products = products,
                            message = "Encontrados: ${products.size} productos"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "Error en búsqueda: ${response.code()}"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${exception.message}"
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun create(name: String, price: Double, category: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)

            runCatching {
                val productRequest = ProductRequest(name, price, category)
                val response = repository.create(productRequest)

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        message = "Producto creado: $name"
                    )
                    loadAll()
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "Error al crear: ${response.code()}"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${exception.message}"
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }


    fun update(id: Long, name: String, price: Double, category: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)

            runCatching {
                val productRequest = ProductRequest(name, price, category)
                val response = repository.update(id, productRequest)

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        message = "Producto actualizado"
                    )
                    loadAll() // Recargar lista
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "Error al actualizar: ${response.code()}"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${exception.message}"
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }


    fun delete(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)

            runCatching {
                val response = repository.delete(id)

                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        message = "Producto eliminado"
                    )
                    loadAll()
                } else {
                    _uiState.value = _uiState.value.copy(
                        message = "Error al eliminar: ${response.code()}"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    message = "Error: ${exception.message}"
                )
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}