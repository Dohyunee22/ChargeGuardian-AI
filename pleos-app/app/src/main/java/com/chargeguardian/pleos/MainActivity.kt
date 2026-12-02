package com.chargeguardian.pleos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chargeguardian.core.*
import java.util.Locale

private val Ink = Color(0xFF101B20)
private val Panel = Color(0xFF1C2C32)
private val Mint = Color(0xFF9DE5CB)
private val Muted = Color(0xFFB5C6C9)
private val Amber = Color(0xFFF4CB80)
private fun pct(v: Double) = String.format(Locale.ROOT, "%.1f%%", v)
private fun km(v: Double) = String.format(Locale.ROOT, "%.1f km", v)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Mint, onPrimary = Ink, surface = Panel, onSurface = Color.White, background = Ink, onBackground = Color.White)) { Dashboard() }
        }
    }
}

@Composable private fun Dashboard() {
    var soc by rememberSaveable { mutableStateOf(32f) }
    var eventName by rememberSaveable { mutableStateOf(Event.NORMAL.name) }
    var details by rememberSaveable { mutableStateOf(false) }
    val event = Event.valueOf(eventName)
    val result = remember(soc, event) { Engine.evaluate(MockProvider.get(soc.toDouble(), event)) }
    val primary = result.primary
    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("CHARGEGUARDIAN", fontSize = 12.sp, color = Mint, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Charging decision lab", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Surface(color = Panel, shape = MaterialTheme.shapes.medium) { Text("MOCK / PARKED", Modifier.padding(12.dp), color = Amber, fontWeight = FontWeight.Bold) }
            }
            Text("Independent emulator prototype • synthetic fixtures only • not for real driving or charging decisions", color = Muted, fontSize = 13.sp)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 720.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(0.9f), verticalArrangement = Arrangement.spacedBy(12.dp)) { VehiclePanel(soc, event, {soc=it}, {eventName=it.name}) }
                        Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(12.dp)) { ResultPanel(primary, result.warning) }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        VehiclePanel(soc, event, {soc=it}, {eventName=it.name})
                        ResultPanel(primary, result.warning)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { details = !details }) { Text(if (details) "Hide decision audit" else "Show decision audit") }
                OutlinedButton(onClick = { soc=32f; eventName=Event.NORMAL.name; details=false }) { Text("Reset example") }
            }
            if(details) {
                PanelCard("Decision audit") {
                    result.ranked.forEach { c ->
                        Text("${c.station.name}   ${pct(c.arrival)}   ${c.risk.name}", fontWeight = FontWeight.Bold)
                        Text(c.reason, color = Muted)
                        HorizontalDivider(color = Ink)
                    }
                    result.excluded.forEach { (id,reason) -> Text("Station $id — $reason", color = Muted) }
                    if(result.ranked.isEmpty() && result.excluded.isEmpty()) Text("No station-level assessment available", color = Muted)
                }
            }
            Text("RULE-BASED MVP  /  No trained ML model  /  No Pleos SDK calls  /  No live API or navigation", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable private fun PanelCard(title: String, body: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title.uppercase(Locale.ROOT), fontSize = 12.sp, color = Mint, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
            body()
        }
    }
}

@Composable private fun VehiclePanel(soc: Float, event: Event, changeSoc: (Float)->Unit, changeEvent: (Event)->Unit) {
    PanelCard("Simulated vehicle") {
        Text(if(event==Event.MISSING) "Unavailable" else pct(soc.toDouble()), fontSize = 48.sp, fontWeight = FontWeight.Light)
        LinearProgressIndicator(progress = { if(event==Event.MISSING) 0f else soc/100f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Mint, trackColor = Ink)
        Text("60 kWh • 5 km/kWh • CCS • assumed reserve 10%", color = Muted, fontSize = 13.sp)
        Slider(value = soc, onValueChange = changeSoc, valueRange = 0f..100f, steps = 99, enabled = event != Event.MISSING)
        Text("Simulation events", fontWeight = FontWeight.SemiBold)
        Event.values().toList().chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { item ->
                    FilterChip(selected = event == item, onClick = {changeEvent(item)}, label = { Text(item.title, fontSize = 12.sp) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable private fun ResultPanel(primary: Candidate?, warning: String?) {
    PanelCard("Primary candidate · mock") {
        if(primary==null) { Text("No recommendation", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text(warning ?: "No result", color = Amber) }
        else {
            Text(primary.station.name, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("Estimated arrival", color=Muted); Text(pct(primary.arrival), fontSize=32.sp, color=Mint, fontWeight=FontWeight.Bold) }
                Column { Text("Fixture distance", color=Muted); Text(km(primary.station.distance), fontSize=24.sp); Text("${primary.station.minutes} min (mock)", color=Muted) }
            }
            Text("${primary.risk.name} · qualitative rule", color = Mint, fontWeight=FontWeight.SemiBold)
            Text(primary.reason, color=Muted)
        }
    }
    Spacer(Modifier.height(12.dp))
    PanelCard("Fallback-aware evaluation") {
        val fallback = primary?.fallback
        if(fallback==null) Text(warning ?: "No fallback assessed", color=Amber)
        else {
            Text("${primary!!.station.name} → ${fallback.station.name}", fontSize=22.sp, fontWeight=FontWeight.Bold)
            Text("${km(fallback.distance)} additional fixture distance", color=Muted)
            Text(pct(fallback.arrival), fontSize=36.sp, color=Mint, fontWeight=FontWeight.Bold)
            Text("${String.format(Locale.ROOT,"%.1f",fallback.arrival-10.0)} percentage points above assumed reserve", color=Muted)
            Text("Energy condition only; availability and actual reachability are not guaranteed.", color=Amber, fontSize=13.sp)
        }
    }
}
