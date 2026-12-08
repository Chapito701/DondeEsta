package com.example.dondeesta.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val correoOUsuario: String,
    val nombre: String,
    val telefono: String,
    val clave: String
)