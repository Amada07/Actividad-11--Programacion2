package com.umg.conectividadmovil.data.remote
import com.umg.conectividadmovil.data.model.Product
import com.umg.conectividadmovil.data.model.ProductRequest
import retrofit2.Response
import retrofit2.http.*

interface ProductApi {
    @GET("api/products")
    suspend fun getAllProducts(): Response<List<Product>>
    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Long): Response<Product>

    @POST("api/products")
    suspend fun createProduct(@Body product: ProductRequest): Response<Product>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body product: ProductRequest
    ): Response<Product>
    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Unit>
    @GET("api/products/search")
    suspend fun searchProducts(@Query("productName") productName: String): Response<List<Product>>
}
