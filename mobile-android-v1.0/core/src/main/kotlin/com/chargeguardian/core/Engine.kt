package com.chargeguardian.core

import java.util.Collections

internal fun <T> immutableList(values: Collection<T>): List<T> = Collections.unmodifiableList(ArrayList(values))
internal fun <K,V> immutableMap(values: Map<K,V>): Map<K,V> = Collections.unmodifiableMap(LinkedHashMap(values))

/** Only synthetic fixtures are supported. This model is not a driving range estimator. */
data class Vehicle(val soc: Double, val capacity: Double = 60.0, val efficiency: Double = 5.0, val reserve: Double = 10.0, val connector: String = "CCS", val multiplier: Double = 1.0) {
    fun valid() = soc.isFinite() && soc in 0.0..100.0 && capacity.isFinite() && capacity in 1.0..300.0 && efficiency.isFinite() && efficiency in 0.1..30.0 && reserve.isFinite() && reserve in 0.0..100.0 && connector in setOf("CCS", "AC") && multiplier.isFinite() && multiplier in 1.0..3.0
}
enum class Status { AVAILABLE, OCCUPIED, FAULT, UNKNOWN }
enum class Risk { LOW, MODERATE, HIGH, UNKNOWN }
data class Charger(val id: String, val connector: String, val status: Status, val changedAt: Long?, val fetchedAt: Long?, val observedAt: Long?)
data class Station(val id: String, val name: String, val distance: Double, val minutes: Int, val connector: String, val open: Boolean?, val status: Status, val observedAgeMinutes: Int?, val compatibleCount: Int, val closesInMinutes: Int? = 1440, val chargers: List<Charger> = emptyList())
data class Leg(val from: String, val to: String, val km: Double, val minutes: Int = 15)
data class Scenario(val vehicle: Vehicle?, val stations: List<Station>, val legs: List<Leg>, val network: Boolean = true, val locationKnown: Boolean = true, val now: Long = 10000, val source: String = "SIMULATION")
interface ScenarioProvider { fun get(soc: Double, event: Event): Scenario }
enum class Event(val title: String) { NORMAL("Normal"), OCCUPIED("Primary occupied"), STALE("Stale data"), OFFLINE("API offline"), MISSING("Vehicle unavailable"), NO_FALLBACK("No fallback"), NO_LOCATION("Location missing"), CLOSED("Arrival after closing"), FAULT("Charger fault"), UNKNOWN("Unknown status"), MIXED("Mixed chargers"), FUTURE("Invalid timestamp") }
data class Fallback(val station: Station, val arrival: Double, val distance: Double, val minutes: Int = 0, val risk: Risk = Risk.UNKNOWN)
data class Candidate(val station: Station, val arrival: Double, val risk: Risk, val reason: String, val fallback: Fallback?, val score: Double = 0.0)
data class Result(val ranked: List<Candidate>, val excluded: Map<String, String>, val warning: String?, val source: String = "SIMULATION") { val primary get() = ranked.firstOrNull() }

object MockProvider : ScenarioProvider {
    override fun get(soc: Double, event: Event): Scenario {
        val now = 10000L
        fun units(id: String, connector: String, status: Status, age: Int?, count: Int) = (1..count).map { i ->
            val obs = age?.let { now - it * 60L }
            Charger("$id-$i", connector, status, obs?.minus(600), now, obs)
        }
        val aStatus = when(event) { Event.OCCUPIED -> Status.OCCUPIED; Event.FAULT -> Status.FAULT; Event.UNKNOWN -> Status.UNKNOWN; else -> Status.AVAILABLE }
        val age = if(event == Event.STALE) 90 else 2
        val aUnits = when(event) {
            Event.MIXED -> units("A", "CCS", Status.AVAILABLE, 2, 1) + Charger("A-AC", "AC", Status.AVAILABLE, now-600, now, now-60) + Charger("A-busy", "CCS", Status.OCCUPIED, now-600, now, now-60)
            Event.FUTURE -> listOf(Charger("A-1", "CCS", Status.AVAILABLE, now-600, now, now+1))
            else -> units("A", "CCS", aStatus, age, 4)
        }
        val stations = listOf(
            Station("A", "Station A", 18.0, 22, "CCS", true, aStatus, age, 4, if(event==Event.CLOSED) 15 else 1440, aUnits),
            Station("B", "Station B", 24.0, 28, "CCS", true, Status.AVAILABLE, 3, 3, 1440, units("B", "CCS", Status.AVAILABLE, 3, 3)),
            Station("C", "Station C", 9.0, 12, "AC", true, Status.AVAILABLE, 2, 2, 1440, units("C", "AC", Status.AVAILABLE, 2, 2)),
            Station("D", "Station D", 15.0, 18, "CCS", false, Status.AVAILABLE, 1, 2, 1440, units("D", "CCS", Status.AVAILABLE, 1, 2)),
            Station("E", "Station E", 32.0, 38, "CCS", null, Status.UNKNOWN, null, 0, null)
        )
        val legs = if(event == Event.NO_FALLBACK) emptyList() else listOf(Leg("A", "B", 12.0), Leg("B", "A", 12.0))
        return Scenario(if(event == Event.MISSING) null else Vehicle(soc), stations, legs, event != Event.OFFLINE, event != Event.NO_LOCATION, now)
    }
}

