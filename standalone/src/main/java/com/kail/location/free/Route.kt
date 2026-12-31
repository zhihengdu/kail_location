package com.kail.location.free

import com.kail.location.geo.GeoMath
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

const val MAX_POINTS = 500
const val MAX_NAME = 60
const val DEFAULT_SPEED = 1.4

data class Point(val lat: Double, val lon: Double, val waitSeconds: Int = 0) {
    init {
        require(lat in -90.0..90.0 && lon in -180.0..180.0 && waitSeconds in 0..86400)
    }
}

data class Route(val name: String, val points: List<Point>, val speed: Double = DEFAULT_SPEED, val loop: Boolean = false) {
    init {
        require(name.length <= MAX_NAME && points.size in 1..MAX_POINTS && speed in 0.1..100.0)
    }

    fun coordinates() = points.joinToString("\n") {
        "${it.lat}, ${it.lon}" + if (it.waitSeconds != 0) ", ${it.waitSeconds}" else ""
    }

    companion object {
        fun parse(name: String, coordinates: String, speed: String, loop: Boolean): Route {
            val points = mutableListOf<Point>()
            coordinates.lineSequence().forEachIndexed { index, line ->
                if (line.isBlank()) return@forEachIndexed
                if (points.size == MAX_POINTS) throw InputError.Limit()
                val parts = line.replace('，', ',').split(',').map(String::trim)
                try {
                    require(parts.size in 2..3)
                    points.add(Point(parts[0].toDouble(), parts[1].toDouble(), parts.getOrNull(2)?.toInt() ?: 0))
                } catch (_: IllegalArgumentException) {
                    throw InputError.Coordinate(index + 1)
                }
            }
            if (points.isEmpty()) throw InputError.Empty()
            val mps = speed.trim().replace(',', '.').toDoubleOrNull()
            if (mps == null || mps !in 0.1..100.0) throw InputError.Speed()
            return Route(name.trim(), points, mps, loop)
        }
    }
}

sealed class InputError : IllegalArgumentException() {
    class Empty : InputError()
    class Limit : InputError()
    class Coordinate(val line: Int) : InputError()
    class Speed : InputError()
}

data class Fix(val point: Point, val speed: Float = 0f, val bearing: Float = 0f, val finished: Boolean = false)

// Elapsed time, not the tick count, drives playback. A delayed tick can span several legs.
class Timeline(private val route: Route) {
    private class Leg(val from: Point, val to: Point, speed: Double) {
        val deltaLon = (to.lon - from.lon + 540.0) % 360.0 - 180.0
        val bearing = (GeoMath.bearingDegrees(from.lon, from.lat, to.lon, to.lat) + 360f) % 360f
        val duration: Double

        init {
            val lat = sin(Math.toRadians(to.lat - from.lat) / 2)
            val lon = sin(Math.toRadians(deltaLon) / 2)
            val a = lat * lat + cos(Math.toRadians(from.lat)) * cos(Math.toRadians(to.lat)) * lon * lon
            duration = 2 * 6371000 * asin(sqrt(a.coerceIn(0.0, 1.0))) / speed
        }

        fun interpolate(fraction: Double) = Point(
            from.lat + (to.lat - from.lat) * fraction,
            (from.lon + deltaLon * fraction + 540.0) % 360.0 - 180.0,
        )
    }

    private val legs = route.points.zipWithNext { from, to -> Leg(from, to, route.speed) }
    val duration = legs.sumOf { it.duration } + route.points.sumOf { it.waitSeconds }

    fun at(elapsedMillis: Long): Fix {
        if (legs.isEmpty()) return Fix(route.points.first())
        var seconds = elapsedMillis.coerceAtLeast(0) / 1000.0
        if (route.loop && duration > 0) seconds %= duration
        for (leg in legs) {
            seconds -= leg.from.waitSeconds
            if (seconds < 0) return Fix(leg.from)
            // Skip coincident points, without dividing by zero or spinning on an empty loop.
            if (seconds < leg.duration) {
                return Fix(leg.interpolate(seconds / leg.duration), route.speed.toFloat(), leg.bearing)
            }
            seconds -= leg.duration
        }
        val last = route.points.last()
        return Fix(last, finished = seconds >= last.waitSeconds)
    }
}
