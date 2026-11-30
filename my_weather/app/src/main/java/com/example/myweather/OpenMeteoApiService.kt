package com.example.myweather

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class GeocodingResponse(
    val results: List<CityDto>?
)

data class CityDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?
)

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val daily: DailyForecastDto,
    val hourly: HourlyForecastDto?
)

data class DailyForecastDto(
    val time: List<String>,
    val weather_code: List<Int>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val precipitation_sum: List<Double>,
    val wind_speed_10m_max: List<Double>,
    val wind_direction_10m_dominant: List<Double>
)

data class HourlyForecastDto(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val precipitation: List<Double>,
    val weather_code: List<Int>,
    val wind_speed_10m: List<Double>
)

interface OpenMeteoApiService {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "sk",
        @Query("format") format: String = "json"
    ): GeocodingResponse

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max,wind_direction_10m_dominant",
        @Query("hourly") hourly: String = "temperature_2m,precipitation,weather_code,wind_speed_10m",
        @Query("forecast_days") forecastDays: Int = 10,
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    companion object {
        private const val GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/"
        private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"

        val geocodingApi: OpenMeteoApiService by lazy {
            Retrofit.Builder()
                .baseUrl(GEOCODING_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenMeteoApiService::class.java)
        }

        val weatherApi: OpenMeteoApiService by lazy {
            Retrofit.Builder()
                .baseUrl(WEATHER_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenMeteoApiService::class.java)
        }
    }
}
