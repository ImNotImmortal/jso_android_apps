package com.example.myweather

data class LocationInfo(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?
)

data class HourlyWeather(
    val time: String, // e.g. "14:00"
    val temperature: Double,
    val precipitation: Double,
    val weatherCode: Int,
    val windSpeed: Double
)

data class DailyWeather(
    val date: String, // e.g. "2025-05-18"
    val weatherCode: Int,
    val maxTemp: Double,
    val minTemp: Double,
    val precipitationSum: Double,
    val windSpeedMax: Double,
    val windDirectionDominant: Double,
    val hourly: List<HourlyWeather> = emptyList()
)

fun getWeatherDescription(code: Int): Pair<String, String> {
    return when (code) {
        0 -> "Slnečno" to "☀️"
        1, 2 -> "Polooblačno" to "⛅"
        3 -> "Zamračené" to "☁️"
        45, 48 -> "Hmla" to "🌫️"
        51, 53, 55, 56, 57 -> "Mrholenie" to "🌦️"
        61, 63, 65, 66, 67 -> "Dážď" to "🌧️"
        71, 73, 75, 77 -> "Sneh" to "❄️"
        80, 81, 82 -> "Prehánky" to "🌧️"
        85, 86 -> "Snehové prehánky" to "🌨️"
        95, 96, 99 -> "Búrka" to "⚡"
        else -> "Neznáme" to "🌤️"
    }
}

fun getWindDirectionArrow(degrees: Double): String {
    val index = (((degrees + 22.5) % 360) / 45).toInt()
    return when (index) {
        0 -> "↓"  // Sever -> fúka na juh
        1 -> "↙"  // Severovýchod
        2 -> "←"  // Východ
        3 -> "↖"  // Juhovýchod
        4 -> "↑"  // Juh
        5 -> "↗"  // Juhozápad
        6 -> "→"  // Západ
        7 -> "↘"  // Severozápad
        else -> "↓"
    }
}
