package com.example.univalle_mobile_dogapp_equipo_tres.repository

import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AppointmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val appointmentsCollection
        get() = firestore.collection(Constants.COLLECTION_APPOINTMENTS)

    private val turnCounterDocument
        get() = firestore.collection(Constants.COLLECTION_COUNTERS)
            .document(Constants.DOCUMENT_APPOINTMENTS_COUNTER)

    // Escucha la colección en tiempo real: cada cambio en Firestore emite la lista nueva (HU 2.0, criterio 6)
    fun getAppointments(): Flow<List<Appointment>> = callbackFlow {
        val registration = appointmentsCollection
            .orderBy(Constants.FIELD_ID, Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val appointments = snapshot?.documents
                    ?.mapNotNull { it.toAppointment() }
                    .orEmpty()
                trySend(appointments)
            }
        // Se quita el listener cuando nadie está observando
        awaitClose { registration.remove() }
    }

    suspend fun getAppointmentById(id: Int): Appointment? {
        return try {
            appointmentsCollection.document(id.toString()).get().await().toAppointment()
        } catch (e: Exception) {
            null
        }
    }

    // Asigna el turno con un contador dentro de una transacción (reemplaza el autoGenerate de Room).
    // Devuelve el turno asignado, o null si falló.
    suspend fun createAppointment(appointment: Appointment): Int? {
        return try {
            firestore.runTransaction { transaction ->
                val counter = transaction.get(turnCounterDocument)
                val newTurn = (counter.getLong(Constants.FIELD_LAST_TURN) ?: 0L).toInt() + 1
                transaction.set(turnCounterDocument, mapOf(Constants.FIELD_LAST_TURN to newTurn))
                transaction.set(
                    appointmentsCollection.document(newTurn.toString()),
                    appointment.copy(id = newTurn).toFirestoreMap()
                )
                newTurn
            }.await()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateAppointment(appointment: Appointment): Boolean {
        return try {
            appointmentsCollection.document(appointment.id.toString())
                .set(appointment.toFirestoreMap())
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteAppointment(id: Int): Boolean {
        return try {
            appointmentsCollection.document(id.toString()).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun Appointment.toFirestoreMap(): Map<String, Any> = mapOf(
        Constants.FIELD_ID to id,
        Constants.FIELD_PET_NAME to petName,
        Constants.FIELD_BREED to breed,
        Constants.FIELD_OWNER_NAME to ownerName,
        Constants.FIELD_PHONE to phone,
        Constants.FIELD_SYMPTOM to symptom,
        Constants.FIELD_IMAGE_URL to imageUrl
    )

    private fun DocumentSnapshot.toAppointment(): Appointment? {
        if (!exists()) return null
        return Appointment(
            id = getLong(Constants.FIELD_ID)?.toInt() ?: id.toIntOrNull() ?: 0,
            petName = getString(Constants.FIELD_PET_NAME).orEmpty(),
            breed = getString(Constants.FIELD_BREED).orEmpty(),
            ownerName = getString(Constants.FIELD_OWNER_NAME).orEmpty(),
            phone = getString(Constants.FIELD_PHONE).orEmpty(),
            symptom = getString(Constants.FIELD_SYMPTOM).orEmpty(),
            imageUrl = getString(Constants.FIELD_IMAGE_URL).orEmpty()
        )
    }
}
