package com.example.univalle_mobile_dogapp_equipo_tres.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.univalle_mobile_dogapp_equipo_tres.R
import com.example.univalle_mobile_dogapp_equipo_tres.databinding.FragmentAppointmentDetailBinding
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import com.example.univalle_mobile_dogapp_equipo_tres.viewmodel.AppointmentDetailViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AppointmentDetailFragment : Fragment() {

    private var _binding: FragmentAppointmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AppointmentDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppointmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeViewModel()

        val appointmentId = arguments?.getInt(Constants.ARG_APPOINTMENT_ID, -1) ?: -1
        if (appointmentId != -1) {
            viewModel.loadAppointment(appointmentId)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.fabDelete.setOnClickListener {
            viewModel.deleteAppointment()
        }

        binding.fabEdit.setOnClickListener {
            viewModel.appointment.value?.let { appointment ->
                val args = bundleOf(Constants.ARG_APPOINTMENT_ID to appointment.id)
                findNavController().navigate(
                    R.id.action_appointmentDetailFragment_to_editAppointmentFragment,
                    args
                )
            }
        }
    }

    private fun observeViewModel() {
        viewModel.appointment.observe(viewLifecycleOwner) { appointment ->
            if (appointment != null) {
                binding.appointment = appointment
                binding.executePendingBindings()

                binding.ivPetImage.load(appointment.imageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.dog_head)
                    error(R.drawable.dog_head)
                }
            }
        }

        viewModel.deleteSuccess.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                viewModel.onDeleteHandled()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
