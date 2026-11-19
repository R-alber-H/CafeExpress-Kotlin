package com.example.cafeexpress.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cafeexpress.R
import com.example.cafeexpress.model.ProductoCatalogo
import com.google.android.material.button.MaterialButton
import java.util.Locale

class CatalogoProductoAdapter(
    private var listaProductos: List<ProductoCatalogo>,
    private val onComprarClick: (ProductoCatalogo) -> Unit
) : RecyclerView.Adapter<CatalogoProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProducto: ImageView = view.findViewById(R.id.imgCatalogoProducto)
        val txtNombre: TextView = view.findViewById(R.id.txtCatalogoNombre)
        val txtDescripcion: TextView = view.findViewById(R.id.txtCatalogoDescripcion)
        val txtPuntuacion: TextView = view.findViewById(R.id.txtCatalogoPuntuacion)
        val txtPrecio: TextView = view.findViewById(R.id.txtCatalogoPrecio)
        val btnComprar: MaterialButton = view.findViewById(R.id.btnComprarCatalogo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_catalogo_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.txtNombre.text = producto.nombre
        holder.txtDescripcion.text = producto.descripcion
        holder.txtPuntuacion.text = "★ ${producto.puntuacion}"
        holder.txtPrecio.text = String.format(Locale.US, "S/ %.2f", producto.precio)

        Glide.with(holder.itemView.context)
            .load(producto.imagen)
            .placeholder(R.drawable.cafe1)
            .error(R.drawable.cafe1)
            .into(holder.imgProducto)

        holder.btnComprar.isEnabled = true
        holder.btnComprar.text = "Comprar"
        holder.btnComprar.setOnClickListener {
            onComprarClick(producto)
        }
    }

    override fun getItemCount(): Int = listaProductos.size

    fun actualizarLista(nuevaLista: List<ProductoCatalogo>) {
        listaProductos = nuevaLista
        notifyDataSetChanged()
    }
}