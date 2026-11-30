package com.example.app_sibcap.presentador

import android.util.Patterns
import com.example.app_sibcap.vista.EditarPerfilActivity
import androidx.lifecycle.lifecycleScope
import com.example.app_sibcap.modelo.clsPerfilModelo
import com.example.app_sibcap.modelo.SesionManager
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class clsEditarPerfilPresenter(
    private val vista: EditarPerfilActivity
) {

    private val modelo = clsPerfilModelo()
    private val sesion = SesionManager(vista)

    private var operacionEnCurso = false


    fun cargarDatos(token: String) {

        if (operacionEnCurso) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {

            vista.mostrarCarga("Cargando información…")

            try {

                val respuesta = modelo.obtenerPerfil(token)

                if (respuesta.success && respuesta.data != null) {

                    vista.mostrarDatos(respuesta.data)
                    vista.ocultarCarga()

                } else {

                    vista.mostrarErrorConsulta(
                        respuesta.message.ifBlank {
                            "No fue posible consultar tus datos."
                        }
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                when (e.code()) {

                    401 -> vista.sesionExpirada()

                    403 -> vista.mostrarErrorConsulta(
                        "No tienes permiso para consultar este perfil."
                    )

                    404 -> vista.mostrarErrorConsulta(
                        "No se encontró el perfil del lector."
                    )

                    else -> vista.mostrarErrorConsulta(
                        "No fue posible consultar tus datos."
                    )
                }

            } catch (e: IOException) {

                vista.mostrarErrorConsulta(
                    "Verifica tu conexión a Internet."
                )

            } catch (e: SerializationException) {

                vista.mostrarErrorConsulta(
                    "No fue posible interpretar la respuesta del servidor."
                )

            } catch (e: Exception) {

                vista.mostrarErrorConsulta(
                    "Ocurrió un error inesperado al consultar tus datos."
                )

            } finally {

                operacionEnCurso = false
            }
        }
    }

    fun guardarCambios(
        usuario: String,
        correo: String,
        telefono: String
    ) {

        if (operacionEnCurso) return

        // Validar nombre de usuario
        if (usuario.isBlank()) {
            vista.mostrarError("Ingresa tu nombre de usuario.")
            return
        }

        if (usuario.length > 50) {
            vista.mostrarError(
                "El usuario no debe superar los 50 caracteres."
            )
            return
        }

        // Validar correo electrónico
        if (correo.isBlank()) {
            vista.mostrarError("Ingresa tu correo electrónico.")
            return
        }

        if (correo.length > 100) {
            vista.mostrarError(
                "El correo no debe superar los 100 caracteres."
            )
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            vista.mostrarError(
                "El correo electrónico no es válido."
            )
            return
        }

        // Validar teléfono opcional
        if (telefono.isNotEmpty() &&
            !telefono.matches(Regex("^[0-9+\\s()-]{7,15}$"))
        ) {
            vista.mostrarError(
                "El teléfono no tiene un formato válido."
            )
            return
        }

        vista.mostrarConfirmacion(usuario, correo, telefono)
    }

    fun confirmarEdicion(
        usuario: String,
        correo: String,
        telefono: String
    ) {

        if (operacionEnCurso) return

        // Recuperar el token de la sesión compartida
        val token = sesion.token()

        if (token.isNullOrBlank()) {

            vista.sesionExpirada()
            return
        }

        // Enviar los cambios al servidor
        actualizarPerfil(
            token,
            usuario,
            correo,
            telefono
        )
    }


    private fun actualizarPerfil(
        token: String,
        usuario: String,
        correo: String,
        telefono: String
    ) {

        if (operacionEnCurso) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {

            vista.mostrarCarga("Guardando cambios…")

            try {

                val respuesta = modelo.actualizarPerfil(
                    token,
                    usuario,
                    correo,
                    telefono
                )

                if (respuesta.success && respuesta.data != null) {

                    vista.ocultarCarga()
                    vista.mostrarEdicionExitosa()

                } else {

                    vista.mostrarErrorGuardado(
                        respuesta.message.ifBlank {
                            "No fue posible actualizar el perfil."
                        }
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                when (e.code()) {

                    400 -> vista.mostrarErrorGuardado(
                        "Los datos proporcionados no son válidos."
                    )

                    401 -> vista.sesionExpirada()

                    403 -> vista.mostrarErrorGuardado(
                        "No tienes permiso para actualizar este perfil."
                    )

                    404 -> vista.mostrarErrorGuardado(
                        "No se encontró el perfil del lector."
                    )

                    409 -> vista.mostrarErrorGuardado(
                        "El correo o nombre de usuario ya está registrado."
                    )

                    else -> vista.mostrarErrorGuardado(
                        "No fue posible actualizar el perfil."
                    )
                }

            } catch (e: IOException) {

                vista.mostrarErrorGuardado(
                    "No fue posible confirmar los cambios. Verifica tu conexión."
                )

            } catch (e: SerializationException) {

                vista.mostrarErrorGuardado(
                    "No fue posible confirmar los cambios. La respuesta del servidor no es válida."
                )

            } catch (e: Exception) {

                vista.mostrarErrorGuardado(
                    "Ocurrió un error inesperado al actualizar el perfil."
                )

            } finally {

                operacionEnCurso = false
            }
        }
    }

}
