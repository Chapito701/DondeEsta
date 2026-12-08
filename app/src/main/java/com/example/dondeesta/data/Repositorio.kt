package com.example.dondeesta.data

import android.content.Context

object Repositorio {

    const val PERDIDO = "PERDIDO"
    const val ENCONTRADO = "ENCONTRADO"

    private const val PREFS_NAME = "donde_esta_sesion"
    private const val KEY_USUARIO = "usuario_activo"

    var consulta: String = ""

    private lateinit var db: AppDatabase
    private val cacheObjetos = mutableListOf<Objeto>()

    fun init(context: Context) {
        if (!::db.isInitialized) {
            db = AppDatabase.obtener(context)
        }
        recargarObjetos()
    }

    private fun recargarObjetos() {
        if (!::db.isInitialized) return
        cacheObjetos.clear()
        cacheObjetos.addAll(db.dao().obtenerObjetos())
    }

    fun todos(): List<Objeto> = cacheObjetos.toList()

    fun porId(id: Long): Objeto? = cacheObjetos.find { it.id == id }

    fun buscar(
        texto: String = "",
        categoria: String? = null,
        tipo: String? = null
    ): List<Objeto> {
        val q = texto.trim().lowercase()
        return cacheObjetos.filter { obj ->
            val coincideTexto = q.isEmpty() ||
                    obj.nombre.lowercase().contains(q) ||
                    obj.descripcion.lowercase().contains(q) ||
                    obj.ubicacion.lowercase().contains(q)
            val coincideCategoria = categoria == null || obj.categoria.equals(categoria, ignoreCase = true)
            val coincideTipo = tipo == null || obj.tipo.equals(tipo, ignoreCase = true)
            coincideTexto && coincideCategoria && coincideTipo
        }
    }

    fun agregar(context: Context, objeto: Objeto) {
        init(context)
        db.dao().insertarObjeto(objeto)
        recargarObjetos()
    }

    fun eliminar(context: Context, id: Long) {
        init(context)
        db.dao().eliminarObjetoPorId(id)
        recargarObjetos()
    }

    fun usuario(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USUARIO, null)
    }

    fun iniciarSesion(context: Context, identificador: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USUARIO, identificador.trim()).apply()
    }

    fun cerrarSesion(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_USUARIO).apply()
    }

    fun obtenerPerfil(context: Context): Usuario? {
        init(context)
        val activo = usuario(context) ?: return null
        return db.dao().buscarUsuario(activo)
    }

    fun crearCuenta(
        context: Context,
        nombre: String,
        correoOUsuario: String,
        telefono: String,
        clave: String
    ): Result<Usuario> {
        init(context)
        val limpioId = correoOUsuario.trim()
        if (db.dao().buscarUsuario(limpioId) != null) {
            return Result.failure(IllegalStateException("Ya existe una cuenta con ese correo o usuario"))
        }
        val nuevo = Usuario(
            correoOUsuario = limpioId,
            nombre = nombre.trim().ifEmpty { limpioId },
            telefono = telefono.trim(),
            clave = clave
        )
        db.dao().registrarUsuario(nuevo)
        iniciarSesion(context, limpioId)
        return Result.success(nuevo)
    }

    fun validarLogin(context: Context, identificador: String, clave: String): Boolean {
        init(context)
        val limpioId = identificador.trim()
        val existente = db.dao().buscarUsuario(limpioId) ?: return false
        return existente.clave == clave
    }

    fun actualizarTelefono(context: Context, nuevoTelefono: String): Usuario? {
        init(context)
        val actual = obtenerPerfil(context) ?: return null
        val actualizado = actual.copy(telefono = nuevoTelefono.trim())
        db.dao().guardarUsuario(actualizado)
        return actualizado
    }
}