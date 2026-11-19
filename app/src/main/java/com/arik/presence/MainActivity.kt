package com.arik.presence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Lime = Color(0xFFB7F34A)
private val LimeDeep = Color(0xFF79B91F)
private val Ink = Color(0xFF172116)
private val Muted = Color(0xFF788273)
private val Glass = Color(0xDFFFFFFF)
private val GlassLine = Color(0xBFFFFFFF)
private val Canvas = Color(0xFFF4F8EF)

class MainActivity : ComponentActivity() {
    private lateinit var rpc: DiscordIpcTransport

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("arikpresence", MODE_PRIVATE)
        setContent {
            var appId by remember { mutableStateOf(prefs.getString("appId", "") ?: "") }
            var activity by remember { mutableStateOf(prefs.getString("activity", "Grand Theft Auto VI") ?: "") }
            var details by remember { mutableStateOf(prefs.getString("details", "Exploring the world") ?: "") }
            var state by remember { mutableStateOf(prefs.getString("state", "In a session") ?: "") }
            var largeImage by remember { mutableStateOf(prefs.getString("largeImage", "") ?: "") }
            var largeText by remember { mutableStateOf(prefs.getString("largeText", "") ?: "") }
            var smallImage by remember { mutableStateOf(prefs.getString("smallImage", "") ?: "") }
            var smallText by remember { mutableStateOf(prefs.getString("smallText", "") ?: "") }
            var buttonLabel by remember { mutableStateOf(prefs.getString("buttonLabel", "") ?: "") }
            var buttonUrl by remember { mutableStateOf(prefs.getString("buttonUrl", "") ?: "") }
            var connected by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf("Ready to connect") }
            var presets by remember { mutableStateOf(loadPresets(prefs.getString("presets", "[]") ?: "[]")) }

