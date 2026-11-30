package com.example.myweather

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun getWeatherBackgroundGradient(code: Int): List<Color> {
    return when (code) {
        0 -> listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)) // Slnečno
        1, 2, 3 -> listOf(Color(0xFF475569), Color(0xFF334155), Color(0xFF1E293B)) // Zamračené / Oblačno (oblaky)
        45, 48 -> listOf(Color(0xFF64748B), Color(0xFF475569), Color(0xFF334155)) // Hmla
        in 51..67, in 80..82 -> listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF0A0F1D)) // Dážď
        in 71..77, in 85..86 -> listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF111827)) // Sneh
        in 95..99 -> listOf(Color(0xFF311042), Color(0xFF1E1B4B), Color(0xFF0F172A)) // Búrka
        else -> listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()

    var showSearchDialog by remember { mutableStateOf(false) }

    // Get current weather code for dynamic background gradient
    val currentweatherCode = when (val state = uiState) {
        is WeatherUiState.Success -> state.forecast.firstOrNull()?.weatherCode ?: 0
        else -> 0
    }
    val bgColors = getWeatherBackgroundGradient(currentweatherCode)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(text = "Počasie (Open-Meteo)", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White))
                            if (uiState is WeatherUiState.Success) {
                                val loc = (uiState as WeatherUiState.Success).location
                                Text(
                                    text = "${loc.name}${loc.admin1?.let { ", $it" } ?: ""} (${loc.country ?: ""})",
                                    style = TextStyle(fontSize = 12.sp, color = Color(0xFF94A3B8))
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSearchDialog = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Vyhľadať mesto", tint = Color.White)
                        }
                        if (uiState is WeatherUiState.Success) {
                            IconButton(onClick = { viewModel.loadWeather() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Obnoviť", tint = Color.White)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (val state = uiState) {
                    is WeatherUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = Color.White
                        )
                    }
                    is WeatherUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "Chyba: ${state.message}", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadWeather() }) {
                                Text("Skúsiť znova")
                            }
                        }
                    }
                    is WeatherUiState.Success -> {
                        WeatherContent(
                            location = state.location,
                            forecast = state.forecast
                        )
                    }
                }

                if (showSearchDialog) {
                    CitySearchDialog(
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        isSearching = isSearching,
                        searchHistory = searchHistory,
                        onQueryChanged = { viewModel.updateSearchQuery(it) },
                        onCitySelected = { city ->
                            viewModel.selectLocation(city)
                            showSearchDialog = false
                        },
                        onDismiss = { showSearchDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherContent(
    location: LocationInfo,
    forecast: List<DailyWeather>
) {
    val todayWeather = forecast.firstOrNull()
    val tomorrowWeather = forecast.getOrNull(1)
    val upcomingForecast = forecast.drop(1)
    var expandedDate by remember(forecast) { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (todayWeather != null) {
            item {
                TodayWeatherCard(
                    location = location,
                    weather = todayWeather,
                    tomorrowHourly = tomorrowWeather?.hourly
                )
            }
        }

        if (upcomingForecast.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "Predpoveď na ďalšie dni",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "(kliknutím zobrazíte hodinové počasie)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            items(upcomingForecast) { dayWeather ->
                DailyWeatherItem(
                    dayWeather = dayWeather,
                    isExpanded = expandedDate == dayWeather.date,
                    onToggleExpand = {
                        expandedDate = if (expandedDate == dayWeather.date) null else dayWeather.date
                    }
                )
            }
        }
    }
}

@Composable
fun TodayWeatherCard(
    location: LocationInfo,
    weather: DailyWeather,
    tomorrowHourly: List<HourlyWeather>?
) {
    val (conditionText, icon) = getWeatherDescription(weather.weatherCode)
    val windDirArrow = getWindDirectionArrow(weather.windDirectionDominant)

    val now = LocalDateTime.now()
    val currentHourFormatted = String.format(Locale.getDefault(), "%02d:00", now.hour)

    // Current temperature for today from hourly data
    val currentHourlyItem = weather.hourly.find { it.time == currentHourFormatted } ?: weather.hourly.firstOrNull()
    val currentTemp = currentHourlyItem?.temperature ?: weather.maxTemp

    // Filter past hours for today's hourly forecast and ensure at least 16 hours
    val todayHourlyFiltered = weather.hourly.filter { it.time >= currentHourFormatted }.ifEmpty { weather.hourly }
    val hourlyToShow = if (todayHourlyFiltered.size < 16 && !tomorrowHourly.isNullOrEmpty()) {
        val needed = 16 - todayHourlyFiltered.size
        todayHourlyFiltered + tomorrowHourly.take(needed)
    } else {
        todayHourlyFiltered
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = location.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = icon,
                fontSize = 56.sp
            )
            Text(
                text = conditionText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${currentTemp.toInt()}°C",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Max: ${weather.maxTemp}°C",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WeatherDetailItem(label = "Zrážky", value = "${weather.precipitationSum} mm", textColor = Color.White)
                WeatherDetailItem(label = "Sila vetra", value = "${weather.windSpeedMax} km/h", textColor = Color.White)
                WeatherDetailItem(label = "Smer vetra", value = windDirArrow, textColor = Color.White)
            }

            if (hourlyToShow.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hodinová predpoveď",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                HourlyForecastRow(hourlyList = hourlyToShow)
            }
        }
    }
}

