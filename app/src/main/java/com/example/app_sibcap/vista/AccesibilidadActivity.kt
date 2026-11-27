
package com.example.app_sibcap.vista

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.app_sibcap.R
import com.example.app_sibcap.presentador.clsAccesibilidadPresenter

class AccesibilidadActivity : AppCompatActivity() {

    private lateinit var chkTextoGrande: CheckBox
    private lateinit var chkAltoContraste: CheckBox

    private lateinit var contenedorTextoGrande: LinearLayout
    private lateinit var contenedorAltoContraste: LinearLayout

    private lateinit var btnAplicarCambios: Button
    private lateinit var btnVolverPerfil: Button

    private lateinit var presenter: clsAccesibilidadPresenter

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_accesibilidad)

        Plantilla.aplicarMargenes(this)

        Plantilla.configurarRegreso(
            this,
            "Accesibilidad"
        )

        inicializarComponentes()

        presenter = clsAccesibilidadPresenter(this)

        configurarEventos()
    }

    private fun inicializarComponentes() {

        chkTextoGrande = findViewById(R.id.chkTextoGrande)

        chkAltoContraste = findViewById(R.id.chkAltoContraste)

        contenedorTextoGrande =
            findViewById(R.id.contenedorTextoGrande)

        contenedorAltoContraste =
            findViewById(R.id.contenedorAltoContraste)

        btnAplicarCambios =
            findViewById(R.id.btnAplicarCambios)

        btnVolverPerfil =
            findViewById(R.id.btnVolverPerfil)
    }

    private fun configurarEventos() {

        contenedorTextoGrande.setOnClickListener {
            chkTextoGrande.isChecked =
                !chkTextoGrande.isChecked
        }

        contenedorAltoContraste.setOnClickListener {
            chkAltoContraste.isChecked =
                !chkAltoContraste.isChecked
        }

        btnAplicarCambios.setOnClickListener {

            presenter.solicitarConfirmacion(
                chkTextoGrande.isChecked,
                chkAltoContraste.isChecked
            )
        }

        btnVolverPerfil.setOnClickListener {
            presenter.volverPerfil()
        }
    }

    fun mostrarConfirmacion(
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {

        val dialogo = Dialog(this)

        dialogo.setContentView(
            R.layout.dialog_confirmar_accesibilidad
        )

        val btnCancelar = dialogo.findViewById<Button>(
            R.id.btnCancelarAccesibilidad
        )

        val btnConfirmar = dialogo.findViewById<Button>(
            R.id.btnConfirmarAccesibilidad
        )

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnConfirmar.setOnClickListener {

            dialogo.dismiss()

            presenter.confirmarCambios(
                textoGrande,
                altoContraste
            )
        }

        dialogo.setCancelable(false)

        dialogo.show()

        dialogo.window?.apply {

            setBackgroundDrawable(
                ColorDrawable(Color.TRANSPARENT)
            )

            setLayout(
                (resources.displayMetrics.widthPixels * 0.88).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            addFlags(
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            )

            setDimAmount(0.30f)
        }
    }

    fun mostrarPreferencias(
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {

        chkTextoGrande.isChecked = textoGrande

        chkAltoContraste.isChecked = altoContraste
    }

    fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    fun volverPerfil() {

        val intent = Intent(
            this,
            PerfilActivity::class.java
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        )

        startActivity(intent)

        finish()
    }
}
