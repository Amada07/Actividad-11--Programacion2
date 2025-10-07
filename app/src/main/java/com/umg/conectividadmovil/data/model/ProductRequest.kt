package com.umg.conectividadmovil.data.model

/**
 * Data Transfer Object (DTO) usado para crear o actualizar productos.
 *
 * No incluye 'id' ni 'createdAt' porque:
 * - El 'id' es generado por el servidor al crear
 * - El 'createdAt' es generado automáticamente por el servidor
 *
 * Solo enviamos los datos que el usuario puede modificar.
 */

data class ProductRequest(
    val name: String,
    val price: Double,
    val category: String?
)
