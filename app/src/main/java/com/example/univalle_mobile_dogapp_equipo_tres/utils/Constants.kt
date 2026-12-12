package com.example.univalle_mobile_dogapp_equipo_tres.utils

object Constants {
    // Splash
    const val SPLASH_DURATION_MS = 5_000L

    // Firestore: colecciones y campos
    const val COLLECTION_APPOINTMENTS = "appointments"
    const val COLLECTION_COUNTERS = "counters"
    const val DOCUMENT_APPOINTMENTS_COUNTER = "appointments"
    const val FIELD_LAST_TURN = "lastTurn"
    const val FIELD_ID = "id"
    const val FIELD_PET_NAME = "petName"
    const val FIELD_BREED = "breed"
    const val FIELD_OWNER_NAME = "ownerName"
    const val FIELD_PHONE = "phone"
    const val FIELD_SYMPTOM = "symptom"
    const val FIELD_IMAGE_URL = "imageUrl"

    // Remote API
    const val BASE_URL = "https://dog.ceo/api/"

    // Navigation argument keys
    const val ARG_APPOINTMENT_ID = "appointmentId"

    // The first item is the default "no selection" placeholder.
    val SYMPTOMS = listOf(
        "Síntomas",
        "Solo duerme",
        "No come",
        "Fractura extremidad",
        "Tiene pulgas",
        "Tiene garrapatas",
        "Bota demasiado pelo"
    )
}