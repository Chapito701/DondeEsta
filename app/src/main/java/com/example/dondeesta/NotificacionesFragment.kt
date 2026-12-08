package com.example.dondeesta

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.FragmentNotificacionesBinding

class NotificacionesFragment : Fragment() {

    private var _binding: FragmentNotificacionesBinding? = null
    private val binding get() = _binding!!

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
        _binding = FragmentNotificacionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvNotificaciones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotificaciones.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        adapter.submit(Repositorio.todos().take(5))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}