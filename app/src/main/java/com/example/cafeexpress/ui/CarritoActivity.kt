package com.example.cafeexpress.ui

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
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class CarritoActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: CarritoProductoAdapter

    private var productosActuales: List<ProductoCarrito> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_carrito)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val btnRegresarCarrito = findViewById<ImageView>(R.id.btnRegresarCarrito)
        val tvCarritoVacio = findViewById<TextView>(R.id.tvCarritoVacio)
        val rvProductosCarrito = findViewById<RecyclerView>(R.id.rvProductosCarrito)
        val rgTipoEntrega = findViewById<RadioGroup>(R.id.rgTipoEntrega)
        val tilDireccionEntrega = findViewById<TextInputLayout>(R.id.tilDireccionEntrega)
        val edtDireccionEntrega = findViewById<TextInputEditText>(R.id.edtDireccionEntrega)
        val tvCantidadProductosCarrito = findViewById<TextView>(R.id.tvCantidadProductosCarrito)
        val tvTotalCarrito = findViewById<TextView>(R.id.tvTotalCarrito)
        val btnConfirmarPedido = findViewById<MaterialButton>(R.id.btnConfirmarPedido)

        btnRegresarCarrito.setOnClickListener {
            finish()
        }

        adapter = CarritoProductoAdapter(emptyList()) { producto ->
            AlmacenCarrito.quitarProducto(producto.id)
        }
        rvProductosCarrito.layoutManager = LinearLayoutManager(this)
        rvProductosCarrito.adapter = adapter

        // Alternar campo de dirección según opción elegida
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

        // Observar productos del carrito y actualizar lista, cantidad y total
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
                btnConfirmarPedido.isEnabled = false
            } else {
                tvCarritoVacio.visibility = View.GONE
                rvProductosCarrito.visibility = View.VISIBLE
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
            AlmacenCarrito.guardarDireccion(direccionIngresada)

            guardarPedidoEnFirestore(
                productos = productosActuales,
                tipoEntrega = if (esDireccion) "direccion" else "recojo",
                direccionEntrega = if (esDireccion) direccionIngresada else "",
                edtDireccionEntrega = edtDireccionEntrega,
                btnConfirmarPedido = btnConfirmarPedido
            )
        }
    }

    private fun guardarPedidoEnFirestore(
        productos: List<ProductoCarrito>,
        tipoEntrega: String,
        direccionEntrega: String,
        edtDireccionEntrega: TextInputEditText,
        btnConfirmarPedido: MaterialButton
    ) {
        btnConfirmarPedido.isEnabled = false

        val nuevoDocRef = db.collection("pedidos").document()
        val cantidadProductos = productos.size
        val total = productos.sumOf { it.precio }
        val userId = auth.currentUser?.uid ?: ""

        val pedidoData = hashMapOf(
            "id" to nuevoDocRef.id,
            "cantidadProductos" to cantidadProductos,
            "total" to total,
            "estado" to "recibido",
            "tipoEntrega" to tipoEntrega,
            "direccionEntrega" to direccionEntrega,
            "uidCliente" to userId,
            "fechaCreacion" to FieldValue.serverTimestamp()
        )

        nuevoDocRef.set(pedidoData)
            .addOnSuccessListener {
                AlmacenCarrito.vaciarCarrito()
                edtDireccionEntrega.setText("")
                Toast.makeText(this, "¡Pedido confirmado y enviado!", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { e ->
                btnConfirmarPedido.isEnabled = true
                Toast.makeText(
                    this,
                    "No se pudo guardar el pedido: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}