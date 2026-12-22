package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Client

/**
 * Decides which client row an appointment points to.
 *
 * Editing a name must never rename a client that other appointments share:
 * if the typed name no longer matches [chosen], the appointment moves to
 * another client (an existing one with that name, or a new one).
 */
fun resolveClient(
    typedName: String,
    typedPhone: String?,
    existingClients: List<Client>,
    chosen: Client?,
): Client {
    val name = typedName.trim()
    val normalized = normalizeName(name)
    val phone = typedPhone?.trim()?.ifEmpty { null }

    if (chosen != null && normalizeName(chosen.name) == normalized) {
        return chosen.copy(name = name, phone = phone)
    }
    val sameName = existingClients.firstOrNull { normalizeName(it.name) == normalized }
    if (sameName != null) return sameName.copy(phone = phone ?: sameName.phone)
    return Client(name = name, phone = phone)
}
