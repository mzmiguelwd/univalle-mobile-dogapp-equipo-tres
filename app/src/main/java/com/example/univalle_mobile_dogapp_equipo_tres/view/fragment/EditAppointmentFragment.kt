package com.example.univalle_mobile_dogapp_equipo_tres.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.univalle_mobile_dogapp_equipo_tres.R
import com.example.univalle_mobile_dogapp_equipo_tres.databinding.FragmentEditAppointmentBinding
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.EditAppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditAppointmentFragment : Fragment() {

    private var _binding: FragmentEditAppointmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditAppointmentViewModel by viewModels()

    private var isFormPopulated: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isFormPopulated = savedInstanceState != null

        setupInputListeners()
        setupButtons()
        observeViewModel()

        viewModel.loadBreeds()
        val appointmentId = arguments?.getInt(Constants.ARG_APPOINTMENT_ID, -1) ?: -1
        if (appointmentId != -1) {
            viewModel.loadAppointment(appointmentId)
        }
    }

    private fun setupInputListeners() {
        binding.etPetName.doAfterTextChanged { notifyFieldsChanged() }
        binding.actvBreed.doAfterTextChanged { notifyFieldsChanged() }
        binding.etOwnerName.doAfterTextChanged { notifyFieldsChanged() }
        binding.etPhone.doAfterTextChanged { notifyFieldsChanged() }
    }

    private fun notifyFieldsChanged() {
        viewModel.onFieldsChanged(
            petName = binding.etPetName.text.toString(),
            breed = binding.actvBreed.text.toString(),
            ownerName = binding.etOwnerName.text.toString(),
            phone = binding.etPhone.text.toString()
        )
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnEditAppointment.setOnClickListener {
            viewModel.updateAppointment(
                petName = binding.etPetName.text.toString(),
                breed = binding.actvBreed.text.toString(),
                ownerName = binding.etOwnerName.text.toString(),
                phone = binding.etPhone.text.toString()
            )
        }
    }

    private fun observeViewModel() {
        viewModel.appointment.observe(viewLifecycleOwner) { appointment ->
            if (appointment != null && !isFormPopulated) {
                isFormPopulated = true
                binding.etPetName.setText(appointment.petName)
                binding.actvBreed.setText(appointment.breed, false)
                binding.etOwnerName.setText(appointment.ownerName)
                binding.etPhone.setText(appointment.phone)
            }
        }

        viewModel.breeds.observe(viewLifecycleOwner) { breeds ->
            val breedAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                breeds
            )
            binding.actvBreed.setAdapter(breedAdapter)
        }

        viewModel.isFormValid.observe(viewLifecycleOwner) { updateEditButtonState() }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            updateEditButtonState()
        }

        viewModel.updateSuccess.observe(viewLifecycleOwner) { updated ->
            if (updated) {
                viewModel.onUpdateHandled()
                findNavController().navigate(R.id.action_editAppointmentFragment_to_homeFragment)
            }
        }
    }

    private fun updateEditButtonState() {
        val allFieldsFilled = viewModel.isFormValid.value == true
        val isLoading = viewModel.isLoading.value == true

        binding.btnEditAppointment.isEnabled = allFieldsFilled && !isLoading

        val colorRes = if (allFieldsFilled) R.color.white else R.color.dark_gray
        val textStyle = if (allFieldsFilled) Typeface.BOLD else Typeface.NORMAL

        binding.btnEditAppointment.setTextColor(
            ContextCompat.getColor(requireContext(), colorRes)
        )
        binding.btnEditAppointment.setTypeface(null, textStyle)
        binding.btnEditAppointment.iconTint =
            ContextCompat.getColorStateList(requireContext(), colorRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
