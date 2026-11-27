package com.example.app_sibcap.vista

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import com.example.app_sibcap.R
import com.example.app_sibcap.presentador.clsPerfilPresenter
import com.example.app_sibcap.modelo.DatosPerfil
import android.widget.Toast
import android.content.Intent
import android.widget.Button

class PerfilActivity : AppCompatActivity() {

    private lateinit var datoNombre: View
    private lateinit var datoApellidoPaterno: View
    private lateinit var datoApellidoMaterno: View
    private lateinit var datoCorreo: View
    private lateinit var datoUsuario: View
    private lateinit var datoTelefono: View
    private lateinit var btnOpcionesCuenta: Button
    private lateinit var txtNombreCompleto: TextView
    private lateinit var txtRolCuenta: TextView
    private lateinit var txtEstadoCuenta: TextView
    // PRESENTADOR
    private lateinit var presenter: clsPerfilPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        // Plantilla compartida: encabezado verde + barra inferior
        Plantilla.aplicarMargenes(this)
        Plantilla.configurarNavegacion(this, Plantilla.PERFIL)

        // Inicializar componentes y presentador
        inicializarComponentes()
        inicializarDatosPerfil()
        presenter = clsPerfilPresenter(this)

        // Navegación hacia Opciones de cuenta
        btnOpcionesCuenta.setOnClickListener {
            val intent = Intent(this, OpcionesCuentaActivity::class.java)
            startActivity(intent)
        }
    }


    private fun inicializarComponentes() {

        datoNombre = findViewById(R.id.datoNombre)
        datoApellidoPaterno = findViewById(R.id.datoApellidoPaterno)
        datoApellidoMaterno = findViewById(R.id.datoApellidoMaterno)
        datoCorreo = findViewById(R.id.datoCorreo)
        datoUsuario = findViewById(R.id.datoUsuario)
        datoTelefono = findViewById(R.id.datoTelefono)
        btnOpcionesCuenta = findViewById(R.id.btnOpcionesCuenta)
        txtNombreCompleto = findViewById(R.id.txtNombreCompleto)
        txtRolCuenta = findViewById(R.id.txtRolCuenta)
        txtEstadoCuenta = findViewById(R.id.txtEstadoCuenta)
    }


    private fun inicializarDatosPerfil() {

        configurarDato(datoNombre, "Nombre(s)", "—")

        configurarDato(datoApellidoPaterno, "Apellido paterno", "—")

        configurarDato(datoApellidoMaterno, "Apellido materno", "—")

        configurarDato(datoCorreo, "Correo electrónico", "—")

        configurarDato(datoUsuario, "Usuario", "—")

        configurarDato(datoTelefono, "Teléfono", "—")
    }

    private fun configurarDato(
        contenedor: View,
        etiqueta: String,
        valor: String
    ) {
        val txtEtiqueta = contenedor.findViewById<TextView>(R.id.txtEtiquetaDato)
        val txtValor = contenedor.findViewById<TextView>(R.id.txtValorDato)

        txtEtiqueta.text = etiqueta
        txtValor.text = valor
    }

    override fun onResume() {
        super.onResume()

        consultarPerfil()
    }

    private fun consultarPerfil() {

        val token = intent.getStringExtra("TOKEN")

        if (!token.isNullOrBlank()) {
            presenter.obtenerPerfil(token)
        } else {
            mostrarError("Debes iniciar sesión para consultar tu perfil.")
        }
    }

    fun mostrarPerfil(datos: DatosPerfil) {

        // Mostrar el nombre completo del lector
        txtNombreCompleto.text = listOfNotNull(
            datos.nombres,
            datos.apellidoPaterno,
            datos.apellidoMaterno
        ).filter { it.isNotBlank() }
            .joinToString(" ")

        txtRolCuenta.text = "Lector"

        // Mostrar los datos personales
        configurarDato(datoNombre, "Nombre(s)", datos.nombres)
        configurarDato(datoApellidoPaterno, "Apellido paterno", datos.apellidoPaterno)
        configurarDato(datoApellidoMaterno, "Apellido materno", datos.apellidoMaterno ?: "—")
        configurarDato(datoCorreo, "Correo electrónico", datos.correo)
        configurarDato(datoUsuario, "Usuario", datos.nombreUsuario)
        configurarDato(datoTelefono, "Teléfono", datos.telefono ?: "—")
    }
    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

}