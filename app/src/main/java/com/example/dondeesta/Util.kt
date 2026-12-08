package com.example.dondeesta

import android.graphics.BitmapFactory
import android.text.format.DateUtils
import android.widget.ImageView
import com.example.dondeesta.data.Objeto
import java.io.File

object Util {

    /** Ej.: "hace 2 horas" (usa el idioma del teléfono). */
    fun tiempoRelativo(fecha: Long): String =
        DateUtils.getRelativeTimeSpanString(
            fecha,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()

    /** Muestra la foto del objeto o un ícono de imagen si no tiene. */
    fun cargarFoto(img: ImageView, objeto: Objeto) {
        val ruta = objeto.fotoPath
        if (ruta != null && File(ruta).exists()) {
            val bmp = BitmapFactory.decodeFile(ruta)
            if (bmp != null) {
                img.scaleType = ImageView.ScaleType.CENTER_CROP
                img.setImageBitmap(bmp)
                return
            }
        }
        img.scaleType = ImageView.ScaleType.CENTER_INSIDE
        img.setImageResource(R.drawable.ic_image)
    }
}