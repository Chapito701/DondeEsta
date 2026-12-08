package com.example.dondeesta

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repositorio.init(applicationContext)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragmento: Fragment = when (item.itemId) {
                R.id.nav_inicio -> InicioFragment()
                R.id.nav_buscar -> BuscarFragment()
                R.id.nav_notificaciones -> NotificacionesFragment()
                else -> PerfilFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.contenedor, fragmento)
                .commit()
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_inicio
        }
    }

    /** Lo usa InicioFragment para saltar a la pestaña Buscar. */
    fun irABuscar() {
        binding.bottomNav.selectedItemId = R.id.nav_buscar
    }
}
