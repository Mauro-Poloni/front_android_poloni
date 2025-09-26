package ar.mauro.ies.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ar.mauro.ies.R
import ar.mauro.ies.api.ApiClient
import ar.mauro.ies.api.FormApiService
import ar.mauro.ies.model.Form
import ar.mauro.ies.model.info.InfoCreateEditForm
import ar.mauro.ies.model.User
import ar.mauro.ies.request.FormUpdateRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Activity para editar un formulario existente.
 * Ahora consume GET /api/forms/{id}/edit que devuelve { entity, users }.
 */
class EditFormActivity : AppCompatActivity() {

    private val apiService: FormApiService = ApiClient.formApiService

    private lateinit var editTextFormName: EditText
    private lateinit var spinnerUsers: Spinner
    private lateinit var buttonSave: android.widget.Button
    private lateinit var progressBar: ProgressBar

    private var userList: List<User> = emptyList()
    private var formId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_form)
        title = getString(R.string.edit_form_title)

        editTextFormName = findViewById(R.id.editTextFormName)
        spinnerUsers = findViewById(R.id.spinnerUsers)
        buttonSave = findViewById(R.id.buttonSave)
        progressBar = findViewById(R.id.progressBar)

        formId = intent.getIntExtra("FORM_ID", -1)
        if (formId == -1) {
            Toast.makeText(this, getString(R.string.error_form_id_not_found), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Carga ENTIDAD + USERS desde el endpoint /api/forms/{id}/edit
        fetchFormForEdit()

        buttonSave.setOnClickListener {
            updateForm()
        }
    }

    /**
     * Llama a GET /api/forms/{id}/edit y usa la respuesta para:
     * - popular el spinner de usuarios
     * - rellenar el campo nombre
     * - seleccionar el usuario actualmente asignado
     */
    private fun fetchFormForEdit() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getFormForEdit(formId)
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        val body: InfoCreateEditForm? = response.body()
                        if (body != null) {
                            // users y entity vienen en la misma respuesta
                            userList = body.users ?: emptyList()
                            val userNames = userList.map { it.name }
                            val adapter = ArrayAdapter(
                                this@EditFormActivity,
                                android.R.layout.simple_spinner_item,
                                userNames
                            )
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            spinnerUsers.adapter = adapter

                            // Llenar datos del formulario
                            val form: Form = body.entity
                            editTextFormName.setText(form.name)

                            // Seleccionar usuario en spinner si existe
                            val selectedUserPosition = userList.indexOfFirst { it.idUser == form.idUserUpdate }
                            if (selectedUserPosition != -1) {
                                spinnerUsers.setSelection(selectedUserPosition)
                            }
                        } else {
                            Toast.makeText(this@EditFormActivity, getString(R.string.error_load_form), Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@EditFormActivity, getString(R.string.error_load_form), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@EditFormActivity, getString(R.string.error_connection_load_form), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Envía los datos actualizados del formulario a la API.
     */
    private fun updateForm() {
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
        val formRequest = FormUpdateRequest(name = formName, idUserUpdate = userId)

        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.updateForm(formId, formRequest)
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(this@EditFormActivity, getString(R.string.success_form_updated), Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Log.e("EditFormActivity", "Error al actualizar: Código ${response.code()}, Mensaje: ${response.errorBody()?.string()}")
                        Toast.makeText(this@EditFormActivity, getString(R.string.error_update_form), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Log.e("EditFormActivity", "Error de conexión", e)
                    Toast.makeText(this@EditFormActivity, getString(R.string.error_connection_update), Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}