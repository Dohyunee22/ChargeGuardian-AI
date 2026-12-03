package com.chargeguardian.core

/** User-entered values are local synthetic inputs, not vehicle telemetry. */
enum class Plug(val label: String, val fixtureConnector: String, val osmKey: String) {
    CCS1("DC 콤보 1 (CCS1)", "CCS", "socket:type1_combo"),
    CCS2("DC 콤보 2 (CCS2)", "CCS", "socket:type2_combo"),
    AC1("AC 타입 1 (J1772)", "AC", "socket:type1"),
    AC2("AC 타입 2", "AC", "socket:type2");
}
data class MobileInput(val soc: String, val capacity: String, val efficiency: String, val reserve: String, val multiplier: String, val plug: Plug) {
    fun vehicle(): Vehicle? {
        fun number(s: String): Double? = s.trim().takeIf { it.length in 1..24 && it.matches(Regex("[0-9]+(?:\\.[0-9]+)?")) }?.toDoubleOrNull()?.takeIf { it.isFinite() }
        val v = Vehicle(number(soc) ?: return null, number(capacity) ?: return null, number(efficiency) ?: return null, number(reserve) ?: return null, plug.fixtureConnector, number(multiplier) ?: return null)
        return v.takeIf { it.valid() }
    }
    fun fixture(event: Event): Scenario? {
        val v = vehicle() ?: return null
        val base = MockProvider.get(v.soc, event)
        return base.copy(vehicle = if (event == Event.MISSING) null else v)
    }
}
enum class Match { REPORTED, NOT_REPORTED, UNKNOWN }
/** OSM metadata is not a statement of live availability or verified compatibility. */
fun connectorMatch(tags: Map<String, String>, plug: Plug): Match {
    return when(val value = tags[plug.osmKey]?.trim()?.lowercase(java.util.Locale.ROOT)) {
        "yes" -> Match.REPORTED
        "no" -> Match.NOT_REPORTED
        null -> Match.UNKNOWN
        else -> {
            val parts = value.split(';').map { it.trim().toIntOrNull() }
            if (parts.any { it == null || it < 0 }) Match.UNKNOWN
            else if (parts.any { it!! > 0 }) Match.REPORTED else Match.NOT_REPORTED
        }
    }
}
