package com.example.univalle_mobile_dogapp_equipo_tres.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.univalle_mobile_dogapp_equipo_tres.repository.AuthRepository
import com.example.univalle_mobile_dogapp_equipo_tres.utils.MainDispatcherRule
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.LoginViewModel.AuthResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        authRepository = mock()
        viewModel = LoginViewModel(authRepository)
    }

    @Test
    fun `onFieldsChanged with email and password enables the form`() {
        viewModel.onFieldsChanged("admin@dogapp.com", "123456")

        assertTrue(viewModel.isFormValid.value!!)
    }

    @Test
    fun `onFieldsChanged with an empty field disables the form`() {
        viewModel.onFieldsChanged("admin@dogapp.com", "")

        assertFalse(viewModel.isFormValid.value!!)
    }

    @Test
    fun `login with a registered user returns SUCCESS`() = runTest {
        whenever(authRepository.login("admin@dogapp.com", "123456")).thenReturn(true)

        viewModel.login(" admin@dogapp.com ", "123456")

        verify(authRepository).login("admin@dogapp.com", "123456")
        assertEquals(AuthResult.SUCCESS, viewModel.authResult.value)
        assertFalse(viewModel.isLoading.value!!)
    }

    @Test
    fun `login with an unknown user returns LOGIN_ERROR`() = runTest {
        whenever(authRepository.login("nobody@dogapp.com", "111111")).thenReturn(false)

        viewModel.login("nobody@dogapp.com", "111111")

        assertEquals(AuthResult.LOGIN_ERROR, viewModel.authResult.value)
    }

    @Test
    fun `register with a new user returns SUCCESS`() = runTest {
        whenever(authRepository.register("new@dogapp.com", "123456")).thenReturn(true)

        viewModel.register("new@dogapp.com", "123456")

        assertEquals(AuthResult.SUCCESS, viewModel.authResult.value)
    }

    @Test
    fun `register with an existing user returns REGISTER_ERROR`() = runTest {
        whenever(authRepository.register("admin@dogapp.com", "123456")).thenReturn(false)

        viewModel.register("admin@dogapp.com", "123456")

        assertEquals(AuthResult.REGISTER_ERROR, viewModel.authResult.value)
    }

    @Test
    fun `onAuthResultHandled clears the result`() = runTest {
        whenever(authRepository.login("admin@dogapp.com", "123456")).thenReturn(true)
        viewModel.login("admin@dogapp.com", "123456")

        viewModel.onAuthResultHandled()

        assertNull(viewModel.authResult.value)
    }
}
