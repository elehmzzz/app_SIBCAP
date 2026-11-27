package com.example.app_sibcap.modelo

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PreferenciasAccesibilidadRequest(

    @SerialName("tamano_texto")
    val tamanoTexto: String,

    @SerialName("alto_contraste")
    val altoContraste: Boolean

)