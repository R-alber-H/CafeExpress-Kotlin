package com.example.cafeexpress.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.model.Pedido
import java.util.Locale

class MisPedidoAdapter(
    private var listaPedidos: List<Pedido>
) : RecyclerView.Adapter<MisPedidoAdapter.MisPedidoViewHolder>() {

    class MisPedidoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtClientePedidoId: TextView = view.findViewById(R.id.txtClientePedidoId)
        val txtClientePedidoDetalle: TextView = view.findViewById(R.id.txtClientePedidoDetalle)
        val txtClientePedidoTotal: TextView = view.findViewById(R.id.txtClientePedidoTotal)
        val txtClientePedidoEstado: TextView = view.findViewById(R.id.txtClientePedidoEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MisPedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido_cliente, parent, false)
        return MisPedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MisPedidoViewHolder, position: Int) {
        val pedido = listaPedidos[position]

        holder.txtClientePedidoId.text = "Pedido #${pedido.id}"
        val entregaTexto = if (pedido.tipoEntrega == "direccion" && pedido.direccionEntrega.isNotBlank()) {
            "Entrega: ${pedido.direccionEntrega}"
        } else {
            "Recojo en tienda"
        }

        holder.txtClientePedidoDetalle.text = "Productos: ${pedido.cantidadProductos}  •  $entregaTexto"
        holder.txtClientePedidoTotal.text = String.format(Locale.US, "Total: S/ %.2f", pedido.total)
        holder.txtClientePedidoEstado.text = "Estado: ${pedido.estado}"
    }

    override fun getItemCount(): Int = listaPedidos.size

    fun actualizarLista(nuevaLista: List<Pedido>) {
        listaPedidos = nuevaLista
        notifyDataSetChanged()
    }
}