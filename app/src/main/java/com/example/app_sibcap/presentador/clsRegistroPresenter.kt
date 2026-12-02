
package com.example.app_sibcap.presentador

import androidx.lifecycle.lifecycleScope
import com.example.app_sibcap.modelo.RegistroRequest
import com.example.app_sibcap.modelo.cslRegistroModelo
import com.example.app_sibcap.vista.RegistroActivity
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class clsRegistroPresenter(private val vista: RegistroActivity){
    private val modelo= cslRegistroModelo()

    fun registrarLector(datos: RegistroRequest){
        if(datos.contrasena!= datos.confirmar){
            vista.mostrarMensaje("Las contraseñas no coinciden.")
            return
        }

        vista.habilitarBotonRegistro(false)

        vista.lifecycleScope.launch {
            try {
                val respuesta = modelo.registrarLector(datos)
                vista.mostrarMensaje(respuesta.message)

                if (respuesta.success) {
                    vista.abrirLogin()
                }
            } catch (e: HttpException) {
                val mensaje = runCatching {
                    val cuerpo = e.response()?.errorBody()?.string().orEmpty()
                    JSONObject(cuerpo).getString("message")
                }.getOrDefault("No se pudo crear la cuenta.")

                vista.mostrarMensaje(mensaje)
            } catch (e: SerializationException) {
                vista.mostrarMensaje("El servidor devolvió una respuesta inesperada.")
            } catch (e: IOException) {
                vista.mostrarMensaje("No se pudo conectar con el servidor.")
            } finally {
                vista.habilitarBotonRegistro(true)
            }
        }
    }
}