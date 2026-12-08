package com.example.dondeesta

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.FragmentBuscarBinding

class BuscarFragment : Fragment() {

    private var _binding: FragmentBuscarBinding? = null
    private val binding get() = _binding!!
    private var tipo: String? = null

    private val adapter = ObjetoAdapter { objeto: Objeto ->
        val intent = Intent(requireContext(), DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_ID, objeto.id)
        startActivity(intent)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuscarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvObjetos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvObjetos.adapter = adapter

        binding.etBuscarLista.setText(Repositorio.consulta)
        binding.etBuscarLista.addTextChangedListener { texto ->
            Repositorio.consulta = texto?.toString().orEmpty()
            actualizar()
        }

        binding.chipGroupTipo.setOnCheckedStateChangeListener { _, ids ->
            tipo = when (ids.firstOrNull()) {
                R.id.chipTipoPerdidos -> Repositorio.PERDIDO
                R.id.chipTipoEncontrados -> Repositorio.ENCONTRADO
                else -> null
            }
            actualizar()
        }

        actualizar()
    }

    override fun onResume() {
        super.onResume()
        actualizar()
    }

    private fun actualizar() {
        val b = _binding ?: return
        val resultados = Repositorio.buscar(texto = Repositorio.consulta, tipo = tipo)
        adapter.submit(resultados)
        b.tvVacio.visibility = if (resultados.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}