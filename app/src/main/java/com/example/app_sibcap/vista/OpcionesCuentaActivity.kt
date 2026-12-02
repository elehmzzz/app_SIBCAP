package com.example.app_sibcap.vista

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.app_sibcap.R
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.presentador.clsOpcionesCuentaPresenter

class OpcionesCuentaActivity : AppCompatActivity() {

    private lateinit var btnEditarInformacion: Button
    private lateinit var btnCambiarContrasenia: Button
    private lateinit var btnAccesibilidad: Button
    private lateinit var btnVerBienvenida: Button
    private lateinit var btnCerrarSesion: Button

    private lateinit var presenter: clsOpcionesCuentaPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_opciones_cuenta)

        Plantilla.aplicarMargenes(this)
        Plantilla.configurarRegreso(this, "Opciones de cuenta")

        inicializarComponentes()
        presenter = clsOpcionesCuentaPresenter(this)
        configurarEventos()
    }

    override fun onResume() {
        super.onResume()
        aplicarAccesibilidad()
    }

    private fun inicializarComponentes() {
        btnEditarInformacion = findViewById(R.id.btnEditarInformacion)
        btnCambiarContrasenia = findViewById(R.id.btnCambiarContrasenia)
        btnAccesibilidad = findViewById(R.id.btnAccesibilidad)
        btnVerBienvenida = findViewById(R.id.btnVerBienvenida)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)
    }

    private fun aplicarAccesibilidad() {
        val raiz = findViewById<View>(R.id.main)
        AccesibilidadHelper.aplicarPreferencias(raiz)
    }

    private fun configurarEventos() {
        btnEditarInformacion.setOnClickListener {
            presenter.editarInformacion()
        }

        btnCambiarContrasenia.setOnClickListener {
            presenter.cambiarContrasenia()
        }

        btnAccesibilidad.setOnClickListener {
            presenter.abrirAccesibilidad()
        }

        btnVerBienvenida.setOnClickListener {
            presenter.verBienvenida()
        }

        btnCerrarSesion.setOnClickListener {
            presenter.cerrarSesion()
        }
    }

    // NAVEGACIÓN
    fun abrirEditarInformacion() {
        startActivity(Intent(this, EditarPerfilActivity::class.java))
    }

    fun abrirCambiarContrasenia() {
        startActivity(Intent(this, CambiarContraseniaActivity::class.java))
    }

    fun abrirAccesibilidad() {
        startActivity(Intent(this, AccesibilidadActivity::class.java))
    }


    fun abrirBienvenida() {
        val sesion = SesionManager(this)
        val intent = Intent(this, BienvenidaActivity::class.java)

        intent.putExtra("MODO_REPRODUCCION", true)
        intent.putExtra("NOMBRE_USUARIO", sesion.nombre())

        startActivity(intent)
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    // CONFIRMAR CIERRE DE SESIÓN

    fun mostrarConfirmacionCerrarSesion() {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_confirmar_edicion)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoConfirmarEdicion)
        val titulo = dialogo.findViewById<TextView>(R.id.txtTituloConfirmacion)
        val mensaje = dialogo.findViewById<TextView>(R.id.txtMensajeConfirmacion)
        val btnCancelar = dialogo.findViewById<Button>(R.id.btnCancelarEdicion)
        val btnConfirmar = dialogo.findViewById<Button>(R.id.btnConfirmarEdicion)

        titulo.text = "¿Cerrar sesión?"
        mensaje.text = "¿Deseas cerrar tu sesión en SIBCAP?"
        btnCancelar.text = "Cancelar"
        btnConfirmar.text = "Cerrar sesión"

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            presenter.confirmarCerrarSesion()
        }

        dialogo.setCancelable(false)
        dialogo.show()

        dialogo.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.88).toInt(), WindowManager.LayoutParams.WRAP_CONTENT)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.30f)
        }
    }

    fun regresarLogin() {
        mostrarMensaje("Sesión cerrada correctamente.")

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
