package ar.mauro.ies.model.info

import ar.mauro.ies.model.Form
import ar.mauro.ies.model.User

/**
 * DTO que mapea la respuesta de GET /api/forms/{id}/edit
 * JSON esperado:
 * {
 *   "entity": { ...Form... },
 *   "users": [ { "id_user": ..., "name": "..." }, ... ]
 * }
 */
data class InfoCreateEditForm(
    val entity: Form,
    val users: List<User>
)
