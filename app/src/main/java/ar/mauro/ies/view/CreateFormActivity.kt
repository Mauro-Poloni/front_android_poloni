package ar.mauro.ies.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ar.mauro.ies.R
import ar.mauro.ies.api.ApiClient
import ar.mauro.ies.api.FormApiService
import ar.mauro.ies.model.User
import ar.mauro.ies.request.FormStoreRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Activity para crear un nuevo formulario.
 * Permite ingresar el nombre del formulario y seleccionar un usuario asociado.
 */
class CreateFormActivity : AppCompatActivity() {

    /** Servicio API para consumir los endpoints de formularios */
    private val apiService: FormApiService = ApiClient.formApiService

    /** Campo de texto para ingresar el nombre del formulario */
    private lateinit var editTextFormName: EditText

    /** Spinner para seleccionar el usuario que creará el formulario */
    private lateinit var spinnerUsers: Spinner

    /** Botón para guardar el formulario */
    private lateinit var buttonSave: Button

    /** Barra de progreso para mostrar carga de datos */
    private lateinit var progressBar: ProgressBar

    /** Lista de usuarios obtenidos desde la API */
    private var userList: List<User> = emptyList()

    /**
     * Método llamado al crear la Activity.
     * Inicializa vistas, carga la lista de usuarios y configura el listener del botón guardar.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_form)
        title = getString(R.string.create_form_title)

        editTextFormName = findViewById(R.id.editTextFormName)
        spinnerUsers = findViewById(R.id.spinnerUsers)
        buttonSave = findViewById(R.id.buttonSave)
        progressBar = findViewById(R.id.progressBar)

        // Carga la lista de usuarios desde la API
        fetchUsers()

        // Configura el botón para guardar el formulario
        buttonSave.setOnClickListener {
            saveForm()
        }
    }

    /**
     * Obtiene la lista de usuarios desde la API.
     * Actualiza el spinner con los nombres de usuario.
     * Maneja errores de conexión y de respuesta del servidor.
     */
    private fun fetchUsers() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getFormForCreate()
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        userList = response.body() ?: emptyList()
                        val userNames = userList.map { it.name }
                        val adapter = ArrayAdapter(
                            this@CreateFormActivity,
                            android.R.layout.simple_spinner_item,
                            userNames
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerUsers.adapter = adapter
                    } else {
                        Toast.makeText(
                            this@CreateFormActivity,
                            getString(R.string.error_fetch_users),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@CreateFormActivity,
                        getString(R.string.error_connection_fetch_users, e.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /**
     * Envía los datos del formulario a la API para crear un nuevo registro.
     * Valida que el nombre del formulario no esté vacío y que se haya seleccionado un usuario.
     * Muestra mensajes de éxito o error según la respuesta de la API.
     */
    private fun saveForm() {
        val formName = editTextFormName.text.toString().trim()
        val selectedUserPosition = spinnerUsers.selectedItemPosition

        if (formName.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_form_name), Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedUserPosition == Spinner.INVALID_POSITION || userList.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_select_user), Toast.LENGTH_SHORT).show()
            return
        }

        val userId = userList[selectedUserPosition].idUser
        val formStoreRequest = FormStoreRequest(name = formName, idUserCreate = userId)

        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.createForm(formStoreRequest)
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@CreateFormActivity,
                            getString(R.string.success_form_created),
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Log.e(
                            "CreateFormActivity",
                            "Error al crear: Código ${response.code()}, Mensaje: ${response.errorBody()?.string()}"
                        )
                        Toast.makeText(
                            this@CreateFormActivity,
                            getString(R.string.error_save_form),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Log.e("CreateFormActivity", "Error de conexión", e)
                    Toast.makeText(
                        this@CreateFormActivity,
                        getString(R.string.error_connection_save),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}