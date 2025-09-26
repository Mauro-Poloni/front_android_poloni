package ar.mauro.ies.request

import com.google.gson.annotations.SerializedName

/**
 * Data class utilizada para enviar los datos al backend al actualizar un formulario existente.
 *
 * @property name Nuevo nombre del formulario que se desea actualizar.
 * @property idUserUpdate ID del usuario que está realizando la actualización del formulario.
 * La propiedad está anotada con [SerializedName] para mapear correctamente
 * el campo al formato esperado por la API.
 */
data class FormUpdateRequest(
    val name: String,
    @SerializedName("id_user_update") val idUserUpdate: Int
)