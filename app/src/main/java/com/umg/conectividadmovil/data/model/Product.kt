package com.umg.conectividadmovil.data.model
/**
 * Data class que representa un Producto completo en el sistema.
 *
 * @property id Identificador único del producto. Es opcional (nullable) porque
 *              cuando creamos un producto nuevo aún no tiene ID asignado por el servidor.
 * @property name Nombre del producto (obligatorio)
 * @property price Precio del producto (obligatorio)
 * @property category Categoría del producto. Es opcional porque un producto
 *                    puede no tener categoría asignada.
 * @property createdAt Fecha de creación del producto. Es opcional (nullable) porque
 *                     es generado automáticamente por el servidor al crear el producto,
 *                     y no existe cuando lo creamos desde el cliente.
 */
data class Product(
    val id: Long? = null,
    val name: String,
    val price: Double,
    val category: String? = null,
    val createdAt: String? = null
)
