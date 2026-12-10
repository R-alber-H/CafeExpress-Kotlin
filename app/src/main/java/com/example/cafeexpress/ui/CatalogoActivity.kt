package com.example.cafeexpress.ui

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.CatalogoProductoAdapter
import com.example.cafeexpress.model.ProductoCatalogo
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import com.example.cafeexpress.model.AlmacenCarrito
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth

class CatalogoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContentView(R.layout.activity_catalogo)

        val db = FirebaseFirestore.getInstance()

        // 1. Leer categoría del Intent
        val categoriaFirestore = intent.getStringExtra(EXTRA_CATEGORIA)
            .orEmpty()
            .trim()
            .lowercase(Locale.ROOT)
            .ifEmpty { "cafes" }

        // 2. Vincular vistas como val dentro de onCreate
        val rvProductosCatalogo = findViewById<RecyclerView>(R.id.rvProductosCatalogo)
        val progressCatalogo = findViewById<ProgressBar>(R.id.progressCatalogo)
        val txtEstadoCatalogo = findViewById<TextView>(R.id.txtEstadoCatalogo)
        val tvTituloCatalogo = findViewById<TextView>(R.id.tvTituloCatalogo)
        val btnRegresarCatalogo = findViewById<ImageView>(R.id.btnRegresarCatalogo)
        val auth = FirebaseAuth.getInstance()
        val prefs = getSharedPreferences("CredencialesApp", Context.MODE_PRIVATE)

        tvTituloCatalogo.text = obtenerTituloCategoria(categoriaFirestore)

        btnRegresarCatalogo.setOnClickListener {
            finish()
        }

        // 5. Lista y Adapter (pasando la lista requerida al constructor)
        val listaProductos = mutableListOf<ProductoCatalogo>()
        val adapter = CatalogoProductoAdapter(listaProductos) { producto ->
            val estaLogueado = prefs.getBoolean("is_logged", false) && auth.currentUser != null
            if (!estaLogueado) {
                Toast.makeText(
                    this,
                    "Inicia sesión para agregar productos y comprar",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, LoginActivity::class.java))
                return@CatalogoProductoAdapter
            }
            val agregado = AlmacenCarrito.agregarProducto(
                id = producto.id,
                nombre = producto.nombre,
                precio = producto.precio,
                imagen = producto.imagen
            )

            val mensaje = if (agregado) {
                "Producto agregado"
            } else {
                "Este producto ya está en tu carrito"
            }

            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        }

        rvProductosCatalogo.layoutManager = LinearLayoutManager(this)
        rvProductosCatalogo.adapter = adapter

        // 6. Consultar Firestore por categoría
        progressCatalogo.visibility = View.VISIBLE
        txtEstadoCatalogo.visibility = View.GONE
        rvProductosCatalogo.visibility = View.GONE

        db.collection("productos")
            .whereEqualTo("categoria", categoriaFirestore)
            .get()
            .addOnSuccessListener { snapshot ->
                progressCatalogo.visibility = View.GONE

                val productosObtenidos = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ProductoCatalogo::class.java)?.copy(
                        id = doc.id
                    )
                }

                if (productosObtenidos.isEmpty()) {
                    txtEstadoCatalogo.text = "No hay productos disponibles en esta categoría."
                    txtEstadoCatalogo.visibility = View.VISIBLE
                    rvProductosCatalogo.visibility = View.GONE
                } else {
                    listaProductos.clear()
                    listaProductos.addAll(productosObtenidos)
                    adapter.notifyDataSetChanged()
                    txtEstadoCatalogo.visibility = View.GONE
                    rvProductosCatalogo.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { exception ->
                progressCatalogo.visibility = View.GONE
                rvProductosCatalogo.visibility = View.GONE
                txtEstadoCatalogo.text = "Error al cargar los productos. Intenta nuevamente."
                txtEstadoCatalogo.visibility = View.VISIBLE
                Toast.makeText(
                    this,
                    "Error al consultar Firestore: ${exception.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun obtenerTituloCategoria(categoriaFirestore: String): String {
        return when (categoriaFirestore) {
            "cafes" -> "Cafés"
            "snacks" -> "Snacks"
            "postres" -> "Postres"
            else -> categoriaFirestore.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }
    }

    companion object {
        const val EXTRA_CATEGORIA = "categoria"
    }
}