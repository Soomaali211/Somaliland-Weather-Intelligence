package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

val SOMALILAND_PLACES = listOf(
    Place("Hargeisa", 9.56, 44.06),
    Place("Berbera", 10.44, 45.02),
    Place("Borama", 9.94, 43.18),
    Place("Burao", 9.52, 45.53),
    Place("Erigavo", 10.62, 47.37),
    Place("Las Anod", 8.48, 47.36),
    Place("Zeila", 11.35, 43.47),
    Place("Oodweyne", 9.41, 45.06)
)

class WeatherViewModel : ViewModel() {
    private val _selectedPlace = MutableStateFlow(SOMALILAND_PLACES[0])
    val selectedPlace: StateFlow<Place> = _selectedPlace.asStateFlow()

    private val _forecast = MutableStateFlow<ForecastResponse?>(null)
    val forecast: StateFlow<ForecastResponse?> = _forecast.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _days = MutableStateFlow(7)
    val days: StateFlow<Int> = _days.asStateFlow()

    private val _tab = MutableStateFlow("overview")
    val tab: StateFlow<String> = _tab.asStateFlow()

    private val _layer = MutableStateFlow("precipitation")
    val layer: StateFlow<String> = _layer.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showSource = MutableStateFlow(false)
    val showSource: StateFlow<Boolean> = _showSource.asStateFlow()

    init {
        loadForecast()
    }

    fun selectPlace(place: Place) {
        _selectedPlace.value = place
        loadForecast()
    }

    fun setDays(newDays: Int) {
        _days.value = newDays
        loadForecast()
    }

    fun setTab(newTab: String) {
        _tab.value = newTab
    }

    fun setLayer(newLayer: String) {
        _layer.value = newLayer
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setShowSource(show: Boolean) {
        _showSource.value = show
    }

    fun loadForecast() {
        val place = _selectedPlace.value
        val d = _days.value
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val res = WeatherRepository.getForecast(place.lat, place.lon, d)
                _forecast.value = res
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to fetch weather forecast"
            } finally {
                _loading.value = false
            }
        }
    }
}
