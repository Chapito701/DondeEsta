package com.example.dondeesta

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import com.example.dondeesta.data.Objeto
import com.example.dondeesta.data.Repositorio
import com.example.dondeesta.databinding.FragmentInicioBinding
import org.json.JSONArray
import org.json.JSONObject

class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!
    private var categoria: String? = null
    private var paginaLista = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarWebMapa()

        binding.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            categoria = when (ids.firstOrNull()) {
                R.id.chipMascotas -> "Mascotas"
                R.id.chipLlaves -> "Llaves"
                R.id.chipTecnologia -> "Tecnología"
                R.id.chipOtros -> "Otros"
                else -> null
            }
            actualizarMarcadoresEnMapa()
        }

        binding.etBuscar.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                Repositorio.consulta = v.text.toString().trim()
                (activity as? MainActivity)?.irABuscar()
                true
            } else {
                false
            }
        }

        binding.btnPerdi.setOnClickListener { abrirReporte(Repositorio.PERDIDO) }
        binding.btnEncontre.setOnClickListener { abrirReporte(Repositorio.ENCONTRADO) }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configurarWebMapa() {
        val webView: WebView = binding.webMapa
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.cacheMode = WebSettings.LOAD_DEFAULT
        webView.addJavascriptInterface(PuenteMapa(), "AndroidMapa")

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                paginaLista = true
                actualizarMarcadoresEnMapa()
            }
        }

        webView.loadDataWithBaseURL("https://localhost/", construirHtmlMapa(), "text/html", "UTF-8", null)
    }

    override fun onResume() {
        super.onResume()
        if (paginaLista) {
            actualizarMarcadoresEnMapa()
        }
    }

    private fun abrirReporte(tipo: String) {
        val intent = Intent(requireContext(), ReporteActivity::class.java)
        intent.putExtra(ReporteActivity.EXTRA_TIPO, tipo)
        startActivity(intent)
    }

    private fun abrirDetalle(id: Long) {
        val intent = Intent(requireContext(), DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_ID, id)
        startActivity(intent)
    }

    private fun actualizarMarcadoresEnMapa() {
        val b = _binding ?: return
        if (!paginaLista) return

        val objetos: List<Objeto> = Repositorio.buscar(categoria = categoria)
        val array = JSONArray()
        for (obj in objetos) {
            val item = JSONObject().apply {
                put("id", obj.id)
                put("nombre", obj.nombre)
                put("ubicacion", obj.ubicacion)
                put("perdido", obj.esPerdido)
                put("lat", obj.latitud)
                put("lng", obj.longitud)
            }
            array.put(item)
        }

        val js = "renderMarkers(${JSONObject.quote(array.toString())});"
        b.webMapa.evaluateJavascript(js, null)
    }

    private fun construirHtmlMapa(): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
              <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
              <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
              <style>
                html, body, #map { width: 100%; height: 100%; margin: 0; padding: 0; background: #eef3f2; }
                .pin-badge {
                  padding: 5px 10px;
                  border-radius: 999px;
                  color: #ffffff;
                  font-family: sans-serif;
                  font-size: 12px;
                  font-weight: 700;
                  white-space: nowrap;
                  box-shadow: 0 2px 6px rgba(0,0,0,0.25);
                  border: 2px solid #ffffff;
                }
                .pin-perdido { background: #e76f51; }
                .pin-encontrado { background: #168aad; }
              </style>
            </head>
            <body>
              <div id="map"></div>
              <script>
                var map = L.map('map', { zoomControl: false }).setView([20.8819, -103.8356], 15);
                L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                  maxZoom: 19,
                  attribution: '© OpenStreetMap'
                }).addTo(map);

                var layerGroup = L.layerGroup().addTo(map);

                function renderMarkers(jsonStr) {
                  layerGroup.clearLayers();
                  var items = JSON.parse(jsonStr);
                  for (var i = 0; i < items.length; i++) {
                    var it = items[i];
                    var cls = it.perdido ? 'pin-perdido' : 'pin-encontrado';
                    var icon = L.divIcon({
                      className: '',
                      html: '<div class="pin-badge ' + cls + '">' + escapeHtml(it.nombre) + '</div>',
                      iconAnchor: [30, 14]
                    });
                    (function(id) {
                      var marker = L.marker([it.lat, it.lng], { icon: icon }).addTo(layerGroup);
                      marker.on('click', function() {
                        if (window.AndroidMapa && window.AndroidMapa.onPinClick) {
                          window.AndroidMapa.onPinClick(id);
                        }
                      });
                    })(it.id);
                  }
                  if (items.length > 0) {
                    map.setView([items[0].lat, items[0].lng], 15);
                  }
                }

                function escapeHtml(text) {
                  return String(text)
                    .replace(/&/g, '&amp;')
                    .replace(/</g, '&lt;')
                    .replace(/>/g, '&gt;')
                    .replace(/"/g, '&quot;');
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    inner class PuenteMapa {
        @JavascriptInterface
        fun onPinClick(id: Long) {
            activity?.runOnUiThread {
                abrirDetalle(id)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}