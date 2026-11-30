package com.example.app_sibcap.presentador

import android.view.View
import com.example.app_sibcap.modelo.clsLoginModelo
import com.example.app_sibcap.modelo.clsPreferenciasModelo
import com.example.app_sibcap.vista.LoginActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsPreferenciasAccesibilidadModelo
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
class clsLoginPresenter(private val view: LoginActivity) {

    private val modelo = clsLoginModelo()
    private val modeloAccesibilidad = clsPreferenciasAccesibilidadModelo()
    private val modeloLocal = clsAccesibilidadLocalModelo
    private val sesion = SesionManager(view)

    //funcion que recibe el nombre de usuario/correo y la contraseña
    fun realizarLogin(usuario: String, clave:String){

        if(usuario.isEmpty() || clave.isEmpty()){
            view.mostrarError("Porfavor, ingresa tu usuario y tu contraseña")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try{
                val respuesta = withContext(Dispatchers.IO){
                    modelo.autenticarUsuario(usuario, clave)
                }

                if (respuesta.exito) {
                    // Limpiar las preferencias de la sesión anterior
                    modeloLocal.limpiar()

                    sesion.guardar(respuesta.token, respuesta.tipoUsuario, respuesta.nombre)

                    // Recuperar las preferencias de accesibilidad del lector
                    if (respuesta.tipoUsuario == "lector") {
                        if (!cargarPreferenciasAccesibilidad(respuesta.token)) return@launch
                    }

                    val preferencias = clsPreferenciasModelo(view)
                    if (preferencias.yaVioBienvenida(usuario)) {
                        view.abrirCatalogo(respuesta.nombre)
                    } else {
                        view.abrirBienvenida(respuesta.nombre, usuario)
                    }
                }

            }catch (e: Exception){
                view.mostrarError("Error de conexión: ${e.localizedMessage ?: "Error desconocido"}")
            }
        }

    }

    // Recuperar las preferencias de accesibilidad del lector
    private suspend fun cargarPreferenciasAccesibilidad(token: String): Boolean {
        if (token.isBlank() || sesion.token() != token) return false

        try {
            val respuesta = modeloAccesibilidad.obtenerPreferencias(token)

            if (sesion.token() != token) return false

            val datos = respuesta.data

            if (respuesta.success && datos != null) {
                val identificadorSesion = modeloLocal.generarIdentificadorSesion(token)
                val textoGrande = datos.tamanoTexto == "grande"
                val altoContraste = datos.altoContraste

                modeloLocal.guardar(identificadorSesion, textoGrande, altoContraste)
            } else {
                view.mostrarError("No se pudieron cargar las preferencias de accesibilidad.")
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: HttpException) {
            if (sesion.token() != token) return false

            if (e.code() == 401 || e.code() == 403) {
                modeloLocal.limpiar()
                sesion.cerrar()

                val mensaje = if (e.code() == 401) "Tu sesión ha expirado." else "Tu cuenta no está disponible."
                view.mostrarError(mensaje)
                return false
            }

            view.mostrarError("No se pudieron cargar las preferencias de accesibilidad.")

        } catch (e: Exception) {
            if (sesion.token() != token) return false

            view.mostrarError("No se pudieron cargar las preferencias de accesibilidad.")
        }

        return sesion.token() == token
    }

}