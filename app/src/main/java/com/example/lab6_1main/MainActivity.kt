package com.example.lab6_1main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab6_1main.ui.theme.Lab6_1mainTheme
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data object ZoneSelectionKey : NavKey

@Serializable
data class TimeDisplayKey(val zoneIds: List<String>) : NavKey

data class TimeZoneOption(
    val city: String,
    val zoneId: String
)

val AVAILABLE_ZONES = listOf(
    TimeZoneOption("Warsaw", "Europe/Warsaw"),
    TimeZoneOption("New York", "America/New_York"),
    TimeZoneOption("Tokyo", "Asia/Tokyo"),
    TimeZoneOption("Sydney", "Australia/Sydney"),
    TimeZoneOption("Sao Paulo", "America/Sao_Paulo"),
    TimeZoneOption("Cairo", "Africa/Cairo")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab6_1mainTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(ZoneSelectionKey)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = { key ->
            when (key) {
                is ZoneSelectionKey -> NavEntry(key) {
                    ZoneSelectionScreen(
                        onShowTimeClick = { selectedZones ->
                            backStack.add(TimeDisplayKey(selectedZones))
                        }
                    )
                }
                is TimeDisplayKey -> NavEntry(key) {
                    TimeScreen(zoneIds = key.zoneIds)
                }
                else -> error("Nieznany klucz nawigacji: $key")
            }
        }
    )
}

@Composable
fun ZoneSelectionScreen(
    onShowTimeClick: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedZoneIds = remember {
        mutableStateListOf("Europe/Warsaw", "America/New_York", "Asia/Tokyo")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Strefy czasowe",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "wybór stref do pokazania",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(AVAILABLE_ZONES) { zone ->
                val isChecked = selectedZoneIds.contains(zone.zoneId)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F4F6),
                    border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isChecked) selectedZoneIds.remove(zone.zoneId)
                            else selectedZoneIds.add(zone.zoneId)
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) selectedZoneIds.add(zone.zoneId)
                                else selectedZoneIds.remove(zone.zoneId)
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = zone.city,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                            Text(
                                text = zone.zoneId,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onShowTimeClick(selectedZoneIds.toList()) },
            enabled = selectedZoneIds.isNotEmpty(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = "Pokaż czas", fontSize = 16.sp)
        }
    }
}

@Composable
fun TimeScreen(zoneIds: List<String>, modifier: Modifier = Modifier) {
    var currentInstant by remember { mutableStateOf(Instant.now()) }
    var isVisible by remember { mutableStateOf(true) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        isVisible = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        isVisible = false
    }

    LaunchedEffect(isVisible) {
        while (isVisible) {
            currentInstant = Instant.now()
            Log.d("ZegarTick", "Odświeżono czas: $currentInstant")
            val nowMillis = System.currentTimeMillis()
            val delayToNextSecond = 1000L - (nowMillis % 1000L)
            delay(delayToNextSecond)
        }
    }

    val localZone = ZoneId.systemDefault()
    val localDateTime = ZonedDateTime.ofInstant(currentInstant, localZone)

    val timeFormatter = remember {
        DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault())
    }
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "czas lokalny",
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = localDateTime.format(timeFormatter),
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = localDateTime.format(dateFormatter),
            fontSize = 14.sp,
            color = Color.Gray
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(zoneIds) { id ->
                val targetZone = ZoneId.of(id)
                val targetDateTime = ZonedDateTime.ofInstant(currentInstant, targetZone)
                val cityName = id.substringAfter('/').replace('_', ' ')

                val diffSeconds = targetDateTime.offset.totalSeconds - localDateTime.offset.totalSeconds
                val diffHours = diffSeconds / 3600
                val diffText = when {
                    diffHours == 0 -> "ten sam czas"
                    diffHours > 0 -> "+$diffHours h"
                    else -> "$diffHours h"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F4F6),
                    border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = cityName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Text(
                                text = id,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = targetDateTime.format(timeFormatter),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = diffText,
                                fontSize = 12.sp,
                                color = Color(0xFF0F766E),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "odświeżane co sekundę",
            fontSize = 12.sp,
            color = Color(0xFF0F766E),
            modifier = Modifier
                .align(Alignment.Start)
                .padding(top = 8.dp)
        )
    }
}