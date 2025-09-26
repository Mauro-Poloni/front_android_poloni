package ar.mauro.ies.api

import ar.mauro.ies.model.Form
import ar.mauro.ies.model.info.InfoCreateEditForm
import ar.mauro.ies.request.FormStoreRequest
import ar.mauro.ies.request.FormUpdateRequest
import ar.mauro.ies.model.User
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz que define los endpoints de la API para manejar formularios.
 * Se utiliza Retrofit para realizar las solicitudes HTTP.
 */
interface FormApiService {
    /**
     * Obtiene la lista de todos los formularios.
     *
     * @return Response con la lista de [Form].
     */
    @GET("api/forms")
    suspend fun getAllForms(): Response<List<Form>>

    /**
     * Obtiene los detalles de un formulario por su ID.
     *
     * @param id ID del formulario a obtener.
     * @return Response con el [Form] correspondiente.
     */
    @GET("api/forms/{id}")
    suspend fun getFormById(@Path("id") id: Int): Response<Form>

    /**
     * Elimina un formulario por su ID.
     *
     * @param id ID del formulario a eliminar.
     * @return Response de tipo Unit.
     */
    @DELETE("api/forms/{id}")
    suspend fun deleteForm(@Path("id") id: Int): Response<Unit>

    /**
     * Obtiene la lista de usuarios disponibles para asignar a un formulario.
     * Este endpoint se usa generalmente al crear un formulario.
     *
     * @return Response con la lista de [User].
     */
    @GET("api/forms/create")
    suspend fun getFormForCreate(): Response<List<User>>

    /**
     * Crea un nuevo formulario en la base de datos.
     *
     * @param form Objeto [FormStoreRequest] con los datos del formulario a crear.
     * @return Response con el [Form] creado.
     */
    @POST("api/forms")
    suspend fun createForm(@Body form: FormStoreRequest): Response<Form>

    /**
     * Obtiene los detalles de un formulario para editarlo.
     * Este endpoint devuelve la información actual del formulario
     * y la lista de usuarios disponibles.
     *
     * @param id ID del formulario a editar.
     * @return Response con el [Form] correspondiente.
     */
    @GET("api/forms/{id}/edit")
    suspend fun getFormForEdit(@Path("id") id: Int): Response<InfoCreateEditForm>

    /**
     * Actualiza un formulario existente.
     *
     * @param id ID del formulario a actualizar.
     * @param form Objeto [FormUpdateRequest] con los nuevos datos del formulario.
     * @return Response con el [Form] actualizado.
     */
    @PUT("api/forms/{id}")
    suspend fun updateForm(@Path("id") id: Int, @Body form: FormUpdateRequest): Response<Form>
}