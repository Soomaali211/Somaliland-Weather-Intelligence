package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF159B70),
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFE2F7EF),
                    onPrimaryContainer = Color(0xFF002114),
                    background = Color(0xFFF7F9FC),
                    surface = Color.White,
                    onSurface = Color(0xFF1E293B)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: WeatherViewModel) {
    val selectedPlace by viewModel.selectedPlace.collectAsState()
    val forecast by viewModel.forecast.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val days by viewModel.days.collectAsState()
    val tab by viewModel.tab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val showSource by viewModel.showSource.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val filteredPlaces = remember(searchQuery) {
        if (searchQuery.isBlank()) SOMALILAND_PLACES
        else SOMALILAND_PLACES.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("SWI", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Somaliland Weather", fontSize = 11.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                
                val navItems = listOf(
                    Triple("overview", "Overview", Icons.Default.Dashboard),
                    Triple("weather", "Weather forecast", Icons.Default.WaterDrop),
                    Triple("climate", "Climate monitoring", Icons.Default.Layers),
                    Triple("analysis", "GIS analysis", Icons.Default.Map),
                    Triple("reports", "Weather bulletins", Icons.Default.Download)
                )

                navItems.forEach { (id, label, icon) ->
                    NavigationDrawerItem(
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label) },
                        selected = tab == id,
                        onClick = {
                            viewModel.setTab(id)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF159B70))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Weather services LIVE", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text("Somaliland / ${tab.replaceFirstChar { it.uppercase() }}", fontSize = 16.sp)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CONNECTED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        IconButton(onClick = { viewModel.loadForecast() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                        IconButton(onClick = { viewModel.setShowSource(!showSource) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Data Source")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header & Export Bulletin
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("NATIONAL WEATHER & CLIMATE PLATFORM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                when(tab) {
                                    "overview" -> "Weather Overview"
                                    "weather" -> "Weather Forecast"
                                    "climate" -> "Climate Monitoring"
                                    "analysis" -> "GIS & Spatial Analysis"
                                    else -> "Weather Bulletins"
                                },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Interactive weather intelligence for Somaliland", fontSize = 13.sp, color = Color.Gray)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Bulletin exported successfully for ${selectedPlace.name}")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                    }
                }

                // Error State
                if (error != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(error ?: "", color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }

                // Data Source Box
                if (showSource) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Data provenance", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Provider: Open-Meteo · Coordinates: ${selectedPlace.lat}°N, ${selectedPlace.lon}°E", fontSize = 13.sp)
                                Text("Forecast data are model estimates from global weather models.", fontSize = 12.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }

                // Metric Cards Grid (Today Summary)
                item {
                    val daily = forecast?.daily
                    val rainToday = daily?.precipitationSum?.getOrNull(0) ?: 0.0
                    val maxTemp = daily?.temperature2mMax?.getOrNull(0) ?: 0.0
                    val maxWind = daily?.windSpeed10mMax?.getOrNull(0) ?: 0.0
                    val rainProb = daily?.precipitationProbabilityMax?.getOrNull(0) ?: 0.0

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                title = "TODAY PRECIPITATION",
                                value = "%.1f".format(rainToday),
                                unit = "mm",
                                sub = "Daily forecast total",
                                icon = Icons.Default.WaterDrop,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "MAX TEMPERATURE",
                                value = "%.1f".format(maxTemp),
                                unit = "°C",
                                sub = "Forecast maximum",
                                icon = Icons.Default.Thermostat,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                title = "MAX WIND SPEED",
                                value = "%.0f".format(maxWind),
                                unit = "km/h",
                                sub = "Daily maximum",
                                icon = Icons.Default.Air,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "RAIN PROBABILITY",
                                value = "%.0f".format(rainProb),
                                unit = "%",
                                sub = "Maximum daily probability",
                                icon = Icons.Default.Grain,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // City Selector & Search Panel
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Select Location in Somaliland", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                label = { Text("Search town (e.g. Hargeisa, Berbera)") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Horizontal Chip list of filtered places
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredPlaces) { p ->
                                    FilterChip(
                                        selected = selectedPlace.name == p.name,
                                        onClick = {
                                            viewModel.selectPlace(p)
                                            viewModel.setSearchQuery("")
                                        },
                                        label = { Text(p.name) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Current Location Forecast & Details Card
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(selectedPlace.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Text("%.3f°N · %.3f°E".format(selectedPlace.lat, selectedPlace.lon), fontSize = 12.sp, color = Color.Gray)
                                }
                                if (loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    IconButton(onClick = { viewModel.loadForecast() }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            val hourly = forecast?.hourly
                            val currentTemp = hourly?.temperature2m?.getOrNull(0) ?: 0.0
                            val currentRain = hourly?.precipitation?.getOrNull(0) ?: 0.0
                            val currentWind = hourly?.windSpeed10m?.getOrNull(0) ?: 0.0
                            val currentHumidity = hourly?.relativeHumidity2m?.getOrNull(0) ?: 0.0
                            val currentCloud = hourly?.cloudCover?.getOrNull(0) ?: 0.0

                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("%.0f".format(currentTemp), fontSize = 48.sp, fontWeight = FontWeight.Bold)
                                Text("°C", fontSize = 20.sp, modifier = Modifier.padding(bottom = 8.dp))
                            }
                            Text("Current conditions (Open-Meteo model estimate)", fontSize = 12.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                DetailItem(icon = Icons.Default.WaterDrop, label = "Precip", value = "%.1f mm".format(currentRain))
                                DetailItem(icon = Icons.Default.Air, label = "Wind", value = "%.0f km/h".format(currentWind))
                                DetailItem(icon = Icons.Default.Cloud, label = "Cloud", value = "%.0f%%".format(currentCloud))
                                DetailItem(icon = Icons.Default.Opacity, label = "Humidity", value = "%.0f%%".format(currentHumidity))
                            }
                        }
                    }
                }

                // Rainfall Outlook Chart & Days Selector
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Rainfall Outlook", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Forecast precipitation accumulation", fontSize = 12.sp, color = Color.Gray)
                                }
                                
                                var expanded by remember { mutableStateOf(false) }
                                Box {
                                    OutlinedButton(onClick = { expanded = true }) {
                                        Text("$days days")
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        listOf(7, 10, 14, 16).forEach { d ->
                                            DropdownMenuItem(
                                                text = { Text("$d days") },
                                                onClick = {
                                                    viewModel.setDays(d)
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Custom Area/Bar Chart representation using Canvas
                            val daily = forecast?.daily
                            val rainList = daily?.precipitationSum ?: emptyList()
                            val timeList = daily?.time ?: emptyList()

                            if (rainList.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val maxRain = (rainList.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
                                    val primaryColor = MaterialTheme.colorScheme.primary

                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val width = size.width
                                        val height = size.height
                                        val stepX = width / (rainList.size.coerceAtLeast(1))

                                        val path = Path().apply {
                                            moveTo(0f, height)
                                            rainList.forEachIndexed { index, value ->
                                                val x = index * stepX + stepX / 2
                                                val y = height - (value.toFloat() / maxRain.toFloat()) * (height * 0.8f) - 10f
                                                if (index == 0) moveTo(x, y) else lineTo(x, y)
                                            }
                                        }

                                        val fillPath = Path().apply {
                                            addPath(path)
                                            lineTo(width, height)
                                            lineTo(0f, height)
                                            close()
                                        }

                                        drawPath(
                                            path = fillPath,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(primaryColor.copy(alpha = 0.4f), Color.Transparent)
                                            )
                                        )

                                        drawPath(
                                            path = path,
                                            color = primaryColor,
                                            style = Stroke(width = 4f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    timeList.take(7).forEach { t ->
                                        Text(
                                            text = t.takeLast(5),
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No chart data available", color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                // Daily Forecast List
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Daily Forecast", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Temperature and rainfall by day", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))

                            val daily = forecast?.daily
                            if (daily != null && daily.time.isNotEmpty()) {
                                daily.time.indices.take(7).forEach { i ->
                                    val dateStr = daily.time[i]
                                    val rain = daily.precipitationSum?.getOrNull(i) ?: 0.0
                                    val minT = daily.temperature2mMin?.getOrNull(i) ?: 0.0
                                    val maxT = daily.temperature2mMax?.getOrNull(i) ?: 0.0

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(dateStr, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("%.1f mm".format(rain), fontSize = 13.sp)
                                        }
                                        Text("%.0f° / %.0f°".format(minT, maxT), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    if (i < 6) Divider(color = Color.LightGray.copy(alpha = 0.5f))
                                }
                            } else {
                                Text("Loading daily forecast...", color = Color.Gray)
                            }
                        }
                    }
                }

                // Footer
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("SWI · Somaliland Weather Intelligence", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Open-source platform · Forecast data attribution: Open-Meteo", fontSize = 11.sp, color = Color.LightGray)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(2.dp))
                Text(unit, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 3.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(sub, fontSize = 10.sp, color = Color.Gray)
        }
    }
}

@Composable
fun DetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
