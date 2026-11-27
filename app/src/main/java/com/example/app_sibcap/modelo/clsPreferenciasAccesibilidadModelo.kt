package com.example.app_sibcap.modelo

class clsPreferenciasAccesibilidadModelo {
    // Consultar las preferencias del lector
    suspend fun obtenerPreferencias(
        token: String
    ): PreferenciasAccesibilidadResponse {

        return RetrofitCliente.apiService
            .obtenerPreferenciasAccesibilidad("Bearer $token")
    }

    // Guardar las preferencias del lector
    suspend fun guardarPreferencias(
        token: String,
        textoGrande: Boolean,
        altoContraste: Boolean
    ): PreferenciasAccesibilidadResponse {

        val datos = PreferenciasAccesibilidadRequest(
            tamanoTexto = if (textoGrande) "grande" else "normal",
            altoContraste = altoContraste
        )

        return RetrofitCliente.apiService
            .guardarPreferenciasAccesibilidad(
                "Bearer $token",
                datos
            )
    }
}