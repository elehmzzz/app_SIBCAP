package com.example.app_sibcap.vista

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import com.example.app_sibcap.R
import com.example.app_sibcap.presentador.clsPerfilPresenter
import com.example.app_sibcap.modelo.DatosPerfil
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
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

    // Componente compartido de estados
    private lateinit var estadoView: EstadoView
    private lateinit var scrollPerfil: View

    // PRESENTADOR
    private lateinit var presenter: clsPerfilPresenter

    // Administrador de sesión compartido
    private lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        // Plantilla compartida
        Plantilla.aplicarMargenes(this)
        Plantilla.configurarNavegacion(this, Plantilla.PERFIL)

        // Inicializar componentes, sesión y presentador
        inicializarComponentes()
        inicializarDatosPerfil()

        sesion = SesionManager(this)
        presenter = clsPerfilPresenter(this)

        // Navegación hacia Opciones de cuenta
        btnOpcionesCuenta.setOnClickListener {

            val intent = Intent(
                this,
                OpcionesCuentaActivity::class.java
            )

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

        estadoView = findViewById(R.id.estadoView)
        scrollPerfil = findViewById(R.id.scrollPerfil)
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

        val txtEtiqueta =
            contenedor.findViewById<TextView>(R.id.txtEtiquetaDato)

        val txtValor =
            contenedor.findViewById<TextView>(R.id.txtValorDato)

        txtEtiqueta.text = etiqueta
        txtValor.text = valor
    }

    override fun onResume() {
        super.onResume()

        aplicarAccesibilidad()
        consultarPerfil()
    }

    // Aplicar las preferencias visuales del lector

    private fun aplicarAccesibilidad() {

        val raiz = findViewById<View>(R.id.main)

        AccesibilidadHelper.aplicarPreferencias(raiz)

        if (estadoView.visibility == View.VISIBLE) {

            val simbolo =
                estadoView.findViewById<TextView>(
                    R.id.estadoSimbolo
                )

            val esError =
                simbolo.visibility == View.VISIBLE &&
                        simbolo.text.toString() == "!"

            AccesibilidadHelper.aplicarContrasteEstado(
                estadoView,
                esError
            )
        }
    }


    private fun consultarPerfil() {

        val token = sesion.token()

        if (!token.isNullOrBlank()) {

            presenter.obtenerPerfil(token)

        } else {

            sesionExpirada()
        }
    }

    // Mostrar el componente compartido de carga
    fun mostrarCarga() {

        scrollPerfil.visibility = View.INVISIBLE

        estadoView.mostrarCarga(
            "Cargando perfil",
            "Estamos consultando los datos de tu cuenta. Espera un momento."
        )

        AccesibilidadHelper.aplicarPreferencias(estadoView)

        AccesibilidadHelper.aplicarContrasteEstado(
            estadoView,
            esError = false
        )
    }


    // Ocultar el estado y recuperar el contenido
    fun ocultarCarga() {

        estadoView.ocultarEstado()

        scrollPerfil.visibility = View.VISIBLE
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
        configurarDato(
            datoNombre,
            "Nombre(s)",
            datos.nombres
        )

        configurarDato(
            datoApellidoPaterno,
            "Apellido paterno",
            datos.apellidoPaterno
        )

        configurarDato(
            datoApellidoMaterno,
            "Apellido materno",
            datos.apellidoMaterno ?: "—"
        )

        configurarDato(
            datoCorreo,
            "Correo electrónico",
            datos.correo
        )

        configurarDato(
            datoUsuario,
            "Usuario",
            datos.nombreUsuario
        )

        configurarDato(
            datoTelefono,
            "Teléfono",
            datos.telefono ?: "—"
        )

        ocultarCarga()
    }

    // Mostrar error mediante el componente compartido
    fun mostrarError(mensaje: String) {

        scrollPerfil.visibility = View.INVISIBLE

        estadoView.mostrarError(
            "No pudimos cargar tu perfil",
            mensaje
        ) {
            consultarPerfil()
        }

        AccesibilidadHelper.aplicarPreferencias(estadoView)

        AccesibilidadHelper.aplicarContrasteEstado(
            estadoView,
            esError = true
        )
    }


    // Manejar sesiones inválidas o expiradas
    fun sesionExpirada() {

        estadoView.ocultarEstado()

        // Limpiar las preferencias visuales en memoria
        clsAccesibilidadLocalModelo.limpiar()

        // Limpiar la sesión compartida
        sesion.cerrar()

        Toast.makeText(
            this,
            "Tu sesión ha expirado. Inicia sesión nuevamente.",
            Toast.LENGTH_LONG
        ).show()

        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
