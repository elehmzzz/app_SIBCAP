package com.example.app_sibcap.presentador

import androidx.lifecycle.lifecycleScope
import com.example.app_sibcap.modelo.clsPerfilModelo
import com.example.app_sibcap.vista.PerfilActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class clsPerfilPresenter(private val vista: PerfilActivity) {

    private val modelo = clsPerfilModelo()

    private var operacionEnCurso = false

    fun obtenerPerfil(token: String) {

        // Evitar consultas simultáneas
        if (operacionEnCurso) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {

            try {

                // Mostrar el componente compartido de carga
                vista.mostrarCarga()

                val respuesta = modelo.obtenerPerfil(token)

                if (respuesta.success && respuesta.data != null) {

                    vista.mostrarPerfil(respuesta.data)

                } else {

                    vista.mostrarError(
                        respuesta.message.ifBlank {
                            "No fue posible consultar el perfil."
                        }
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                when (e.code()) {

                    401 -> {
                        vista.sesionExpirada()
                    }

                    403 -> {
                        vista.mostrarError(
                            "No tienes permiso para consultar este perfil."
                        )
                    }

                    404 -> {
                        vista.mostrarError(
                            "No se encontró el perfil del lector."
                        )
                    }

                    else -> {
                        vista.mostrarError(
                            "No fue posible consultar el perfil."
                        )
                    }
                }

            } catch (e: IOException) {

                vista.mostrarError(
                    "Verifica tu conexión a Internet."
                )

            } catch (e: SerializationException) {

                vista.mostrarError(
                    "No fue posible interpretar la respuesta del servidor."
                )

            } catch (e: Exception) {

                vista.mostrarError(
                    "Ocurrió un error inesperado al consultar el perfil."
                )

            } finally {

                operacionEnCurso = false
            }
        }
    }
}
