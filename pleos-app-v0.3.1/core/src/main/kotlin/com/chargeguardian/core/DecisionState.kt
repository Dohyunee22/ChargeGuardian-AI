package com.chargeguardian.core

/** Session-local immutable reducer, not a vehicle control interface. */
data class Snapshot(val revision: Long, val scenario: Scenario)
enum class Update { APPLIED, DUPLICATE, STALE, CONFLICT, INVALID }
data class State(val snapshot: Snapshot? = null, val result: Result? = null, val proposedId: String? = null, val previewId: String? = null, val event: Update = Update.INVALID)
object DecisionState {
    fun accept(previous: State, incoming: Snapshot): State {
        if(incoming.revision<0 || incoming.scenario.source!="SIMULATION" || !Engine.bounded(incoming.scenario)) return previous.copy(event=Update.INVALID)
        val old=previous.snapshot
        if(old!=null && incoming.revision<old.revision) return previous.copy(event=Update.STALE)
        if(old!=null && incoming.revision==old.revision) return previous.copy(event=if(old==incoming) Update.DUPLICATE else Update.CONFLICT)
        // Copy nested lists before storing; no asynchronous UI-owned mutation.
        val safe=incoming.copy(scenario=Engine.frozen(incoming.scenario))
        val result=Engine.evaluate(safe.scenario)
        val best=result.primary
        val oldCandidate=result.ranked.firstOrNull{it.station.id==previous.proposedId}
        // Retain a valid previous proposal only for a small score change and same fallback/risk class.
        val proposal=if(best!=null && oldCandidate!=null && oldCandidate.risk==best.risk && (oldCandidate.fallback==null)==(best.fallback==null) && oldCandidate.score-best.score<0.10) oldCandidate else best
        return State(safe,result,proposal?.station?.id,null,Update.APPLIED)
    }
    fun preview(state: State, revision:Long, id:String): State {
        if(state.snapshot?.revision!=revision || state.proposedId!=id || state.result?.ranked?.none{it.station.id==id}!=false) return state
        return state.copy(previewId=id)
    }
}
