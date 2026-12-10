package com.example.cafeexpress.model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object AlmacenCarrito {

    private val _productos = MutableLiveData<List<ProductoCarrito>>(emptyList())
    val productos: LiveData<List<ProductoCarrito>> = _productos

    private val _tipoEntrega = MutableLiveData("recojo") // "recojo" o "direccion"
    val tipoEntrega: LiveData<String> = _tipoEntrega

    private val _direccionEntrega = MutableLiveData("")
    val direccionEntrega: LiveData<String> = _direccionEntrega

    fun agregarProducto(id: String, nombre: String, precio: Double, imagen: String = ""): Boolean {
        val listaActual = _productos.value.orEmpty().toMutableList()
        val yaExiste = listaActual.any { it.id == id }

        if (yaExiste) {
            return false
        }

        listaActual.add(
            ProductoCarrito(
                id = id,
                nombre = nombre,
                precio = precio,
                imagen = imagen,
                cantidad = 1
            )
        )
        _productos.value = listaActual
        return true
    }

    fun quitarProducto(id: String) {
        val listaActual = _productos.value.orEmpty().filterNot { it.id == id }
        _productos.value = listaActual
    }

    fun cambiarTipoEntrega(nuevoTipo: String) {
        _tipoEntrega.value = nuevoTipo
    }

    fun guardarDireccion(direccion: String) {
        _direccionEntrega.value = direccion.trim()
    }

    fun vaciarCarrito() {
        _productos.value = emptyList()
        _tipoEntrega.value = "recojo"
        _direccionEntrega.value = ""
    }
}