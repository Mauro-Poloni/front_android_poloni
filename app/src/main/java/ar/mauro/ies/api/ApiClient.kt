package ar.mauro.ies.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Objeto singleton que maneja la configuración de Retrofit para consumir la API de Laravel.
 * Centraliza la creación del cliente HTTP y del servicio FormApiService para que pueda ser usado en toda la app.
 */
object ApiClient {

    /**
     * URL base de la API de Laravel.
     * Debe terminar con "/" y apunta al servidor donde está corriendo la API.
     */
    private const val BASE_URL = "http://10.0.5.216/ies/public/"

    /**
     * Instancia perezosa (lazy) de Retrofit.
     * Se inicializa solo la primera vez que se accede a esta propiedad.
     * Configura la URL base y el convertidor Gson para manejar JSON automáticamente.
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Servicio de API para los formularios (FormApiService).
     * Se instancia usando Retrofit y proporciona todos los endpoints definidos en FormApiService.
     * Se accede de manera singleton para que todas las Activities o Repositories lo utilicen.
     */
    val formApiService: FormApiService by lazy {
        retrofit.create(FormApiService::class.java)
    }
}