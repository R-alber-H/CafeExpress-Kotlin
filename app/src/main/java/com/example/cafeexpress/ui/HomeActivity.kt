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
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

class HomeActivity : AppCompatActivity() {

    private var categoriaBannerClima: String = "cafes"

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
        val btnBannerOrder1 = findViewById<MaterialButton>(R.id.btnBannerOrder1)

        val tvContadorCarrito = findViewById<TextView>(R.id.tvContadorCarrito)

        configurarRecyclerViewProductos()
        is_logged(userIsLogged, mostrarCarrito)
        cargarClimaBanner()

        btnBannerOrder1.setOnClickListener {
            val intent = Intent(this, CatalogoActivity::class.java)
            intent.putExtra(CatalogoActivity.EXTRA_CATEGORIA, categoriaBannerClima)
            startActivity(intent)
        }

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
            startActivity(intent)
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

    private fun cargarClimaBanner() {
        val txtBannerHorario1 = findViewById<TextView>(R.id.txtBannerHorario1)
        val txtBannerTitulo1 = findViewById<TextView>(R.id.txtBannerTitulo1)

        Thread {
            var connection: HttpURLConnection? = null
            try {
                val url = URL("https://api.open-meteo.com/v1/forecast?latitude=-12.0464&longitude=-77.0428&current=temperature_2m")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = reader.use { it.readText() }
                    val json = JSONObject(response)
                    val temp = json.getJSONObject("current").getDouble("temperature_2m")
                    val tempRedondeada = temp.roundToInt()

                    val mensajeCafe = if (temp < 21.0) {
                        "El clima perfecto para\nuna taza de café"
                    } else {
                        "Buen clima para\nun café o snack"
                    }
                    categoriaBannerClima = if (temp < 21.0) "cafes" else "snacks"

                    runOnUiThread {
                        txtBannerHorario1.text = String.format(Locale.US, "Lima · %d°C ahora", tempRedondeada)
                        txtBannerTitulo1.text = mensajeCafe
                    }
                } else {
                    runOnUiThread {
                        txtBannerHorario1.text = "Clima en Lima"
                        txtBannerTitulo1.text = "El clima perfecto para\nuna taza de café"
                    }
                }
            } catch (_: Exception) {
                runOnUiThread {
                    txtBannerHorario1.text = "Clima en Lima"
                    txtBannerTitulo1.text = "El clima perfecto para\nuna taza de café"
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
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