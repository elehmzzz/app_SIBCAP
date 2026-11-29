package com.example.app_sibcap.modelo
import java.security.MessageDigest

object clsAccesibilidadLocalModelo {

    private var sesionAsociada: String? = null
    private var textoGrande: Boolean = false
    private var altoContraste: Boolean = false
    private var preferenciasCargadas: Boolean = false

    fun generarIdentificadorSesion(token: String): String {
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))

        return hash.joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }
    }

    fun guardar(
        identificadorSesion: String,
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {
        sesionAsociada = identificadorSesion
        this.textoGrande = textoGrande
        this.altoContraste = altoContraste
        preferenciasCargadas = true
    }

    fun tienePreferencias(identificadorSesion: String): Boolean {
        return preferenciasCargadas &&
                sesionAsociada == identificadorSesion
    }

    fun obtenerTextoGrande(identificadorSesion: String): Boolean {
        return tienePreferencias(identificadorSesion) && textoGrande
    }

    fun obtenerAltoContraste(identificadorSesion: String): Boolean {
        return tienePreferencias(identificadorSesion) && altoContraste
    }

    fun limpiar() {
        sesionAsociada = null
        textoGrande = false
        altoContraste = false
        preferenciasCargadas = false
    }
}
