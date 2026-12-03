package com.example.lab6

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import com.example.lab6.ui.theme.Lab6Theme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity2 : ComponentActivity() {

    companion object {
        private const val TAG = "CyklZycia_Time"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")

        val receivedZones = intent.getStringArrayListExtra(MainActivity.EXTRA_SELECTED_ZONES)
            ?: arrayListOf("Europe/Warsaw")

        enableEdgeToEdge()
        setContent {
            Lab6Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimeScreen(
                        zoneIds = receivedZones,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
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