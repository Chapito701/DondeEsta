package com.example.dondeesta

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.ActivityReporteBinding
import org.json.JSONArray
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.random.Random

class ReporteActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TIPO = "tipo"
    }

    private data class SugerenciaDireccion(
        val textoFormateado: String,
        val latitud: Double,
        val longitud: Double
    )

    private lateinit var binding: ActivityReporteBinding
    private var tipo: String = Repositorio.PERDIDO
    private var fotoPath: String? = null
    private var latitudActual: Double = 20.8819 + (Random.nextDouble() - 0.5) * 0.008
    private var longitudActual: Double = -103.8356 + (Random.nextDouble() - 0.5) * 0.008
    private var ultimaDireccionElegida: String? = null

    private val handler = Handler(Looper.getMainLooper())
    private var busquedaRunnable: Runnable? = null
    private var dialogSugerencias: AlertDialog? = null

    private val selectorFoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                val ruta = guardarFoto(uri)
                if (ruta != null) {
                    fotoPath = ruta
                    binding.imgPreview.setImageBitmap(BitmapFactory.decodeFile(ruta))
                    binding.imgPreview.visibility = View.VISIBLE
                    binding.grupoFoto.visibility = View.GONE
                } else {
                    Toast.makeText(this, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private val permisoUbicacion =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
            if (resultado.values.any { it }) {
                obtenerUbicacion()
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado. Escríbela manualmente.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repositorio.init(applicationContext)
        binding = ActivityReporteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tipo = intent.getStringExtra(EXTRA_TIPO) ?: Repositorio.PERDIDO
        binding.tvTituloReporte.text =
            if (tipo == Repositorio.PERDIDO) "Reportar Objeto Perdido" else "Reportar Objeto Encontrado"

        val perfilActual = Repositorio.obtenerPerfil(this)
        if (!perfilActual?.telefono.isNullOrBlank()) {
            binding.etTelefonoReporte.setText(perfilActual?.telefono)
        }

        configurarAutocompletadoUbicacion()

        binding.btnAtras.setOnClickListener { finish() }
        binding.boxFoto.setOnClickListener { selectorFoto.launch("image/*") }

        binding.btnUbicacion.setOnClickListener {
            permisoUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        binding.btnPublicar.setOnClickListener { publicar() }
    }

    override fun onDestroy() {
        busquedaRunnable?.let { handler.removeCallbacks(it) }
        dialogSugerencias?.dismiss()
        super.onDestroy()
    }

    private fun configurarAutocompletadoUbicacion() {
        binding.etUbicacion.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                val texto = s?.toString()?.trim().orEmpty()
                busquedaRunnable?.let { handler.removeCallbacks(it) }

                if (texto == ultimaDireccionElegida) {
                    return
                }
                ultimaDireccionElegida = null

                if (texto.length < 4) {
                    return
                }

                busquedaRunnable = Runnable {
                    buscarSugerenciasDomicilio(texto)
                }
                handler.postDelayed(busquedaRunnable!!, 550L)
            }
        })
    }

    private fun buscarSugerenciasDomicilio(consulta: String) {
        Thread {
            val sugerencias = consultarNominatim(consulta)
            runOnUiThread {
                if (isFinishing || isDestroyed || sugerencias.isEmpty()) return@runOnUiThread
                if (binding.etUbicacion.text.toString().trim() != consulta) return@runOnUiThread

                dialogSugerencias?.dismiss()
                val opciones = sugerencias.map { it.textoFormateado }.toTypedArray()

                dialogSugerencias = AlertDialog.Builder(this)
                    .setTitle("Elige el domicilio")
                    .setItems(opciones) { _, index ->
                        val elegida = sugerencias[index]
                        ultimaDireccionElegida = elegida.textoFormateado
                        latitudActual = elegida.latitud
                        longitudActual = elegida.longitud
                        binding.etUbicacion.setText(elegida.textoFormateado)
                        binding.etUbicacion.setSelection(elegida.textoFormateado.length)
                    }
                    .setNegativeButton("Seguir escribiendo", null)
                    .show()
            }
        }.start()
    }

    private fun consultarNominatim(consulta: String): List<SugerenciaDireccion> {
        return try {
            val consultaConContexto = if (
                consulta.contains("jalisco", ignoreCase = true) ||
                consulta.contains("tequila", ignoreCase = true) ||
                consulta.contains("méxico", ignoreCase = true) ||
                consulta.contains("mexico", ignoreCase = true)
            ) {
                consulta
            } else {
                "$consulta, Tequila, Jalisco, México"
            }

            val codificada = URLEncoder.encode(consultaConContexto, "UTF-8")
            val urlStr =
                "https://nominatim.openstreetmap.org/search?q=$codificada&format=json&addressdetails=1&countrycodes=mx&limit=6"

            val conexion = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "DondeEstaApp/1.0 (${packageName})")
                setRequestProperty("Accept-Language", "es")
            }

            val respuesta = conexion.inputStream.use { input ->
                BufferedReader(InputStreamReader(input)).use { reader ->
                    reader.readText()
                }
            }
            conexion.disconnect()

            val arr = JSONArray(respuesta)
            val lista = mutableListOf<SugerenciaDireccion>()
            val vistos = mutableSetOf<String>()

            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val lat = item.optDouble("lat", Double.NaN)
                val lon = item.optDouble("lon", Double.NaN)
                if (lat.isNaN() || lon.isNaN()) continue

                val addr = item.optJSONObject("address")
                val calle = addr?.optString("road").orEmpty().ifBlank {
                    addr?.optString("pedestrian").orEmpty()
                }.ifBlank {
                    addr?.optString("footway").orEmpty()
                }
                val numero = addr?.optString("house_number").orEmpty()
                val ciudad = addr?.optString("city").orEmpty()
                    .ifBlank { addr?.optString("town").orEmpty() }
                    .ifBlank { addr?.optString("village").orEmpty() }
                    .ifBlank { addr?.optString("municipality").orEmpty() }
                val estado = addr?.optString("state").orEmpty()

                val calleYNumero = listOf(calle.trim(), numero.trim())
                    .filter { it.isNotEmpty() }
                    .joinToString(" ")

                val formateado = when {
                    calleYNumero.isNotEmpty() && ciudad.isNotEmpty() && estado.isNotEmpty() ->
                        "$calleYNumero, $ciudad, $estado"
                    calleYNumero.isNotEmpty() && ciudad.isNotEmpty() ->
                        "$calleYNumero, $ciudad"
                    else -> {
                        val display = item.optString("display_name")
                        val partes = display.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        partes.take(3).joinToString(", ")
                    }
                }

                if (formateado.isNotBlank() && vistos.add(formateado)) {
                    lista.add(SugerenciaDireccion(formateado, lat, lon))
                }
            }

            lista
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun publicar() {
        val nombre = binding.etNombre.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val ubicacion = binding.etUbicacion.text.toString().trim()
        val telefono = binding.etTelefonoReporte.text.toString().trim()

        if (nombre.isEmpty()) {
            binding.etNombre.error = "Escribe qué objeto es"
            Toast.makeText(this, "Falta el nombre del objeto", Toast.LENGTH_SHORT).show()
            return
        }
        if (ubicacion.isEmpty()) {
            binding.etUbicacion.error = "Escribe la ubicación"
            Toast.makeText(this, "Falta la ubicación aproximada", Toast.LENGTH_SHORT).show()
            return
        }

        if (ultimaDireccionElegida != ubicacion) {
            Thread {
                val coincidencia = consultarNominatim(ubicacion).firstOrNull()
                runOnUiThread {
                    if (coincidencia != null) {
                        latitudActual = coincidencia.latitud
                        longitudActual = coincidencia.longitud
                    }
                    guardarReporteEnRepositorio(nombre, descripcion, ubicacion, telefono)
                }
            }.start()
        } else {
            guardarReporteEnRepositorio(nombre, descripcion, ubicacion, telefono)
        }
    }

    private fun guardarReporteEnRepositorio(
        nombre: String,
        descripcion: String,
        ubicacion: String,
        telefono: String
    ) {
        val categoria = when (binding.chipGroupCat.checkedChipId) {
            R.id.chipCatMascotas -> "Mascotas"
            R.id.chipCatLlaves -> "Llaves"
            R.id.chipCatTecnologia -> "Tecnología"
            else -> "Otros"
        }

        val perfil = Repositorio.obtenerPerfil(this)
        val telefonoFinal = if (telefono.isNotEmpty()) telefono else perfil?.telefono.orEmpty()

        val ahora = System.currentTimeMillis()
        val objeto = Objeto(
            id = ahora,
            nombre = nombre,
            descripcion = if (descripcion.isEmpty()) "Sin descripción" else descripcion,
            categoria = categoria,
            tipo = tipo,
            ubicacion = ubicacion,
            fecha = ahora,
            fotoPath = fotoPath,
            x = 0.05f + Random.nextFloat() * 0.85f,
            y = 0.05f + Random.nextFloat() * 0.85f,
            latitud = latitudActual,
            longitud = longitudActual,
            autor = Repositorio.usuario(this) ?: "anónimo",
            telefonoContacto = telefonoFinal
        )
        Repositorio.agregar(applicationContext, objeto)
        Toast.makeText(this, "¡Reporte publicado!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun guardarFoto(uri: Uri): String? {
        return try {
            val medidas = BitmapFactory.Options()
            medidas.inJustDecodeBounds = true
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }

            var muestra = 1
            while (medidas.outWidth / muestra > 1200) muestra *= 2

            val opciones = BitmapFactory.Options()
            opciones.inSampleSize = muestra
            val bmp: Bitmap? = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opciones)
            }
            if (bmp == null) {
                null
            } else {
                val archivo = File(filesDir, "foto_${System.currentTimeMillis()}.jpg")
                FileOutputStream(archivo).use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                archivo.absolutePath
            }
        } catch (e: Exception) {
            null
        }
    }

    @SuppressLint("MissingPermission")
    private fun obtenerUbicacion() {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var mejor: Location? = null
        for (proveedor in lm.getProviders(true)) {
            try {
                val loc = lm.getLastKnownLocation(proveedor) ?: continue
                val actual = mejor
                if (actual == null || loc.accuracy < actual.accuracy) mejor = loc
            } catch (e: SecurityException) {
                // proveedor no permitido con este permiso; se ignora
            }
        }
        val ubicacion = mejor
        if (ubicacion == null) {
            Toast.makeText(this, "No se pudo obtener la ubicación. Escríbela manualmente.", Toast.LENGTH_LONG).show()
            return
        }

        latitudActual = ubicacion.latitude
        longitudActual = ubicacion.longitude
        Toast.makeText(this, "Buscando dirección...", Toast.LENGTH_SHORT).show()
        Thread {
            val texto: String? = try {
                val dirs = Geocoder(this, Locale.getDefault()).getFromLocation(latitudActual, longitudActual, 1)
                dirs?.firstOrNull()?.let { d ->
                    val calleNum = listOfNotNull(d.thoroughfare, d.subThoroughfare).joinToString(" ").trim()
                    val ciudad = d.locality.orEmpty().trim()
                    val estado = d.adminArea.orEmpty().trim()
                    if (calleNum.isNotEmpty() && ciudad.isNotEmpty() && estado.isNotEmpty()) {
                        "$calleNum, $ciudad, $estado"
                    } else {
                        listOfNotNull(d.locality, d.adminArea).joinToString(", ")
                    }
                }
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                val textoFinal = if (texto.isNullOrBlank()) {
                    String.format(Locale.US, "%.4f, %.4f", latitudActual, longitudActual)
                } else {
                    texto
                }
                ultimaDireccionElegida = textoFinal
                binding.etUbicacion.setText(textoFinal)
            }
        }.start()
    }
}