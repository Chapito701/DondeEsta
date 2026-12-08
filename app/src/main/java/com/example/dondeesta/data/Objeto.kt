package com.example.dondeesta.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "objetos")
data class Objeto(
    @PrimaryKey val id: Long,
    val nombre: String,
    val descripcion: String,
    val categoria: String,
    val tipo: String,
    val ubicacion: String,
    val fecha: Long,
    val fotoPath: String? = null,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val latitud: Double = 20.8819,
    val longitud: Double = -103.8356,
    val autor: String = "anónimo",
    val telefonoContacto: String = ""
) {
    val esPerdido: Boolean
        get() = tipo == Repositorio.PERDIDO
}