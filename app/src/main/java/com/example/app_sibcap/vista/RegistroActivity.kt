package com.example.app_sibcap.vista

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.app_sibcap.R
import com.example.app_sibcap.modelo.RegistroRequest
import com.example.app_sibcap.presentador.clsRegistroPresenter
import java.util.Calendar
import java.util.Locale

class RegistroActivity : AppCompatActivity() {
    private lateinit var presentador: clsRegistroPresenter
    private lateinit var btnCrearCuenta: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(
                barras.left,
                barras.top,
                barras.right,
                maxOf(barras.bottom, teclado.bottom)  // usa el que sea más alto
            )
            insets
        }
        presentador = clsRegistroPresenter(this)

        val campoFecha = findViewById<EditText>(R.id.edtFechaNacimiento)
        campoFecha.setOnClickListener { mostrarSelectorFecha(campoFecha) }

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)
        btnCrearCuenta.setOnClickListener { enviarFormulario() }

        findViewById<View>(R.id.txtIniciaSesion).setOnClickListener {
            abrirLogin()
        }
    }

    private fun mostrarSelectorFecha(campo: EditText) {
        val hoy = Calendar.getInstance()

        val selector = DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val fecha = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)
                campo.setText(fecha)
            },
            hoy.get(Calendar.YEAR),
            hoy.get(Calendar.MONTH),
            hoy.get(Calendar.DAY_OF_MONTH)
        )

        selector.datePicker.maxDate = hoy.timeInMillis
        selector.show()
    }

    private fun enviarFormulario() {
        val datos = RegistroRequest(
            nombres = leer(R.id.edtNombres),
            apellido_paterno = leer(R.id.edtApellidoPaterno),
            apellido_materno = leer(R.id.edtApellidoMaterno),
            telefono = leer(R.id.edtTelefono),
            correo = leer(R.id.edtCorreo),
            fecha_nacimiento = leer(R.id.edtFechaNacimiento),
            municipio = leer(R.id.edtMunicipio),
            colonia = leer(R.id.edtColonia),
            cp = leer(R.id.edtCodigoPostal),
            nombre_usuario = leer(R.id.edtNombreUsuario),
            contrasena = leer(R.id.edtContrasenia),
            confirmar = leer(R.id.edtConfirmarContrasenia)
        )

        presentador.registrarLector(datos)
    }

    private fun leer(id: Int): String {
        return findViewById<EditText>(id).text.toString()
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun habilitarBotonRegistro(habilitado: Boolean) {
        btnCrearCuenta.isEnabled = habilitado
    }

    fun abrirLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}