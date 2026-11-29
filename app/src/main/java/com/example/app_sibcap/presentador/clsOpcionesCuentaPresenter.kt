package com.example.app_sibcap.presentador

import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import com.example.app_sibcap.vista.OpcionesCuentaActivity

class clsOpcionesCuentaPresenter(private val vista: OpcionesCuentaActivity) {

    private val sesion = SesionManager(vista)
    private val modeloLocal = clsAccesibilidadLocalModelo

    fun editarInformacion() {
        vista.abrirEditarInformacion()
    }

    fun cambiarContrasenia() {
        vista.mostrarMensaje("La opción de cambiar contraseña aún no está disponible.")
    }

    fun abrirAccesibilidad() {
        vista.abrirAccesibilidad()
    }

    fun verBienvenida() {
        vista.abrirBienvenida()
    }

    fun cerrarSesion() {
        vista.mostrarConfirmacionCerrarSesion()
    }

    fun confirmarCerrarSesion() {
        modeloLocal.limpiar()
        sesion.cerrar()
        vista.regresarLogin()
    }
}
