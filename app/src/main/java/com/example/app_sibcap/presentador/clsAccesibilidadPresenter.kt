package com.example.app_sibcap.presentador

import androidx.lifecycle.lifecycleScope
import com.example.app_sibcap.modelo.clsPreferenciasAccesibilidadModelo
import com.example.app_sibcap.vista.AccesibilidadActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class clsAccesibilidadPresenter(
    private val vista: AccesibilidadActivity
) {

    // MODELO
    private val modelo = clsPreferenciasAccesibilidadModelo()

    private var operacionEnCurso = false

    // Consultar preferencias del lector
    fun cargarPreferencias(token: String) {

        if (operacionEnCurso) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {

            try {

                val respuesta = modelo.obtenerPreferencias(token)

                if (respuesta.success && respuesta.data != null) {

                    vista.mostrarPreferencias(
                        respuesta.data.tamanoTexto == "grande",
                        respuesta.data.altoContraste
                    )

                } else {

                    vista.mostrarMensaje(respuesta.message)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                mostrarErrorHttp(e)

            } catch (e: IOException) {

                vista.mostrarMensaje(
                    "Verifica tu conexión a Internet."
                )

            } catch (e: SerializationException) {

                vista.mostrarMensaje(
                    "No fue posible interpretar las preferencias."
                )

            } finally {

                operacionEnCurso = false
            }
        }
    }

    // Solicitar confirmación de los cambios
    fun solicitarConfirmacion(
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {

        if (operacionEnCurso) return

        vista.mostrarConfirmacion(
            textoGrande,
            altoContraste
        )
    }

    // Confirmar los cambios seleccionados
    fun confirmarCambios(
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {

        // Pendiente: obtener el token de la sesión
        // y llamar al método guardarPreferencias.

        vista.mostrarMensaje(
            "La integración de sesión aún no está disponible."
        )
    }

    // Guardar las preferencias en el servidor
    fun guardarPreferencias(
        token: String,
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {

        if (operacionEnCurso) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {

            try {

                val respuesta = modelo.guardarPreferencias(
                    token,
                    textoGrande,
                    altoContraste
                )

                if (respuesta.success && respuesta.data != null) {

                    vista.mostrarPreferencias(
                        respuesta.data.tamanoTexto == "grande",
                        respuesta.data.altoContraste
                    )

                    vista.mostrarMensaje(respuesta.message)

                    // Pendiente: aplicar visualmente
                    // las preferencias confirmadas.

                } else {

                    vista.mostrarMensaje(respuesta.message)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                mostrarErrorHttp(e)

            } catch (e: IOException) {

                vista.mostrarMensaje(
                    "No fue posible confirmar el guardado. Verifica tu conexión."
                )

            } catch (e: SerializationException) {

                vista.mostrarMensaje(
                    "No fue posible interpretar la respuesta del servidor."
                )

            } finally {

                operacionEnCurso = false
            }
        }
    }

    // Manejar errores HTTP
    private fun mostrarErrorHttp(e: HttpException) {

        val mensaje = when (e.code()) {

            400 -> "Las preferencias seleccionadas no son válidas."

            401 -> "Tu sesión ha vencido. Inicia sesión nuevamente."

            403 -> "Tu cuenta no está disponible."

            else -> "No fue posible procesar las preferencias."
        }

        vista.mostrarMensaje(mensaje)
    }

    // Regresar a Mi perfil
    fun volverPerfil() {

        vista.volverPerfil()
    }
}