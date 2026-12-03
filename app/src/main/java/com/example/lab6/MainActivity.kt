package com.example.lab6

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab6.ui.theme.Lab6Theme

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

    companion object {
        const val EXTRA_SELECTED_ZONES = "com.example.lab6.EXTRA_SELECTED_ZONES"
        private const val TAG = "CyklZycia_Main"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContent {
            Lab6Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ZoneSelectionScreen(modifier = Modifier.padding(innerPadding))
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
fun ZoneSelectionScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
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
                            if (isChecked) {
                                selectedZoneIds.remove(zone.zoneId)
                            } else {
                                selectedZoneIds.add(zone.zoneId)
                            }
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
            onClick = {
                val intent = Intent(context, MainActivity2::class.java).apply {
                    putStringArrayListExtra(
                        MainActivity.EXTRA_SELECTED_ZONES,
                        ArrayList(selectedZoneIds)
                    )
                }
                context.startActivity(intent)
            },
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