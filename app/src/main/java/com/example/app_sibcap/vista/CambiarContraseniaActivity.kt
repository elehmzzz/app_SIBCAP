package com.example.app_sibcap.vista

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.app_sibcap.R

class CambiarContraseniaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cambiar_contrasenia)

        Plantilla.aplicarMargenes(this)
        Plantilla.configurarRegreso(this, "Cambiar contraseña")

        aplicarAccesibilidad()
    }

    override fun onResume() {
        super.onResume()
        aplicarAccesibilidad()
    }

    private fun aplicarAccesibilidad() {
        val raiz = findViewById<View>(R.id.main)
        AccesibilidadHelper.aplicarPreferencias(raiz)
    }

    // CONFIRMAR CAMBIO DE CONTRASEÑA

    fun mostrarConfirmacionCambioContrasenia(alConfirmar: () -> Unit) {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_confirmar_edicion)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoConfirmarEdicion)
        val titulo = dialogo.findViewById<TextView>(R.id.txtTituloConfirmacion)
        val mensaje = dialogo.findViewById<TextView>(R.id.txtMensajeConfirmacion)
        val btnCancelar = dialogo.findViewById<Button>(R.id.btnCancelarEdicion)
        val btnConfirmar = dialogo.findViewById<Button>(R.id.btnConfirmarEdicion)

        titulo.text = "¿Cambiar contraseña?"
        mensaje.text = "¿Confirmas que deseas actualizar tu contraseña de acceso?"
        btnCancelar.text = "Cancelar"
        btnConfirmar.text = "Confirmar"

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnConfirmar.setOnClickListener {
            dialogo.dismiss()
            alConfirmar()
        }

        configurarDialogo(dialogo)
    }

    // CONTRASEÑA ACTUALIZADA

    fun mostrarCambioContraseniaExitoso() {
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_edicion_exitosa)

        val contenedor = dialogo.findViewById<View>(R.id.contenedorDialogoEdicionExitosa)
        val titulo = dialogo.findViewById<TextView>(R.id.txtTituloEdicionExitosa)
        val mensaje = dialogo.findViewById<TextView>(R.id.txtMensajeEdicionExitosa)
        val btnVolver = dialogo.findViewById<Button>(R.id.btnVolverPerfil)

        titulo.text = "Contraseña actualizada"
        mensaje.text = "Tu contraseña se cambió correctamente. Podrás utilizarla en tu próximo inicio de sesión."
        btnVolver.text = "Volver a Opciones de cuenta"

        AccesibilidadHelper.aplicarPreferencias(contenedor)

        btnVolver.setOnClickListener {
            dialogo.dismiss()
            finish()
        }

        configurarDialogo(dialogo)
    }

    // CONFIGURACIÓN VISUAL DE LOS DIÁLOGOS

    private fun configurarDialogo(dialogo: Dialog) {
        dialogo.setCancelable(false)
        dialogo.show()

        dialogo.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.88).toInt(), WindowManager.LayoutParams.WRAP_CONTENT)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.30f)
        }
    }
}