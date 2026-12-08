package com.example.dondeesta

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.databinding.ItemObjetoBinding

/** Adaptador del RecyclerView que muestra la lista de objetos reportados. */
class ObjetoAdapter(
    private val onClick: (Objeto) -> Unit
) : RecyclerView.Adapter<ObjetoAdapter.VH>() {

    private var items: List<Objeto> = emptyList()

    fun submit(nuevos: List<Objeto>) {
        items = nuevos
        notifyDataSetChanged()
    }

    class VH(val b: ItemObjetoBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemObjetoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val o = items[position]
        val b = holder.b
        val ctx = b.root.context

        b.tvNombre.text = o.nombre
        b.tvUbicacion.text = o.ubicacion
        b.tvFecha.text = Util.tiempoRelativo(o.fecha)

        if (o.esPerdido) {
            b.tvTipo.text = "PERDIDO"
            b.tvTipo.setBackgroundResource(R.drawable.bg_tag_perdido)
            b.tvTipo.setTextColor(ContextCompat.getColor(ctx, R.color.coral))
        } else {
            b.tvTipo.text = "ENCONTRADO"
            b.tvTipo.setBackgroundResource(R.drawable.bg_tag_encontrado)
            b.tvTipo.setTextColor(ContextCompat.getColor(ctx, R.color.teal))
        }

        Util.cargarFoto(b.imgFoto, o)
        b.root.setOnClickListener { onClick(o) }
    }
}