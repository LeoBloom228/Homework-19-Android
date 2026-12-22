package com.example.weatherapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MapFragment : FadeFragment() {
    private val viewModel: WeatherViewModel by activityViewModels()
    private var map: GoogleMap? = null

    private val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) showMyLocation()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.googleMap) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            googleMap.uiSettings.isZoomControlsEnabled = true
            val granted = permissions.any {
                ContextCompat.checkSelfPermission(requireContext(), it) ==
                        PackageManager.PERMISSION_GRANTED
            }
            if (granted) showMyLocation() else permissionLauncher.launch(permissions)
        }
    }

    @SuppressLint("MissingPermission")
    private fun showMyLocation() {
        val googleMap = map ?: return
        googleMap.isMyLocationEnabled = true

        LocationServices.getFusedLocationProviderClient(requireActivity())
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location == null || view == null) return@addOnSuccessListener
                val here = LatLng(location.latitude, location.longitude)
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(here, 11f))
                saveMyCity(here)
            }
    }

    // Finds the city name and puts it first in the Cities list
    @Suppress("DEPRECATION")
    private fun saveMyCity(point: LatLng) {
        val geocoder = Geocoder(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val name = withContext(Dispatchers.IO) {
                runCatching {
                    geocoder.getFromLocation(point.latitude, point.longitude, 1)
                        ?.firstOrNull()?.locality
                }.getOrNull()
            } ?: "My location"
            viewModel.setMyCity(City("📍 $name", point.latitude, point.longitude))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        map = null
    }
}