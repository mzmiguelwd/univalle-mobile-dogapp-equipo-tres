package com.example.univalle_mobile_dogapp_equipo_tres.model

// Documento de Firestore appointments/{id}. El id es el turno de atención (HU 2.0, criterio 3)
data class Appointment(
    val id: Int = 0,
    val petName: String = "",
    val breed: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val symptom: String = "",
    // URL de la imagen del perro obtenida de la API según la raza
    val imageUrl: String = ""
)
