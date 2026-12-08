package com.example.dondeesta

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var modoRegistro = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repositorio.init(applicationContext)

        if (Repositorio.usuario(this) != null) {
            irAPrincipal()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        actualizarModoUi()

        binding.tvCrearCuenta.setOnClickListener {
            modoRegistro = !modoRegistro
            actualizarModoUi()
        }

        binding.btnEntrar.setOnClickListener {
            val usuario = binding.etUsuario.text.toString().trim()
            val clave = binding.etClave.text.toString()

            if (usuario.isEmpty() || clave.isEmpty()) {
                Toast.makeText(this, "Completa tu correo/usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (clave.length < 4) {
                Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (modoRegistro) {
                val nombre = binding.etNombreRegistro.text.toString().trim()
                val telefono = binding.etTelefonoRegistro.text.toString().trim()
                if (nombre.isEmpty() || telefono.length < 7) {
                    Toast.makeText(this, "Ingresa tu nombre y un teléfono válido", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val resultado = Repositorio.crearCuenta(this, nombre, usuario, telefono, clave)
                resultado.onSuccess {
                    Toast.makeText(this, "Cuenta creada. ¡Bienvenido, ${it.nombre}!", Toast.LENGTH_SHORT).show()
                    irAPrincipal()
                }.onFailure {
                    Toast.makeText(this, it.message ?: "No se pudo crear la cuenta", Toast.LENGTH_SHORT).show()
                }
            } else {
                if (Repositorio.validarLogin(this, usuario, clave)) {
                    Repositorio.iniciarSesion(this, usuario)
                    val perfil = Repositorio.obtenerPerfil(this)
                    Toast.makeText(this, "¡Bienvenido, ${perfil?.nombre ?: usuario}!", Toast.LENGTH_SHORT).show()
                    irAPrincipal()
                } else {
                    Toast.makeText(
                        this,
                        "Cuenta no encontrada o contraseña incorrecta. Toca 'Crear cuenta'.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.tvOlvide.setOnClickListener {
            Toast.makeText(this, "Prototipo local: crea una cuenta nueva si olvidaste tus datos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun actualizarModoUi() {
        if (modoRegistro) {
            binding.layoutCamposRegistro.visibility = View.VISIBLE
            binding.tvOlvide.visibility = View.GONE
            binding.tvSubtituloLogin.text = "Crea tu cuenta con teléfono de contacto"
            binding.btnEntrar.text = "Crear cuenta"
            binding.tvPreguntaCuenta.text = "¿Ya tienes cuenta? "
            binding.tvCrearCuenta.text = "Iniciar sesión"
        } else {
            binding.layoutCamposRegistro.visibility = View.GONE
            binding.tvOlvide.visibility = View.VISIBLE
            binding.tvSubtituloLogin.text = "Encuentra lo que dabas por perdido"
            binding.btnEntrar.text = "Entrar"
            binding.tvPreguntaCuenta.text = "¿No tienes una cuenta? "
            binding.tvCrearCuenta.text = "Crear cuenta"
        }
    }

    private fun irAPrincipal() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}