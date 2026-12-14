package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import com.example.univalle_mobile_dogapp_equipo_tres.repository.DogRepository
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import com.example.univalle_mobile_dogapp_equipo_tres.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class NewAppointmentViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var dogRepository: DogRepository
    private lateinit var viewModel: NewAppointmentViewModel

    @Before
    fun setUp() {
        appointmentRepository = mock()
        dogRepository = mock()
        viewModel = NewAppointmentViewModel(appointmentRepository, dogRepository)
    }

    @Test
    fun `loadBreeds exposes the breeds from the API`() = runTest {
        whenever(dogRepository.getAllBreeds()).thenReturn(listOf("akita", "boxer"))

        viewModel.loadBreeds()

        assertEquals(listOf("akita", "boxer"), viewModel.breeds.value)
    }

    @Test
    fun `loadBreeds does not call the API again when breeds are loaded`() = runTest {
        whenever(dogRepository.getAllBreeds()).thenReturn(listOf("akita"))

        viewModel.loadBreeds()
        viewModel.loadBreeds()

        verify(dogRepository, times(1)).getAllBreeds()
    }

    @Test
    fun `onFieldsChanged with all fields filled enables the form`() {
        viewModel.onFieldsChanged("Cory", "akita", "Walter", "3001234567")

        assertTrue(viewModel.isFormValid.value!!)
    }

    @Test
    fun `onFieldsChanged with a blank field disables the form`() {
        viewModel.onFieldsChanged("Cory", "akita", " ", "3001234567")

        assertFalse(viewModel.isFormValid.value!!)
    }

    @Test
    fun `saveAppointment without symptom shows the error and does not save`() = runTest {
        viewModel.saveAppointment("Cory", "akita", "Walter", "3001234567", Constants.SYMPTOMS.first())

        assertTrue(viewModel.showSymptomError.value!!)
        verify(appointmentRepository, never()).createAppointment(any())
    }

    @Test
    fun `saveAppointment stores the appointment with the breed image`() = runTest {
        whenever(dogRepository.getDogImageByBreed("akita")).thenReturn("https://dog.ceo/akita.jpg")
        whenever(appointmentRepository.createAppointment(any())).thenReturn(1)

        viewModel.saveAppointment(" Cory ", "akita", " Walter ", "3001234567", "No come")

        val captor = argumentCaptor<Appointment>()
        verify(appointmentRepository).createAppointment(captor.capture())
        assertEquals(
            Appointment(
                petName = "Cory",
                breed = "akita",
                ownerName = "Walter",
                phone = "3001234567",
                symptom = "No come",
                imageUrl = "https://dog.ceo/akita.jpg"
            ),
            captor.firstValue
        )
        assertTrue(viewModel.saveSuccess.value!!)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `saveAppointment does not report success when Firestore fails`() = runTest {
        whenever(dogRepository.getDogImageByBreed("akita")).thenReturn("")
        whenever(appointmentRepository.createAppointment(any())).thenReturn(null)

        viewModel.saveAppointment("Cory", "akita", "Walter", "3001234567", "No come")

        assertFalse(viewModel.saveSuccess.value!!)
    }

    @Test
    fun `onSymptomErrorShown and onSaveHandled reset the events`() {
        viewModel.saveAppointment("Cory", "akita", "Walter", "3001234567", Constants.SYMPTOMS.first())

        viewModel.onSymptomErrorShown()
        viewModel.onSaveHandled()

        assertFalse(viewModel.showSymptomError.value!!)
        assertFalse(viewModel.saveSuccess.value!!)
    }
}