            MaterialTheme(colorScheme = lightColorScheme(
                primary = LimeDeep, onPrimary = Ink, background = Canvas, surface = Color.White,
                onBackground = Ink, onSurface = Ink, secondary = LimeDeep
            )) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(listOf(Color(0xFFF8FBEF), Color(0xFFEAF7D8), Color(0xFFF7FAF4)))
                    )
                ) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text("ArikPresence", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Ink)
                                Text("MAKE YOUR DISCORD PROFILE YOURS", style = MaterialTheme.typography.labelSmall, color = Muted, fontWeight = FontWeight.Bold)
                            }
                            Image(painter = painterResource(R.drawable.arikpresence_logo), contentDescription = "ArikPresence logo", modifier = Modifier.size(58.dp).clip(RoundedCornerShape(17.dp)))
                        }

                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.weight(1f)) {
                                    Text("CONNECTION", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(5.dp))
                                    Text(if (connected) "You’re showing on Discord" else "Ready to go live?", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(message, color = if (connected) LimeDeep else Muted, style = MaterialTheme.typography.bodySmall)
                                }
                                Box(Modifier.size(12.dp).clip(CircleShape).background(if (connected) LimeDeep else Color(0xFFD7DED1)))
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        prefs.edit().putString("appId", appId).putString("activity", activity).putString("details", details).putString("state", state)
                                            .putString("largeImage", largeImage).putString("largeText", largeText).putString("smallImage", smallImage)
                                            .putString("smallText", smallText).putString("buttonLabel", buttonLabel).putString("buttonUrl", buttonUrl).apply()
                                        message = "Connecting…"
                                        lifecycleScope.launch {
                                            val result = withContext(Dispatchers.IO) {
                                                DiscordIpcTransport.connectOrNull(this@MainActivity, appId.trim())
                                            }
                                            if (result == null) {
                                                connected = false
                                                message = "Couldn't connect — open Discord and try again"
                                            } else {
                                                rpc = result
                                                val sent = withContext(Dispatchers.IO) {
                                                    rpc.setActivity(appId, activity, details, state, largeImage, largeText, smallImage, smallText, buttonLabel, buttonUrl)
                                                }
                                                connected = sent
                                                message = if (sent) "Presence sent successfully" else "Couldn't send presence"
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
                                    shape = RoundedCornerShape(17.dp)
                                ) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Start presence", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = {
                                        lifecycleScope.launch(Dispatchers.IO) { if (::rpc.isInitialized) rpc.close() }
                                        connected = false
                                        message = "Stopped"
                                    },
                                    modifier = Modifier.height(50.dp),
                                    shape = RoundedCornerShape(17.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCE6D3))
                                ) { Icon(Icons.Default.Stop, null, tint = Ink); Text("Stop", color = Ink) }
                            }
                        }

                        GlassCard {
                            SectionTitle("PROFILE PREVIEW", "A quick look at the activity you’re building")
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                                Box(Modifier.size(76.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(Lime, Color(0xFFE6F8C8)))), contentAlignment = Alignment.Center) {
                                    Text("▶", color = Ink, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(activity.ifBlank { "Activity name" }, color = Ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(details.ifBlank { "Details" }, color = Muted, style = MaterialTheme.typography.bodySmall)
                                    Text(state.ifBlank { "State" }, color = Muted, style = MaterialTheme.typography.bodySmall)
                                }
                                Box(Modifier.size(10.dp).clip(CircleShape).background(LimeDeep))
                            }
                        }

                        GlassCard {
                            SectionTitle("BUILD YOUR ACTIVITY", "Choose the name and messages people will see")
                            Field("Discord Application ID", appId, { appId = it }, "Paste your Application ID")
                            Field("Activity name", activity, { activity = it }, "e.g. Grand Theft Auto VI")
                            Field("Details", details, { details = it }, "e.g. Exploring Los Santos")
                            Field("State", state, { state = it }, "e.g. In a session")
                            Text("ARTWORK", color = LimeDeep, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                            Field("Large image URL / asset key", largeImage, { largeImage = it }, "Image URL or asset key")
                            Field("Large image tooltip", largeText, { largeText = it }, "Shown when hovering")
                            Field("Small image URL / asset key", smallImage, { smallImage = it }, "Optional")
                            Field("Small image tooltip", smallText, { smallText = it }, "Optional")
                            Text("BUTTON · OPTIONAL", color = LimeDeep, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                            Field("Button label", buttonLabel, { buttonLabel = it }, "e.g. View website")
                            Field("Button URL", buttonUrl, { buttonUrl = it }, "https://…")
                        }

                        GlassCard {
                            SectionTitle("FIRST TIME HERE?", "Set up your first custom Discord activity")
                            TutorialStep("1", "Create a Discord application", "Open the Discord Developer Portal, create a New Application, then copy its Application ID.")
                            TutorialStep("2", "Add your artwork", "In your application’s Rich Presence / Art Assets area, upload images and note each asset key.")
                            TutorialStep("3", "Connect Discord", "Install and open Discord on this phone, sign in, then return here and paste your Application ID.")
                            TutorialStep("4", "Build your status", "Enter an activity name, details and state. Add image asset keys and optional button details if you want them.")
                            TutorialStep("5", "Go live", "Tap Start presence. Open your Discord profile to check the activity. Tap Stop whenever you want to clear it.")
                            Text("Tip: image URLs are not uploaded by this app. For the most reliable artwork, use asset keys uploaded to your Discord application.", color = Muted, style = MaterialTheme.typography.bodySmall)
                            Text("Never enter your Discord password or account token here — ArikPresence does not need them.", color = LimeDeep, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }

                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                SectionTitle("YOUR PRESETS", "Save setups and switch between them anytime")
                                IconButton(onClick = {
                                    val item = JSONObject().put("name", activity.ifBlank { "My preset" }).put("activity", activity).put("details", details).put("state", state)
                                        .put("largeImage", largeImage).put("largeText", largeText).put("smallImage", smallImage).put("smallText", smallText)
                                        .put("buttonLabel", buttonLabel).put("buttonUrl", buttonUrl)
                                    presets = presets + item
                                    prefs.edit().putString("presets", JSONArray(presets).toString()).apply()
                                }) { Icon(Icons.Default.Add, "Save preset", tint = LimeDeep) }
                            }
                            if (presets.isEmpty()) Text("No presets yet — tap + to save your current activity.", color = Muted, style = MaterialTheme.typography.bodySmall)
                            presets.forEachIndexed { index, item ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.optString("name", "Preset"), color = Ink, fontWeight = FontWeight.Bold)
                                        Text(item.optString("details", ""), color = Muted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = {
                                        activity = item.optString("activity")
                                        details = item.optString("details")
                                        state = item.optString("state")
                                        largeImage = item.optString("largeImage")
                                        largeText = item.optString("largeText")
                                        smallImage = item.optString("smallImage")
                                        smallText = item.optString("smallText")
                                        buttonLabel = item.optString("buttonLabel")
                                        buttonUrl = item.optString("buttonUrl")
                                    }) { Icon(Icons.Default.Check, null); Text("Load") }
                                    IconButton(onClick = {
                                        presets = presets.toMutableList().also { it.removeAt(index) }
                                        prefs.edit().putString("presets", JSONArray(presets).toString()).apply()
                                    }) { Icon(Icons.Default.Delete, null, tint = Muted) }
                                }
                                if (index != presets.lastIndex) HorizontalDivider(color = Color(0xFFE8EEE1))
                            }
                        }
                        Text("ArikPresence connects to the Discord app on this phone. Keep Discord installed and signed in while using your status.", color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }

    private fun loadPresets(raw: String): List<JSONObject> = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { array.getJSONObject(it) }
    }.getOrDefault(emptyList())
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Glass)
            .border(1.dp, GlassLine, RoundedCornerShape(26.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
        content = content
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Ink, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit, hint: String = "") {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        placeholder = { if (hint.isNotBlank()) Text(hint) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LimeDeep,
            unfocusedBorderColor = Color(0xFFE0E9D8),
            focusedLabelColor = LimeDeep,
            cursorColor = LimeDeep,
            focusedContainerColor = Color(0xFFF9FCF5),
            unfocusedContainerColor = Color(0xFFF9FCF5)
        )
    )
}

@Composable
private fun TutorialStep(number: String, title: String, description: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(Lime), contentAlignment = Alignment.Center) { Text(number, color = Ink, fontWeight = FontWeight.ExtraBold) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Text(title, color = Ink, fontWeight = FontWeight.Bold); Text(description, color = Muted, style = MaterialTheme.typography.bodySmall) }
    }
}
