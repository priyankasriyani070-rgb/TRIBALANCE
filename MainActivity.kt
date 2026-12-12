package com.tribalance.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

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

private val ussdCodes = mapOf(
    "Dialog" to "#678#",
    "Mobitel" to "#170#",
    "Hutch" to "*344#"
)
private val networks = listOf("Dialog", "Mobitel", "Hutch")

private val requiredPermissions = arrayOf(
    Manifest.permission.CALL_PHONE,
    Manifest.permission.READ_PHONE_STATE
)

private fun hasPermissions(context: Context): Boolean =
    requiredPermissions.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

/** Sends the USSD code on the given SIM slot (0 = SIM 1, 1 = SIM 2). */
private fun requestBalance(
    context: Context,
    slot: Int,
    network: String,
    onResult: (String) -> Unit
) {
    val code = ussdCodes[network]
    if (code == null) {
        onResult("Unknown network")
        return
    }
    try {
        val sm = context.getSystemService(SubscriptionManager::class.java)
        @Suppress("MissingPermission")
        val info = sm.getActiveSubscriptionInfoForSimSlotIndex(slot)
        if (info == null) {
            onResult("No active SIM in slot ${slot + 1}")
            return
        }
        val tm = context.getSystemService(TelephonyManager::class.java)
            .createForSubscriptionId(info.subscriptionId)

        @Suppress("MissingPermission")
        tm.sendUssdRequest(
            code,
            object : TelephonyManager.UssdResponseCallback() {
                override fun onReceiveUssdResponse(
                    telephonyManager: TelephonyManager,
                    request: String,
                    response: CharSequence
                ) {
                    onResult(response.toString())
                }

                override fun onReceiveUssdResponseFailed(
                    telephonyManager: TelephonyManager,
                    request: String,
                    failureCode: Int
                ) {
                    onResult("USSD request failed (code $failureCode)")
                }
            },
            Handler(Looper.getMainLooper())
        )
    } catch (e: Exception) {
        onResult("Error: ${e.message}")
    }
}

@Composable
fun SimCard(
    title: String,
    selected: String,
    onSelect: (String) -> Unit,
    result: String,
    loading: Boolean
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when {
                    loading -> "Checking..."
                    result.isEmpty() -> "Not checked yet"
                    else -> result
                },
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun DashboardScreen() {
    val context = LocalContext.current

    var sim1 by remember { mutableStateOf("Dialog") }
    var sim2 by remember { mutableStateOf("Mobitel") }
    var result1 by remember { mutableStateOf("") }
    var result2 by remember { mutableStateOf("") }
    var loading1 by remember { mutableStateOf(false) }
    var loading2 by remember { mutableStateOf(false) }

    fun refresh() {
        loading1 = true
        requestBalance(context, 0, sim1) { r1 ->
            result1 = r1
            loading1 = false
            loading2 = true
            requestBalance(context, 1, sim2) { r2 ->
                result2 = r2
                loading2 = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            refresh()
        } else {
            result1 = "Permission denied. Allow Phone permission in app settings."
            result2 = ""
        }
    }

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

            SimCard("SIM 1", sim1, { sim1 = it }, result1, loading1)
            SimCard("SIM 2", sim2, { sim2 = it }, result2, loading2)

            Button(
                onClick = {
                    if (hasPermissions(context)) {
                        refresh()
                    } else {
                        permissionLauncher.launch(requiredPermissions)
                    }
                },
                enabled = !loading1 && !loading2,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh")
            }
        }
    }
}
