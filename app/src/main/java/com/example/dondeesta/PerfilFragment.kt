package com.example.dondeesta

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.FragmentPerfilBinding

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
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
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvMisReportes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMisReportes.adapter = adapter

        binding.btnCerrarSesion.setOnClickListener {
            Repositorio.cerrarSesion(requireContext())
            Toast.makeText(requireContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val b = _binding ?: return
        Repositorio.init(requireContext())
        val usuarioActivo = Repositorio.usuario(requireContext()) ?: "Invitado"
        val perfil = Repositorio.obtenerPerfil(requireContext())
        val mios = Repositorio.todos().filter { it.autor == usuarioActivo }

        b.tvUsuario.text = perfil?.nombre ?: usuarioActivo
        b.tvCorreoPerfil.text = perfil?.correoOUsuario ?: usuarioActivo
        b.tvTelefonoPerfil.text = if (!perfil?.telefono.isNullOrBlank()) {
            "Tel: ${perfil?.telefono}"
        } else {
            "Sin teléfono registrado"
        }
        b.tvResumen.text = "${mios.size} reportes publicados"
        adapter.submit(mios)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}