object Engine {
    private const val MAX_AGE_SECONDS = 900L
    private const val EPS = 1e-9
    fun arrival(v: Vehicle, start: Double, km: Double): Double? {
        if(!v.valid() || !start.isFinite() || start !in 0.0..100.0 || !km.isFinite() || km !in 0.0..10000.0) return null
        return (start - (km / v.efficiency / v.capacity * v.multiplier * 100.0)).takeIf { it.isFinite() }
    }
    fun fresh(c: Charger, now: Long): Boolean {
        val obs = c.observedAt ?: return false
        val fetch = c.fetchedAt ?: return false
        val change = c.changedAt ?: return false
        return now in 1..4102444800L && change >= 0 && change <= obs && obs <= fetch && fetch <= now && now - obs <= MAX_AGE_SECONDS
    }
    private fun validId(id: String) = id.length in 1..64 && id.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '_' }
    private data class Evidence(val available: Int, val error: String?)
    // Station evidence depends only on this immutable snapshot and connector.
    private fun evidence(v: Vehicle, s: Station, now: Long): Evidence {
        if(!validId(s.id) || s.name.isBlank() || s.name.length > 120 || s.name.any { it.isISOControl() } || s.compatibleCount !in 0..100 || s.chargers.size>100 || s.chargers.any { !validId(it.id) || it.connector !in setOf("CCS","AC") } || s.chargers.map{it.id}.toSet().size!=s.chargers.size) return Evidence(0,"INVALID_STATION")
        val compatible = s.chargers.filter { it.connector==v.connector }
        if(compatible.isEmpty()) return Evidence(0,"CONNECTOR_MISMATCH_OR_MISSING")
        val freshUnits = compatible.filter { fresh(it,now) }
        val count = freshUnits.count { it.status==Status.AVAILABLE }
        val error = if(count>0) null else if(freshUnits.any { it.status==Status.OCCUPIED }) "OCCUPIED" else if(freshUnits.size==compatible.size && freshUnits.all { it.status==Status.FAULT }) "REPORTED_FAULT" else "UNKNOWN_OR_STALE_STATUS"
        return Evidence(count,error)
    }
    private fun stationError(s: Station, e: Evidence, arrivalMinutes: Int): String? {
        if(e.error=="INVALID_STATION" || e.error=="CONNECTOR_MISMATCH_OR_MISSING") return e.error
        if(s.open!=true || s.closesInMinutes==null) return "ACCESS_CLOSED_OR_UNKNOWN"
        if(s.closesInMinutes !in 0..2880) return "INVALID_OPERATING_WINDOW"
        if(arrivalMinutes<0 || arrivalMinutes>=s.closesInMinutes) return "CLOSED_AT_ESTIMATED_ARRIVAL"
        return e.error
    }
    private fun risk(e: Evidence, arrivalMinutes:Int): Risk = if(e.available==1 || arrivalMinutes>=30) Risk.MODERATE else Risk.LOW
    private fun validRoute(km: Double,minutes: Int)=km.isFinite() && km in 0.0..10000.0 && minutes in 0..1440
    internal fun bounded(s: Scenario) = s.stations.size <= 200 && s.legs.size <= 40000 && s.stations.all { it.chargers.size <= 100 }
    internal fun frozen(s: Scenario): Scenario = s.copy(stations = immutableList(s.stations.map { it.copy(chargers = immutableList(it.chargers)) }), legs = immutableList(s.legs))
    fun evaluate(input: Scenario): Result {
        if(!bounded(input)) return Result(emptyList(),emptyMap(),"Fixture exceeds size limits")
        val s = frozen(input)
        fun stop(message:String)=Result(emptyList(),emptyMap(),message)
        if(s.source!="SIMULATION") return stop("Only explicit SIMULATION input supported")
        if(s.now !in 1..4102444800L) return stop("Invalid fixture clock")
        val v=s.vehicle ?: return stop("Mock vehicle data unavailable")
        if(!v.valid()) return stop("Invalid mock vehicle data")
        if(!s.network) return stop("Simulated API outage — no recommendation")
        if(!s.locationKnown) return stop("Mock location missing — no recommendation")
        if(s.stations.any { !validId(it.id) }) return stop("Invalid station identity")
        if(s.stations.map{it.id}.toSet().size!=s.stations.size || s.legs.map{it.from to it.to}.toSet().size!=s.legs.size) return stop("Ambiguous mock fixture")
        val ids=s.stations.map{it.id}.toSet()
        if(s.legs.any { it.from==it.to || it.from !in ids || it.to !in ids || !validRoute(it.km,it.minutes) }) return stop("Invalid route fixture")
        val outgoing=s.legs.groupBy { it.from }
        val byId=s.stations.associateBy { it.id }
        val observations=s.stations.associate { it.id to evidence(v,it,s.now) }
        val excluded=sortedMapOf<String,String>()
        val candidates=s.stations.mapNotNull { st ->
            val at=arrival(v,v.soc,st.distance)
            val reason=when {
                !validRoute(st.distance,st.minutes) -> "INVALID_DIRECT_ROUTE"
                at==null || at+EPS<v.reserve || at<0 -> "BELOW_ASSUMED_RESERVE"
                else -> stationError(st,observations.getValue(st.id),st.minutes)
            }
            if(reason!=null){ excluded[st.id]=reason; return@mapNotNull null }
            val arrivalSoc=at!!
            // Evaluate B from A, not from the initial origin. Its ETA is cumulative.
            val fallback=outgoing[st.id].orEmpty().asSequence().mapNotNull fallback@{ leg ->
                val alt=byId.getValue(leg.to)
                val totalMinutes=st.minutes+leg.minutes
                if(stationError(alt,observations.getValue(alt.id),totalMinutes)!=null) return@fallback null
                val rem=arrival(v,arrivalSoc,leg.km) ?: return@fallback null
                if(rem+EPS<v.reserve || rem<0) return@fallback null
                Fallback(alt,rem,leg.km,leg.minutes,risk(observations.getValue(alt.id),totalMinutes))
            }.minWithOrNull(compareBy<Fallback>{it.risk.ordinal}.thenBy{it.minutes}.thenByDescending{it.arrival}.thenBy{it.station.id})
            val r=risk(observations.getValue(st.id),st.minutes)
            // Dimensionless illustrative cost. Hard eligibility precedes this score.
            val score=st.minutes/60.0 + (100.0-arrivalSoc)/100.0 + if(r==Risk.MODERATE) 0.25 else 0.0
            Candidate(st,arrivalSoc,r,"${observations.getValue(st.id).available} compatible available mock units; ETA ${st.minutes} min; ${if(fallback==null) "no fallback" else "fallback fixture passes"}",fallback,score)
        }.sortedWith(compareBy<Candidate>{it.fallback==null}.thenBy{it.risk.ordinal}.thenBy{it.score}.thenBy{it.station.id})
        val warning=when { candidates.isEmpty()->"No eligible fresh available mock candidate"; candidates.first().fallback==null->"No fallback verified in this fixture"; else->null }
        return Result(immutableList(candidates),immutableMap(excluded),warning)
    }
}
