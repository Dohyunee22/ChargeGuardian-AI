package com.chargeguardian.core

fun main() {
    var n = 0
    fun test(name: String, f: () -> Unit) { f(); n++; println("PASS: $name") }
    val input = MobileInput("32", "60", "5", "10", "1", Plug.CCS1)
    test("default report fixture") { val c=Engine.evaluate(input.fixture(Event.NORMAL)!!).primary!!; check(c.arrival==26.0 && c.fallback!!.arrival==22.0) }
    test("capacity changes result") { val c=Engine.evaluate(input.copy(capacity="80").fixture(Event.NORMAL)!!).primary!!; check(c.arrival==27.5) }
    test("efficiency changes result") { check(Engine.evaluate(input.copy(efficiency="4").fixture(Event.NORMAL)!!).primary!!.arrival==24.5) }
    test("reserve above available energy") { check(Engine.evaluate(input.copy(reserve="40").fixture(Event.NORMAL)!!).primary==null) }
    test("multiplier changes result") { check(Engine.evaluate(input.copy(multiplier="2").fixture(Event.NORMAL)!!).primary!!.arrival==20.0) }
    test("AC fixture connector") { check(Engine.evaluate(input.copy(plug=Plug.AC1).fixture(Event.NORMAL)!!).primary!!.station.id=="C") }
    test("missing vehicle preserved") { check(input.fixture(Event.MISSING)!!.vehicle==null) }
    test("offline preserved") { check(Engine.evaluate(input.fixture(Event.OFFLINE)!!).primary==null) }
    test("invalid numeric forms") { listOf("NaN","Infinity","-1","1e2","", "1,5", "101", "9".repeat(100)).forEach { check(input.copy(soc=it).vehicle()==null) } }
    test("boundaries") { check(input.copy(soc="0", reserve="0", capacity="1", efficiency="0.1", multiplier="3").vehicle()!=null); check(input.copy(capacity="0").vehicle()==null); check(input.copy(efficiency="0").vehicle()==null); check(input.copy(multiplier="3.01").vehicle()==null) }
    test("exact plug distinction") { check(connectorMatch(mapOf("socket:type2_combo" to "3"),Plug.CCS1)==Match.UNKNOWN); check(connectorMatch(mapOf("socket:type1_combo" to "3"),Plug.CCS1)==Match.REPORTED) }
    test("metadata missing not negative") { check(connectorMatch(emptyMap(),Plug.AC1)==Match.UNKNOWN) }
    test("socket tag formats") { val k=Plug.AC1.osmKey; listOf("yes","1","6;3").forEach { check(connectorMatch(mapOf(k to it),Plug.AC1)==Match.REPORTED) }; listOf("0","no","0;0").forEach { check(connectorMatch(mapOf(k to it),Plug.AC1)==Match.NOT_REPORTED) }; listOf("?","-1","1;?","999999999999999999").forEach { check(connectorMatch(mapOf(k to it),Plug.AC1)==Match.UNKNOWN) } }
    println("ALL $n MOBILE CHECK GROUPS PASSED")
}
