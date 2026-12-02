package com.chargeguardian.core

/** Offline fixture comparison only. No real routes, station observations or recommendations. */
object ComparisonLab {
    data class Counts(val selected: Int, val fallback: Int, val noCandidate: Int)
    data class Summary(val cases: Int, val nearest: Counts, val fallbackAware: Counts, val changed: Int)
    fun run(): Summary {
        var cases=0; var eligible=0; var nearWith=0; var awareWith=0; var changed=0
        for(event in Event.values()) for(soc in 0..100) {
            val result=Engine.evaluate(MockProvider.get(soc.toDouble(),event))
            val nearest=result.ranked.minWithOrNull(compareBy<Candidate>{it.station.distance}.thenBy{it.station.id})
            val aware=result.primary
            cases++
            check((nearest==null)==(aware==null))
            if(nearest!=null && aware!=null) {
                eligible++
                if(nearest.fallback!=null) nearWith++
                if(aware.fallback!=null) awareWith++
                if(nearest.station.id!=aware.station.id) changed++
                check(nearest.fallback==null || aware.fallback!=null)
            }
        }
        return Summary(cases,Counts(eligible,nearWith,cases-eligible),Counts(eligible,awareWith,cases-eligible),changed)
    }
    // Constructed counterexample, explicitly separate from the fixed event grid.
    fun asymmetricExample(): Pair<Candidate,Candidate> {
        val fixture=MockProvider.get(32.0,Event.NORMAL).copy(legs=listOf(Leg("B","A",12.0)))
        val r=Engine.evaluate(fixture)
        return r.ranked.minWithOrNull(compareBy<Candidate>{it.station.distance}.thenBy{it.station.id})!! to r.primary!!
    }
    @JvmStatic fun main(args: Array<String>) {
        require(args.isEmpty())
        val r=run()
        println("SYNTHETIC FIXTURE COMPARISON ONLY")
        println("cases=${r.cases}, changed_choice=${r.changed}")
        println("nearest_eligible=${r.nearest}")
        println("fallback_aware=${r.fallbackAware}")
        val (nearest, aware)=asymmetricExample()
        println("constructed_asymmetric_example: nearest=${nearest.station.id}, fallback=${nearest.fallback?.station?.id ?: "none"}; aware=${aware.station.id}, fallback=${aware.fallback?.station?.id ?: "none"}")
        println("Both methods share eligibility constraints; no empirical success rate or real-driving result.")
    }
}
