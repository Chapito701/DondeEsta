package com.example.dondeesta

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "objeto_id"
    }

    private lateinit var binding: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repositorio.init(applicationContext)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val objeto = Repositorio.porId(id)
        if (objeto == null) {
            Toast.makeText(this, "No se encontró el objeto", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnAtras.setOnClickListener { finish() }

        binding.tvNombre.text = objeto.nombre
        binding.tvDescripcion.text = objeto.descripcion
        binding.tvUbicacion.text = objeto.ubicacion
        binding.tvFecha.text = Util.tiempoRelativo(objeto.fecha).replaceFirstChar { it.uppercase() }
        binding.tvCategoria.text = objeto.categoria.uppercase()
        Util.cargarFoto(binding.imgFoto, objeto)

        val telefono = objeto.telefonoContacto.trim()
        binding.tvTelefonoContacto.text = if (telefono.isNotEmpty()) telefono else "No especificado"

        if (objeto.esPerdido) {
            binding.tvTipo.text = "PERDIDO"
            binding.tvTipo.setBackgroundResource(R.drawable.bg_tag_perdido)
            binding.tvTipo.setTextColor(ContextCompat.getColor(this, R.color.coral))
            binding.tvEtiquetaUbicacion.text = "Visto por última vez"
            binding.btnContactar.text = "Contactar al dueño"
        } else {
            binding.tvTipo.text = "ENCONTRADO"
            binding.tvTipo.setBackgroundResource(R.drawable.bg_tag_encontrado)
            binding.tvTipo.setTextColor(ContextCompat.getColor(this, R.color.teal))
            binding.tvEtiquetaUbicacion.text = "Encontrado en"
            binding.btnContactar.text = "Es mío, contactar"
        }

        binding.btnContactar.setOnClickListener {
            if (telefono.isEmpty()) {
                Toast.makeText(this, "Este reporte no tiene teléfono; usa el correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            AlertDialog.Builder(this)
                .setTitle("Contactar ($telefono)")
                .setItems(arrayOf("Abrir WhatsApp", "Llamar por teléfono")) { _, which ->
                    when (which) {
                        0 -> abrirWhatsApp(telefono, objeto.nombre)
                        1 -> abrirLlamada(telefono)
                    }
                }
                .show()
        }

        binding.btnCorreo.setOnClickListener {
            val correo = Intent(Intent.ACTION_SENDTO)
            correo.data = Uri.parse("mailto:")
            if (objeto.autor.contains("@")) {
                correo.putExtra(Intent.EXTRA_EMAIL, arrayOf(objeto.autor))
            }
            correo.putExtra(Intent.EXTRA_SUBJECT, "¿Dónde Está?: ${objeto.nombre}")
            correo.putExtra(
                Intent.EXTRA_TEXT,
                "Hola, vi tu reporte de \"${objeto.nombre}\" en ¿Dónde Está? y me gustaría ponerme en contacto contigo."
            )
            try {
                startActivity(Intent.createChooser(correo, "Contactar con"))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "No hay una app de correo instalada", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnResuelto.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Marcar como resuelto")
                .setMessage("El reporte se eliminará de la lista. ¿Continuar?")
                .setPositiveButton("Sí") { _, _ ->
                    Repositorio.eliminar(applicationContext, objeto.id)
                    Toast.makeText(this, "¡Qué bueno! Reporte cerrado", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun abrirLlamada(telefono: String) {
        val limpio = telefono.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$limpio"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se puede abrir el marcador telefónico", Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirWhatsApp(telefono: String, nombreObjeto: String) {
        val digitos = telefono.filter { it.isDigit() }
        val numeroConLada = if (digitos.length == 10) "52$digitos" else digitos
        val mensaje = Uri.encode(
            "Hola, vi tu reporte de \"$nombreObjeto\" en ¿Dónde Está? y quiero comunicarme contigo."
        )
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$numeroConLada?text=$mensaje"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}