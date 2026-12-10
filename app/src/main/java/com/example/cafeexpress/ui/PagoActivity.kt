package com.example.cafeexpress.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeexpress.R
import com.example.cafeexpress.model.AlmacenCarrito
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class PagoActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private val metodosPago = listOf("Tarjeta", "Yape", "Plin", "Efectivo")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pago)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val btnRegresarPago = findViewById<ImageView>(R.id.btnRegresarPago)
        val tilMetodoPago = findViewById<TextInputLayout>(R.id.tilMetodoPago)
        val actvMetodoPago = findViewById<AutoCompleteTextView>(R.id.actvMetodoPago)
        val tvResumenEntregaPago = findViewById<TextView>(R.id.tvResumenEntregaPago)
        val tvResumenMontoPago = findViewById<TextView>(R.id.tvResumenMontoPago)
        val btnFinalizarPedido = findViewById<MaterialButton>(R.id.btnFinalizarPedido)

        btnRegresarPago.setOnClickListener {
            finish()
        }

        val cantidadProductos = intent.getIntExtra(EXTRA_CANTIDAD_PRODUCTOS, 0)
        val totalPedido = intent.getDoubleExtra(EXTRA_TOTAL_PEDIDO, 0.0)
        val tipoEntrega = intent.getStringExtra(EXTRA_TIPO_ENTREGA).orEmpty()
        val direccionEntrega = intent.getStringExtra(EXTRA_DIRECCION_ENTREGA).orEmpty()

        val textoEntrega = if (tipoEntrega == "direccion" && direccionEntrega.isNotBlank()) {
            "Entrega: $direccionEntrega"
        } else {
            "Entrega: Recojo en tienda"
        }

        tvResumenEntregaPago.text = "Productos: $cantidadProductos · $textoEntrega"
        tvResumenMontoPago.text = String.format(Locale.US, "Total a pagar: S/ %.2f", totalPedido)

        val adapterMetodos = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            metodosPago
        )
        actvMetodoPago.setAdapter(adapterMetodos)
        actvMetodoPago.setOnItemClickListener { _, _, _, _ ->
            tilMetodoPago.error = null
        }

        btnFinalizarPedido.setOnClickListener {
            val metodoSeleccionado = actvMetodoPago.text?.toString()?.trim().orEmpty()
            if (metodoSeleccionado !in metodosPago) {
                tilMetodoPago.error = "Selecciona un método de pago"
                return@setOnClickListener
            }

            tilMetodoPago.error = null
            guardarPedidoConPago(
                cantidadProductos = cantidadProductos,
                total = totalPedido,
                tipoEntrega = if (tipoEntrega == "direccion") "direccion" else "recojo",
                direccionEntrega = if (tipoEntrega == "direccion") direccionEntrega else "",
                metodoPago = metodoSeleccionado.lowercase(Locale.ROOT),
                btnFinalizarPedido = btnFinalizarPedido
            )
        }
    }

    private fun guardarPedidoConPago(
        cantidadProductos: Int,
        total: Double,
        tipoEntrega: String,
        direccionEntrega: String,
        metodoPago: String,
        btnFinalizarPedido: MaterialButton
    ) {
        btnFinalizarPedido.isEnabled = false

        val nuevoDocRef = db.collection("pedidos").document()
        val userId = auth.currentUser?.uid ?: ""

        val pedidoData = hashMapOf(
            "id" to nuevoDocRef.id,
            "cantidadProductos" to cantidadProductos,
            "total" to total,
            "estado" to "recibido",
            "tipoEntrega" to tipoEntrega,
            "direccionEntrega" to direccionEntrega,
            "metodoPago" to metodoPago,
            "uidCliente" to userId,
            "fechaCreacion" to FieldValue.serverTimestamp()
        )

        nuevoDocRef.set(pedidoData)
            .addOnSuccessListener {
                AlmacenCarrito.vaciarCarrito()
                Toast.makeText(this, "¡Pedido confirmado y enviado!", Toast.LENGTH_LONG).show()
                val intentHome = Intent(this, HomeActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intentHome)
                finish()
            }
            .addOnFailureListener { e ->
                btnFinalizarPedido.isEnabled = true
                Toast.makeText(
                    this,
                    "No se pudo guardar el pedido: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    companion object {
        const val EXTRA_CANTIDAD_PRODUCTOS = "extra_cantidad_productos"
        const val EXTRA_TOTAL_PEDIDO = "extra_total_pedido"
        const val EXTRA_TIPO_ENTREGA = "extra_tipo_entrega"
        const val EXTRA_DIRECCION_ENTREGA = "extra_direccion_entrega"
    }
}