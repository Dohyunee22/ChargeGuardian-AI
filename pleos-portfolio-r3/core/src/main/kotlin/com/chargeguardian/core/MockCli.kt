package com.chargeguardian.core

/** Fixed fixture CLI for local backend parity. Only constants and numeric fields are serialized. */
object MockCli {
    private fun quote(s:String) = "\"" + s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r") + "\""
    @JvmStatic fun main(args:Array<String>) {
        require(args.size==2)
        val soc=args[0].toDouble()
        require(soc.isFinite() && soc in 0.0..100.0)
        val event=Event.valueOf(args[1])
        val r=Engine.evaluate(MockProvider.get(soc,event))
        val ranked=r.ranked.joinToString(",") { c ->
            val f=c.fallback?.let { "{\"id\":${quote(it.station.id)},\"arrival_soc\":${it.arrival},\"additional_km\":${it.distance},\"additional_minutes\":${it.minutes},\"risk\":${quote(it.risk.name)}}" } ?: "null"
            "{\"id\":${quote(c.station.id)},\"arrival_soc\":${c.arrival},\"risk\":${quote(c.risk.name)},\"reason\":${quote(c.reason)},\"score\":${c.score},\"fallback\":$f}"
        }
        val excluded=r.excluded.entries.joinToString(","){quote(it.key)+":"+quote(it.value)}
        println("{\"source\":\"SIMULATION\",\"ranked\":[$ranked],\"excluded\":{$excluded},\"warning\":${r.warning?.let{quote(it)} ?: "null"},\"event\":${quote(event.name)}}")
    }
}
