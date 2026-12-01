package com.example.cafeexpress.model

data class ProductoCatalogo(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val imagen: String = "",
    val categoria: String = "",
    val puntuacion: Int = 5,
)