@Composable
fun DailyWeatherItem(
    dayWeather: DailyWeather,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val (conditionText, icon) = getWeatherDescription(dayWeather.weatherCode)
    val windDirArrow = getWindDirectionArrow(dayWeather.windDirectionDominant)
    val formattedDate = formatLocalDate(dayWeather.date)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = icon, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = conditionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${dayWeather.maxTemp}° / ${dayWeather.minTemp}°",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "🌧️ ${dayWeather.precipitationSum} mm | 💨 ${dayWeather.windSpeedMax} km/h ($windDirArrow)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8)
                    )
                }
            }

            if (isExpanded && dayWeather.hourly.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hodinová predpoveď",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                HourlyForecastRow(hourlyList = dayWeather.hourly)
            }
        }
    }
}

@Composable
fun HourlyForecastRow(hourlyList: List<HourlyWeather>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(hourlyList) { hourly ->
            val (_, hIcon) = getWeatherDescription(hourly.weatherCode)
            Surface(
                shape = MaterialTheme.shapes.small,
                color = Color(0xFF0F172A).copy(alpha = 0.6f),
                modifier = Modifier.width(72.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = hourly.time,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = hIcon, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${hourly.temperature.toInt()}°",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "💧${hourly.precipitation}mm",
                        style = TextStyle(fontSize = 10.sp),
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherDetailItem(label: String, value: String, textColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = textColor.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        val isArrow = value in listOf("↓", "↙", "←", "↖", "↑", "↗", "→", "↘")
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
            fontSize = if (isArrow) 24.sp else 16.sp
        )
    }
}

@Composable
fun CitySearchDialog(
    searchQuery: String,
    searchResults: List<LocationInfo>,
    isSearching: Boolean,
    searchHistory: List<LocationInfo>,
    onQueryChanged: (String) -> Unit,
    onCitySelected: (LocationInfo) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vyhľadať miesto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChanged,
                    label = { Text("Zadajte názov mesta") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isSearching) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                } else if (searchResults.isNotEmpty()) {
                    Text(
                        text = "Výsledky vyhľadáwania:",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(searchResults) { city ->
                            ListItem(
                                headlineContent = { Text(city.name) },
                                supportingContent = { Text("${city.admin1 ?: ""}, ${city.country ?: ""}") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCitySelected(city) }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "História vyhľadáwania (posledných 20 miest):",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    if (searchHistory.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Zatiaľ žiadna história",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(searchHistory) { city ->
                                ListItem(
                                    headlineContent = { Text(city.name) },
                                    supportingContent = { Text("${city.admin1 ?: ""}, ${city.country ?: ""}") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onCitySelected(city) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Zavrieť")
            }
        }
    )
}

fun formatLocalDate(dateStr: String): String {
    return try {
        val date = LocalDate.parse(dateStr)
        val today = LocalDate.now()
        val localeSk = Locale.forLanguageTag("sk")
        val formatter = DateTimeFormatter.ofPattern("EEEE, d.M.", localeSk)
        val formatted = date.format(formatter).replaceFirstChar { it.uppercase(localeSk) }

        if (date == today.plusDays(1)) {
            "$formatted (zajtra)"
        } else {
            formatted
        }
    } catch (_: Exception) {
        dateStr
    }
}
