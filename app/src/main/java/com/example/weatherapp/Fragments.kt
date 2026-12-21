package com.example.weatherapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.weatherapp.databinding.FragmentScreenBinding

// Shared base with ViewBinding; each screen only supplies its own texts for now
abstract class ScreenFragment(
    private val title: String,
    private val description: String
) : Fragment() {
    private var _binding: FragmentScreenBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.titleText.text = title
        binding.descriptionText.text = description
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class MapFragment : ScreenFragment(
    "Map", "A Google map with the user's current location will be here"
)

class CitiesFragment : ScreenFragment(
    "Cities", "List of cities: the user's city first, then default cities"
)

class DetailFragment : ScreenFragment(
    "Weather", "Detailed weather of the selected city with a picture"
)