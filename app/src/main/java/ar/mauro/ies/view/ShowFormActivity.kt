package ar.mauro.ies.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ar.mauro.ies.R
import ar.mauro.ies.api.ApiClient
import ar.mauro.ies.api.FormApiService
import ar.mauro.ies.model.Form
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Activity que muestra los detalles de un formulario.
 * Obtiene la información de la API y la despliega en la interfaz.
 */
class ShowFormActivity : AppCompatActivity() {

    private val apiService: FormApiService = ApiClient.formApiService

    private lateinit var textViewDetailId: TextView
    private lateinit var textViewDetailName: TextView
    private lateinit var textViewDetailDateCreate: TextView
    private lateinit var textViewDetailDateUpdate: TextView
    private lateinit var textViewDetailCreatedBy: TextView
    private lateinit var textViewDetailUpdatedBy: TextView
    private lateinit var progressBarDetail: ProgressBar

    /**
     * Inicializa la Activity.
     * Configura las vistas, obtiene el ID del formulario desde el Intent
     * y dispara la carga de los detalles del formulario.
     *
     * @param savedInstanceState Estado previo de la Activity.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_detail)

        textViewDetailId = findViewById(R.id.textViewDetailId)
        textViewDetailName = findViewById(R.id.textViewDetailName)
        textViewDetailDateCreate = findViewById(R.id.textViewDetailDateCreate)
        textViewDetailDateUpdate = findViewById(R.id.textViewDetailDateUpdate)
        textViewDetailCreatedBy = findViewById(R.id.textViewDetailCreatedBy)
        textViewDetailUpdatedBy = findViewById(R.id.textViewDetailUpdatedBy)
        progressBarDetail = findViewById(R.id.progressBarDetail)

        val formId = intent.getIntExtra("FORM_ID", -1)
        if (formId != -1) {
            fetchFormDetails(formId)
        } else {
            Toast.makeText(this, getString(R.string.error_form_id_not_found), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    /**
     * Realiza la solicitud a la API para obtener los detalles de un formulario por su ID.
     * Muestra un ProgressBar mientras se realiza la carga y gestiona errores de conexión o de respuesta.
     *
     * @param formId ID del formulario a consultar.
     */
    private fun fetchFormDetails(formId: Int) {
        progressBarDetail.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getFormById(formId)
                launch(Dispatchers.Main) {
                    progressBarDetail.visibility = View.GONE
                    if (response.isSuccessful) {
                        val form = response.body()
                        if (form != null) {
                            displayFormDetails(form)
                        } else {
                            Toast.makeText(this@ShowFormActivity, getString(R.string.error_form_not_found), Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("API_ERROR", "Error: ${response.code()} - $errorBody")
                        Toast.makeText(this@ShowFormActivity, getString(R.string.error_fetch_details, response.code()), Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBarDetail.visibility = View.GONE
                    Log.e("API_ERROR", "Error de conexión", e)
                    Toast.makeText(this@ShowFormActivity, getString(R.string.error_connection_fetch_details, e.message), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Despliega los detalles del formulario en las vistas correspondientes.
     * Maneja valores nulos mostrando "N/A" si no hay información disponible.
     *
     * @param form Objeto [Form] que contiene los detalles a mostrar.
     */
    private fun displayFormDetails(form: Form) {
        textViewDetailId.text = getString(R.string.label_id, form.idForms)
        textViewDetailName.text = getString(R.string.label_name, form.name)
        textViewDetailDateCreate.text = getString(R.string.label_date_create, form.dateCreate)
        textViewDetailDateUpdate.text = getString(R.string.label_date_update, form.dateUpdate)
        textViewDetailCreatedBy.text = getString(
            R.string.label_created_by, form.createdBy?.name ?: getString(
                R.string.not_available
            ))
        textViewDetailUpdatedBy.text = getString(
            R.string.label_updated_by, form.updatedBy?.name ?: getString(
                R.string.not_available
            ))
    }
}