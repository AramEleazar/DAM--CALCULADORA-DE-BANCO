package com.example.hellojetpackcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.pow

// Color verde exacto del diseño solicitado
val AppGreen = Color(0xFF38D382)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanCalculatorApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanCalculatorApp() {
    var currentScreen by remember { mutableIntStateOf(0) } // 0: Input, 1: Result

    // Estados para los datos
    var monto by remember { mutableDoubleStateOf(5000.0) }
    var plazoStr by remember { mutableStateOf("5") }
    var isYears by remember { mutableStateOf(true) }
    var tasaStr by remember { mutableStateOf("4.5") }

    // Resultados calculados
    var cuotaMensual by remember { mutableDoubleStateOf(0.0) }
    var interesesTotales by remember { mutableDoubleStateOf(0.0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (currentScreen == 0) "Calculate Loan" else "Calculation result",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    // Botón de atrás solo visible en la pantalla de resultados
                    if (currentScreen == 1) {
                        IconButton(onClick = { currentScreen = 0 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (currentScreen == 0) {
                // --- PANTALLA DE ENTRADA ---
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Loan amount", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = "$${monto.toInt()}",
                        onValueChange = { },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Slider interactivo
                    Column {
                        Slider(
                            value = monto.toFloat(),
                            onValueChange = { monto = it.toDouble() },
                            valueRange = 500f..10000f,
                            colors = SliderDefaults.colors(
                                thumbColor = AppGreen,
                                activeTrackColor = AppGreen
                            )
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Min", fontSize = 12.sp, color = Color.Gray)
                            Text("$${monto.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Max", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    Text("Loan term", fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = plazoStr,
                            onValueChange = { if (it.all { c -> c.isDigit() }) plazoStr = it },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        
                        // Selector Años/Meses (Pill Toggle)
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                                .padding(4.dp)
                        ) {
                            val btnModifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            Box(
                                modifier = Modifier
                                    .background(if (isYears) AppGreen else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable { isYears = true }
                                    .then(btnModifier)
                            ) {
                                Text("Years", color = if (isYears) Color.White else Color.Gray, fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .background(if (!isYears) AppGreen else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable { isYears = false }
                                    .then(btnModifier)
                            ) {
                                Text("Months", color = if (!isYears) Color.White else Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }

                    Text("Interest rate per year", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = tasaStr,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) tasaStr = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            val p = plazoStr.toIntOrNull() ?: 0
                            val tAnual = tasaStr.toDoubleOrNull() ?: 0.0
                            val meses = if (isYears) p * 12 else p
                            val tMensual = tAnual / 12 / 100

                            if (meses > 0) {
                                if (tAnual == 0.0) {
                                    cuotaMensual = monto / meses
                                } else {
                                    val num = tMensual * (1 + tMensual).pow(meses.toDouble())
                                    val den = (1 + tMensual).pow(meses.toDouble()) - 1
                                    cuotaMensual = monto * (num / den)
                                }
                                interesesTotales = (cuotaMensual * meses) - monto
                                currentScreen = 1
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Calculate", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // --- PANTALLA DE RESULTADOS ---
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ResultItem(label = "Monthly Rate", value = "$${String.format(Locale.US, "%.2f", cuotaMensual)}")
                    Spacer(modifier = Modifier.height(32.dp))
                    ResultItem(label = "Principal amount", value = "$${monto.toInt()}")
                    Spacer(modifier = Modifier.height(32.dp))
                    ResultItem(label = "Total Interest", value = "$${String.format(Locale.US, "%.2f", interesesTotales)}")

                    Spacer(modifier = Modifier.weight(1f))

                    OutlinedButton(
                        onClick = { currentScreen = 0 },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        border = BorderStroke(1.dp, AppGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Compare loan rates", color = AppGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ResultItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Color.Gray, fontSize = 16.sp)
        Text(
            text = value,
            color = AppGreen,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
