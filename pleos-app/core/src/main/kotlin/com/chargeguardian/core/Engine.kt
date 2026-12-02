package com.chargeguardian.core

import kotlin.math.max

/** Educational mock-only inputs. No vehicle or live navigation connection. */
data class Vehicle(val soc: Double, val capacity: Double = 60.0, val efficiency: Double = 5.0, val reserve: Double = 10.0, val connector: String = "CCS") {
    fun valid() = soc.isFinite() && soc in 0.0..100.0 && capacity.isFinite() && capacity > 0 && efficiency.isFinite() && efficiency > 0 && reserve.isFinite() && reserve in 0.0..100.0 && connector.isNotBlank()
}
enum class Status { AVAILABLE, OCCUPIED, FAULT, UNKNOWN }
enum class Risk { LOW, MODERATE, HIGH, UNKNOWN }
data class Station(val id: String, val name: String, val distance: Double, val minutes: Int, val connector: String, val open: Boolean?, val status: Status, val observedAgeMinutes: Int?, val compatibleCount: Int)
data class Leg(val from: String, val to: String, val km: Double)
data class Scenario(val vehicle: Vehicle?, val stations: List<Station>, val legs: List<Leg>, val network: Boolean = true)
interface ScenarioProvider { fun get(soc: Double, event: Event): Scenario }
enum class Event(val title: String) { NORMAL("Normal"), OCCUPIED("Primary occupied"), STALE("Stale data"), OFFLINE("API offline"), MISSING("Vehicle unavailable"), NO_FALLBACK("No fallback") }
data class Candidate(val station: Station, val arrival: Double, val risk: Risk, val reason: String, val fallback: Fallback?)
data class Fallback(val station: Station, val arrival: Double, val distance: Double)
data class Result(val ranked: List<Candidate>, val excluded: Map<String, String>, val warning: String?) { val primary get() = ranked.firstOrNull() }

object MockProvider : ScenarioProvider {
    override fun get(soc: Double, event: Event): Scenario {
        val stations = listOf(
            Station("A", "Station A", 18.0, 22, "CCS", true, if(event == Event.OCCUPIED) Status.OCCUPIED else Status.AVAILABLE, if(event == Event.STALE) 90 else 2, 4),
            Station("B", "Station B", 24.0, 28, "CCS", true, Status.AVAILABLE, 3, 3),
            Station("C", "Station C", 9.0, 12, "AC", true, Status.AVAILABLE, 2, 2),
            Station("D", "Station D", 15.0, 18, "CCS", false, Status.AVAILABLE, 1, 2),
            Station("E", "Station E", 32.0, 38, "CCS", null, Status.UNKNOWN, null, 0)
        )
        val legs = if(event == Event.NO_FALLBACK) emptyList() else listOf(Leg("A", "B", 12.0), Leg("B", "A", 12.0))
        return Scenario(if(event == Event.MISSING) null else Vehicle(soc), stations, legs, event != Event.OFFLINE)
    }
}

object Engine {
    private const val MAX_AGE = 15
    fun arrival(v: Vehicle, start: Double, km: Double): Double? {
        if(!v.valid() || !start.isFinite() || start !in 0.0..100.0 || !km.isFinite() || km < 0) return null
        val estimate = start - (km / v.efficiency / v.capacity * 100.0)
        return estimate.takeIf { it.isFinite() }
    }
    private fun fresh(s: Station) = s.observedAgeMinutes?.let { it in 0..MAX_AGE } == true
    private fun eligibility(v: Vehicle, s: Station): String? = when {
        s.id.isBlank() || !s.distance.isFinite() || s.distance < 0 || s.minutes < 0 || s.compatibleCount < 0 -> "Invalid fixture"
        s.connector != v.connector -> "Connector mismatch"
        s.open != true -> "Access closed or unknown"
        s.status == Status.FAULT -> "Reported fault"
        (arrival(v, v.soc, s.distance) ?: Double.NEGATIVE_INFINITY) < v.reserve -> "Below assumed reserve"
        else -> null
    }
    private fun risk(s: Station) = when {
        !fresh(s) || s.status == Status.UNKNOWN || s.compatibleCount == 0 -> Risk.UNKNOWN
        s.status == Status.OCCUPIED -> Risk.HIGH
        s.status == Status.FAULT -> Risk.HIGH
        s.compatibleCount == 1 -> Risk.MODERATE
        else -> Risk.LOW
    }
    fun evaluate(s: Scenario): Result {
        val v = s.vehicle ?: return Result(emptyList(), emptyMap(), "Mock vehicle data unavailable")
        if(!v.valid()) return Result(emptyList(), emptyMap(), "Invalid mock vehicle data")
        if(!s.network) return Result(emptyList(), emptyMap(), "Simulated API outage — no recommendation")
        if(s.stations.map { it.id }.toSet().size != s.stations.size || s.legs.map { it.from to it.to }.toSet().size != s.legs.size) return Result(emptyList(), emptyMap(), "Ambiguous mock fixture")
        val excluded = linkedMapOf<String,String>()
        val eligible = s.stations.filter { st -> eligibility(v, st)?.let { excluded[st.id] = it; false } ?: true }
        val candidates = eligible.map { st ->
            val at = arrival(v, v.soc, st.distance)!!
            val fallback = eligible.asSequence().filter { it.id != st.id && fresh(it) && it.status == Status.AVAILABLE && it.compatibleCount > 0 }.mapNotNull { alt ->
                val leg = s.legs.firstOrNull { it.from == st.id && it.to == alt.id } ?: return@mapNotNull null
                val rem = arrival(v, at, leg.km) ?: return@mapNotNull null
                if(rem < v.reserve) null else Fallback(alt, rem, leg.km)
            }.sortedWith(compareBy<Fallback> { it.distance }.thenBy { it.station.id }).firstOrNull()
            val r = risk(st)
            Candidate(st, at, r, when(r) { Risk.LOW -> "Fresh available mock observation"; Risk.MODERATE -> "Limited compatible units"; Risk.HIGH -> "Reported occupied or fault"; Risk.UNKNOWN -> "Missing or stale observation" }, fallback)
        }.sortedWith(compareBy<Candidate> { when(it.risk) { Risk.LOW -> 0; Risk.MODERATE -> 1; Risk.HIGH -> 2; Risk.UNKNOWN -> 3 } }.thenBy { it.fallback == null }.thenBy { it.station.minutes }.thenBy { it.station.id })
        val ranked = candidates.filter { it.risk == Risk.LOW || it.risk == Risk.MODERATE }
        candidates.filter { it.risk == Risk.HIGH || it.risk == Risk.UNKNOWN }.forEach { excluded[it.station.id] = it.reason }
        val warning = when { ranked.isEmpty() -> "No eligible fresh available mock candidate"; ranked.first().fallback == null -> "No fallback verified in this fixture"; else -> null }
        return Result(ranked, excluded, warning)
    }
}
