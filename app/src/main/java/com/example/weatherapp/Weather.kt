package com.example.weatherapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapp.databinding.ItemCityBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class City(val name: String, val lat: Double, val lon: Double)
data class Weather(val temperature: Double, val windSpeed: Double, val code: Int)

sealed class UiState {
    object Empty : UiState()
    object Loading : UiState()
    data class Success(val city: City, val weather: Weather) : UiState()
    data class Error(val message: String) : UiState()
}

object WeatherRepository {
    suspend fun load(city: City): Weather = withContext(Dispatchers.IO) {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}" +
                    "&current=temperature_2m,wind_speed_10m,weather_code"
        )
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(text).getJSONObject("current")
            Weather(
                current.getDouble("temperature_2m"),
                current.getDouble("wind_speed_10m"),
                current.getInt("weather_code")
            )
        } finally {
            connection.disconnect()
        }
    }
}

// Shared by all screens
class WeatherViewModel : ViewModel() {
    private val defaultCities = listOf(
        City("Moscow", 55.75, 37.62),
        City("Saint Petersburg", 59.93, 30.34),
        City("London", 51.51, -0.13),
        City("New York", 40.71, -74.01),
        City("Tokyo", 35.68, 139.69),
        City("Bangkok", 13.76, 100.50)
    )

    private val _cities = MutableLiveData(defaultCities)
    val cities: LiveData<List<City>> = _cities

    private val _state = MutableLiveData<UiState>(UiState.Empty)
    val state: LiveData<UiState> = _state

    // The user's city goes first in the list
    fun setMyCity(city: City) {
        _cities.value = listOf(city) + defaultCities
    }

    fun select(city: City) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(city, WeatherRepository.load(city))
            } catch (e: Exception) {
                UiState.Error("Could not load weather: ${e.message}")
            }
        }
    }
}

// Picture (emoji) and text for each weather code
fun describe(code: Int): Pair<String, String> = when (code) {
    0 -> "☀️" to "Clear sky"
    1, 2 -> "🌤️" to "Mostly clear"
    3 -> "☁️" to "Cloudy"
    45, 48 -> "🌫️" to "Fog"
    in 51..57 -> "🌦️" to "Drizzle"
    in 61..67, in 80..82 -> "🌧️" to "Rain"
    in 71..77, 85, 86 -> "❄️" to "Snow"
    95, 96, 99 -> "⛈️" to "Thunderstorm"
    else -> "🌡️" to "Unknown"
}

class CitiesAdapter(
    private val cities: List<City>,
    private val onClick: (City) -> Unit
) : RecyclerView.Adapter<CitiesAdapter.Holder>() {

    inner class Holder(val binding: ItemCityBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCityBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val city = cities[position]
        holder.binding.cityName.text = city.name
        holder.binding.root.setOnClickListener { onClick(city) }
    }

    override fun getItemCount() = cities.size
}