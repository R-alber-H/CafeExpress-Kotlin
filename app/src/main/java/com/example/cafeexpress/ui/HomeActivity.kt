package com.example.cafeexpress.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.ProductoAdapter
import com.example.cafeexpress.model.AlmacenCarrito
import com.example.cafeexpress.model.DatosProductos
import com.google.android.material.button.MaterialButton

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        val logonav = findViewById<ImageView>(R.id.imgLogoNav)
        val sharedPreferences = getSharedPreferences("CredencialesApp", Context.MODE_PRIVATE)
        val userIsLogged = sharedPreferences.getBoolean("is_logged", false)
        val userRol = sharedPreferences.getString("user_rol", "cliente") ?: "cliente"
        val mostrarCarrito = userIsLogged && userRol == "cliente"

        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val btnPerfil = findViewById<ImageView>(R.id.btnPerfil)
        val btnCarrito = findViewById<ImageView>(R.id.btnCarritoHome)

        val btnCategoriaCafes = findViewById<MaterialButton>(R.id.btnCategoriaCafes)
        val btnCategoriaSnacks = findViewById<MaterialButton>(R.id.btnCategoriaSnacks)
        val btnCategoriaPostres = findViewById<MaterialButton>(R.id.btnCategoriaPostres)

        val tvContadorCarrito = findViewById<TextView>(R.id.tvContadorCarrito)


        configurarRecyclerViewProductos()
        is_logged(userIsLogged, mostrarCarrito)

        logonav.setOnClickListener {
            val intent = Intent(this, UbicacionActivity::class.java)
            startActivity(intent)
        }

        btnCategoriaCafes.setOnClickListener {
            val intent = Intent(this, CatalogoActivity::class.java)
            intent.putExtra(CatalogoActivity.EXTRA_CATEGORIA, "cafes")
            startActivity(intent)
        }

        btnCategoriaSnacks.setOnClickListener {
            val intent = Intent(this, CatalogoActivity::class.java)
            intent.putExtra(CatalogoActivity.EXTRA_CATEGORIA, "snacks")
            startActivity(intent)
        }

        btnCategoriaPostres.setOnClickListener {
            val intent = Intent(this, CatalogoActivity::class.java)
            intent.putExtra(CatalogoActivity.EXTRA_CATEGORIA, "postres")
            startActivity(intent)
        }

        btnPerfil.setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        btnCarrito.setOnClickListener {
            val intent = Intent(this, CarritoActivity::class.java)
            startActivity((intent))
        }

        AlmacenCarrito.productos.observe(this) { productos ->
            val cantidad = productos.size
            if (mostrarCarrito && cantidad > 0) {
                tvContadorCarrito.text = cantidad.toString()
                tvContadorCarrito.visibility = View.VISIBLE
            } else {
                tvContadorCarrito.visibility = View.GONE
            }
        }
    }

    private fun configurarRecyclerViewProductos() {
        val recycler = findViewById<RecyclerView>(R.id.recyclerProductos)

        // 1. Configuramos el diseño horizontal
        recycler.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        // Obtenemos los productos
        val fuenteDeDatos = DatosProductos()
        val listaDeProductos = fuenteDeDatos.obtenerProductosPopulares()



        // 3. Asignamos el adaptador
        recycler.adapter = ProductoAdapter(listaDeProductos)
    }

    private fun is_logged(userIsLogged: Boolean, mostrarCarrito: Boolean) {
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val icPerfil = findViewById<ImageView>(R.id.btnPerfil)
        val btnCarritoHome = findViewById<ImageView>(R.id.btnCarritoHome)
        val tvContadorCarrito = findViewById<TextView>(R.id.tvContadorCarrito)

        if (userIsLogged) {
            btnIniciarSesion.visibility = View.GONE
            icPerfil.visibility = View.VISIBLE
        } else {
            btnIniciarSesion.visibility = View.VISIBLE
            icPerfil.visibility = View.GONE
        }

        if (mostrarCarrito) {
            btnCarritoHome.visibility = View.VISIBLE
            val cantidad = AlmacenCarrito.productos.value?.size ?: 0
            tvContadorCarrito.text = cantidad.toString()
            tvContadorCarrito.visibility = if (cantidad > 0) View.VISIBLE else View.GONE
        } else {
            btnCarritoHome.visibility = View.GONE
            tvContadorCarrito.visibility = View.GONE
        }
    }
}