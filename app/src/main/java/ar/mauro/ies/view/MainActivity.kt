package ar.mauro.ies.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ar.mauro.ies.R
import ar.mauro.ies.api.ApiClient
import ar.mauro.ies.api.FormApiService
import ar.mauro.ies.view.adapter.FormActionListener
import ar.mauro.ies.view.adapter.FormAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Activity principal que muestra la lista de formularios.
 * Implementa [FormActionListener] para manejar acciones sobre cada formulario
 * (ver, editar y eliminar).
 */
class MainActivity : AppCompatActivity(), FormActionListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var formAdapter: FormAdapter
    private lateinit var fabAddForm: FloatingActionButton
    private val apiService: FormApiService = ApiClient.formApiService

    /**
     * Inicializa la vista, componentes y carga los formularios.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerViewForms)
        progressBar = findViewById(R.id.progressBar)
        fabAddForm = findViewById(R.id.buttonAddForm)

        setupRecyclerView()
        fetchForms()

        fabAddForm.setOnClickListener {
            val intent = Intent(this, CreateFormActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Cada vez que la Activity vuelve al frente, recarga la lista de formularios.
     */
    override fun onResume() {
        super.onResume()
        fetchForms()
    }

    /**
     * Configura el RecyclerView con el adaptador y layout manager.
     */
    private fun setupRecyclerView() {
        formAdapter = FormAdapter(emptyList(), this)
        recyclerView.adapter = formAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    /**
     * Obtiene la lista de formularios desde la API y actualiza el RecyclerView.
     * Muestra un ProgressBar mientras se realiza la carga.
     */
    private fun fetchForms() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getAllForms()
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        val forms = response.body()
                        if (forms != null) {
                            formAdapter.updateForms(forms)
                        }
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.error_fetch_forms),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.error_connection_fetch_forms, e.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /**
     * Acción al hacer clic en "Ver" un formulario.
     * Navega a [ShowFormActivity] mostrando los detalles del formulario.
     *
     * @param formId ID del formulario a visualizar
     */
    override fun onViewClicked(formId: Int) {
        val intent = Intent(this, ShowFormActivity::class.java)
        intent.putExtra("FORM_ID", formId)
        startActivity(intent)
    }

    /**
     * Acción al hacer clic en "Editar" un formulario.
     * Navega a [EditFormActivity] para editar el formulario seleccionado.
     *
     * @param formId ID del formulario a editar
     */
    override fun onEditClicked(formId: Int) {
        val intent = Intent(this, EditFormActivity::class.java)
        intent.putExtra("FORM_ID", formId)
        startActivity(intent)
    }

    /**
     * Acción al hacer clic en "Eliminar" un formulario.
     * Muestra un AlertDialog de confirmación antes de eliminar.
     *
     * @param formId ID del formulario a eliminar
     */
    override fun onDeleteClicked(formId: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_delete_title))
            .setMessage(getString(R.string.confirm_delete_message))
            .setPositiveButton(getString(R.string.confirm_delete_positive)) { _, _ ->
                deleteForm(formId)
            }
            .setNegativeButton(getString(R.string.confirm_delete_negative), null)
            .show()
    }

    /**
     * Elimina un formulario mediante la API.
     * Actualiza la lista de formularios tras eliminar y maneja errores de conexión.
     *
     * @param formId ID del formulario a eliminar
     */
    private fun deleteForm(formId: Int) {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.deleteForm(formId)
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(this@MainActivity, getString(R.string.form_deleted), Toast.LENGTH_SHORT).show()
                        fetchForms()
                    } else {
                        Toast.makeText(this@MainActivity, getString(R.string.error_delete_form), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.error_connection_delete_form),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}