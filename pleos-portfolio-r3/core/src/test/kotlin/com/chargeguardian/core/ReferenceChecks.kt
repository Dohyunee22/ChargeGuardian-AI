package com.chargeguardian.core

import kotlin.random.Random
import kotlin.math.abs

/** Independent enumerator on deliberately restricted integer synthetic fixtures. */
fun referenceChecks() {
    val rng=Random(1032026)
    repeat(600) { case ->
        val soc=rng.nextInt(101)
        val count=rng.nextInt(2,9)
        val now=10000L
        val stations=(0 until count).map { i ->
            val id="S$i"
            val distance=3*rng.nextInt(0,41)
            val minutes=rng.nextInt(1,61)
            val open=rng.nextInt(4)!=0
            val closes=rng.nextInt(1,121)
            val n=rng.nextInt(1,5)
            val chargers=(0 until n).map { j ->
                val connector=if(rng.nextInt(4)==0) "AC" else "CCS"
                val status=Status.values()[rng.nextInt(Status.values().size)]
                val observed=if(rng.nextInt(3)==0) now-901 else now-60
                Charger("$id-$j",connector,status,1,now,observed)
            }
            Station(id,id,distance.toDouble(),minutes,"CCS",open,Status.UNKNOWN,null,n,closes,chargers)
        }
        val legs=stations.flatMap { a -> stations.filter { b -> a.id!=b.id && rng.nextBoolean() }.map { b -> Leg(a.id,b.id,(3*rng.nextInt(0,41)).toDouble(),rng.nextInt(1,61)) } }
        val fixture=Scenario(Vehicle(soc.toDouble()),stations,legs,now=now)
        fun units(s:Station)=s.chargers.count{it.connector=="CCS" && it.status==Status.AVAILABLE && it.observedAt==now-60}
        fun access(s:Station,t:Int)=s.open==true && t<s.closesInMinutes!! && units(s)>0
        fun grade(s:Station,t:Int)=if(units(s)>1 && t<30) Risk.LOW else Risk.MODERATE
        data class RefAlt(val id:String,val soc:Int,val risk:Risk,val time:Int)
        data class Ref(val id:String,val soc:Int,val risk:Risk,val score:Double,val fallback:RefAlt?)
        val expected=mutableListOf<Ref>()
        for(a in stations) {
            val remaining=soc-a.distance.toInt()/3
            if(remaining<10 || !access(a,a.minutes)) continue
            val alternatives=mutableListOf<RefAlt>()
            for(edge in legs) {
                if(edge.from!=a.id) continue
                val b=stations.single{it.id==edge.to}
                val eta=a.minutes+edge.minutes
                val rem=remaining-edge.km.toInt()/3
                if(rem>=10 && access(b,eta)) alternatives.add(RefAlt(b.id,rem,grade(b,eta),edge.minutes))
            }
            val alt=alternatives.minWithOrNull(compareBy<RefAlt>{it.risk.ordinal}.thenBy{it.time}.thenByDescending{it.soc}.thenBy{it.id})
            val r=grade(a,a.minutes)
            val score=a.minutes/60.0+(100-remaining)/100.0+(if(r==Risk.MODERATE) 0.25 else 0.0)
            expected.add(Ref(a.id,remaining,r,score,alt))
        }
        expected.sortWith(compareBy<Ref>{it.fallback==null}.thenBy{it.risk.ordinal}.thenBy{it.score}.thenBy{it.id})
        val actual=Engine.evaluate(fixture)
        check(actual.ranked.map{it.station.id}==expected.map{it.id}) { "Reference candidate mismatch, case $case" }
        check(actual.excluded.keys==stations.map{it.id}.toSet()-expected.map{it.id}.toSet())
        actual.ranked.zip(expected).forEach { (a,e) ->
            check(abs(a.arrival-e.soc)<1e-9 && a.risk==e.risk && abs(a.score-e.score)<1e-9)
            check(a.fallback?.station?.id==e.fallback?.id)
            if(e.fallback!=null) { val f=a.fallback!!; check(abs(f.arrival-e.fallback.soc)<1e-9 && f.risk==e.fallback.risk && f.minutes==e.fallback.time) }
        }
    }
}
