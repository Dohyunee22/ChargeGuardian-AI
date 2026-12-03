package com.chargeguardian.mobile

import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection
import java.io.ByteArrayOutputStream
import java.time.Instant

/** Public city-centre presets; no GPS, address, vehicle identifiers, or telemetry. */
enum class Region(val label: String, val lat: Double, val lon: Double) {
    SEOUL("서울 시청 일대",37.5665,126.9780), SUWON("수원 시청 일대",37.2636,127.0286),
    DAEJEON("대전 시청 일대",36.3504,127.3845), BUSAN("부산 시청 일대",35.1796,129.0756),
    INCHEON("인천 시청 일대",37.4563,126.7052), DAEGU("대구 시청 일대",35.8714,128.6014),
    GWANGJU("광주 시청 일대",35.1595,126.8526), JEJU("제주 시청 일대",33.4996,126.5312);
}
data class DirectoryEntry(val id: String, val name: String, val operator: String?, val access: String?, val hours: String?, val address: String?, val tags: Map<String,String>)
data class Directory(val entries: List<DirectoryEntry>, val fetchedAt: String, val databaseAt: String?)
data class Weather(val temperature: Double, val wind: Double, val precipitation: Double, val modelTime: String)
object OnlineDirectory {
    private const val LIMIT=2_000_000
    private fun get(url: URL): JSONObject {
        val con=url.openConnection() as HttpsURLConnection
        con.connectTimeout=10_000; con.readTimeout=15_000; con.instanceFollowRedirects=false
        con.setRequestProperty("Accept","application/json")
        con.setRequestProperty("User-Agent","ChargeGuardian-Mobile-Lab/1.0 (manual educational queries)")
        try {
            if(con.responseCode!=200) throw IllegalStateException("HTTP ${con.responseCode}")
            val declared=con.contentLengthLong
            require(declared<=LIMIT) { "Response exceeds limit" }
            val raw=ByteArrayOutputStream()
            con.inputStream.use { stream ->
                val buf=ByteArray(8192); var n=stream.read(buf)
                while(n!=-1) { require(raw.size()+n<=LIMIT){"Response exceeds limit"}; raw.write(buf,0,n); n=stream.read(buf) }
            }
            return JSONObject(raw.toString("UTF-8"))
        } finally { con.disconnect() }
    }
    private fun clean(s:String?):String?=s?.replace(Regex("[\\p{Cc}\\p{Cf}]")," ")?.trim()?.take(120)?.takeIf{it.isNotEmpty()}
    fun stations(region:Region):Directory {
        // Search only a public 2 km city-centre circle. No origin or road route is inferred.
        val query="[out:json][timeout:15];nwr[amenity=charging_station](around:2000,${region.lat},${region.lon});out tags 150;"
        val body=get(URL("https://overpass-api.de/api/interpreter?data="+URLEncoder.encode(query,"UTF-8")))
        require(!body.has("remark")){"Incomplete upstream response"}
        val elements=body.getJSONArray("elements")
        require(elements.length()<=150){"Unexpected response size"}
        val entries=linkedMapOf<String,DirectoryEntry>()
        for(i in 0 until elements.length()) {
            val item=elements.getJSONObject(i); val kind=item.getString("type"); val id=item.getLong("id")
            require(kind in setOf("node","way","relation") && id>0)
            val key="$kind/$id"; val tags=item.optJSONObject("tags")?:continue
            if(tags.optString("amenity")!="charging_station") continue
            val sockets=tags.keys().asSequence().filter { it in setOf("socket:type1_combo","socket:type2_combo","socket:type1","socket:type2") }.associateWith { tags.optString(it) }
            fun label(k:String)=clean(tags.optString(k,""))
            val value=DirectoryEntry(key,label("name:ko")?:label("name")?:"이름 미등록 충전시설",label("operator"),label("access"),label("opening_hours"), label("addr:full") ?: listOfNotNull(label("addr:city"),label("addr:street"),label("addr:housenumber")).joinToString(" ").takeIf{it.isNotBlank()},sockets)
            if(entries.put(key,value)!=null) throw IllegalStateException("Duplicate map identity")
        }
        return Directory(entries.values.sortedWith(compareBy<DirectoryEntry>{it.name}.thenBy{it.id}),Instant.now().toString(),clean(body.optJSONObject("osm3s")?.optString("timestamp_osm_base")))
    }
    fun weather(region:Region):Weather {
        val current=get(URL("https://api.open-meteo.com/v1/forecast?latitude=${region.lat}&longitude=${region.lon}&current=temperature_2m,wind_speed_10m,precipitation&timezone=Asia%2FSeoul")).getJSONObject("current")
        fun number(k:String,range:ClosedFloatingPointRange<Double>):Double=current.getDouble(k).also{require(it.isFinite() && it in range)}
        return Weather(number("temperature_2m",-100.0..70.0),number("wind_speed_10m",0.0..500.0),number("precipitation",0.0..1000.0),clean(current.getString("time"))?:error("Missing model time"))
    }
}
