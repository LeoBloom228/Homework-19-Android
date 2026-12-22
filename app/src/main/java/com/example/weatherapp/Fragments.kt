package com.example.weatherapp

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherapp.databinding.FragmentCitiesBinding
import com.example.weatherapp.databinding.FragmentDetailBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.transition.MaterialFadeThrough

// Animation 1 (Material Motion): screens fade through when you switch tabs
abstract class FadeFragment : Fragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough()
        exitTransition = MaterialFadeThrough()
    }
}

class CitiesFragment : FadeFragment() {
    private var _binding: FragmentCitiesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WeatherViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCitiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.citiesRecycler.layoutManager = LinearLayoutManager(requireContext())
        viewModel.cities.observe(viewLifecycleOwner) { list ->
            binding.citiesRecycler.adapter = CitiesAdapter(list) { city ->
                viewModel.select(city)
                // Switch to the Weather tab
                requireActivity()
                    .findViewById<BottomNavigationView>(R.id.bottom_nav)
                    .selectedItemId = R.id.detailFragment
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class DetailFragment : FadeFragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WeatherViewModel by activityViewModels()

    private var bobbing: ObjectAnimator? = null
    private var counter: ValueAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.state.observe(viewLifecycleOwner) { render(it) }
    }

    private fun render(state: UiState) {
        when (state) {
            UiState.Empty -> showMessage("Choose a city on the Cities tab")
            UiState.Loading -> {
                binding.weatherCard.visibility = View.INVISIBLE
                binding.messageText.visibility = View.GONE
                binding.progress.visibility = View.VISIBLE
            }
            is UiState.Error -> showMessage(state.message)
            is UiState.Success -> showWeather(state.city, state.weather)
        }
    }

    private fun showMessage(text: String) {
        binding.progress.visibility = View.GONE
        binding.weatherCard.visibility = View.INVISIBLE
        binding.messageText.visibility = View.VISIBLE
        binding.messageText.text = text
    }

    private fun showWeather(city: City, weather: Weather) {
        binding.progress.visibility = View.GONE
        binding.messageText.visibility = View.GONE

        val (icon, description) = describe(weather.code)
        binding.cityText.text = city.name
        binding.iconText.text = icon
        binding.descText.text = description
        binding.windText.text = "Wind: ${weather.windSpeed} km/h"

        // Animation 2: the card fades in, slides up and scales with overshoot
        binding.weatherCard.apply {
            visibility = View.VISIBLE
            alpha = 0f
            translationY = 120f
            scaleX = 0.85f
            scaleY = 0.85f
            animate()
                .alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setDuration(600)
                .setInterpolator(OvershootInterpolator())
                .start()
        }

        // Animation 3: the temperature counts up from 0
        counter?.cancel()
        counter = ValueAnimator.ofFloat(0f, weather.temperature.toFloat()).apply {
            duration = 1000
            addUpdateListener { animator ->
                val b = _binding ?: return@addUpdateListener
                b.tempText.text = "%.1f°C".format(animator.animatedValue as Float)
            }
            start()
        }

        // Animation 4: the weather picture floats up and down
        bobbing?.cancel()
        bobbing = ObjectAnimator.ofFloat(binding.iconText, View.TRANSLATION_Y, 0f, -24f).apply {
            duration = 1200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        bobbing?.cancel()
        counter?.cancel()
        _binding = null
    }
}