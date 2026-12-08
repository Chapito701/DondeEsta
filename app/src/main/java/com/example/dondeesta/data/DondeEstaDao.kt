package com.example.dondeesta.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DondeEstaDao {

    @Query("SELECT * FROM objetos ORDER BY fecha DESC")
    fun obtenerObjetos(): List<Objeto>

    @Query("SELECT * FROM objetos WHERE id = :id LIMIT 1")
    fun obtenerObjetoPorId(id: Long): Objeto?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarObjeto(objeto: Objeto)

    @Query("DELETE FROM objetos WHERE id = :id")
    fun eliminarObjetoPorId(id: Long)

    @Query("SELECT * FROM usuarios WHERE correoOUsuario = :identificador LIMIT 1")
    fun buscarUsuario(identificador: String): Usuario?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun registrarUsuario(usuario: Usuario)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun guardarUsuario(usuario: Usuario)
}