package com.example.app_sibcap.presentador

import com.example.app_sibcap.vista.OpcionesCuentaActivity

class clsOpcionesCuentaPresenter(
    private val vista: OpcionesCuentaActivity
) {

    fun editarInformacion() {
        vista.abrirEditarInformacion()
    }

    fun cambiarContrasenia() {

    }

    fun abrirAccesibilidad() {
        vista.abrirAccesibilidad()
    }

    fun cerrarSesion() {

    }
}