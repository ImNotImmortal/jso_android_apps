package com.example.myweather

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val location: LocationInfo,
        val forecast: List<DailyWeather>
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<LocationInfo>>(emptyList())
    val searchResults: StateFlow<List<LocationInfo>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<LocationInfo>>(emptyList())
    val searchHistory: StateFlow<List<LocationInfo>> = _searchHistory.asStateFlow()

    private var currentLocation: LocationInfo

    init {
        val context = getApplication<Application>()
        _searchHistory.value = LocationPreferences.loadSearchHistory(context)

        // Load saved location or default to Bratislava
        val savedLocation = LocationPreferences.loadCurrentLocation(context)
        currentLocation = savedLocation ?: LocationInfo(
            name = "Bratislava",
            latitude = 48.1482,
            longitude = 17.1067,
            country = "Slovensko",
            admin1 = "Bratislavský kraj"
        )

        loadWeather(currentLocation)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.length >= 2) {
            searchCities(query)
        } else {
            _searchResults.value = emptyList()
        }
    }

    private fun searchCities(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                val response = OpenMeteoApiService.geocodingApi.searchCity(name = query)
                val cities = response.results?.map { dto ->
                    LocationInfo(
                        name = dto.name,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        country = dto.country,
                        admin1 = dto.admin1
                    )
                } ?: emptyList()
                _searchResults.value = cities
            } catch (_: Exception) {
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun selectLocation(location: LocationInfo) {
        currentLocation = location
        _searchQuery.value = ""
        _searchResults.value = emptyList()

        val context = getApplication<Application>()
        LocationPreferences.saveCurrentLocation(context, location)
        _searchHistory.value = LocationPreferences.loadSearchHistory(context)

        loadWeather(location)
    }

    fun loadWeather(location: LocationInfo = currentLocation) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val response = OpenMeteoApiService.weatherApi.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                val daily = response.daily
                val hourly = response.hourly
                val forecastList = mutableListOf<DailyWeather>()

                for (i in daily.time.indices) {
                    val dateStr = daily.time[i]
                    val dayHourly = mutableListOf<HourlyWeather>()

                    if (hourly != null) {
                        for (j in hourly.time.indices) {
                            val hTime = hourly.time[j]
                            if (hTime.startsWith(dateStr)) {
                                val timeOnly = if (hTime.length >= 16) hTime.substring(11, 16) else hTime
                                dayHourly.add(
                                    HourlyWeather(
                                        time = timeOnly,
                                        temperature = hourly.temperature_2m[j],
                                        precipitation = hourly.precipitation[j],
                                        weatherCode = hourly.weather_code[j],
                                        windSpeed = hourly.wind_speed_10m[j]
                                    )
                                )
                            }
                        }
                    }

                    forecastList.add(
                        DailyWeather(
                            date = dateStr,
                            weatherCode = daily.weather_code[i],
                            maxTemp = daily.temperature_2m_max[i],
                            minTemp = daily.temperature_2m_min[i],
                            precipitationSum = daily.precipitation_sum[i],
                            windSpeedMax = daily.wind_speed_10m_max[i],
                            windDirectionDominant = daily.wind_direction_10m_dominant[i],
                            hourly = dayHourly
                        )
                    )
                }
                _uiState.value = WeatherUiState.Success(
                    location = location,
                    forecast = forecastList
                )
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.localizedMessage ?: "Nepodarilo sa načítať údaje o počasí")
            }
        }
    }
}
