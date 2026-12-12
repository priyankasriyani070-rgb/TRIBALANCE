package com.tribalance.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TribalanceTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun TribalanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF4FC3F7),
            background = Color(0xFF0D1117),
            surface = Color(0xFF161B22),
            onBackground = Color(0xFFE6EDF3),
            onSurface = Color(0xFFE6EDF3)
        ),
        content = content
    )
}

private val networks = listOf("Dialog", "Mobitel", "Hutch")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimCard(
    title: String,
    selected: String,
    onSelect: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                networks.forEach { name ->
                    FilterChip(
                        selected = name == selected,
                        onClick = { onSelect(name) },
                        label = { Text(name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Balance", fontSize = 13.sp)
            Text("--", fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Not connected yet", fontSize = 12.sp)
        }
    }
}

@Composable
fun DashboardScreen() {
    var sim1 by remember { mutableStateOf("Dialog") }
    var sim2 by remember { mutableStateOf("Mobitel") }
    var message by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("TRIBALANCE", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Dual SIM balance dashboard", fontSize = 14.sp)

            SimCard("SIM 1", sim1) { sim1 = it }
            SimCard("SIM 2", sim2) { sim2 = it }

            Button(
                onClick = {
                    message = "Live balance check is not implemented yet."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh")
            }

            if (message.isNotEmpty()) {
                Text(message, fontSize = 13.sp)
            }
        }
    }
}
