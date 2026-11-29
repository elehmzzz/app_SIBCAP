package com.example.app_sibcap.vista

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.app_sibcap.R
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import com.example.app_sibcap.presentador.clsAccesibilidadPresenter

class AccesibilidadActivity : AppCompatActivity() {

    private lateinit var chkTextoGrande: CheckBox
    private lateinit var chkAltoContraste: CheckBox
    private lateinit var contenedorTextoGrande: LinearLayout
    private lateinit var contenedorAltoContraste: LinearLayout
    private lateinit var btnAplicarCambios: Button
    private lateinit var btnVolverPerfil: Button
    private lateinit var estadoView: EstadoView
    private lateinit var scrollAccesibilidad: View

    private lateinit var presenter: clsAccesibilidadPresenter
    private lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_accesibilidad)

        Plantilla.aplicarMargenes(this)
        Plantilla.configurarRegreso(this, "Accesibilidad")

        inicializarComponentes()

        sesion = SesionManager(this)
        presenter = clsAccesibilidadPresenter(this)

        configurarEventos()
        habilitarOpciones(false)
        aplicarAccesibilidad()
        consultarPreferencias()
    }

    override fun onResume() {
        super.onResume()
        aplicarAccesibilidad()
    }

    private fun inicializarComponentes() {
        chkTextoGrande = findViewById(R.id.chkTextoGrande)
        chkAltoContraste = findViewById(R.id.chkAltoContraste)
        contenedorTextoGrande = findViewById(R.id.contenedorTextoGrande)
        contenedorAltoContraste = findViewById(R.id.contenedorAltoContraste)
        btnAplicarCambios = findViewById(R.id.btnAplicarCambios)
        btnVolverPerfil = findViewById(R.id.btnVolverPerfil)
        estadoView = findViewById(R.id.estadoView)
        scrollAccesibilidad = findViewById(R.id.scrollAccesibilidad)
    }

    // ACCESIBILIDAD

    private fun aplicarAccesibilidad() {
        val raiz = findViewById<View>(R.id.main)
        AccesibilidadHelper.aplicarPreferencias(raiz)

        if (estadoView.visibility == View.VISIBLE) {
            val simbolo = estadoView.findViewById<TextView>(R.id.estadoSimbolo)
            val esError = simbolo.visibility == View.VISIBLE && simbolo.text.toString() == "!"
            AccesibilidadHelper.aplicarContrasteEstado(estadoView, esError)
        }
    }

    // CONSULTA Y SESIÓN

    private fun consultarPreferencias() {
        val token = sesion.token()

        if (!token.isNullOrBlank()) {
            presenter.cargarPreferencias(token)
        } else {
            sesionExpirada()
        }
    }

    fun sesionExpirada() {
        estadoView.ocultarEstado()
        clsAccesibilidadLocalModelo.limpiar()
        sesion.cerrar()

        mostrarMensaje("Debes iniciar sesión nuevamente.")

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun habilitarOpciones(habilitado: Boolean) {
        chkTextoGrande.isEnabled = habilitado
        chkAltoContraste.isEnabled = habilitado
        contenedorTextoGrande.isEnabled = habilitado
        contenedorAltoContraste.isEnabled = habilitado
        btnAplicarCambios.isEnabled = habilitado
    }

    // ESTADOS DE CARGA Y ERROR

    fun mostrarCarga(mensaje: String) {
        habilitarOpciones(false)
        scrollAccesibilidad.visibility = View.INVISIBLE

        val descripcion = if (mensaje == "Guardando preferencias…") {
            "Estamos guardando tus ajustes de accesibilidad. Espera un momento."
        } else {
            "Estamos consultando tus preferencias. Espera un momento."
        }

        estadoView.mostrarCarga(mensaje, descripcion)
        aplicarAccesibilidad()
    }

    fun ocultarCarga() {
        estadoView.ocultarEstado()
        scrollAccesibilidad.visibility = View.VISIBLE
    }

    fun mostrarErrorConsulta(mensaje: String) {
        habilitarOpciones(false)
        scrollAccesibilidad.visibility = View.INVISIBLE

        estadoView.mostrarError("No pudimos cargar tus preferencias", mensaje) {
            consultarPreferencias()
        }

        aplicarAccesibilidad()
    }

    fun mostrarErrorGuardado(mensaje: String) {
        ocultarCarga()
        habilitarOpciones(true)
        aplicarAccesibilidad()
        mostrarMensaje(mensaje)
    }

    // EVENTOS

    private fun configurarEventos() {
        contenedorTextoGrande.setOnClickListener {
            chkTextoGrande.isChecked = !chkTextoGrande.isChecked
        }

        contenedorAltoContraste.setOnClickListener {
            chkAltoContraste.isChecked = !chkAltoContraste.isChecked
        }

        btnAplicarCambios.setOnClickListener {
            presenter.solicitarConfirmacion(chkTextoGrande.isChecked, chkAltoContraste.isChecked)
        }

        btnVolverPerfil.setOnClickListener {
            presenter.volverPerfil()
        }
    }

    // DIÁLOGO DE CONFIRMACIÓN

    fun mostrarConfirmacion(textoGrande: Boolean, altoContraste: Boolean) {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_confirmar_accesibilidad)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoConfirmarAccesibilidad)
        val btnCancelar = dialogo.findViewById<Button>(R.id.btnCancelarAccesibilidad)
        val btnConfirmar = dialogo.findViewById<Button>(R.id.btnConfirmarAccesibilidad)

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            presenter.confirmarCambios(textoGrande, altoContraste)
        }

        dialogo.setCancelable(false)
        dialogo.show()

        dialogo.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                (resources.displayMetrics.widthPixels * 0.88).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.30f)
        }
    }

    // MOSTRAR Y APLICAR PREFERENCIAS

    fun mostrarPreferencias(textoGrande: Boolean, altoContraste: Boolean) {
        chkTextoGrande.isChecked = textoGrande
        chkAltoContraste.isChecked = altoContraste

        ocultarCarga()
        habilitarOpciones(true)
        aplicarAccesibilidad()
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun volverPerfil() {
        val intent = Intent(this, PerfilActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        startActivity(intent)
        finish()
    }
}
