package com.kail.location.free

import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// saved_routes stores Baidu coordinates, not GPS coordinates. One bad waypoint invalidates
// the whole route: silently removing it would join two unrelated legs.
fun legacyRoutes(raw: String): List<Entry> {
    val array = JSONArray(raw)
    return buildList {
        for (index in array.length() - 1 downTo 0) {
            val item = array.optJSONObject(index) ?: continue
            val points = item.optJSONArray("points") ?: continue
            if (points.length() !in 1..MAX_POINTS) continue
            val converted = try {
                List(points.length()) {
                    val p = requireNotNull(points.optJSONObject(it))
                    val wait = if (p.has("wait")) p.optDouble("wait") else 0.0
                    require(wait.toInt().toDouble() == wait)
                    toWgs84(Point(p.optDouble("lat"), p.optDouble("lng"), wait.toInt()))
                }
            } catch (_: IllegalArgumentException) {
                continue
            }
            val name = listOf("startName", "endName").map { item.optString(it) }
                .filter { it.isNotBlank() && it != "null" }.joinToString(" → ").take(MAX_NAME)
            add(Entry(Route(name, converted), item.optBoolean("isFavorite")))
            if (size == 100) break
        }
    }
}

// Approximation adapted from upstream 7c5116a, utils/MapUtils.kt (GPL-3.0).
// Only the numeric BD-09 -> GCJ-02 -> WGS84 conversion; no map SDK.
private fun toWgs84(bd: Point): Point {
    val x = bd.lon - 0.0065
    val y = bd.lat - 0.006
    val scale = PI * 3000 / 180
    val z = sqrt(x * x + y * y) - 0.00002 * sin(y * scale)
    val theta = atan2(y, x) - 0.000003 * cos(x * scale)
    val lng = z * cos(theta)
    val lat = z * sin(theta)
    val a = 6378245.0
    val ee = 0.00669342162296594323
    val rad = Math.toRadians(lat)
    val magic = 1 - ee * sin(rad) * sin(rad)
    val dLat = transformLat(lng - 105, lat - 35) * 180 / (a * (1 - ee) / (magic * sqrt(magic)) * PI)
    val dLon = transformLon(lng - 105, lat - 35) * 180 / (a / sqrt(magic) * cos(rad) * PI)
    return Point(lat - dLat, lng - dLon, bd.waitSeconds)
}

private fun transformLat(lat: Double, lon: Double): Double {
    var ret = -100.0 + 2.0 * lat + 3.0 * lon + 0.2 * lon * lon + 0.1 * lat * lon + 0.2 * sqrt(abs(lat))
    ret += (20.0 * sin(6.0 * lat * PI) + 20.0 * sin(2.0 * lat * PI)) * 2.0 / 3.0
    ret += (20.0 * sin(lon * PI) + 40.0 * sin(lon / 3.0 * PI)) * 2.0 / 3.0
    ret += (160.0 * sin(lon / 12.0 * PI) + 320 * sin(lon * PI / 30.0)) * 2.0 / 3.0
    return ret
}

private fun transformLon(lat: Double, lon: Double): Double {
    var ret = 300.0 + lat + 2.0 * lon + 0.1 * lat * lat + 0.1 * lat * lon + 0.1 * sqrt(abs(lat))
    ret += (20.0 * sin(6.0 * lat * PI) + 20.0 * sin(2.0 * lat * PI)) * 2.0 / 3.0
    ret += (20.0 * sin(lat * PI) + 40.0 * sin(lat / 3.0 * PI)) * 2.0 / 3.0
    ret += (150.0 * sin(lat / 12.0 * PI) + 300.0 * sin(lat / 30.0 * PI)) * 2.0 / 3.0
    return ret
}
