package com.example.assignment6q1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assignment6q1.ui.theme.Assignment6Q1Theme
import kotlin.math.pow

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var pressureSensor: Sensor? = null

    private var currentPressure = mutableStateOf(1013.25f)
    private var currentAltitude = mutableStateOf(0f)
    private var isSimulationMode = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
        setContent {
            Assignment6Q1Theme {
                AltimeterScreen(
                    pressure = currentPressure.value,
                    altitude = currentAltitude.value,
                    isSimulationMode = isSimulationMode.value,
                    onToggleMode = { enabled ->
                        isSimulationMode.value = enabled
                    },
                    onSimulatePressure = { newPressure ->
                        currentPressure.value = newPressure
                        currentAltitude.value = calculateAltitude(newPressure)
                    }
                )
            }
        }
    }
    override fun onResume() {
        super.onResume()
        pressureSensor?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!isSimulationMode.value) {
            event?.let {
                if (it.sensor.type == Sensor.TYPE_PRESSURE) {
                    currentPressure.value = it.values[0]
                    currentAltitude.value = calculateAltitude(it.values[0])
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    private fun calculateAltitude(pressure: Float): Float {
        val P0 = 1013.25f
        return (44330 * (1 - (pressure / P0).pow(1f / 5.255f))).toFloat()
    }
}

@Composable
fun AltimeterScreen(
    pressure: Float,
    altitude: Float,
    isSimulationMode: Boolean,
    onToggleMode: (Boolean) -> Unit,
    onSimulatePressure: (Float) -> Unit
) {
    val backgroundColor = when {
        altitude < 500 -> Color(0xFF87CEEB)
        altitude < 1000 -> Color(0xFF6495ED)
        altitude < 2000 -> Color(0xFF4169E1)
        altitude < 3000 -> Color(0xFF0000CD)
        else -> Color(0xFF00008B)
    }

    var simulatedPressure by remember { mutableStateOf(1013.25f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            Text(
                text = "ALTIMETER",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Altitude",
                        fontSize = 20.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "%.2f m".format(altitude),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Pressure: %.2f hPa".format(pressure),
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Simulation Mode",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = isSimulationMode,
                            onCheckedChange = onToggleMode
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "%.2f hPa".format(simulatedPressure),
                        fontSize = 24.sp,
                        color = if (isSimulationMode) Color(0xFF1976D2) else Color.Gray
                    )

                    Slider(
                        value = simulatedPressure,
                        onValueChange = {
                            simulatedPressure = it
                            if (isSimulationMode) {
                                onSimulatePressure(it)
                            }
                        },
                        valueRange = 800f..1100f,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isSimulationMode
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("800 hPa", fontSize = 12.sp, color = Color.Gray)
                        Text("1100 hPa", fontSize = 12.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(onClick = {
                            simulatedPressure = 1013.25f
                            if (isSimulationMode) {
                                onSimulatePressure(1013.25f)
                            }
                        },
                            enabled = isSimulationMode
                        ) {
                            Text("Sea Level")
                        }
                        Button(onClick = {
                            simulatedPressure = 950f
                            if (isSimulationMode) {
                                onSimulatePressure(950f)
                            }
                        }) {
                            Text("500m")
                        }
                        Button(onClick = {
                            simulatedPressure = 850f
                            if (isSimulationMode) {
                                onSimulatePressure(850f)
                            }
                        },
                            enabled = isSimulationMode
                        ) {
                            Text("1500m")
                        }
                    }
                }
            }
        }
    }
}