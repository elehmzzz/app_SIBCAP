package com.example.app_sibcap.modelo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class  RegistroRequest(
    val nombres: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val telefono: String,
    val correo: String,
    val fecha_nacimiento: String,
    val municipio: String,
    val colonia: String,
    val cp: String,
    val nombre_usuario: String,
    val contrasena: String,
    val confirmar:String,
)