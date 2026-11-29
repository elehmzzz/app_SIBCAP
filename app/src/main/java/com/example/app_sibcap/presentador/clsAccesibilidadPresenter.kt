package com.example.app_sibcap.presentador

import androidx.lifecycle.lifecycleScope
import com.example.app_sibcap.modelo.clsPreferenciasAccesibilidadModelo
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.vista.AccesibilidadActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class clsAccesibilidadPresenter(private val vista: AccesibilidadActivity) {

    private val modelo = clsPreferenciasAccesibilidadModelo()
    private val modeloLocal = clsAccesibilidadLocalModelo
    private val sesion = SesionManager(vista)

    private var operacionEnCurso = false

    // VERIFICAR SESIÓN

    private fun sesionVigente(token: String): Boolean {
        return token.isNotBlank() && sesion.token() == token
    }

    private fun sincronizarPreferenciasLocales(
        token: String,
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {
        if (!sesionVigente(token)) return

        val identificadorSesion = modeloLocal.generarIdentificadorSesion(token)
        modeloLocal.guardar(identificadorSesion, textoGrande, altoContraste)
    }

    // CONSULTAR PREFERENCIAS

    fun cargarPreferencias(token: String) {
        if (operacionEnCurso || !sesionVigente(token)) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {
            try {
                vista.mostrarCarga("Cargando preferencias…")

                val respuesta = modelo.obtenerPreferencias(token)

                if (!sesionVigente(token)) return@launch

                if (respuesta.success && respuesta.data != null) {
                    val textoGrande = respuesta.data.tamanoTexto == "grande"
                    val altoContraste = respuesta.data.altoContraste

                    sincronizarPreferenciasLocales(token, textoGrande, altoContraste)
                    vista.mostrarPreferencias(textoGrande, altoContraste)
                } else {
                    vista.mostrarErrorConsulta(
                        respuesta.message.ifBlank { "No fue posible consultar las preferencias." }
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                if (sesionVigente(token)) mostrarErrorHttp(e, false)

            } catch (e: IOException) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorConsulta("Verifica tu conexión a Internet.")
                }

            } catch (e: SerializationException) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorConsulta("No fue posible interpretar las preferencias.")
                }

            } catch (e: Exception) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorConsulta("Ocurrió un error inesperado al consultar las preferencias.")
                }

            } finally {
                operacionEnCurso = false
            }
        }
    }

    // CONFIRMAR CAMBIOS

    fun solicitarConfirmacion(textoGrande: Boolean, altoContraste: Boolean) {
        if (operacionEnCurso) return

        vista.mostrarConfirmacion(textoGrande, altoContraste)
    }

    fun confirmarCambios(textoGrande: Boolean, altoContraste: Boolean) {
        if (operacionEnCurso) return

        val token = sesion.token()

        if (token.isNullOrBlank()) {
            vista.sesionExpirada()
            return
        }

        guardarPreferencias(token, textoGrande, altoContraste)
    }

    // GUARDAR PREFERENCIAS

    private fun guardarPreferencias(
        token: String,
        textoGrande: Boolean,
        altoContraste: Boolean
    ) {
        if (operacionEnCurso || !sesionVigente(token)) return

        operacionEnCurso = true

        vista.lifecycleScope.launch {
            try {
                vista.mostrarCarga("Guardando preferencias…")

                val respuesta = modelo.guardarPreferencias(token, textoGrande, altoContraste)

                if (!sesionVigente(token)) return@launch

                if (respuesta.success && respuesta.data != null) {
                    val textoGrandeConfirmado = respuesta.data.tamanoTexto == "grande"
                    val altoContrasteConfirmado = respuesta.data.altoContraste

                    sincronizarPreferenciasLocales(token, textoGrandeConfirmado, altoContrasteConfirmado)
                    vista.mostrarPreferencias(textoGrandeConfirmado, altoContrasteConfirmado)

                    vista.mostrarMensaje(
                        respuesta.message.ifBlank { "Preferencias guardadas correctamente." }
                    )
                } else {
                    vista.mostrarErrorGuardado(
                        respuesta.message.ifBlank { "No fue posible guardar las preferencias." }
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                if (sesionVigente(token)) mostrarErrorHttp(e, true)

            } catch (e: IOException) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorGuardado("No fue posible confirmar el guardado. Verifica tu conexión.")
                }

            } catch (e: SerializationException) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorGuardado("No fue posible interpretar la respuesta del servidor.")
                }

            } catch (e: Exception) {
                if (sesionVigente(token)) {
                    vista.mostrarErrorGuardado("Ocurrió un error inesperado al guardar las preferencias.")
                }

            } finally {
                operacionEnCurso = false
            }
        }
    }

    // MANEJAR ERRORES HTTP

    private fun mostrarErrorHttp(e: HttpException, duranteGuardado: Boolean) {
        if (e.code() == 401) {
            vista.sesionExpirada()
            return
        }

        if (e.code() == 403) {
            modeloLocal.limpiar()
        }

        val mensaje = when (e.code()) {
            400 -> "Las preferencias seleccionadas no son válidas."
            403 -> "Tu cuenta no está disponible."
            else -> "No fue posible procesar las preferencias."
        }

        if (duranteGuardado && e.code() != 403) {
            vista.mostrarErrorGuardado(mensaje)
        } else {
            vista.mostrarErrorConsulta(mensaje)
        }
    }

    // REGRESAR AL PERFIL

    fun volverPerfil() {
        if (operacionEnCurso) return

        vista.volverPerfil()
    }
}
