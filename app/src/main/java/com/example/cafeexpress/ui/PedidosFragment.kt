package com.example.cafeexpress.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.PedidoAdapter
import com.example.cafeexpress.model.Pedido
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PedidosFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: PedidoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pedidos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()

        val progressPedidos = view.findViewById<ProgressBar>(R.id.progressPedidos)
        val tvEstadoVacioPedidos = view.findViewById<TextView>(R.id.tvEstadoVacioPedidos)
        val rvPedidosAdmin = view.findViewById<RecyclerView>(R.id.rvPedidosAdmin)

        adapter = PedidoAdapter(emptyList()) { pedido, nuevoEstado ->
            actualizarEstadoPedido(pedido.id, nuevoEstado, progressPedidos)
        }

        rvPedidosAdmin.layoutManager = LinearLayoutManager(requireContext())
        rvPedidosAdmin.adapter = adapter

        cargarPedidos(progressPedidos, tvEstadoVacioPedidos, rvPedidosAdmin)
    }

    private fun cargarPedidos(
        progressPedidos: ProgressBar,
        tvEstadoVacioPedidos: TextView,
        rvPedidosAdmin: RecyclerView
    ) {
        progressPedidos.visibility = View.VISIBLE
        tvEstadoVacioPedidos.visibility = View.GONE

        db.collection("pedidos")
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                progressPedidos.visibility = View.GONE
                val pedidos = snapshot.documents.mapNotNull { doc ->
                    val cantidad = (doc.getLong("cantidadProductos") ?: 0L).toInt()
                    val total = doc.getDouble("total") ?: 0.0
                    val estado = doc.getString("estado") ?: "recibido"
                    val tipoEntrega = doc.getString("tipoEntrega") ?: "recojo"
                    val direccion = doc.getString("direccionEntrega") ?: ""
                    Pedido(
                        id = doc.id,
                        cantidadProductos = cantidad,
                        total = total,
                        estado = estado,
                        tipoEntrega = tipoEntrega,
                        direccionEntrega = direccion
                    )
                }

                if (pedidos.isEmpty()) {
                    tvEstadoVacioPedidos.visibility = View.VISIBLE
                    rvPedidosAdmin.visibility = View.GONE
                } else {
                    tvEstadoVacioPedidos.visibility = View.GONE
                    rvPedidosAdmin.visibility = View.VISIBLE
                    adapter.actualizarLista(pedidos)
                }
            }
            .addOnFailureListener { e ->
                progressPedidos.visibility = View.GONE
                tvEstadoVacioPedidos.text = "Error al cargar pedidos: ${e.localizedMessage}"
                tvEstadoVacioPedidos.visibility = View.VISIBLE
            }
    }

    private fun actualizarEstadoPedido(
        pedidoId: String,
        nuevoEstado: String,
        progressPedidos: ProgressBar
    ) {
        if (pedidoId.isBlank()) return
        progressPedidos.visibility = View.VISIBLE

        db.collection("pedidos")
            .document(pedidoId)
            .update("estado", nuevoEstado)
            .addOnSuccessListener {
                Toast.makeText(
                    requireContext(),
                    "Estado actualizado a $nuevoEstado",
                    Toast.LENGTH_SHORT
                ).show()
                view?.let { root ->
                    val tvVacio = root.findViewById<TextView>(R.id.tvEstadoVacioPedidos)
                    val rv = root.findViewById<RecyclerView>(R.id.rvPedidosAdmin)
                    cargarPedidos(progressPedidos, tvVacio, rv)
                }
            }
            .addOnFailureListener { e ->
                progressPedidos.visibility = View.GONE
                Toast.makeText(
                    requireContext(),
                    "No se pudo actualizar: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}