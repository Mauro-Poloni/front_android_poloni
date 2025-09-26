package ar.mauro.ies.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de datos que representa un formulario.
 *
 * @property idForms ID único del formulario.
 * @property name Nombre del formulario.
 * @property idUserUpdate ID del usuario que realizó la última actualización (puede ser null si nunca se actualizó).
 * @property idUserCreate ID del usuario que creó el formulario (puede ser null).
 * @property dateCreate Fecha de creación del formulario en formato String.
 * @property dateUpdate Fecha de la última actualización del formulario en formato String.
 * @property createdBy Usuario que creó el formulario, representado por un objeto [User] (puede ser null).
 * @property updatedBy Usuario que actualizó el formulario por última vez, representado por un objeto [User] (puede ser null).
 */
data class Form(

    @SerializedName("id_forms")
    val idForms: Int,

    val name: String,

    @SerializedName("id_user_update")
    val idUserUpdate: Int?,

    @SerializedName("id_user_create")
    val idUserCreate: Int?,

    @SerializedName("date_create")
    val dateCreate: String,

    @SerializedName("date_update")
    val dateUpdate: String,

    @SerializedName("created_by")
    val createdBy: User?,

    @SerializedName("updated_by")
    val updatedBy: User?
)