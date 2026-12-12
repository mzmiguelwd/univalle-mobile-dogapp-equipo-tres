package com.example.univalle_mobile_dogapp_equipo_tres.repository

import com.example.univalle_mobile_dogapp_equipo_tres.data.DogApi
import javax.inject.Inject

class DogRepository @Inject constructor(
    private val dogApi: DogApi
) {

    // Lista de razas para el AutoCompleteTextView, ordenada alfabéticamente
    suspend fun getAllBreeds(): List<String> {
        return try {
            dogApi.getAllBreeds().message.keys.sorted()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Imagen aleatoria de la raza; si la raza no existe en la API usa una imagen aleatoria general
    suspend fun getDogImageByBreed(breed: String): String {
        val normalizedBreed = breed.trim().lowercase()
        return try {
            dogApi.getRandomImageByBreed(normalizedBreed).message
        } catch (e: Exception) {
            try {
                dogApi.getRandomImage().message
            } catch (fallbackError: Exception) {
                ""
            }
        }
    }
}
