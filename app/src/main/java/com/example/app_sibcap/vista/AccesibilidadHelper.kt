package com.example.app_sibcap.vista

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.EditText
import android.widget.Button
import android.widget.CompoundButton
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.ImageViewCompat
import com.example.app_sibcap.R
import com.example.app_sibcap.modelo.SesionManager
import com.example.app_sibcap.modelo.clsAccesibilidadLocalModelo
import java.util.WeakHashMap
import kotlin.math.roundToInt

object AccesibilidadHelper {

    private val modeloLocal = clsAccesibilidadLocalModelo

    private const val FACTOR_TEXTO = 1.25f
    private const val FACTOR_BOTON = 1.20f

    // Tamaños originales
    private val tamanosOriginales = WeakHashMap<TextView, Float>()
    private val alturasOriginales = WeakHashMap<Button, Int>()
    private val minimosOriginales = WeakHashMap<Button, Int>()

    // Fondos y colores originales
    private data class FondoOriginal(
        val estado: Drawable.ConstantState?,
        val fondoAlternativo: Drawable?,
        val tinte: ColorStateList?
    )

    private val fondosOriginales = WeakHashMap<View, FondoOriginal>()
    private val coloresTextoOriginales = WeakHashMap<TextView, ColorStateList>()
    private val coloresHintOriginales = WeakHashMap<EditText, ColorStateList>()
    private val tintesIconosOriginales = WeakHashMap<ImageView, ColorStateList?>()

    // Identificar la sesión actual del lector
    private fun obtenerIdentificadorSesion(context: Context): String? {
        val sesion = SesionManager(context)

        if (sesion.tipoUsuario() != "lector") return null

        val token = sesion.token()

        if (token.isNullOrBlank()) return null

        return modeloLocal.generarIdentificadorSesion(token)
    }

    fun tienePreferencias(context: Context): Boolean {
        val identificador = obtenerIdentificadorSesion(context) ?: return false
        return modeloLocal.tienePreferencias(identificador)
    }

    fun textoGrandeActivo(context: Context): Boolean {
        val identificador = obtenerIdentificadorSesion(context) ?: return false
        return modeloLocal.obtenerTextoGrande(identificador)
    }

    fun altoContrasteActivo(context: Context): Boolean {
        val identificador = obtenerIdentificadorSesion(context) ?: return false
        return modeloLocal.obtenerAltoContraste(identificador)
    }

    // Aplicar ambas preferencias
    fun aplicarPreferencias(raiz: View) {
        aplicarTamanoTexto(raiz)
        aplicarAltoContraste(raiz)
    }

    // ==========================================
    // TEXTO Y BOTONES GRANDES
    // ==========================================

    fun aplicarTamanoTexto(raiz: View) {
        val activo = textoGrandeActivo(raiz.context)
        recorrerComponentes(raiz, activo)
    }

