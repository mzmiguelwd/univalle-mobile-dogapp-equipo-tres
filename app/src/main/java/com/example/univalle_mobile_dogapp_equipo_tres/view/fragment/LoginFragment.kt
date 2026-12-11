package com.example.univalle_mobile_dogapp_equipo_tres.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.univalle_mobile_dogapp_equipo_tres.R
import com.example.univalle_mobile_dogapp_equipo_tres.databinding.FragmentLoginBinding
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.LoginViewModel
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.LoginViewModel.AuthResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    // Propiedad de respaldo: solo es válida entre onCreateView y onDestroyView
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupInputListeners()
        setupButtons()
        observeViewModel()
    }

    private fun setupInputListeners() {
        binding.etEmail.doAfterTextChanged { notifyFieldsChanged() }
        binding.etPassword.doAfterTextChanged { notifyFieldsChanged() }
    }

    private fun notifyFieldsChanged() {
        viewModel.onFieldsChanged(email(), password())
    }

    private fun setupButtons() {
        binding.btnLogin.setOnClickListener { viewModel.login(email(), password()) }
        binding.tvRegister.setOnClickListener { viewModel.register(email(), password()) }
    }

    private fun observeViewModel() {
        viewModel.isFormValid.observe(viewLifecycleOwner) { updateButtonsState() }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            updateButtonsState()
        }

        viewModel.authResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                AuthResult.SUCCESS ->
                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                AuthResult.LOGIN_ERROR -> showToast(R.string.login_error)
                AuthResult.REGISTER_ERROR -> showToast(R.string.register_error)
                null -> return@observe
            }
            viewModel.onAuthResultHandled()
        }
    }

    private fun updateButtonsState() {
        val isFormValid = viewModel.isFormValid.value == true
        val canSubmit = isFormValid && viewModel.isLoading.value != true

        binding.btnLogin.isEnabled = canSubmit
        binding.tvRegister.isEnabled = canSubmit

        // Criterio 9: una vez habilitado, el texto "Login" queda blanco y en negrita
        val colorRes = if (isFormValid) R.color.white else R.color.dark_gray
        binding.btnLogin.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        binding.btnLogin.setTypeface(null, if (isFormValid) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun showToast(messageRes: Int) {
        Toast.makeText(requireContext(), getString(messageRes), Toast.LENGTH_SHORT).show()
    }

    private fun email() = binding.etEmail.text.toString()

    private fun password() = binding.etPassword.text.toString()

    override fun onDestroyView() {
        super.onDestroyView()
        // Libera el binding para evitar fugas de memoria
        _binding = null
    }
}
