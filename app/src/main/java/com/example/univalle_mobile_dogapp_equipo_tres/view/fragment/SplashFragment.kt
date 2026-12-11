package com.example.univalle_mobile_dogapp_equipo_tres.view.fragment

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.findNavController
import com.example.univalle_mobile_dogapp_equipo_tres.R
import com.example.univalle_mobile_dogapp_equipo_tres.databinding.FragmentSplashBinding
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private var dogAnimator: AnimatorSet? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setSystemBarsVisible(false)
        startDogAnimation()
        navigateToLoginAfterDelay()
    }

    // Criterio 1: sin barra superior ni inferior mientras se ve el splash
    private fun setSystemBarsVisible(visible: Boolean) {
        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (visible) {
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Criterio 2: el perro salta y se balancea en bucle
    private fun startDogAnimation() {
        val jump = ObjectAnimator.ofFloat(binding.ivSplashDog, View.TRANSLATION_Y, 0f, -48f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
        }
        val wobble = ObjectAnimator.ofFloat(binding.ivSplashDog, View.ROTATION, -8f, 8f).apply {
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
        }
        dogAnimator = AnimatorSet().apply {
            playTogether(jump, wobble)
            duration = DOG_ANIMATION_DURATION_MS
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    // Criterio 4: a los 5 segundos navega al login. La acción saca el splash de la pila,
    // así que el botón atrás en el login cierra la app (criterio 5).
    private fun navigateToLoginAfterDelay() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(Constants.SPLASH_DURATION_MS)
            viewLifecycleOwner.withResumed {
                findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dogAnimator?.cancel()
        dogAnimator = null
        setSystemBarsVisible(true)
        _binding = null
    }

    private companion object {
        const val DOG_ANIMATION_DURATION_MS = 450L
    }
}