    private fun recorrerComponentes(vista: View, activo: Boolean) {

        if (vista is TextView) {
            val tamanoOriginal = tamanosOriginales.getOrPut(vista) { vista.textSize }
            val tamanoNuevo = if (activo) tamanoOriginal * FACTOR_TEXTO else tamanoOriginal

            vista.setTextSize(TypedValue.COMPLEX_UNIT_PX, tamanoNuevo)
        }

        // Excluir CheckBox y otros CompoundButton
        if (vista is Button && vista !is CompoundButton) {

            val minimoOriginal = minimosOriginales.getOrPut(vista) { vista.minimumHeight }
            val minimoAccesible = (58 * vista.resources.displayMetrics.density).roundToInt()
            val parametros = vista.layoutParams

            if (parametros != null) {
                val alturaOriginal = alturasOriginales.getOrPut(vista) { parametros.height }

                parametros.height = if (activo && alturaOriginal > 0) {
                    maxOf((alturaOriginal * FACTOR_BOTON).roundToInt(), minimoAccesible)
                } else {
                    alturaOriginal
                }

                vista.layoutParams = parametros
            }

            vista.minimumHeight = if (activo) {
                maxOf(minimoOriginal, minimoAccesible)
            } else {
                minimoOriginal
            }
        }

        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                recorrerComponentes(vista.getChildAt(i), activo)
            }
        }
    }

    // ==========================================
    // ALTO CONTRASTE
    // ==========================================

    fun aplicarAltoContraste(raiz: View) {
        val activo = altoContrasteActivo(raiz.context)
        recorrerContraste(raiz, activo)
    }

    private fun recorrerContraste(vista: View, activo: Boolean) {

        if (activo) {

            // Botones secundarios identificados mediante etiquetas
            if (vista.tag == "accesibilidad_secundario") {
                cambiarFondoDrawable(vista, R.drawable.bg_contraste_boton_secundario)
            } else {

                when (vista.id) {

                    // Fondos principales
                    R.id.main -> cambiarFondoColor(vista, R.color.contraste_fondo)
                    R.id.encabezado -> cambiarFondoColor(vista, R.color.contraste_encabezado)
                    R.id.navegacion -> cambiarFondoColor(vista, R.color.contraste_navegacion)
                    R.id.contenedorResumenCuenta -> cambiarFondoColor(vista, R.color.contraste_tarjeta)

                    // Tarjetas
                    R.id.datoNombre,
                    R.id.datoApellidoPaterno,
                    R.id.datoApellidoMaterno,
                    R.id.datoCorreo,
                    R.id.datoUsuario,
                    R.id.datoTelefono,
                    R.id.contenedorTextoGrande,
                    R.id.contenedorAltoContraste ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_tarjeta_dato)

                    // Botones primarios
                    R.id.btnOpcionesCuenta,
                    R.id.btnEditarInformacion,
                    R.id.btnCambiarContrasenia,
                    R.id.btnAccesibilidad,
                    R.id.btnVerBienvenida,
                    R.id.btnCerrarSesion,
                    R.id.btnGuardarCambios,
                    R.id.btnConfirmarEdicion,
                    R.id.btnVolverPerfil,
                    R.id.btnAplicarCambios,
                    R.id.btnConfirmarAccesibilidad,
                    R.id.estadoBoton ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_boton_primario)

                    // Campos de edición
                    R.id.edtUsuario,
                    R.id.edtCorreo,
                    R.id.edtTelefono ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_campo_texto)

                    // Botón cancelar
                    R.id.btnCancelarEdicion ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_boton_cancelar)

                    // Estado de carga
                    R.id.estadoView ->
                        cambiarFondoColor(vista, R.color.contraste_fondo)

                    // Diálogos
                    R.id.estadoTarjeta,
                    R.id.contenedorDialogoConfirmarEdicion,
                    R.id.contenedorDialogoEdicionExitosa,
                    R.id.contenedorDialogoConfirmarAccesibilidad ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_dialogo)

                    // Indicadores de navegación
                    R.id.indicadorCatalogo,
                    R.id.indicadorPrestamos,
                    R.id.indicadorPerfil ->
                        cambiarFondoColor(vista, R.color.contraste_indicador)
                }
            }

            // Textos
            if (vista is TextView) {
                aplicarColorTexto(vista)
            }

            // Hints de los campos
            if (vista is EditText) {
                coloresHintOriginales.getOrPut(vista) { vista.hintTextColors }
                vista.setHintTextColor(obtenerColor(vista, R.color.contraste_texto_secundario))
            }

            // Iconos
            if (vista is ImageView && (perteneceANavegacion(vista) || vista.id == R.id.btnEncabezadoRegresar)) {

                if (!tintesIconosOriginales.containsKey(vista)) {
                    tintesIconosOriginales[vista] = ImageViewCompat.getImageTintList(vista)
                }

                ImageViewCompat.setImageTintList(vista, ColorStateList.valueOf(obtenerColor(vista, R.color.contraste_icono)))
            }

        } else {

            // Restaurar fondo original
            restaurarFondo(vista)

            // Restaurar textos
            if (vista is TextView) {
                coloresTextoOriginales[vista]?.let { vista.setTextColor(it) }
            }

            // Restaurar hints
            if (vista is EditText) {
                coloresHintOriginales.remove(vista)?.let { vista.setHintTextColor(it) }
            }

            // Restaurar iconos
            if (vista is ImageView && tintesIconosOriginales.containsKey(vista)) {
                ImageViewCompat.setImageTintList(vista, tintesIconosOriginales[vista])
            }
        }

        // CheckBox personalizados de accesibilidad
        if (vista is CompoundButton && (vista.id == R.id.chkTextoGrande || vista.id == R.id.chkAltoContraste)) {

            val recurso = if (activo) {
                R.drawable.bg_contraste_check
            } else {
                R.drawable.bg_check_accesibilidad
            }

            vista.foreground = ContextCompat.getDrawable(vista.context, recurso)?.mutate()
            vista.refreshDrawableState()
        }

        // Recorrer los componentes hijos
        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                recorrerContraste(vista.getChildAt(i), activo)
            }
        }
    }

    // Cambiar el color de los textos
    private fun aplicarColorTexto(vista: TextView) {

        val original = coloresTextoOriginales.getOrPut(vista) { vista.textColors }
        val colorOriginal = original.defaultColor

        val colorNuevo = when {

            // Botones secundarios identificados mediante etiquetas
            vista.tag == "accesibilidad_secundario" ->
                R.color.contraste_texto_boton_secundario

            // Botones primarios
            vista.id == R.id.btnOpcionesCuenta ||
                    vista.id == R.id.btnEditarInformacion ||
                    vista.id == R.id.btnCambiarContrasenia ||
                    vista.id == R.id.btnAccesibilidad ||
                    vista.id == R.id.btnVerBienvenida ||
                    vista.id == R.id.btnCerrarSesion ||
                    vista.id == R.id.btnGuardarCambios ||
                    vista.id == R.id.btnConfirmarEdicion ||
                    vista.id == R.id.btnVolverPerfil ||
                    vista.id == R.id.btnAplicarCambios ||
                    vista.id == R.id.btnConfirmarAccesibilidad ||
                    vista.id == R.id.estadoBoton ->
                R.color.contraste_texto_boton_primario

            // Botón cancelar
            vista.id == R.id.btnCancelarEdicion ->
                R.color.contraste_texto_boton_secundario

            // Campos de edición
            vista is EditText ->
                R.color.contraste_texto_principal

            // Estados de carga y error
            vista.id == R.id.estadoTitulo ->
                R.color.contraste_texto_principal

            vista.id == R.id.estadoMensaje ->
                R.color.contraste_texto_secundario

            // Textos secundarios
            colorOriginal == obtenerColor(vista, R.color.lector_texto_secundario) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_hint) ->
                R.color.contraste_texto_secundario

            // Textos principales
            colorOriginal == obtenerColor(vista, R.color.lector_texto_principal) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_negro) ->
                R.color.contraste_texto_principal

            else -> return
        }

        vista.setTextColor(obtenerColor(vista, colorNuevo))
    }

    // ==========================================
    // CONSERVAR Y RESTAURAR FONDOS
    // ==========================================

    private fun guardarFondoOriginal(vista: View) {

        if (fondosOriginales.containsKey(vista)) return

        val fondo = vista.background

        fondosOriginales[vista] = FondoOriginal(
            estado = fondo?.constantState,
            fondoAlternativo = if (fondo?.constantState == null) fondo else null,
            tinte = ViewCompat.getBackgroundTintList(vista)
        )
    }

    // Cambiar el fondo conservando el padding actual
    private fun cambiarFondoColor(vista: View, color: Int) {

        guardarFondoOriginal(vista)

        val padding = intArrayOf(vista.paddingLeft, vista.paddingTop, vista.paddingRight, vista.paddingBottom)

        vista.background = ColorDrawable(obtenerColor(vista, color))

        ViewCompat.setBackgroundTintList(vista, ColorStateList.valueOf(obtenerColor(vista, color)))

        vista.setPadding(padding[0], padding[1], padding[2], padding[3])
    }

    // Cambiar el drawable conservando el padding actual
    private fun cambiarFondoDrawable(vista: View, drawable: Int) {

        guardarFondoOriginal(vista)

        val padding = intArrayOf(vista.paddingLeft, vista.paddingTop, vista.paddingRight, vista.paddingBottom)

        vista.background = ContextCompat.getDrawable(vista.context, drawable)?.mutate()

        ViewCompat.setBackgroundTintList(vista, null)

        vista.setPadding(padding[0], padding[1], padding[2], padding[3])
    }

    // Restaurar el fondo original
    private fun restaurarFondo(vista: View) {

        val original = fondosOriginales.remove(vista) ?: return

        val padding = intArrayOf(vista.paddingLeft, vista.paddingTop, vista.paddingRight, vista.paddingBottom)

        ViewCompat.setBackgroundTintList(vista, null)

        vista.background = original.estado?.newDrawable(vista.resources)?.mutate() ?: original.fondoAlternativo

        ViewCompat.setBackgroundTintList(vista, original.tinte)

        vista.setPadding(padding[0], padding[1], padding[2], padding[3])
    }

    private fun obtenerColor(vista: View, color: Int): Int {
        return ContextCompat.getColor(vista.context, color)
    }

    private fun perteneceANavegacion(vista: View): Boolean {

        var padre = vista.parent

        while (padre is View) {

            if (padre.id == R.id.navegacion) return true

            padre = padre.parent
        }

        return false
    }

    // ==========================================
    // ESTADOS DE CARGA, VACÍO Y ERROR
    // ==========================================

    // Adaptar los colores dinámicos del componente EstadoView
    fun aplicarContrasteEstado(estado: EstadoView, esError: Boolean = false) {

        val activo = altoContrasteActivo(estado.context)

        val circulo = estado.findViewById<View>(R.id.estadoCirculo)
        val progreso = estado.findViewById<ProgressBar>(R.id.estadoProgreso)
        val simbolo = estado.findViewById<TextView>(R.id.estadoSimbolo)

        val colorCirculo = when {
            activo -> R.color.contraste_tarjeta
            esError -> R.color.sib_circulo_error
            progreso.visibility == View.VISIBLE -> R.color.sib_circulo_carga
            else -> R.color.sib_tarjeta
        }

        val colorProgreso = if (activo) R.color.contraste_icono else R.color.sib_primario

        val colorSimbolo = when {
            activo && esError -> R.color.contraste_error
            activo -> R.color.contraste_icono
            esError -> R.color.sib_error_icono
            else -> R.color.sib_primario
        }

        circulo.backgroundTintList = ColorStateList.valueOf(obtenerColor(circulo, colorCirculo))

        progreso.indeterminateTintList = ColorStateList.valueOf(obtenerColor(progreso, colorProgreso))

        simbolo.setTextColor(obtenerColor(simbolo, colorSimbolo))

        // Adaptar el botón y evitar el tinte morado
        val boton = estado.findViewById<Button>(R.id.estadoBoton)

        val colorBoton = if (activo) R.color.contraste_boton_primario else R.color.sib_primario

        val colorTextoBoton = if (activo) R.color.contraste_texto_boton_primario else R.color.sib_blanco

        ViewCompat.setBackgroundTintList(boton, ColorStateList.valueOf(obtenerColor(boton, colorBoton)))

        boton.setTextColor(obtenerColor(boton, colorTextoBoton))
    }
}
