package com.example.contracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121212) // dark mode for the con floor
                ) {
                    // start with navigation to handle the splash screen first
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    // track if the splash screen should stay up
    var showSplash by remember { mutableStateOf(true) }

    // wait 2 seconds then switch screens
    LaunchedEffect(Unit) {
        delay(2000)
        showSplash = false
    }

    if (showSplash) {
        // full-screen splash display
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.launch_logo),
                contentDescription = "Launch Screen Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    } else {
        // main app grid takes over
        TrackerScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen() {
    val context = LocalContext.current
    val file = File(context.filesDir, "sales_data.txt")
    val scrollState = rememberScrollState()

    // states for all our items
    var sticker by remember { mutableStateOf(0) }
    var a4 by remember { mutableStateOf(0) }
    var a3 by remember { mutableStateOf(0) }
    var bundle by remember { mutableStateOf(0) }
    var btn by remember { mutableStateOf(0) }
    var pin by remember { mutableStateOf(0) }
    var logs by remember { mutableStateOf("Ready") }
    var showInfoModal by remember { mutableStateOf(false) }

    val totalMoney = (sticker * 5) + (a4 * 20) + (a3 * 25) + (bundle * 20) + (btn * 20) + (pin * 25)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // header with the info button
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ConTracker", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
            IconButton(onClick = { showInfoModal = true }) {
                Text("ℹ️", fontSize = 24.sp)
            }
        }

        // top dashboard card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E36))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Total Revenue", color = Color.Gray, fontSize = 14.sp)
                Text("$totalMoney AED", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text("Status: $logs", color = Color.LightGray, fontSize = 12.sp)
            }
        }

        // helper to build rows without repeating code
        @Composable
        fun ItemRow(name: String, price: Int, count: Int, onAdd: () -> Unit, onSub: () -> Unit) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("$name\n(${price} AED)", modifier = Modifier.weight(1f), color = Color.White, fontSize = 14.sp)
                Button(onClick = onSub, modifier = Modifier.size(45.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) { Text("-") }
                Text("$count", modifier = Modifier.padding(horizontal = 16.dp), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = onAdd, modifier = Modifier.size(45.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) { Text("+") }
            }
        }

        // render the 6 buttons
        ItemRow("Sticker", 5, sticker, { sticker++ }, { if (sticker > 0) sticker-- })
        ItemRow("A4 Poster", 20, a4, { a4++ }, { if (a4 > 0) a4-- })
        ItemRow("A3 Poster", 25, a3, { a3++ }, { if (a3 > 0) a3-- })
        ItemRow("Bundle", 20, bundle, { bundle++ }, { if (bundle > 0) bundle-- })
        ItemRow("Button", 20, btn, { btn++ }, { if (btn > 0) btn-- })
        ItemRow("Acrylic Pin", 25, pin, { pin++ }, { if (pin > 0) pin-- })

        Spacer(modifier = Modifier.height(24.dp))

        // save and load buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    file.writeText("$sticker,$a4,$a3,$bundle,$btn,$pin")
                    logs = "Saved!"
                },
                modifier = Modifier.weight(1f)
            ) { Text("💾 Save") }

            Button(
                onClick = {
                    if (file.exists()) {
                        val data = file.readText().split(",")
                        if (data.size == 6) {
                            sticker = data[0].toInt(); a4 = data[1].toInt(); a3 = data[2].toInt()
                            bundle = data[3].toInt(); btn = data[4].toInt(); pin = data[5].toInt()
                            logs = "Loaded!"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("📂 Load") }
        }

        // clear button
        Button(
            onClick = { sticker=0; a4=0; a3=0; bundle=0; btn=0; pin=0; logs = "Cleared" },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373))
        ) {
            Text("Clear Session")
        }
    }

    // the help popup
    if (showInfoModal) {
        ModalBottomSheet(onDismissRequest = { showInfoModal = false }) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp)) {
                Text("How to use ConTracker", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Text("• Tap - or + to account sales\n• Revenue updates as you account\n• 'Save' to return progress later\n• 'Load' restores the last saved session\n• 'Clear Session' resets everything to 0")
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { showInfoModal = false }, modifier = Modifier.fillMaxWidth()) { Text("Close") }
            }
        }
    }
}