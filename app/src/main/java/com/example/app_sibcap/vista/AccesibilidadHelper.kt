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
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.widget.ImageViewCompat
import com.example.app_sibcap.R
import com.google.android.material.textfield.TextInputLayout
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
    private val minimosMultimediaOriginales = WeakHashMap<View, Int>()

    // Dimensiones originales de los controles del catálogo
    private data class DimensionesOriginales(
        val ancho: Int,
        val alto: Int,
        val minimo: Int
    )

    private val dimensionesCatalogoOriginales = WeakHashMap<View, DimensionesOriginales>()

    // Restricciones originales de las tarjetas
    private val restriccionesLibrosOriginales = WeakHashMap<ConstraintLayout, ConstraintSet>()
    private val lineasOriginales = WeakHashMap<TextView, Int>()

    // Distribución original de las tarjetas de detalle del libro
    private val orientacionesDetalleOriginales = WeakHashMap<LinearLayout, Int>()
    private val parametrosDetalleOriginales = WeakHashMap<View, LinearLayout.LayoutParams>()
    private val minimosDetalleOriginales = WeakHashMap<View, Int>()

    // Distribución original de las tarjetas de préstamos
    private val orientacionesPrestamosOriginales = WeakHashMap<LinearLayout, Int>()
    private val parametrosPrestamosOriginales = WeakHashMap<View, LinearLayout.LayoutParams>()
    private val minimosPrestamosOriginales = WeakHashMap<View, Int>()
    private val dimensionesPrestamosOriginales = WeakHashMap<View, DimensionesOriginales>()
    private val visibilidadesPrestamosOriginales = WeakHashMap<View, Int>()
    private val gravedadesPrestamosOriginales = WeakHashMap<LinearLayout, Int>()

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
    private val tintesProgresoOriginales = WeakHashMap<ProgressBar, ColorStateList?>()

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

        // Aumentar o restaurar el tamaño del texto
        if (vista is TextView) {
            val tamanoOriginal = tamanosOriginales.getOrPut(vista) { vista.textSize }
            val tamanoNuevo = if (activo) tamanoOriginal * FACTOR_TEXTO else tamanoOriginal

            vista.setTextSize(TypedValue.COMPLEX_UNIT_PX, tamanoNuevo)
        }

        // Adaptar la distribución de las tarjetas de libros
        if (vista is ConstraintLayout && vista.id == R.id.contenedorTarjetaLibro) {
            adaptarTarjetaLibro(vista, activo)
        }

        // Adaptar la distribución de categoría y disponibilidad
        if (vista is LinearLayout && vista.id == R.id.contenedorDatosDetalleLibro) {
            adaptarDatosDetalleLibro(vista, activo)
        }

        // Adaptar las tarjetas de resumen y detalle de préstamos
        if (vista is LinearLayout && (vista.id == R.id.contenedorResumenPrestamos ||
                    vista.id == R.id.contenedorFechasPrestamo ||
                    vista.id == R.id.contenedorEstadoDiasPrestamo)) {
            adaptarResumenPrestamos(vista, activo)
        }

        // Adaptar el encabezado secundario de Detalle del préstamo
        if (vista is TextView && vista.id == R.id.txtEncabezadoTitulo &&
            vista.rootView.findViewById<View>(R.id.contenedorFechasPrestamo) != null) {
            adaptarEncabezadoDetallePrestamo(vista, activo)
        }

        // Adaptar la distribución del estado y la multa
        if (vista is LinearLayout && vista.id == R.id.contenedorEstadoMulta) {
            adaptarEstadoMultaPrestamo(vista, activo)
        }
        // Excluir CheckBox y otros CompoundButton
        if (vista is Button && vista !is CompoundButton) {

            val minimoOriginal = minimosOriginales.getOrPut(vista) { vista.minimumHeight }
            val minimoAccesible = convertirDp(vista, 58)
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

        // Ampliar los controles multimedia de Bienvenida
        if (vista.id == R.id.layoutAudio || vista.id == R.id.txtOmitir) {

            val minimoOriginal = minimosMultimediaOriginales.getOrPut(vista) { vista.minimumHeight }

            vista.minimumHeight = if (activo) {
                (minimoOriginal * FACTOR_BOTON).roundToInt()
            } else {
                minimoOriginal
            }
        }

        // Ampliar los controles de Catálogo
        when (vista.id) {
            R.id.contenedorBuscadorCatalogo,
            R.id.contenedorCategoriasCatalogo,
            R.id.btnBuscar -> adaptarControlCatalogo(vista, activo)
        }

        // Ampliar los controles de Préstamos
        if (vista.id == R.id.contenedorFiltroPrestamos) {
            adaptarControlPrestamos(vista, activo)
        }

        // Recorrer los componentes hijos
        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                recorrerComponentes(vista.getChildAt(i), activo)
            }
        }
    }

    // Ampliar buscador, selector de categorías y botón de búsqueda
    private fun adaptarControlCatalogo(vista: View, activo: Boolean) {

        val parametros = vista.layoutParams ?: return

        val original = dimensionesCatalogoOriginales.getOrPut(vista) {
            DimensionesOriginales(parametros.width, parametros.height, vista.minimumHeight)
        }

        parametros.height = if (activo && original.alto > 0) {
            (original.alto * FACTOR_BOTON).roundToInt()
        } else {
            original.alto
        }

        parametros.width = if (activo && vista.id == R.id.btnBuscar && original.ancho > 0) {
            (original.ancho * FACTOR_BOTON).roundToInt()
        } else {
            original.ancho
        }

        vista.minimumHeight = if (activo) {
            (original.minimo * FACTOR_BOTON).roundToInt()
        } else {
            original.minimo
        }

        vista.layoutParams = parametros
    }

    // Adaptar la distribución de cada tarjeta del catálogo
    private fun adaptarTarjetaLibro(tarjeta: ConstraintLayout, activo: Boolean) {

        val titulo = tarjeta.findViewById<TextView>(R.id.txtTitulo)
        val autor = tarjeta.findViewById<TextView>(R.id.txtAutor)
        val categoria = tarjeta.findViewById<TextView>(R.id.txtCategoria)
        val boton = tarjeta.findViewById<Button>(R.id.btnVerDetalles)

        val original = restriccionesLibrosOriginales.getOrPut(tarjeta) {
            ConstraintSet().apply { clone(tarjeta) }
        }

        // Guardar las alturas antes de modificar las restricciones
        alturasOriginales.getOrPut(boton) { boton.layoutParams.height }

        val lineasTitulo = lineasOriginales.getOrPut(titulo) { titulo.maxLines }
        val lineasAutor = lineasOriginales.getOrPut(autor) { autor.maxLines }
        val lineasCategoria = lineasOriginales.getOrPut(categoria) { categoria.maxLines }

        if (activo) {

            val restricciones = ConstraintSet()
            restricciones.clone(original)

            // Permitir que los textos ocupen varias líneas
            titulo.maxLines = Int.MAX_VALUE
            autor.maxLines = Int.MAX_VALUE
            categoria.maxLines = Int.MAX_VALUE

            // Colocar la categoría debajo del autor
            restricciones.clear(R.id.txtCategoria, ConstraintSet.TOP)
            restricciones.clear(R.id.txtCategoria, ConstraintSet.BOTTOM)
            restricciones.clear(R.id.txtCategoria, ConstraintSet.START)
            restricciones.clear(R.id.txtCategoria, ConstraintSet.END)

            restricciones.connect(R.id.txtCategoria, ConstraintSet.TOP, R.id.txtAutor, ConstraintSet.BOTTOM, convertirDp(tarjeta, 8))
            restricciones.connect(R.id.txtCategoria, ConstraintSet.START, R.id.txtTitulo, ConstraintSet.START)
            restricciones.connect(R.id.txtCategoria, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)

            restricciones.constrainWidth(R.id.txtCategoria, ConstraintSet.MATCH_CONSTRAINT)

            // Colocar el botón debajo de la categoría
            restricciones.clear(R.id.btnVerDetalles, ConstraintSet.TOP)
            restricciones.clear(R.id.btnVerDetalles, ConstraintSet.START)

            restricciones.connect(R.id.btnVerDetalles, ConstraintSet.TOP, R.id.txtCategoria, ConstraintSet.BOTTOM, convertirDp(tarjeta, 12))
            restricciones.connect(R.id.btnVerDetalles, ConstraintSet.START, R.id.txtTitulo, ConstraintSet.START)
            restricciones.connect(R.id.btnVerDetalles, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)

            restricciones.constrainWidth(R.id.btnVerDetalles, ConstraintSet.MATCH_CONSTRAINT)

            restricciones.applyTo(tarjeta)

        } else {

            // Recuperar la distribución original
            original.applyTo(tarjeta)

            titulo.maxLines = lineasTitulo
            autor.maxLines = lineasAutor
            categoria.maxLines = lineasCategoria
        }
    }

    // Adaptar las tarjetas de categoría y disponibilidad del detalle
    private fun adaptarDatosDetalleLibro(contenedor: LinearLayout, activo: Boolean) {

        val orientacionOriginal = orientacionesDetalleOriginales.getOrPut(contenedor) { contenedor.orientation }

        contenedor.orientation = if (activo) LinearLayout.VERTICAL else orientacionOriginal

        for (i in 0 until contenedor.childCount) {

            val tarjeta = contenedor.getChildAt(i)

            if (tarjeta.id != R.id.contenedorDetalleCategoria && tarjeta.id != R.id.contenedorDetalleDisponibles) continue

            val parametros = tarjeta.layoutParams as? LinearLayout.LayoutParams ?: continue

            val original = parametrosDetalleOriginales.getOrPut(tarjeta) {
                LinearLayout.LayoutParams(parametros)
            }

            val minimoOriginal = minimosDetalleOriginales.getOrPut(tarjeta) { tarjeta.minimumHeight }

            if (activo) {

                val nuevos = LinearLayout.LayoutParams(original)

                nuevos.width = ViewGroup.LayoutParams.MATCH_PARENT
                nuevos.height = ViewGroup.LayoutParams.WRAP_CONTENT
                nuevos.weight = 0f

                nuevos.setMargins(0, if (i == 0) 0 else convertirDp(tarjeta, 12), 0, 0)
                nuevos.marginStart = 0
                nuevos.marginEnd = 0

                tarjeta.layoutParams = nuevos
                tarjeta.minimumHeight = (minimoOriginal * FACTOR_BOTON).roundToInt()

            } else {

                // Recuperar ancho, peso, márgenes y altura originales
                tarjeta.layoutParams = LinearLayout.LayoutParams(original)
                tarjeta.minimumHeight = minimoOriginal
            }
        }
    }

    // ==========================================
    // DISTRIBUCIÓN ACCESIBLE DE PRÉSTAMOS
    // ==========================================

    // Ampliar el filtro de Préstamos
    private fun adaptarControlPrestamos(vista: View, activo: Boolean) {

        val parametros = vista.layoutParams ?: return

        val original = dimensionesPrestamosOriginales.getOrPut(vista) {
            DimensionesOriginales(parametros.width, parametros.height, vista.minimumHeight)
        }

        parametros.height = if (activo && original.alto > 0) {
            (original.alto * FACTOR_BOTON).roundToInt()
        } else {
            original.alto
        }

        parametros.width = original.ancho

        vista.minimumHeight = if (activo) {
            (original.minimo * FACTOR_BOTON).roundToInt()
        } else {
            original.minimo
        }

        vista.layoutParams = parametros
    }


    // Colocar las tarjetas de préstamos una debajo de otra
    private fun adaptarResumenPrestamos(contenedor: LinearLayout, activo: Boolean) {

        val orientacionOriginal = orientacionesPrestamosOriginales.getOrPut(contenedor) { contenedor.orientation }

        contenedor.orientation = if (activo) LinearLayout.VERTICAL else orientacionOriginal

        for (i in 0 until contenedor.childCount) {

            val tarjeta = contenedor.getChildAt(i)

            val esTarjetaPrestamo = when (tarjeta.id) {
                R.id.contenedorLibrosPrestados,
                R.id.contenedorLibrosVencidos,
                R.id.tarjetaFechaPrestamo,
                R.id.tarjetaFechaLimite,
                R.id.tarjetaEstado,
                R.id.tarjetaDiasPrestamo -> true
                else -> false
            }

            if (!esTarjetaPrestamo) continue

            val parametros = tarjeta.layoutParams as? LinearLayout.LayoutParams ?: continue

            val original = parametrosPrestamosOriginales.getOrPut(tarjeta) {
                LinearLayout.LayoutParams(parametros)
            }

            val minimoOriginal = minimosPrestamosOriginales.getOrPut(tarjeta) { tarjeta.minimumHeight }

            if (activo) {

                val nuevos = LinearLayout.LayoutParams(original)

                nuevos.width = ViewGroup.LayoutParams.MATCH_PARENT
                nuevos.height = ViewGroup.LayoutParams.WRAP_CONTENT
                nuevos.weight = 0f

                nuevos.setMargins(0, if (i == 0) 0 else convertirDp(tarjeta, 12), 0, 0)
                nuevos.marginStart = 0
                nuevos.marginEnd = 0

                tarjeta.layoutParams = nuevos
                tarjeta.minimumHeight = maxOf(minimoOriginal, (original.height * FACTOR_BOTON).roundToInt())

            } else {

                tarjeta.layoutParams = LinearLayout.LayoutParams(original)
                tarjeta.minimumHeight = minimoOriginal
            }
        }
    }


    // Adaptar el encabezado de Detalle del préstamo
    private fun adaptarEncabezadoDetallePrestamo(titulo: TextView, activo: Boolean) {

        val contenedor = titulo.parent as? LinearLayout ?: return
        val boton = contenedor.findViewById<View>(R.id.btnEncabezadoRegresar) ?: return

        val parametrosContenedor = contenedor.layoutParams ?: return
        val parametrosBoton = boton.layoutParams ?: return

        val lineas = lineasOriginales.getOrPut(titulo) { titulo.maxLines }

        val originalContenedor = dimensionesPrestamosOriginales.getOrPut(contenedor) {
            DimensionesOriginales(parametrosContenedor.width, parametrosContenedor.height, contenedor.minimumHeight)
        }

        val originalBoton = dimensionesPrestamosOriginales.getOrPut(boton) {
            DimensionesOriginales(parametrosBoton.width, parametrosBoton.height, boton.minimumHeight)
        }

        titulo.maxLines = if (activo) Int.MAX_VALUE else lineas

        parametrosContenedor.height = if (activo) ViewGroup.LayoutParams.WRAP_CONTENT else originalContenedor.alto

        contenedor.minimumHeight = if (activo) {
            maxOf(originalContenedor.minimo, (originalContenedor.alto * FACTOR_BOTON).roundToInt())
        } else {
            originalContenedor.minimo
        }

        parametrosBoton.width = if (activo) (originalBoton.ancho * FACTOR_BOTON).roundToInt() else originalBoton.ancho
        parametrosBoton.height = if (activo) (originalBoton.alto * FACTOR_BOTON).roundToInt() else originalBoton.alto

        contenedor.layoutParams = parametrosContenedor
        boton.layoutParams = parametrosBoton
    }

    // Colocar el estado y la multa en filas independientes
    private fun adaptarEstadoMultaPrestamo(contenedor: LinearLayout, activo: Boolean) {

        val orientacionOriginal = orientacionesPrestamosOriginales.getOrPut(contenedor) { contenedor.orientation }
        val gravedadOriginal = gravedadesPrestamosOriginales.getOrPut(contenedor) { contenedor.gravity }

        contenedor.orientation = if (activo) LinearLayout.VERTICAL else orientacionOriginal
        contenedor.gravity = if (activo) android.view.Gravity.START else gravedadOriginal

        for (i in 0 until contenedor.childCount) {

            val componente = contenedor.getChildAt(i)

            if (componente.id == R.id.espaciadorEstadoMulta) {

                val visibilidadOriginal = visibilidadesPrestamosOriginales.getOrPut(componente) { componente.visibility }

                componente.visibility = if (activo) View.GONE else visibilidadOriginal

                continue
            }

            if (componente.id != R.id.tvItemEstado && componente.id != R.id.contenedorMultaPrestamo) continue

            val parametros = componente.layoutParams as? LinearLayout.LayoutParams ?: continue

            val original = parametrosPrestamosOriginales.getOrPut(componente) {
                LinearLayout.LayoutParams(parametros)
            }

            val minimoOriginal = minimosPrestamosOriginales.getOrPut(componente) { componente.minimumHeight }

            if (activo) {

                val nuevos = LinearLayout.LayoutParams(original)

                nuevos.width = ViewGroup.LayoutParams.MATCH_PARENT
                nuevos.height = ViewGroup.LayoutParams.WRAP_CONTENT
                nuevos.weight = 0f

                val margenSuperior = if (componente.id == R.id.contenedorMultaPrestamo) convertirDp(componente, 12) else 0

                nuevos.setMargins(0, margenSuperior, 0, 0)
                nuevos.marginStart = 0
                nuevos.marginEnd = 0

                componente.layoutParams = nuevos

                if (componente.id == R.id.tvItemEstado) {
                    componente.minimumHeight = maxOf(minimoOriginal, convertirDp(componente, 46))
                }

            } else {

                // Recuperar la distribución original
                componente.layoutParams = LinearLayout.LayoutParams(original)
                componente.minimumHeight = minimoOriginal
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

        // Adaptar los campos de contraseña de Material Design
        if (vista is TextInputLayout && (vista.id == R.id.contenedorContraseniaActual ||
                    vista.id == R.id.contenedorNuevaContrasenia ||
                    vista.id == R.id.contenedorConfirmarContrasenia)) {
            adaptarCampoContrasenia(vista, activo)
        }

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


                    // Tarjetas de perfil, accesibilidad, bienvenida, catálogo, detalle y préstamos
                    R.id.datoNombre,
                    R.id.datoApellidoPaterno,
                    R.id.datoApellidoMaterno,
                    R.id.datoCorreo,
                    R.id.datoUsuario,
                    R.id.datoTelefono,
                    R.id.contenedorTextoGrande,
                    R.id.contenedorAltoContraste,
                    R.id.frameVideo,
                    R.id.layoutAudio,
                    R.id.contenedorTarjetaLibro,
                    R.id.contenedorDetalleCategoria,
                    R.id.contenedorDetalleDisponibles,
                    R.id.contenedorDetalleIsbn,
                    R.id.contenedorLibrosPrestados,
                    R.id.contenedorLibrosVencidos,
                    R.id.contenedorMultasPendientes,
                    R.id.contenedorTarjetaPrestamo,
                    R.id.tarjetaFechaPrestamo,
                    R.id.tarjetaFechaLimite,
                    R.id.tarjetaDiasPrestamo,
                    R.id.tarjetaMulta,
                    R.id.tarjetaDatosPrestamo ->
                        cambiarFondoDrawable(vista, R.drawable.bg_contraste_tarjeta_dato)


                    // Separadores de Detalle del préstamo
                    R.id.separadorCodigoPrestamo,
                    R.id.separadorLibroPrestamo,
                    R.id.separadorAutorPrestamo ->
                        cambiarFondoColor(vista, R.color.contraste_texto_secundario)

                    // Botones Material
                    R.id.btnIrCatalogo,
                    R.id.btnVerMas ->
                        cambiarTinteBotonMaterial(vista, true)

                    // Distinguir el botón de Catálogo del botón de Préstamos
                    R.id.btnVerDetalles -> {
                        if (perteneceAContenedor(vista, R.id.contenedorTarjetaPrestamo)) {
                            cambiarFondoDrawable(vista, R.drawable.bg_contraste_boton_primario)
                        } else {
                            cambiarTinteBotonMaterial(vista, true)
                        }
                    }

                    // Botones primarios
                    R.id.btnOpcionesCuenta,
                    R.id.btnEditarInformacion,
                    R.id.btnCambiarContrasenia,
                    R.id.btnActualizarContrasenia,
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

                    // Campos de edición y controles de catálogo y préstamos
                    R.id.edtUsuario,
                    R.id.edtCorreo,
                    R.id.edtTelefono,
                    R.id.contenedorBuscadorCatalogo,
                    R.id.contenedorCategoriasCatalogo,
                    R.id.contenedorFiltroPrestamos ->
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

            // Iconos de navegación, bienvenida, catálogo y préstamos
            if (vista is ImageView && esIconoAccesible(vista)) {

                if (!tintesIconosOriginales.containsKey(vista)) {
                    tintesIconosOriginales[vista] = ImageViewCompat.getImageTintList(vista)
                }

                ImageViewCompat.setImageTintList(vista, ColorStateList.valueOf(obtenerColor(vista, R.color.contraste_icono)))
            }

        } else {

            // Restaurar fondo original
            restaurarFondo(vista)

            // Restaurar botones Material
            if (esBotonMaterialAccesible(vista)) {
                cambiarTinteBotonMaterial(vista, false)
            }

            // Restaurar textos
            if (vista is TextView) {
                coloresTextoOriginales.remove(vista)?.let { vista.setTextColor(it) }
            }

            // Restaurar hints
            if (vista is EditText) {
                coloresHintOriginales.remove(vista)?.let { vista.setHintTextColor(it) }
            }

            // Restaurar iconos
            if (vista is ImageView && tintesIconosOriginales.containsKey(vista)) {
                ImageViewCompat.setImageTintList(vista, tintesIconosOriginales.remove(vista))
            }
        }

        // Indicadores de carga de Bienvenida, Catálogo y Detalle
        if (vista is ProgressBar && (vista.id == R.id.pbVideo || vista.id == R.id.pbAudio || vista.id == R.id.pbCatalogo || vista.id == R.id.pbDetalle)) {

            if (activo) {

                if (!tintesProgresoOriginales.containsKey(vista)) {
                    tintesProgresoOriginales[vista] = vista.indeterminateTintList
                }

                vista.indeterminateTintList = ColorStateList.valueOf(obtenerColor(vista, R.color.contraste_icono))

            } else if (tintesProgresoOriginales.containsKey(vista)) {

                vista.indeterminateTintList = tintesProgresoOriginales.remove(vista)
            }
        }

        // CheckBox personalizados de accesibilidad
        if (vista is CompoundButton && (vista.id == R.id.chkTextoGrande || vista.id == R.id.chkAltoContraste)) {

            val recurso = if (activo) R.drawable.bg_contraste_check else R.drawable.bg_check_accesibilidad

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

    // Adaptar los campos de contraseña y sus iconos
    private fun adaptarCampoContrasenia(campo: TextInputLayout, activo: Boolean) {

        val colorFondo = if (activo) R.color.contraste_campo else R.color.fondo_campo
        val colorIcono = if (activo) R.color.contraste_icono else R.color.lector_texto_secundario

        campo.boxBackgroundColor = obtenerColor(campo, colorFondo)

        val coloresBorde = if (activo) {
            ColorStateList.valueOf(obtenerColor(campo, R.color.contraste_borde))
        } else {
            ContextCompat.getColorStateList(campo.context, R.color.borde_campo_selector)
        }

        coloresBorde?.let { campo.setBoxStrokeColorStateList(it) }

        campo.setEndIconTintList(ColorStateList.valueOf(obtenerColor(campo, colorIcono)))
    }

    // Cambiar el color de los textos
    private fun aplicarColorTexto(vista: TextView) {

        // Conservar los colores de la portada alternativa
        if (vista.id == R.id.tvItemPortada) return

        val original = coloresTextoOriginales.getOrPut(vista) { vista.textColors }
        val colorOriginal = original.defaultColor

        val colorNuevo = when {

            // Botones secundarios
            vista.tag == "accesibilidad_secundario" ->
                R.color.contraste_texto_boton_secundario

            // Botones primarios
            vista.id == R.id.btnOpcionesCuenta ||
                    vista.id == R.id.btnEditarInformacion ||
                    vista.id == R.id.btnCambiarContrasenia ||
                    vista.id == R.id.btnActualizarContrasenia ||
                    vista.id == R.id.btnAccesibilidad ||
                    vista.id == R.id.btnVerBienvenida ||
                    vista.id == R.id.btnCerrarSesion ||
                    vista.id == R.id.btnGuardarCambios ||
                    vista.id == R.id.btnConfirmarEdicion ||
                    vista.id == R.id.btnVolverPerfil ||
                    vista.id == R.id.btnAplicarCambios ||
                    vista.id == R.id.btnConfirmarAccesibilidad ||
                    vista.id == R.id.btnIrCatalogo ||
                    vista.id == R.id.btnVerMas ||
                    vista.id == R.id.btnVerDetalles ||
                    vista.id == R.id.estadoBoton ->
                R.color.contraste_texto_boton_primario

            // Botón cancelar
            vista.id == R.id.btnCancelarEdicion ->
                R.color.contraste_texto_boton_secundario

            // Campos de edición
            vista is EditText ->
                R.color.contraste_texto_principal

            // Textos multimedia de Bienvenida
            vista.id == R.id.txtSaludo ||
                    vista.id == R.id.txtVideo ||
                    vista.id == R.id.txtAudio ||
                    vista.id == R.id.txtOmitir ->
                R.color.contraste_texto_principal

            // Categoría de las tarjetas del catálogo
            vista.id == R.id.txtCategoria ->
                R.color.contraste_texto_principal

            // Número de ejemplares disponibles
            vista.id == R.id.txtDetalleDisponibles ->
                R.color.contraste_texto_principal

// Textos principales de Préstamos
            vista.id == R.id.txtFlechaFiltroPrestamos ||
                    vista.id == R.id.tvLibrosPrestados ||
                    vista.id == R.id.tvLibrosVencidos ||
                    vista.id == R.id.tvMultaTotal ||
                    vista.id == R.id.tvItemTitulo ||
                    vista.id == R.id.tvItemAutor ||
                    vista.id == R.id.tvItemFecha ||
                    vista.id == R.id.tvItemEstado ||
                    vista.id == R.id.tvItemMulta ->
                R.color.contraste_texto_principal

            // Textos secundarios de Préstamos
            vista.id == R.id.tvBienvenida ||
                    vista.id == R.id.tvTarifa ||
                    vista.id == R.id.tvSinResultados ->
                R.color.contraste_texto_secundario


            // Textos secundarios de Detalle del préstamo
            vista.id == R.id.tvSubtitulo ||
                    vista.id == R.id.tvDiasEtiqueta ||
                    vista.id == R.id.tvMultaEtiqueta ->
                R.color.contraste_texto_secundario

            // Textos restantes de Préstamos y Detalle del préstamo
            perteneceAContenedor(vista, R.id.scrollPrestamos) ||
                    perteneceAContenedor(vista, R.id.contenedorTarjetaPrestamo) ||
                    perteneceAContenedor(vista, R.id.scrollDetalle) ->
                R.color.contraste_texto_principal

            // Estados de carga y error
            vista.id == R.id.estadoTitulo ->
                R.color.contraste_texto_principal

            vista.id == R.id.estadoMensaje ->
                R.color.contraste_texto_secundario

            // Textos secundarios
            colorOriginal == obtenerColor(vista, R.color.lector_texto_secundario) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_hint) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_secundario) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_etiqueta) ->
                R.color.contraste_texto_secundario

            // Textos principales
            colorOriginal == obtenerColor(vista, R.color.lector_texto_principal) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_negro) ||
                    colorOriginal == obtenerColor(vista, R.color.texto_principal) ->
                R.color.contraste_texto_principal

            else -> return
        }

        vista.setTextColor(obtenerColor(vista, colorNuevo))
    }

    // Adaptar el color dinámico de los ejemplares disponibles
    fun aplicarColorDisponibilidad(vista: TextView, disponible: Boolean) {

        val color = when {
            altoContrasteActivo(vista.context) -> R.color.contraste_texto_principal
            disponible -> R.color.verde_oscuro
            else -> R.color.rojo_no_disponible
        }

        vista.setTextColor(obtenerColor(vista, color))
    }

    // Identificar los iconos que deben cambiar de color
    private fun esIconoAccesible(vista: ImageView): Boolean {

        return perteneceANavegacion(vista) ||
                vista.id == R.id.btnEncabezadoRegresar ||
                vista.id == R.id.imgPlayBienvenida ||
                vista.id == R.id.imgAudio ||
                vista.id == R.id.btnBuscar ||
                vista.id == R.id.imgFlechaCategorias
    }

    // Identificar los botones Material
    private fun esBotonMaterialAccesible(vista: View): Boolean {

        return vista.id == R.id.btnIrCatalogo ||
                vista.id == R.id.btnVerMas ||
                (vista.id == R.id.btnVerDetalles && !perteneceAContenedor(vista, R.id.contenedorTarjetaPrestamo))
    }

    // ==========================================
    // CONSERVAR Y RESTAURAR FONDOS
    // ==========================================

    // Adaptar botones Material sin reemplazar su fondo
    private fun cambiarTinteBotonMaterial(vista: View, activo: Boolean) {

        val color = if (activo) {
            R.color.contraste_boton_primario
        } else {
            R.color.verde_oscuro
        }

        ViewCompat.setBackgroundTintList(vista, ColorStateList.valueOf(obtenerColor(vista, color)))
    }

    // Guardar el fondo original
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

    private fun convertirDp(vista: View, dp: Int): Int {
        return (dp * vista.resources.displayMetrics.density).roundToInt()
    }

    // Identificar si un componente pertenece a un contenedor
    private fun perteneceAContenedor(vista: View, idContenedor: Int): Boolean {

        var padre = vista.parent

        while (padre is View) {

            if (padre.id == idContenedor) return true

            padre = padre.parent
        }

        return false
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
