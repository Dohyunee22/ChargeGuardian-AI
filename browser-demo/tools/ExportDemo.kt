package com.chargeguardian.core

/** Export exact outputs for integer SoC values and all fixed r3 fixtures. */
object ExportDemo {
    private fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""
    private fun candidate(c: Candidate): String {
        val f = c.fallback?.let { """{"id":${q(it.station.id)},"arrival":${it.arrival},"km":${it.distance},"minutes":${it.minutes},"risk":${q(it.risk.name)}}""" } ?: "null"
        return """{"id":${q(c.station.id)},"arrival":${c.arrival},"km":${c.station.distance},"minutes":${c.station.minutes},"risk":${q(c.risk.name)},"reason":${q(c.reason)},"score":${c.score},"fallback":$f}"""
    }
    @JvmStatic fun main(args: Array<String>) {
        require(args.isEmpty())
        val events = Event.values().joinToString(",") { e ->
            val cases = (0..100).joinToString(",") { soc ->
                val fixture = MockProvider.get(soc.toDouble(), e)
                val r = Engine.evaluate(fixture)
                val nearest = r.ranked.minWithOrNull(compareBy<Candidate>{it.station.distance}.thenBy{it.station.id})?.station?.id
                val ranked = r.ranked.joinToString(",") { candidate(it) }
                val excluded = r.excluded.entries.joinToString(",") { q(it.key)+":"+q(it.value) }
                """{"ranked":[$ranked],"excluded":{$excluded},"warning":${r.warning?.let{q(it)} ?: "null"},"nearest":${nearest?.let{q(it)} ?: "null"}}"""
            }
            """${q(e.name)}:{"title":${q(e.title)},"cases":[$cases]}"""
        }
        println("""{"source":"SIMULATION","core":"0.4.0","events":{$events}}""")
    }
}
