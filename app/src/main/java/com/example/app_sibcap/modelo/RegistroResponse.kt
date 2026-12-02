package com.example.app_sibcap.modelo
import  kotlinx.serialization.Serializable

@Serializable
data class RegistroResponse(
    val success: Boolean,
    val message:String
)