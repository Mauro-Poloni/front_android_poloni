package ar.mauro.ies.request

import com.google.gson.annotations.SerializedName

/**
 * Data class utilizada para enviar los datos al backend al crear un nuevo formulario.
 *
 * @property name Nombre del formulario que se desea crear.
 * @property idUserCreate ID del usuario que está creando el formulario.
 * La propiedad está anotada con [SerializedName] para mapear correctamente
 * el campo al formato esperado por la API.
 */
data class FormStoreRequest(
    val name: String,
    @SerializedName("id_user_create") val idUserCreate: Int
)
