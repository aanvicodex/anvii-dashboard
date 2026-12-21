package com.anvii.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import com.chaquo.python.Python.Companion.isStarted
import com.chaquo.python.Python.Companion.start
import com.chaquo.python.PyObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!isStarted) {
            start()
        }

        setContent {
            AnviiDashboardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnviiDashboardScreen()
                }
            }
        }
    }
}

/** ==================== THEME COLORS ==================== */
private val AnviiPurple = Color(0xFF6200EE)
private val AnviiDarkPurple = Color(0xFF3700B3)
private val AnviiPink = Color(0xFFEC407A)
private val AnviiCyan = Color(0xFF00BCD4)
private val AnviiGreen = Color(0xFF4CAF50)
private val AnviiRed = Color(0xFFF44336)
private val AnviiYellow = Color(0xFFFFEB3B)

/** ==================== DASHBOARD SCREEN ==================== */
@Composable
fun AnviiDashboardScreen() {
    var botsCount by remember { mutableStateOf("8") }
    var guildId by remember { mutableStateOf("") }
    var server by remember { mutableStateOf("IND") }
    var isRunning by remember { mutableStateOf(false) }
    var onlineBots by remember { mutableStateOf(0) }
    var offlineBots by remember { mutableStateOf(0) }
    var matchesComplete by remember { mutableStateOf(0) }
    var logs by remember { mutableStateOf(listOf<String>()) }
    var showStats by remember { mutableStateOf(false) }

    val serverOptions = listOf("IND", "BD", "PK", "US", "EU", "SG")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- HEADER ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(AnviiPurple, AnviiDarkPurple, AnviiPink),
                        start = Alignment.CenterStart,
                        end = Alignment.CenterEnd
                    )
                )
                .border(2.dp, AnviiPurple, roundedCornerShape = CornerSize(16.dp))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ANVII",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp
                    )
                )
                Text(
                    text = "Glory Bot Dashboard",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFE0E0E0),
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- CONFIG CARD ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = 4.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "⚙️ Configuration",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = AnviiPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Bots count
                TextField(
                    value = botsCount,
                    onValueChange = { botsCount = it },
                    label = { Text("Number of Bots (Recommended: 8)") },
                    leadingIcon = { Icon(Icons.Default.People, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Guild ID
                TextField(
                    value = guildId,
                    onValueChange = { guildId = it },
                    label = { Text("Guild ID (leave blank to skip)") },
                    leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Server
                OutlinedTextField(
                    value = server,
                    onValueChange = { server = it },
                    label = { Text("Server / Region") },
                    leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- ACTION BUTTONS ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    val bots = botsCount.toIntOrNull() ?: 8
                    BackgroundEngineServiceHelper.startService(
                        context = LocalContext.current,
                        bots = bots,
                        guild = guildId,
                        server = server
                    )
                    isRunning = true
                    showStats = true
                    addLog("Started background engine with $bots bots")
                },
                enabled = !isRunning,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AnviiGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isRunning) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("🚀 START BACKGROUND", style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ))
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    BackgroundEngineServiceHelper.stopService(LocalContext.current)
                    isRunning = false
                    addLog("Stopped background engine")
                },
                enabled = isRunning,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AnviiRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("⏹ STOP", style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- STATS ----------
        if (showStats) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "📊 Live Stats",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = AnviiCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBox("Online Bots", onlineBots.toString(), AnviiGreen)
                    StatBox("Offline Bots", offlineBots.toString(), AnviiRed)
                    StatBox("Matches Complete", matchesComplete.toString(), AnviiYellow)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---------- LOGS ----------
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "📜 Engine Logs",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = AnviiPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF333333)
                            ),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }

    private fun addLog(message: String) {
        // Note: This is a simple log - in production you'd observe the service state
        logs = logs + message
    }
}

/** ==================== STAT BOX ==================== */
@Composable
fun StatBox(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(8.dp)
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .border(1.dp, color, RoundedCornerShape(8.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = color.copy(alpha = 0.7f)
            )
        )
    }
}

/** ==================== THEME ==================== */
@Composable
fun AnviiDashboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> darkColorScheme(
            primary = AnviiPurple,
            secondary = AnviiCyan,
            tertiary = AnviiPink
        )
        else -> lightColorScheme(
            primary = AnviiPurple,
            secondary = AnviiCyan,
            tertiary = AnviiPink
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private val Typography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 12.sp)
)
