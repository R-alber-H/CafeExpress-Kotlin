package com.example.cafeexpress.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.CarritoProductoAdapter
import com.example.cafeexpress.model.AlmacenCarrito
import com.example.cafeexpress.model.ProductoCarrito
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class CarritoActivity : AppCompatActivity() {

    private lateinit var adapter: CarritoProductoAdapter
    private var productosActuales: List<ProductoCarrito> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_carrito)

        val btnRegresarCarrito = findViewById<ImageView>(R.id.btnRegresarCarrito)
        val tvCarritoVacio = findViewById<TextView>(R.id.tvCarritoVacio)
        val rvProductosCarrito = findViewById<RecyclerView>(R.id.rvProductosCarrito)
        val rgTipoEntrega = findViewById<RadioGroup>(R.id.rgTipoEntrega)
        val tilDireccionEntrega = findViewById<TextInputLayout>(R.id.tilDireccionEntrega)
        val edtDireccionEntrega = findViewById<TextInputEditText>(R.id.edtDireccionEntrega)
        val tvCantidadProductosCarrito = findViewById<TextView>(R.id.tvCantidadProductosCarrito)
        val tvTotalCarrito = findViewById<TextView>(R.id.tvTotalCarrito)
        val btnConfirmarPedido = findViewById<MaterialButton>(R.id.btnConfirmarPedido)
        val cardResumenCarrito = findViewById<MaterialCardView>(R.id.cardResumenCarrito)

        btnRegresarCarrito.setOnClickListener {
            finish()
        }

        adapter = CarritoProductoAdapter(emptyList()) { producto ->
            AlmacenCarrito.quitarProducto(producto.id)
        }
        rvProductosCarrito.layoutManager = LinearLayoutManager(this)
        rvProductosCarrito.adapter = adapter

        rgTipoEntrega.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbIngresarDireccion) {
                AlmacenCarrito.cambiarTipoEntrega("direccion")
                tilDireccionEntrega.visibility = View.VISIBLE
            } else {
                AlmacenCarrito.cambiarTipoEntrega("recojo")
                tilDireccionEntrega.visibility = View.GONE
                tilDireccionEntrega.error = null
            }
        }

        AlmacenCarrito.productos.observe(this) { lista ->
            productosActuales = lista
            adapter.actualizarLista(lista)

            val cantidadProductos = lista.size
            val total = lista.sumOf { it.precio }

            tvCantidadProductosCarrito.text = "Productos: $cantidadProductos"
            tvTotalCarrito.text = String.format(Locale.US, "Total: S/ %.2f", total)

            if (lista.isEmpty()) {
                tvCarritoVacio.visibility = View.VISIBLE
                rvProductosCarrito.visibility = View.GONE
                cardResumenCarrito.visibility = View.GONE
            } else {
                tvCarritoVacio.visibility = View.GONE
                rvProductosCarrito.visibility = View.VISIBLE
                cardResumenCarrito.visibility = View.VISIBLE
                btnConfirmarPedido.isEnabled = true
            }
        }

        btnConfirmarPedido.setOnClickListener {
            if (productosActuales.isEmpty()) {
                Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val esDireccion = rgTipoEntrega.checkedRadioButtonId == R.id.rbIngresarDireccion
            val direccionIngresada = edtDireccionEntrega.text?.toString()?.trim().orEmpty()

            if (esDireccion && direccionIngresada.isEmpty()) {
                tilDireccionEntrega.error = "Ingresa una dirección de entrega"
                return@setOnClickListener
            }

            tilDireccionEntrega.error = null
            val tipoEntrega = if (esDireccion) "direccion" else "recojo"
            val direccionEntrega = if (esDireccion) direccionIngresada else ""
            val cantidadProductos = productosActuales.size
            val total = productosActuales.sumOf { it.precio }

            AlmacenCarrito.guardarDireccion(direccionEntrega)

            val intent = Intent(this, PagoActivity::class.java).apply {
                putExtra(PagoActivity.EXTRA_CANTIDAD_PRODUCTOS, cantidadProductos)
                putExtra(PagoActivity.EXTRA_TOTAL_PEDIDO, total)
                putExtra(PagoActivity.EXTRA_TIPO_ENTREGA, tipoEntrega)
                putExtra(PagoActivity.EXTRA_DIRECCION_ENTREGA, direccionEntrega)
            }
            startActivity(intent)
        }
    }
}