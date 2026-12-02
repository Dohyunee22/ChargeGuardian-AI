package com.chargeguardian.core

/** Pure presentation projection for synthetic fixtures; rejected or restricted states expose no detail. */
data class LabView(val result: Result, val proposal: Candidate?, val nearest: Candidate?, val previewId: String?)
object LabPresentation {
    fun project(state: State, revision: Long, fixture: Scenario, restricted: Boolean): LabView? {
        if (restricted || revision < 0 || fixture.source != "SIMULATION") return null
        if (state.event != Update.APPLIED && state.event != Update.DUPLICATE) return null
        if (state.snapshot?.revision != revision || state.snapshot.scenario != fixture) return null
        val result = state.result ?: return null
        if (result.source != "SIMULATION") return null
        val proposal = result.ranked.firstOrNull { it.station.id == state.proposedId }
        if (result.ranked.isNotEmpty() && proposal == null) return null
        val nearest = result.ranked.minWithOrNull(compareBy<Candidate> { it.station.distance }.thenBy { it.station.id })
        val preview = state.previewId?.takeIf { it == proposal?.station?.id }
        return LabView(result, proposal, nearest, preview)
    }
}
