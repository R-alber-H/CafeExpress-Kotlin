package com.example.cafeexpress.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.model.Pedido
import com.google.android.material.button.MaterialButton
import java.util.Locale

class PedidoAdapter(
    private var listaPedidos: List<Pedido>,
    private val onCambiarEstadoClick: (Pedido, String) -> Unit
) : RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder>() {

    class PedidoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtPedidoId: TextView = view.findViewById(R.id.txtPedidoId)
        val txtPedidoCantidad: TextView = view.findViewById(R.id.txtPedidoCantidad)
        val txtPedidoTotal: TextView = view.findViewById(R.id.txtPedidoTotal)
        val txtPedidoEstado: TextView = view.findViewById(R.id.txtPedidoEstado)
        val btnMarcarEntregado: MaterialButton = view.findViewById(R.id.btnMarcarEntregado)
        val btnMarcarCancelado: MaterialButton = view.findViewById(R.id.btnMarcarCancelado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = listaPedidos[position]

        holder.txtPedidoId.text = "Pedido #${pedido.id}"
        val entregaTexto = if (pedido.tipoEntrega == "direccion" && pedido.direccionEntrega.isNotBlank()) {
            "Entrega: ${pedido.direccionEntrega}"
        } else {
            "Recojo en tienda"
        }
        holder.txtPedidoCantidad.text = "Productos: ${pedido.cantidadProductos}  •  $entregaTexto"
        holder.txtPedidoTotal.text = String.format(Locale.US, "Total: S/ %.2f", pedido.total)
        holder.txtPedidoEstado.text = "Estado: ${pedido.estado}"

        holder.btnMarcarEntregado.setOnClickListener {
            onCambiarEstadoClick(pedido, "entregado")
        }

        holder.btnMarcarCancelado.setOnClickListener {
            onCambiarEstadoClick(pedido, "cancelado")
        }
    }

    override fun getItemCount(): Int = listaPedidos.size

    fun actualizarLista(nuevaLista: List<Pedido>) {
        listaPedidos = nuevaLista
        notifyDataSetChanged()
    }
}