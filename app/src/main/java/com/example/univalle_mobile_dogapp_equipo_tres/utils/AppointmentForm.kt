package com.example.univalle_mobile_dogapp_equipo_tres.utils

object AppointmentForm {

    // El nombre de la mascota, la raza, el nombre del propietario y el teléfono son obligatorios para guardar o editar una cita.
    fun isComplete(petName: String, breed: String, ownerName: String, phone: String): Boolean {
        return listOf(petName, breed, ownerName, phone).all { it.isNotBlank() }
    }

    // El primer elemento de la lista es el texto predeterminado "Síntomas".
    fun isSymptomSelected(symptom: String): Boolean {
        return symptom.isNotBlank() && symptom != Constants.SYMPTOMS.first()
    }
}