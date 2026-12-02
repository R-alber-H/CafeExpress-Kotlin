package com.example.cafeexpress.model

data class ProductoCarrito(
    val id: String,
    val nombre: String,
    val precio: Double,
    val imagen: String = "",
    val cantidad: Int = 1
)
