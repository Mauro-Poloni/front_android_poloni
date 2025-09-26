package ar.mauro.ies.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ar.mauro.ies.R
import ar.mauro.ies.model.Form

/**
 * Interfaz para manejar las acciones que se pueden realizar sobre un formulario en la lista.
 */
interface FormActionListener {

    /**
     * Se llama cuando se desea ver los detalles de un formulario.
     *
     * @param formId ID del formulario que se quiere ver.
     */
    fun onViewClicked(formId: Int)

    /**
     * Se llama cuando se desea editar un formulario.
     *
     * @param formId ID del formulario que se quiere editar.
     */
    fun onEditClicked(formId: Int)

    /**
     * Se llama cuando se desea eliminar un formulario.
     *
     * @param formId ID del formulario que se quiere eliminar.
     */
    fun onDeleteClicked(formId: Int)
}

/**
 * Adapter para mostrar la lista de formularios en un RecyclerView.
 *
 * @property forms Lista de formularios a mostrar.
 * @property listener Listener para manejar las acciones de los botones (ver, editar, eliminar).
 */
class FormAdapter(
    private var forms: List<Form>,
    private val listener: FormActionListener
) : RecyclerView.Adapter<FormAdapter.FormViewHolder>() {

    /**
     * ViewHolder que mantiene referencias a los elementos de la fila de un formulario.
     *
     * @property formId TextView que muestra el ID del formulario.
     * @property formName TextView que muestra el nombre del formulario.
     * @property editButton Botón para editar el formulario.
     * @property viewButton Botón para ver los detalles del formulario.
     * @property deleteButton Botón para eliminar el formulario.
     */
    class FormViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val formId: TextView = view.findViewById(R.id.textViewFormId)
        val formName: TextView = view.findViewById(R.id.textViewFormName)
        val editButton: ImageView = view.findViewById(R.id.buttonEditForm)
        val viewButton: ImageView = view.findViewById(R.id.buttonViewForm)
        val deleteButton: ImageView = view.findViewById(R.id.buttonDeleteForm)
    }

    /**
     * Infla la vista del item del RecyclerView y retorna un ViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_form, parent, false)
        return FormViewHolder(view)
    }

    /**
     * Asocia los datos de un formulario a los elementos de la fila.
     *
     * @param holder ViewHolder que contiene los elementos de la fila.
     * @param position Posición del formulario en la lista.
     */
    override fun onBindViewHolder(holder: FormViewHolder, position: Int) {
        val form = forms[position]

        // Mostrar ID y nombre usando strings del resources
        holder.formId.text = holder.itemView.context.getString(R.string.form_id_prefix, form.idForms)
        holder.formName.text = holder.itemView.context.getString(R.string.form_name_prefix, form.name)

        // Configurar click listeners para los botones
        holder.editButton.setOnClickListener { listener.onEditClicked(form.idForms) }
        holder.viewButton.setOnClickListener { listener.onViewClicked(form.idForms) }
        holder.deleteButton.setOnClickListener { listener.onDeleteClicked(form.idForms) }
    }

    /**
     * Retorna la cantidad de formularios en la lista.
     */
    override fun getItemCount(): Int = forms.size

    /**
     * Actualiza la lista de formularios y notifica al RecyclerView para que se refresque.
     *
     * @param newForms Nueva lista de formularios.
     */
    fun updateForms(newForms: List<Form>) {
        this.forms = newForms
        notifyDataSetChanged()
    }
}