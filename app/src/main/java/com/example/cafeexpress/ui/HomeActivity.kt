package com.example.cafeexpress.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cafeexpress.R
import com.example.cafeexpress.adapter.ProductoAdapter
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

        val btnCategoriaCafes = findViewById<MaterialButton>(R.id.btnCategoriaCafes)
        val btnCategoriaSnacks = findViewById<MaterialButton>(R.id.btnCategoriaSnacks)
        val btnCategoriaPostres = findViewById<MaterialButton>(R.id.btnCategoriaPostres)

        configurarRecyclerViewProductos()
        is_logged(userIsLogged)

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

        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val btnPerfil = findViewById<ImageView>(R.id.btnPerfil)

        btnPerfil.setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        // 3. Asignamos el adaptador
        recycler.adapter = ProductoAdapter(listaDeProductos)
    }

    private fun is_logged(userIsLogged: Boolean) {
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val icPerfil = findViewById<ImageView>(R.id.btnPerfil)

        if (userIsLogged) {
            btnIniciarSesion.visibility = View.GONE
            icPerfil.visibility = View.VISIBLE
        } else {
            btnIniciarSesion.visibility = View.VISIBLE
            icPerfil.visibility = View.GONE
        }
    }
}