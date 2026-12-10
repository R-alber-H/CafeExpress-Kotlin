package com.example.cafeexpress.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.MisPedidoAdapter
import com.example.cafeexpress.model.Pedido
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MisPedidosActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: MisPedidoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_pedidos)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val btnRegresarMisPedidos = findViewById<ImageView>(R.id.btnRegresarMisPedidos)
        val progressMisPedidos = findViewById<ProgressBar>(R.id.progressMisPedidos)
        val tvEstadoVacioMisPedidos = findViewById<TextView>(R.id.tvEstadoVacioMisPedidos)
        val rvMisPedidos = findViewById<RecyclerView>(R.id.rvMisPedidos)

        btnRegresarMisPedidos.setOnClickListener {
            finish()
        }

        adapter = MisPedidoAdapter(emptyList())
        rvMisPedidos.layoutManager = LinearLayoutManager(this)
        rvMisPedidos.adapter = adapter

        cargarMisPedidos(progressMisPedidos, tvEstadoVacioMisPedidos, rvMisPedidos)
    }

    private fun cargarMisPedidos(
        progressBar: ProgressBar,
        tvVacio: TextView,
        recyclerView: RecyclerView
    ) {
        val userId = auth.currentUser?.uid
        if (userId.isNullOrBlank()) {
            tvVacio.text = "Inicia sesión para ver tus pedidos."
            tvVacio.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            return
        }

        progressBar.visibility = View.VISIBLE
        tvVacio.visibility = View.GONE

        db.collection("pedidos")
            .whereEqualTo("uidCliente", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                progressBar.visibility = View.GONE

                val pedidosOrdenados = snapshot.documents
                    .sortedByDescending { it.getTimestamp("fechaCreacion")?.toDate()?.time ?: 0L }
                    .map { doc ->
                        Pedido(
                            id = doc.id,
                            cantidadProductos = (doc.getLong("cantidadProductos") ?: 0L).toInt(),
                            total = doc.getDouble("total") ?: 0.0,
                            estado = doc.getString("estado") ?: "recibido",
                            tipoEntrega = doc.getString("tipoEntrega") ?: "recojo",
                            direccionEntrega = doc.getString("direccionEntrega") ?: ""
                        )
                    }

                if (pedidosOrdenados.isEmpty()) {
                    tvVacio.text = "Aún no tienes pedidos registrados."
                    tvVacio.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvVacio.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.actualizarLista(pedidosOrdenados)
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                tvVacio.text = "Error al cargar tus pedidos: ${e.localizedMessage}"
                tvVacio.visibility = View.VISIBLE
            }
    }
}