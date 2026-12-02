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
    test("unknown status not promoted") { val s=normal.copy(stations=normal.stations.map{it.copy(status=Status.UNKNOWN, chargers=it.chargers.map { c -> c.copy(status=Status.UNKNOWN) })}); check(Engine.evaluate(s).primary==null) }
    test("arrival closure") { check(Engine.evaluate(MockProvider.get(32.0,Event.CLOSED)).primary?.station?.id=="B") }
    test("location unavailable") { check(Engine.evaluate(MockProvider.get(32.0,Event.NO_LOCATION)).primary==null) }
    test("fault and future timestamp") { for(e in listOf(Event.FAULT,Event.FUTURE,Event.UNKNOWN)) check(Engine.evaluate(MockProvider.get(32.0,e)).primary?.station?.id=="B") }
    test("mixed charger status and connector") { val r=Engine.evaluate(MockProvider.get(32.0,Event.MIXED)); check(r.ranked.first{it.station.id=="A"}.risk==Risk.MODERATE) }
    test("fallback evaluated independent of origin") { val s=normal.copy(stations=normal.stations.map{if(it.id=="B")it.copy(distance=200.0) else it}); check(Engine.evaluate(s).primary?.fallback?.station?.id=="B") }
    test("fallback cumulative ETA") { val s=normal.copy(stations=normal.stations.map{if(it.id=="B")it.copy(closesInMinutes=35) else it}); val r=Engine.evaluate(s); check(r.ranked.first{it.station.id=="A"}.fallback==null) }
    test("old change time is not stale observation") { val c=normal.stations.first().chargers.first().copy(changedAt=1); check(Engine.fresh(c,normal.now)) }
    test("timestamp order and boundaries") { val now=10000L; val c=Charger("x","CCS",Status.AVAILABLE,1,now,now-900); check(Engine.fresh(c,now)); check(!Engine.fresh(c.copy(observedAt=now-901),now)); check(!Engine.fresh(c.copy(fetchedAt=now+1),now)); check(!Engine.fresh(c.copy(changedAt=now),now)); check(!Engine.fresh(c.copy(observedAt=null),now)) }
    test("duplicate charger identity rejected") { val s=normal.copy(stations=normal.stations.map{if(it.id=="A")it.copy(chargers=it.chargers+it.chargers.first()) else it}); check(Engine.evaluate(s).excluded["A"]=="INVALID_STATION") }
    test("bad route rejected") { check(Engine.evaluate(normal.copy(legs=listOf(Leg("A","X",1.0)))).primary==null) }
    test("empty charger array never inferred available") { val s=normal.copy(stations=normal.stations.map{it.copy(chargers=emptyList())}); check(Engine.evaluate(s).primary==null) }
    test("non simulation rejected") { check(Engine.evaluate(normal.copy(source="PLEOS")).primary==null) }
    test("energy monotonicity") { for(i in 0..100) for(d in 0..100) { val v=Vehicle(i.toDouble()); val a=Engine.arrival(v,v.soc,d.toDouble())!!; val b=Engine.arrival(v,v.soc,d+1.0)!!; check(b<a) } }
    test("all event and soc invariants") { for(e in Event.values()) for(i in 0..100) { val r=Engine.evaluate(MockProvider.get(i.toDouble(),e)); r.ranked.forEach{c->check(c.arrival>=10.0-1e-9); c.fallback?.let{f->check(f.arrival>=10.0-1e-9 && f.arrival<=c.arrival && f.station.id!=c.station.id)}} } }
    test("state duplicate and stale") { val a=DecisionState.accept(State(),Snapshot(2,normal)); check(DecisionState.accept(a,Snapshot(2,normal)).event==Update.DUPLICATE); check(DecisionState.accept(a,Snapshot(1,normal)).event==Update.STALE) }
    test("state same revision conflict") { val a=DecisionState.accept(State(),Snapshot(2,normal)); val b=DecisionState.accept(a,Snapshot(2,normal.copy(network=false))); check(b.event==Update.CONFLICT && b.result==a.result) }
    test("state invalid source") { check(DecisionState.accept(State(),Snapshot(1,normal.copy(source="LIVE"))).event==Update.INVALID) }
    test("preview invalidated after update") { val a=DecisionState.accept(State(),Snapshot(2,normal)); val b=DecisionState.preview(a,2,"A"); check(b.previewId=="A"); val c=DecisionState.accept(b,Snapshot(3,normal.copy(network=false))); check(c.previewId==null && c.proposedId==null); check(DecisionState.preview(c,2,"A")==c) }
    test("input list mutation isolated") { val list=normal.stations.toMutableList(); val a=DecisionState.accept(State(),Snapshot(1,normal.copy(stations=list))); list.clear(); check(a.snapshot!!.scenario.stations.size==5) }
    test("uncertain data invalidates old result") { val a=DecisionState.accept(State(),Snapshot(1,normal)); val b=DecisionState.accept(a,Snapshot(2,normal.copy(locationKnown=false))); check(b.result?.primary==null && b.proposedId==null) }
    test("fallback energy specifically insufficient") { val s=normal.copy(legs=listOf(Leg("A","B",100.0),Leg("B","A",100.0))); val r=Engine.evaluate(s); check(r.primary!=null && r.ranked.all{it.fallback==null}) }
    test("hysteresis retains valid nearby proposal") { val start=normal.copy(stations=normal.stations.map{if(it.id=="A")it.copy(minutes=28) else if(it.id=="B")it.copy(minutes=21) else it}); val a=DecisionState.accept(State(),Snapshot(1,start)); check(a.proposedId=="B"); val close=normal.copy(stations=normal.stations.map{if(it.id=="B")it.copy(minutes=22) else it}); val b=DecisionState.accept(a,Snapshot(2,close)); check(b.result?.primary?.station?.id=="A" && b.proposedId=="B"); val c=DecisionState.accept(b,Snapshot(3,MockProvider.get(32.0,Event.NORMAL))); check(c.proposedId=="A") }
    test("directed fallback not inferred in reverse") { val r=Engine.evaluate(normal.copy(legs=listOf(Leg("A","B",12.0)))); check(r.ranked.first{it.station.id=="A"}.fallback?.station?.id=="B"); check(r.ranked.first{it.station.id=="B"}.fallback==null) }
    test("reserve and invalid revision boundaries") { check(Engine.evaluate(normal.copy(vehicle=Vehicle(32.0,reserve=Double.POSITIVE_INFINITY))).primary==null); val a=DecisionState.accept(State(),Snapshot(0,normal)); val b=DecisionState.accept(a,Snapshot(-1,normal)); check(b.event==Update.INVALID && b.snapshot==a.snapshot && b.result==a.result) }
    test("preview rejects wrong station and revision") { val a=DecisionState.accept(State(),Snapshot(5,normal)); check(DecisionState.preview(a,5,"B")==a); check(DecisionState.preview(a,4,"A")==a) }
    test("route identities and clocks") { check(Engine.evaluate(normal.copy(legs=normal.legs+normal.legs.first())).primary==null); check(Engine.evaluate(normal.copy(now=0)).primary==null); check(Engine.evaluate(normal.copy(legs=listOf(Leg("A","B",Double.NaN)))).primary==null) }
    test("invalid station identifiers fail closed") { check(Engine.evaluate(normal.copy(stations=normal.stations.map{if(it.id=="A") it.copy(id="A\n") else it},legs=emptyList())).primary==null) }
    test("invalid station names and connector records") { for(bad in listOf(normal.stations[0].copy(name="A\n"),normal.stations[0].copy(chargers=listOf(Charger("x","INVALID",Status.AVAILABLE,1,10000,9999))))) { val r=Engine.evaluate(normal.copy(stations=listOf(bad)+normal.stations.drop(1))); check(r.excluded["A"]=="INVALID_STATION") } }
    test("invalid operating window") { val r=Engine.evaluate(normal.copy(stations=normal.stations.map{if(it.id=="A")it.copy(closesInMinutes=Int.MAX_VALUE) else it})); check(r.excluded["A"]=="INVALID_OPERATING_WINDOW") }
    test("oversized inputs rejected before state copying") { val big=normal.copy(stations=List(201){normal.stations[0]}); check(Engine.evaluate(big).primary==null); check(DecisionState.accept(State(),Snapshot(1,big)).event==Update.INVALID) }
    test("immutable snapshots and results") { val a=DecisionState.accept(State(),Snapshot(1,normal)); check(runCatching{(a.snapshot!!.scenario.stations as MutableList).clear()}.isFailure); check(runCatching{(a.result!!.ranked as MutableList).clear()}.isFailure); check(runCatching{(a.snapshot!!.scenario.stations[0].chargers as MutableList).clear()}.isFailure); check(runCatching{(a.result!!.excluded as MutableMap).clear()}.isFailure); check(a.proposedId=="A") }
    test("direct result unaffected by caller mutation") { val mutable=normal.stations[0].chargers.toMutableList(); val r=Engine.evaluate(normal.copy(stations=listOf(normal.stations[0].copy(chargers=mutable))+normal.stations.drop(1))); mutable.clear(); check(r.primary!!.station.chargers.size==4) }
    test("timestamp invalid clock even for direct call") { val c=normal.stations[0].chargers[0]; check(!Engine.fresh(c,Long.MAX_VALUE)); check(!Engine.fresh(c,-1)) }
    test("deterministic seeded permutations and nonfinite inputs") { val rng=kotlin.random.Random(20261202); repeat(250) { val soc=rng.nextInt(101).toDouble(); val fixture=MockProvider.get(soc,Event.values()[rng.nextInt(Event.values().size)]); val expected=Engine.evaluate(fixture); val actual=Engine.evaluate(fixture.copy(stations=fixture.stations.shuffled(rng),legs=fixture.legs.shuffled(rng))); check(actual==expected) }; for(x in listOf(Double.NaN,Double.NEGATIVE_INFINITY,Double.POSITIVE_INFINITY,-1.0,101.0)) check(Engine.evaluate(MockProvider.get(x,Event.NORMAL)).primary==null) }
    test("600 independent integer fixture reference comparisons") { referenceChecks() }
    test("continuous reserve threshold neighborhoods") {
        for (i in 0..100) {
            val threshold=16.0+i*0.001
            val below=Engine.evaluate(MockProvider.get(threshold-0.101,Event.NORMAL))
            val at=Engine.evaluate(MockProvider.get(threshold,Event.NORMAL))
            check(below.ranked.none { it.station.id=="A" })
            check(at.ranked.any { it.station.id=="A" })
        }
    }
    test("nonfinite vehicle fields independently rejected") {
        for (x in listOf(Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY)) {
            for (v in listOf(Vehicle(x),Vehicle(32.0,capacity=x),Vehicle(32.0,efficiency=x),Vehicle(32.0,reserve=x),Vehicle(32.0,multiplier=x))) {
                check(Engine.evaluate(normal.copy(vehicle=v)).primary==null)
            }
        }
    }
    test("state revision exhaustion does not wrap silently") {
        val a=DecisionState.accept(State(),Snapshot(Long.MAX_VALUE,normal))
        check(a.event==Update.APPLIED)
        val b=DecisionState.accept(a,Snapshot(0,normal))
        check(b.event==Update.STALE && b.snapshot==a.snapshot)
    }
    test("preview cleared on conflict and invalid update") {
        val a=DecisionState.preview(DecisionState.accept(State(),Snapshot(5,normal)),5,"A")
        check(a.previewId=="A")
        for(incoming in listOf(Snapshot(4,normal),Snapshot(5,normal.copy(network=false)),Snapshot(-1,normal))) {
            val b=DecisionState.accept(a,incoming)
            check(b.previewId==null && b.result==a.result)
            check(DecisionState.preview(b,5,"A").previewId==null)
        }
        check(DecisionState.clearPreview(a).previewId==null)
    }
    test("sparse directed graph remains order invariant") {
        val r=Engine.evaluate(normal.copy(legs=normal.legs.reversed()))
        check(r==Engine.evaluate(normal))
    }
    test("dense directed graph stress fixture") {
        val stations=(0 until 200).map { i ->
            val id="S$i"
            Station(id,id,3.0,5,"CCS",true,Status.AVAILABLE,1,2,1440,listOf(Charger("$id-1","CCS",Status.AVAILABLE,1,10000,9999),Charger("$id-2","CCS",Status.AVAILABLE,1,10000,9999)))
        }
        val edges=stations.flatMap { a -> stations.filter { it.id!=a.id }.map { b->Leg(a.id,b.id,3.0,5) } }
        val r=Engine.evaluate(Scenario(Vehicle(32.0),stations,edges))
        check(edges.size==39800 && r.ranked.size==200 && r.ranked.all { it.fallback!=null })
        check(r==Engine.evaluate(Scenario(Vehicle(32.0),stations.reversed(),edges.reversed())))
    }
    test("comparative fixture study invariants") {
        val a=ComparisonLab.run(); check(a==ComparisonLab.run()); check(a.cases==1212)
        check(a.nearest.selected+a.nearest.noCandidate==a.cases)
        check(a.nearest.selected==a.fallbackAware.selected)
        check(a.nearest.fallback<=a.fallbackAware.fallback && a.fallbackAware.fallback<=a.fallbackAware.selected)
        check(a.changed in 0..a.nearest.selected)
        val (nearest,aware)=ComparisonLab.asymmetricExample()
        check(nearest.station.id=="A" && nearest.fallback==null && aware.station.id=="B" && aware.fallback?.station?.id=="A")
    }
    test("presentation current snapshot and preview") {
        val state=DecisionState.accept(State(),Snapshot(8,normal))
        val a=LabPresentation.project(state,8,normal,false)!!
        check(a.proposal?.station?.id=="A" && a.nearest?.station?.id=="A" && a.previewId==null)
        val preview=DecisionState.preview(state,8,"A")
        check(LabPresentation.project(preview,8,normal,false)?.previewId=="A")
        check(LabPresentation.project(preview.copy(previewId="B"),8,normal,false)?.previewId==null)
        check(LabPresentation.project(state.copy(proposedId="missing"),8,normal,false)==null)
    }
    test("presentation hides restricted or stale data") {
        val state=DecisionState.accept(State(),Snapshot(8,normal))
        check(LabPresentation.project(state,8,normal,true)==null)
        check(LabPresentation.project(state,9,normal,false)==null)
        check(LabPresentation.project(state,8,normal.copy(network=false),false)==null)
        for(event in listOf(Update.INVALID,Update.STALE,Update.CONFLICT))
            check(LabPresentation.project(state.copy(event=event),8,normal,false)==null)
        check(LabPresentation.project(state.copy(result=state.result!!.copy(source="REAL")),8,normal,false)==null)
    }
    test("presentation comparison distinguishes asymmetric fixture") {
        val s=normal.copy(legs=listOf(Leg("B","A",12.0)))
        val a=LabPresentation.project(DecisionState.accept(State(),Snapshot(0,s)),0,s,false)!!
        check(a.nearest?.station?.id=="A" && a.proposal?.station?.id=="B")
        check(a.nearest?.fallback==null && a.proposal?.fallback?.station?.id=="A")
    }
    test("presentation empty result and duplicate update") {
        val s=normal.copy(network=false)
        val state=DecisionState.accept(State(),Snapshot(3,s))
        val view=LabPresentation.project(state,3,s,false)!!
        check(view.proposal==null && view.nearest==null && view.result.warning!=null)
        check(LabPresentation.project(DecisionState.accept(state,Snapshot(3,s)),3,s,false)==view)
    }
    println("ALL $count CORE CHECK GROUPS PASSED")
}
