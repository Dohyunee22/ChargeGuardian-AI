package com.chargeguardian.pleos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chargeguardian.core.*
import java.util.Locale

private fun pct(v: Double) = String.format(Locale.ROOT,"%.1f%%",v)
private fun num(v: Double) = String.format(Locale.ROOT,"%.2f",v)
private val Dark = darkColorScheme(primary=Color(0xFF9DE5CB),onPrimary=Color(0xFF10251E),background=Color(0xFF101B20),surface=Color(0xFF1C2C32),onSurface=Color.White,onBackground=Color.White)
private val White = lightColorScheme(primary=Color(0xFF14594F),onPrimary=Color.White,background=Color(0xFFF5F3ED),surface=Color.White,onSurface=Color(0xFF182A2D),onBackground=Color(0xFF182A2D))
private val Contrast = darkColorScheme(primary=Color(0xFFFFE000),onPrimary=Color.Black,background=Color.Black,surface=Color(0xFF151515),onSurface=Color.White,onBackground=Color.White)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Lab() }
    }
}

@Composable private fun Lab() {
    var soc by rememberSaveable { mutableStateOf(32f) }
    var eventName by rememberSaveable { mutableStateOf(Event.NORMAL.name) }
    var theme by rememberSaveable { mutableStateOf(0) }
    var page by rememberSaveable { mutableStateOf(0) }
    var locked by rememberSaveable { mutableStateOf(false) }
    var revision by rememberSaveable { mutableStateOf(0L) }
    var state by remember { mutableStateOf(State()) }
    val normalizedSoc=if(soc.isFinite()) soc.coerceIn(0f,100f) else 32f
    val event=Event.values().firstOrNull { it.name==eventName } ?: Event.NORMAL
    fun advance() {
        if(revision==Long.MAX_VALUE) { state=State(); revision=0L } else revision++
    }
    val fixture=remember(normalizedSoc,event) { MockProvider.get(normalizedSoc.toDouble(),event) }
    LaunchedEffect(revision,fixture) { state=DecisionState.accept(state,Snapshot(revision,fixture)) }
    val view=LabPresentation.project(state,revision,fixture,locked)
    val current=view!=null
    val result=view?.result
    val primary=view?.proposal
    MaterialTheme(colorScheme=when(theme){1->White;2->Contrast;else->Dark}) {
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Text("C H A R G E G U A R D I A N",fontSize=13.sp,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
                Text("Charging intelligence lab",fontSize=30.sp,fontWeight=FontWeight.Bold)
                Text("ENGINEERING / ASSURANCE · R3",fontSize=12.sp,letterSpacing=2.sp,color=MaterialTheme.colorScheme.primary)
                Text("SIMULATION ONLY · independent educational prototype · not for real driving or charging decisions",fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
                if(locked) {
                    Panel("Mock restricted state") { Text("Detailed content and controls are hidden in this test state."); Text("This is a laboratory UI test, not a platform driving-state signal."); Button(onClick={locked=false}){Text("End mock restriction test")} }
                } else {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val labels=listOf("Overview","Evidence","Compare","System")
                        val rows=if(maxWidth>=640.dp) listOf(labels) else labels.chunked(2)
                        Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            rows.forEach { labelsInRow -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                labelsInRow.forEach { label ->
                                    val i=labels.indexOf(label)
                                    FilterChip(selected=page==i,onClick={page=i},label={Text(label)},modifier=Modifier.weight(1f).heightIn(min=48.dp))
                                }
                            } }
                        }
                    }
                    when(page.coerceIn(0,3)) {
                        0 -> BoxWithConstraints(Modifier.fillMaxWidth()) {
                            if(maxWidth>=720.dp) Row(horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                                Column(Modifier.weight(1f)) { Inputs(normalizedSoc,event,{if(soc!=it){soc=it;advance()}},{if(eventName!=it.name){eventName=it.name;advance()}}) }
                                Column(Modifier.weight(1.4f),verticalArrangement=Arrangement.spacedBy(12.dp)) { Decision(primary,result?.warning,fixture.vehicle?.reserve ?: 10.0) }
                            } else Column(verticalArrangement=Arrangement.spacedBy(12.dp)) { Inputs(normalizedSoc,event,{if(soc!=it){soc=it;advance()}},{if(eventName!=it.name){eventName=it.name;advance()}}); Decision(primary,result?.warning,fixture.vehicle?.reserve ?: 10.0) }
                        }
                        1 -> Panel("Decision audit · revision $revision") {
                            result?.ranked?.forEach { c -> Text("${c.station.name} · ${pct(c.arrival)} · ${c.risk.name}",fontWeight=FontWeight.Bold); Text(c.reason); Text("Illustrative cost ${num(c.score)} · fallback ${c.fallback?.station?.name ?: "none"}"); HorizontalDivider() }
                            result?.excluded?.forEach { (id,reason)->Text("$id — $reason") }
                            if(result==null) Text("Awaiting matching snapshot")
                            if(current) fixture.stations.forEach { station ->
                                Text(station.name,fontWeight=FontWeight.Bold)
                                station.chargers.forEach { c -> Text("${c.id} · ${c.connector} · ${c.status}\nchanged ${c.changedAt ?: "—"} / fetched ${c.fetchedAt ?: "—"} / observed ${c.observedAt ?: "—"}",fontSize=12.sp) }
                            }
                        }
                        2 -> Panel("Policy comparison · current synthetic fixture") {
                            Text("Same eligibility rules, different ranking policies. No real-world performance claim.")
                            if(view==null) Text("Awaiting matching snapshot") else {
                                ComparisonCard("Nearest eligible",view.nearest)
                                HorizontalDivider()
                                ComparisonCard("Current proposal · fallback-aware",view.proposal)
                                if(view.nearest?.station?.id!=view.proposal?.station?.id) Text("Different candidates selected in this fixture.",color=MaterialTheme.colorScheme.primary)
                            }
                            Text("The current proposal can retain a prior eligible candidate through revision hysteresis.",fontSize=12.sp)
                            Text("Compound-outage assurance remains a separate offline research module; not a live prediction.",fontSize=12.sp)
                        }
                        3 -> Panel("System & accessibility") {
                            Text("Source: SIMULATION · clock is a synthetic fixture")
                            Text("No live data, SDK calls, navigation dispatch or trained prediction model.")
                            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("Dark","White","Contrast").forEachIndexed { i,t -> FilterChip(selected=theme==i,onClick={theme=i},label={Text(t)},modifier=Modifier.weight(1f).heightIn(min=48.dp)) } }
                            Button(onClick={state=DecisionState.clearPreview(state);locked=true}){Text("Test restricted UI")}
                        }
                    }
                    if(page==0) {
                        if(primary!=null && current) Button(onClick={if(!locked && LabPresentation.project(state,revision,fixture,locked)?.proposal?.station?.id==primary.station.id) state=DecisionState.preview(state,revision,primary.station.id)}) { Text("Preview mock choice") }
                        if(view?.previewId!=null) Text("Preview recorded: ${view.previewId} · no navigation request sent")
                    }
                    OutlinedButton(onClick={soc=32f;eventName=Event.NORMAL.name;page=0;state=State();advance()}){Text("Reset report example")}
                }
                Text("UI r3 · core/API v0.4.0 · rule-based model · no real-world safety or availability guarantee",fontSize=12.sp)
            }
        }
    }
}
@Composable private fun Panel(title:String, body:@Composable ColumnScope.()->Unit) {
    Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text(title.uppercase(Locale.ROOT),color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,letterSpacing=1.sp,fontSize=13.sp); body()
        }
    }
}
@Composable private fun Inputs(soc:Float,event:Event,onSoc:(Float)->Unit,onEvent:(Event)->Unit) {
    Panel("Synthetic vehicle") {
        Text(if(event==Event.MISSING) "Unavailable" else pct(soc.toDouble()),fontSize=44.sp,fontWeight=FontWeight.Bold)
        if(event!=Event.MISSING) LinearProgressIndicator(progress={soc/100f},modifier=Modifier.fillMaxWidth().height(8.dp))
        Text("60 kWh · 5 km/kWh · CCS · illustrative reserve 10%")
        Slider(value=soc,onValueChange=onSoc,valueRange=0f..100f,steps=99,enabled=event!=Event.MISSING)
        Text("Laboratory events",fontWeight=FontWeight.SemiBold)
        Event.values().toList().chunked(2).forEach { pair -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            pair.forEach { e->FilterChip(selected=event==e,onClick={onEvent(e)},label={Text(e.title,fontSize=12.sp)},modifier=Modifier.weight(1f).heightIn(min=48.dp)) }
        } }
    }
}
@Composable private fun Decision(c:Candidate?,warning:String?,reserve:Double) {
    Panel("Primary candidate") {
        if(c==null) { Text("No current proposal",fontSize=26.sp,fontWeight=FontWeight.Bold); Text(warning ?: "Awaiting current snapshot") }
        else { Text(c.station.name,fontSize=30.sp,fontWeight=FontWeight.Bold); Text(pct(c.arrival),fontSize=40.sp,color=MaterialTheme.colorScheme.primary); Text("Estimated arrival · ${num(c.station.distance)} km · ${c.station.minutes} min fixture ETA"); Text("${c.risk} · qualitative rule, not a probability"); Text(c.reason) }
    }
    Spacer(Modifier.height(12.dp))
    Panel("Fallback evaluation") {
        val f=c?.fallback
        if(f==null) Text(if(c==null) "Not assessed" else "No fallback verified in current fixture")
        else { Text("${c?.station?.name ?: "—"} → ${f.station.name}",fontSize=24.sp,fontWeight=FontWeight.Bold); Text(pct(f.arrival),fontSize=38.sp,color=MaterialTheme.colorScheme.primary); Text("${num(f.distance)} km additional · ${f.minutes} min additional"); Text("${num(f.arrival-reserve)} percentage points above illustrative reserve"); Text("No guarantee of actual availability or reachability") }
    }
}

@Composable private fun ComparisonCard(label:String,candidate:Candidate?) {
    Text(label,fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.primary)
    Text(candidate?.station?.name ?: "No eligible candidate",fontSize=24.sp,fontWeight=FontWeight.Bold)
    if(candidate!=null) {
        Text("Fixture arrival ${pct(candidate.arrival)} · ${candidate.risk.name}")
        Text("Fallback: ${candidate.fallback?.station?.name ?: "Not verified in fixture"}")
    }
}
