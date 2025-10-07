package com.umg.conectividadmovil.data.repository
import com.umg.conectividadmovil.data.model.Product
import com.umg.conectividadmovil.data.model.ProductRequest
import com.umg.conectividadmovil.data.remote.RetrofitInstance
import retrofit2.Response
class ProductRepository {
    private val api = RetrofitInstance.api
    suspend fun listAll(): Response<List<Product>> {
        return api.getAllProducts()
    }
    suspend fun get(id: Long): Response<Product> {
        return api.getProductById(id)
    }

    suspend fun create(productRequest: ProductRequest): Response<Product> {
        return api.createProduct(productRequest)
    }

    suspend fun update(id: Long, productRequest: ProductRequest): Response<Product> {
        return api.updateProduct(id, productRequest)
    }

    suspend fun delete(id: Long): Response<Unit> {
        return api.deleteProduct(id)
    }

    suspend fun search(productName: String): Response<List<Product>> {
        return api.searchProducts(productName)
    }
}
