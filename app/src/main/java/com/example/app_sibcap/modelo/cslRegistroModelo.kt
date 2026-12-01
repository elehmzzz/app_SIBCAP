package com.example.app_sibcap.modelo

class cslRegistroModelo {
    suspend fun registrarLector(datos: RegistroRequest): RegistroResponse{
        return RetrofitCliente.apiService.regitrarLector(datos)
    }
}