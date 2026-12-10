package com.example.cafeexpress.model

data class Pedido(
    val id: String = "",
    val cantidadProductos: Int = 0,
    val total: Double = 0.0,
    val estado: String = "recibido",
    val tipoEntrega: String = "recojo",
    val direccionEntrega: String = ""
)
