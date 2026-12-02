package com.chargeguardian.core
import kotlin.math.abs
fun main() {
    var count = 0
    fun test(name: String, action: () -> Unit) { action(); count++; println("PASS: $name") }
    fun close(a: Double,b: Double) = check(abs(a-b)<1e-9)
    val normal = MockProvider.get(32.0,Event.NORMAL)
    test("report energy example") { close(Engine.arrival(normal.vehicle!!,32.0,18.0)!!,26.0); close(Engine.arrival(normal.vehicle,26.0,12.0)!!,22.0) }
    test("primary and fallback") { val r=Engine.evaluate(normal); check(r.primary?.station?.id=="A"); check(r.primary?.fallback?.station?.id=="B"); close(r.primary!!.fallback!!.arrival,22.0) }
    test("connector and access filtering") { val r=Engine.evaluate(normal); check(r.excluded.keys.containsAll(listOf("C","D","E"))) }
    test("occupied primary") { check(Engine.evaluate(MockProvider.get(32.0,Event.OCCUPIED)).primary?.station?.id=="B") }
    test("stale observation") { check(Engine.evaluate(MockProvider.get(32.0,Event.STALE)).primary?.station?.id=="B") }
    test("offline suppresses recommendations") { check(Engine.evaluate(MockProvider.get(32.0,Event.OFFLINE)).primary==null) }
    test("missing vehicle") { check(Engine.evaluate(MockProvider.get(32.0,Event.MISSING)).primary==null) }
    test("no fallback") { check(Engine.evaluate(MockProvider.get(32.0,Event.NO_FALLBACK)).primary?.fallback==null) }
    test("low SOC") { check(Engine.evaluate(MockProvider.get(10.0,Event.NORMAL)).primary==null) }
    test("invalid numeric inputs") { check(Engine.arrival(Vehicle(Double.NaN),32.0,18.0)==null); check(Engine.arrival(Vehicle(32.0,efficiency=0.0),32.0,18.0)==null); check(Engine.arrival(Vehicle(32.0),32.0,-1.0)==null) }
    test("duplicate fixture identity") { check(Engine.evaluate(normal.copy(stations=normal.stations+normal.stations[0])).primary==null) }
    test("repeatable ordering") { check(Engine.evaluate(normal)==Engine.evaluate(normal)); check(Engine.evaluate(normal.copy(stations=normal.stations.reversed())).ranked==Engine.evaluate(normal).ranked) }
    test("boundary reserve inclusive") { close(Engine.arrival(Vehicle(16.0),16.0,18.0)!!,10.0); check(Engine.evaluate(MockProvider.get(16.0,Event.NORMAL)).primary?.station?.id=="A") }
    test("unknown status not promoted") { val s=normal.copy(stations=normal.stations.map{it.copy(status=Status.UNKNOWN)}); check(Engine.evaluate(s).primary==null) }
    println("ALL $count CORE CHECK GROUPS PASSED")
}
