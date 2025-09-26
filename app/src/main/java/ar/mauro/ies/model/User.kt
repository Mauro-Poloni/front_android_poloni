package ar.mauro.ies.model

import com.google.gson.annotations.SerializedName

/**
 * Representa un usuario dentro del sistema.
 *
 * @property idUser Identificador único del usuario (correspondiente al campo "id_user" del API).
 * @property name Nombre completo del usuario.
 */
data class User(

    @SerializedName("id_user") val idUser: Int,

    val name: String
)