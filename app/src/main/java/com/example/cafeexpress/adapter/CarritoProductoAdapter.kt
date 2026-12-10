package com.example.cafeexpress.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeexpress.R
import com.example.cafeexpress.model.ProductoCarrito
import com.google.android.material.button.MaterialButton
import java.util.Locale

class CarritoProductoAdapter(
    private var listaProductos: List<ProductoCarrito>,
    private val onQuitarClick: (ProductoCarrito) -> Unit
) : RecyclerView.Adapter<CarritoProductoAdapter.CarritoViewHolder>() {

    class CarritoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProducto: ImageView = view.findViewById(R.id.imgCarritoProducto)
        val txtNombre: TextView = view.findViewById(R.id.txtCarritoNombre)
        val txtCantidad: TextView = view.findViewById(R.id.txtCarritoCantidad)
        val txtPrecio: TextView = view.findViewById(R.id.txtCarritoPrecio)
        val btnQuitar: MaterialButton = view.findViewById(R.id.btnQuitarCarrito)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarritoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carrito, parent, false)
        return CarritoViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarritoViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.txtNombre.text = producto.nombre
        holder.txtCantidad.text = "Cantidad: ${producto.cantidad}"
        holder.txtPrecio.text = String.format(Locale.US, "S/ %.2f", producto.precio)

        Glide.with(holder.itemView.context)
            .load(producto.imagen)
            .placeholder(R.drawable.cafe1)
            .error(R.drawable.cafe1)
            .into(holder.imgProducto)

        holder.btnQuitar.setOnClickListener {
            onQuitarClick(producto)
        }
    }

    override fun getItemCount(): Int = listaProductos.size

    fun actualizarLista(nuevaLista: List<ProductoCarrito>) {
        listaProductos = nuevaLista
        notifyDataSetChanged()
    }
}