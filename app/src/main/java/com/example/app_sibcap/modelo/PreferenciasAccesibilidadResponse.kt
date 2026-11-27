package com.example.app_sibcap.modelo

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PreferenciasAccesibilidadResponse(
    val success: Boolean,
    val message: String,
    val data: DatosPreferenciasAccesibilidad? = null
)

@Serializable
data class DatosPreferenciasAccesibilidad(

    @SerialName("tamano_texto")
    val tamanoTexto: String,

    @SerialName("alto_contraste")
    val altoContraste: Boolean
)