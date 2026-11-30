package com.example.app_sibcap.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.app_sibcap.R
import com.example.app_sibcap.adaptador.PrestamoAdapter
import com.example.app_sibcap.modelo.Prestamo
import com.example.app_sibcap.modelo.ResumenPrestamos
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.presentador.FiltroPrestamos
import com.example.app_sibcap.presentador.MisPrestamosContract
import com.example.app_sibcap.presentador.MisPrestamosPresenter
import com.example.app_sibcap.utils.Formato

class PrestamosActivity : AppCompatActivity(), MisPrestamosContract.View {

    private lateinit var presentador: MisPrestamosContract.Presenter
    private lateinit var estadoView: EstadoView
    private lateinit var tvBienvenida: TextView
    private lateinit var tvLibrosPrestados: TextView
    private lateinit var tvLibrosVencidos: TextView
    private lateinit var tvMultaTotal: TextView
    private lateinit var tvTarifa: TextView
    private lateinit var spFiltro: Spinner
    private lateinit var tvSinResultados: TextView
    private lateinit var rvPrestamos: RecyclerView
    private lateinit var adapter: PrestamoAdapter

    // Adaptador del filtro de préstamos
    private lateinit var adapterFiltro: ArrayAdapter<String>

    // Conservar el tipo de estado mostrado
    private var estadoEsError = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_prestamos)

        // Plantilla compartida: encabezado y barra inferior
        Plantilla.aplicarMargenes(this)
        Plantilla.configurarNavegacion(this, Plantilla.PRESTAMOS)

        estadoView = findViewById(R.id.estadoView)
        tvBienvenida = findViewById(R.id.tvBienvenida)
        tvLibrosPrestados = findViewById(R.id.tvLibrosPrestados)
        tvLibrosVencidos = findViewById(R.id.tvLibrosVencidos)
        tvMultaTotal = findViewById(R.id.tvMultaTotal)
        tvTarifa = findViewById(R.id.tvTarifa)
        spFiltro = findViewById(R.id.spFiltro)
        tvSinResultados = findViewById(R.id.tvSinResultados)
        rvPrestamos = findViewById(R.id.rvPrestamos)

        tvBienvenida.text = "Hola, ${SesionManager(this).nombre() ?: "lector"}"

        adapter = PrestamoAdapter(emptyList()) { prestamo ->
            val intent = Intent(this, DetallePrestamoActivity::class.java)
            intent.putExtra("id_prestamo", prestamo.idPrestamo)
            startActivity(intent)
        }

        rvPrestamos.layoutManager = LinearLayoutManager(this)
        rvPrestamos.adapter = adapter

        // Inicializar el presentador antes de configurar el filtro
        presentador = MisPrestamosPresenter(this, SesionManager(this))

        configurarFiltro()

        // Aplicar las preferencias antes de consultar los préstamos
        aplicarAccesibilidad()

        presentador.cargarPrestamos()
    }

    override fun onResume() {
        super.onResume()

        // Recuperar las preferencias actuales del lector
        aplicarAccesibilidad()

        // Actualizar las tarjetas y las opciones del filtro
        adapter.actualizarAccesibilidad()
        adapterFiltro.notifyDataSetChanged()
    }

    // Aplicar las preferencias de accesibilidad
    private fun aplicarAccesibilidad() {
        AccesibilidadHelper.aplicarPreferencias(findViewById<View>(R.id.main))
        adaptarSelectorFiltro()

        if (estadoView.visibility == View.VISIBLE) {
            AccesibilidadHelper.aplicarContrasteEstado(estadoView, estadoEsError)
        }
    }

    private fun configurarFiltro() {
        val opciones = listOf("Todos", "Vigentes", "Vencidos")

        adapterFiltro = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, opciones) {

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val vista = super.getView(position, convertView, parent)
                adaptarTextoFiltro(vista, false)
                return vista
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val vista = super.getDropDownView(position, convertView, parent)
                adaptarTextoFiltro(vista, true)
                return vista
            }
        }

        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFiltro.adapter = adapterFiltro

        spFiltro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val filtro = when (position) {
                    1 -> FiltroPrestamos.VIGENTES
                    2 -> FiltroPrestamos.VENCIDOS
                    else -> FiltroPrestamos.TODOS
                }

                presentador.filtrar(filtro)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Adaptar el fondo del selector desplegable
    private fun adaptarSelectorFiltro() {
        val contraste = AccesibilidadHelper.altoContrasteActivo(this)
        val fondo = if (contraste) R.drawable.bg_contraste_campo_texto else R.drawable.bg_filtro

        spFiltro.setPopupBackgroundResource(fondo)
    }

    // Adaptar los textos de las opciones del filtro
    private fun adaptarTextoFiltro(vista: View, desplegable: Boolean) {
        if (vista !is TextView) return

        val contraste = AccesibilidadHelper.altoContrasteActivo(this)
        val textoGrande = AccesibilidadHelper.textoGrandeActivo(this)
        val colorTexto = if (contraste) R.color.contraste_texto_principal else R.color.sib_texto

        vista.setTextColor(ContextCompat.getColor(this, colorTexto))

        AccesibilidadHelper.aplicarTamanoTexto(vista)

        vista.maxLines = if (textoGrande) Int.MAX_VALUE else 1

        if (desplegable) {
            val colorFondo = if (contraste) R.color.contraste_fondo else R.color.sib_filtro_fondo

            vista.setBackgroundColor(ContextCompat.getColor(this, colorFondo))

            val altura = if (textoGrande) 60 else 48

            vista.minimumHeight = (altura * resources.displayMetrics.density).toInt()
        }
    }

    override fun onDestroy() {
        if (::presentador.isInitialized) presentador.destruir()
        super.onDestroy()
    }

    override fun mostrarCarga() {
        estadoEsError = false

        estadoView.mostrarCarga("Cargando préstamos", "Estamos consultando tus libros prestados.")

        // Adaptar el estado de carga
        AccesibilidadHelper.aplicarPreferencias(estadoView)
        AccesibilidadHelper.aplicarContrasteEstado(estadoView)
    }

    override fun ocultarCarga() {
        estadoView.ocultarEstado()
    }

    override fun mostrarResumen(resumen: ResumenPrestamos, librosVencidos: Int) {
        tvLibrosPrestados.text = resumen.prestamosActivos.toString()
        tvLibrosVencidos.text = librosVencidos.toString()
        tvMultaTotal.text = Formato.mxn(resumen.totalMultaPendiente)
        tvTarifa.text = "Tarifa: ${Formato.mxn(resumen.multaPorDia)} por día de retraso"
    }

    override fun mostrarPrestamos(prestamos: List<Prestamo>) {
        tvSinResultados.visibility = View.GONE
        rvPrestamos.visibility = View.VISIBLE
        adapter.actualizarLista(prestamos)
    }

    override fun mostrarVacio(mensaje: String, sinPrestamos: Boolean) {
        rvPrestamos.visibility = View.GONE
        tvSinResultados.visibility = View.VISIBLE
        tvSinResultados.text = mensaje

        // Adaptar el mensaje cuando no existan resultados
        AccesibilidadHelper.aplicarPreferencias(tvSinResultados)
    }

    override fun mostrarError(mensaje: String, sinConexion: Boolean) {
        estadoEsError = true

        val titulo = if (sinConexion) "No pudimos conectar" else "No pudimos cargar tus préstamos"

        estadoView.mostrarError(titulo, mensaje) { presentador.reintentar() }

        // Adaptar el estado de error
        AccesibilidadHelper.aplicarPreferencias(estadoView)
        AccesibilidadHelper.aplicarContrasteEstado(estadoView, true)
    }

    override fun sesionExpirada() {
        Toast.makeText(this, "Tu sesión expiró. Inicia sesión de nuevo.", Toast.LENGTH_LONG).show()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}