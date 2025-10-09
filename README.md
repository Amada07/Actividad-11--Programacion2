## Conectividad Móvil: Retrofit y acceso a APIs REST
Amada Noemi Cárcamo Renderos 
### 1.	Prompt de Planeación
-Creamos el arbol de paquetes

![1: prompt](Imag/1.jpg)

### 2.Prompt de Modelos
-Creamos la data class Product

![1: prompt](Imag/2.jpg)

-Creamos el ProductRequest

![1: prompt](Imag/3.jpg)

### 3.Prompt de Retrofit
- Creamos ProductApi.kt

![1: prompt](Imag/4.jpg)  

- Creamos RetrofitInstance
  
![1: prompt](Imag/5.jpg)

### 4.Prompt de Repository

-Creamos la clase ProductRepository

![1: prompt](Imag/6.jpg)

### 5.Prompt de ViewModel + State
Primero se crea ProductUIState para poder crear un ProductViewModel 

![1: prompt](Imag/7.jpg)

-Creamos el ProductViewModeL

¿Cómo actualizamos la lista inmutable?
_uiState.value = _uiState.value.copy(products = newList)
El .copy() crea una nueva instancia del data class, lo que hace que Compose detecte el cambio y recomponga la UI automáticamente.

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

### 6.Prompt de UI Compose
-El codigo completo lo encuentras en la carpeta de app


@Composable
fun ProductItem(
    product: Product,
    onUpdate: (Product) -> Unit,
    onDelete: (Product) -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Información del producto
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Precio: $${String.format("%.2f", product.price)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                product.category?.let {
                    Text(
                        text = "Categoría: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                product.id?.let {
                    Text(
                        text = "ID: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Botones de acción
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Botón: Incrementar precio +$1.00
                Button(
                    onClick = {
                        val updatedProduct = product.copy(price = product.price + 1.00)
                        onUpdate(updatedProduct)
                    },
                    modifier = Modifier.width(140.dp)
                ) {
                    Text("+ $1.00")
                }

                // Botón: Eliminar
                OutlinedButton(
                    onClick = { onDelete(product) },
                    modifier = Modifier.width(140.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
    }
### 7.Prompt de Pruebas manuales
-Se creo un producto como pueden ver en la siguiente captura

![1: prompt](Imag/12.jpg)

![1: prompt](Imag/8.jpg)

### 8.Prompt de de Depuración
### Error CLEARTEXT communication not permitted
**Causa:** El tráfico HTTP sin cifrar está bloqueado desde Android 9+.  
**Solución:**
1. Agregué `android:usesCleartextTraffic="true"` en el `<application>` del Manifest.  
2. Creé `res/xml/network_security_config.xml` permitiendo el dominio `10.0.2.2`.  
3. Re-emulé la app.  
**Verificación:** Ya se puede conectar al endpoint `http://10.0.2.2:8080/api/products`.

### Errores encontrados
- Error de red
- Solucion: colocar un permiso para poder utilizarlo en el internet

![1: prompt](Imag/13.jpg)

### Reflexion sobre chatgtp
Utilicé ChatGPT para la configuración de las dependencias porque me permitió obtener una guía clara y actualizada sobre las versiones compatibles con Kotlin 2.0 y Android Compose. 
La herramienta me ayudó a comprender la función de cada librería, como Retrofit para la conexión con APIs, Coroutines para el manejo asíncrono y las dependencias de Jetpack Compose para la interfaz moderna.
Además, me facilitó la integración correcta de las librerías de pruebas y depuración. Gracias a ChatGPT, pude asegurar que mi proyecto tuviera una estructura eficiente, funcional y sin errores de compatibilidad.

![1: prompt](Imag/9.jpg)
![1: prompt](Imag/10.jpg)

