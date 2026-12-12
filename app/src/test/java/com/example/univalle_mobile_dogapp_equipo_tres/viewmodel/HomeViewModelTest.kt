package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.univalle_mobile_dogapp_equipo_tres.model.Appointment
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AppointmentRepository
import com.example.univalle_mobile_dogapp_equipo_tres.utils.MainDispatcherRule
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var appointmentRepository: AppointmentRepository

    // asLiveData() solo empieza a recolectar el Flow cuando hay un observador
    private val observer = Observer<List<Appointment>> { }

    @Before
    fun setUp() {
        appointmentRepository = mock()
    }

    @Test
    fun `appointments exposes the list received from Firestore`() {
        val appointments = listOf(
            Appointment(1, "Cory", "akita", "Walter", "3001234567", "No come", "https://images.dog.ceo/akita.jpg"),
            Appointment(2, "Max", "beagle", "Laura", "3109876543", "Tiene pulgas", "https://images.dog.ceo/beagle.jpg")
        )
        whenever(appointmentRepository.getAppointments()).thenReturn(flowOf(appointments))

        val viewModel = HomeViewModel(appointmentRepository)
        viewModel.appointments.observeForever(observer)

        verify(appointmentRepository).getAppointments()
        assertEquals(appointments, viewModel.appointments.value)
        assertEquals(1, viewModel.appointments.value!!.first().id)

        viewModel.appointments.removeObserver(observer)
    }

    @Test
    fun `appointments is empty when Firestore has no appointments`() {
        whenever(appointmentRepository.getAppointments()).thenReturn(flowOf(emptyList()))

        val viewModel = HomeViewModel(appointmentRepository)
        viewModel.appointments.observeForever(observer)

        assertTrue(viewModel.appointments.value!!.isEmpty())

        viewModel.appointments.removeObserver(observer)
    }
}
