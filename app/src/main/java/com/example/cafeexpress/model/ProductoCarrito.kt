package com.example.cafeexpress.model

data class ProductoCarrito(
    val id: String,
    val nombre: String,
    val precio: Double,
    val cantidad: Int = 1
)
