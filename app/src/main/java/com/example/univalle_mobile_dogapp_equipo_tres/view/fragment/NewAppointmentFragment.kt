package com.example.univalle_mobile_dogapp_equipo_tres.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.univalle_mobile_dogapp_equipo_tres.R
import com.example.univalle_mobile_dogapp_equipo_tres.databinding.FragmentNewAppointmentBinding
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.NewAppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NewAppointmentFragment : Fragment() {

    private var _binding: FragmentNewAppointmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NewAppointmentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        setupSymptomsSpinner()
        setupInputListeners()
        setupButtons()
        observeViewModel()

        viewModel.loadBreeds()
    }

    private fun setupSymptomsSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            Constants.SYMPTOMS
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spSymptoms.adapter = adapter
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

        binding.btnSaveAppointment.setOnClickListener {

            viewModel.saveAppointment(
                petName = binding.etPetName.text.toString(),
                breed = binding.actvBreed.text.toString(),
                ownerName = binding.etOwnerName.text.toString(),
                phone = binding.etPhone.text.toString(),
                symptom = binding.spSymptoms.selectedItem.toString()
            )
        }
    }

    private fun observeViewModel() {
        viewModel.breeds.observe(viewLifecycleOwner) { breeds ->
            val breedAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                breeds
            )
            binding.actvBreed.setAdapter(breedAdapter)
        }

        viewModel.isFormValid.observe(viewLifecycleOwner) { updateSaveButtonState() }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            updateSaveButtonState()
        }

        viewModel.showSymptomError.observe(viewLifecycleOwner) { show ->
            if (show) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.select_symptom),
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.onSymptomErrorShown()
            }
        }

        viewModel.saveSuccess.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                viewModel.onSaveHandled()
                findNavController().popBackStack()
            }
        }
    }

    private fun updateSaveButtonState() {
        val allFieldsFilled = viewModel.isFormValid.value == true

        val isLoading = viewModel.isLoading.value == true

        binding.btnSaveAppointment.isEnabled = allFieldsFilled && !isLoading

        val colorRes = if (allFieldsFilled) R.color.white else R.color.dark_gray
        val textStyle = if (allFieldsFilled) Typeface.BOLD else Typeface.NORMAL

        binding.btnSaveAppointment.setTextColor(
            ContextCompat.getColor(requireContext(), colorRes)
        )
        binding.btnSaveAppointment.setTypeface(null, textStyle)
        binding.btnSaveAppointment.iconTint =
            ContextCompat.getColorStateList(requireContext(), colorRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}