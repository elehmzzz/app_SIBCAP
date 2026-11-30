package com.example.app_sibcap.vista

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.app_sibcap.R
import android.widget.Toast
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import android.view.View
import android.widget.TextView
import com.example.app_sibcap.modelo.DatosPerfil
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import com.example.app_sibcap.presentador.clsEditarPerfilPresenter

class EditarPerfilActivity : AppCompatActivity() {

    private lateinit var edtUsuario: EditText
    private lateinit var edtCorreo: EditText
    private lateinit var edtTelefono: EditText
    private lateinit var btnGuardarCambios: Button
    private lateinit var estadoView: EstadoView
    private lateinit var scrollEditarPerfil: View

    // PRESENTADOR
    private lateinit var presenter: clsEditarPerfilPresenter

    // Administrador de sesión compartido
    private lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_perfil)

        Plantilla.aplicarMargenes(this)
        Plantilla.configurarRegreso(this, "Editar información")

        inicializarComponentes()

        sesion = SesionManager(this)
        presenter = clsEditarPerfilPresenter(this)

        configurarEventos()
        habilitarFormulario(false)
        aplicarAccesibilidad()

        // Consultar los datos actuales del lector
        consultarDatos()
    }

    override fun onResume() {
        super.onResume()
        aplicarAccesibilidad()
    }

    private fun inicializarComponentes() {
        edtUsuario = findViewById(R.id.edtUsuario)
        edtCorreo = findViewById(R.id.edtCorreo)
        edtTelefono = findViewById(R.id.edtTelefono)
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios)
        estadoView = findViewById(R.id.estadoView)
        scrollEditarPerfil = findViewById(R.id.scrollEditarPerfil)
    }

    // ==========================================
    // ACCESIBILIDAD
    // ==========================================

    private fun aplicarAccesibilidad() {
        val raiz = findViewById<View>(R.id.main)
        AccesibilidadHelper.aplicarPreferencias(raiz)

        if (estadoView.visibility == View.VISIBLE) {
            val simbolo = estadoView.findViewById<TextView>(R.id.estadoSimbolo)
            val esError = simbolo.visibility == View.VISIBLE && simbolo.text.toString() == "!"

            AccesibilidadHelper.aplicarContrasteEstado(estadoView, esError)
        }
    }

    // ==========================================
    // CONSULTA Y SESIÓN
    // ==========================================

    private fun consultarDatos() {
        val token = sesion.token()

        if (!token.isNullOrBlank()) {
            presenter.cargarDatos(token)
        } else {
            sesionExpirada()
        }
    }

    fun sesionExpirada() {
        estadoView.ocultarEstado()
        clsAccesibilidadLocalModelo.limpiar()
        sesion.cerrar()

        mostrarError("Debes iniciar sesión nuevamente.")

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun habilitarFormulario(habilitado: Boolean) {
        edtUsuario.isEnabled = habilitado
        edtCorreo.isEnabled = habilitado
        edtTelefono.isEnabled = habilitado
        btnGuardarCambios.isEnabled = habilitado
    }

    // ==========================================
    // ESTADOS DE CARGA Y ERROR
    // ==========================================

    fun mostrarCarga(mensaje: String) {
        habilitarFormulario(false)
        scrollEditarPerfil.visibility = View.INVISIBLE

        val descripcion = if (mensaje == "Guardando cambios…") {
            "Estamos actualizando tu información personal. Espera un momento."
        } else {
            "Estamos consultando los datos de tu cuenta. Espera un momento."
        }

        estadoView.mostrarCarga(mensaje, descripcion)

        AccesibilidadHelper.aplicarPreferencias(estadoView)
        AccesibilidadHelper.aplicarContrasteEstado(estadoView, esError = false)
    }

    fun ocultarCarga() {
        estadoView.ocultarEstado()
        scrollEditarPerfil.visibility = View.VISIBLE
    }

    fun mostrarErrorConsulta(mensaje: String) {
        habilitarFormulario(false)
        scrollEditarPerfil.visibility = View.INVISIBLE

        estadoView.mostrarError("No pudimos cargar tus datos", mensaje) {
            consultarDatos()
        }

        AccesibilidadHelper.aplicarPreferencias(estadoView)
        AccesibilidadHelper.aplicarContrasteEstado(estadoView, esError = true)
    }

    fun mostrarErrorGuardado(mensaje: String) {
        ocultarCarga()
        habilitarFormulario(true)
        mostrarError(mensaje)
    }

    // ==========================================
    // FORMULARIO
    // ==========================================

    private fun configurarEventos() {
        btnGuardarCambios.setOnClickListener {
            val usuario = edtUsuario.text.toString().trim()
            val correo = edtCorreo.text.toString().trim()
            val telefono = edtTelefono.text.toString().trim()

            presenter.guardarCambios(usuario, correo, telefono)
        }
    }

    fun mostrarDatos(datos: DatosPerfil) {
        edtUsuario.setText(datos.nombreUsuario)
        edtCorreo.setText(datos.correo)
        edtTelefono.setText(datos.telefono ?: "")

        habilitarFormulario(true)
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    // ==========================================
    // DIÁLOGO DE EDICIÓN EXITOSA
    // ==========================================

    fun mostrarEdicionExitosa() {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_edicion_exitosa)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoEdicionExitosa)
        val btnVolverPerfil = dialogo.findViewById<Button>(R.id.btnVolverPerfil)

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnVolverPerfil.setOnClickListener {
            dialogo.dismiss()

            val intent = Intent(this, PerfilActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

            startActivity(intent)
            finish()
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

    // ==========================================
    // DIÁLOGO DE CONFIRMACIÓN
    // ==========================================

    fun mostrarConfirmacion(usuario: String, correo: String, telefono: String) {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_confirmar_edicion)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoConfirmarEdicion)
        val btnCancelar = dialogo.findViewById<Button>(R.id.btnCancelarEdicion)
        val btnConfirmar = dialogo.findViewById<Button>(R.id.btnConfirmarEdicion)

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            presenter.confirmarEdicion(usuario, correo, telefono)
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
}
