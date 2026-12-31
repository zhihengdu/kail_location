package com.kail.location.free

import org.junit.Assert.*
import org.junit.Test

class RouteTest {
    private val origin = Point(0.0, 0.0)
    private val east = Point(0.0, 0.001)

    @Test fun parseAndEditRoundTrip() {
        val route = Route.parse(" 试验 ", "-90， 180, 86400\n\n90, -180\r\n0, 0", "1,5", true)
        assertEquals("试验", route.name)
        assertEquals(1.5, route.speed, 0.0)
        assertEquals(listOf(Point(-90.0, 180.0, 86400), Point(90.0, -180.0), origin), route.points)
        assertEquals(route, Route.parse(route.name, route.coordinates(), "1.5", true))
    }

    @Test fun rejectMalformedCoordinatesWithLineNumbers() {
        for (bad in listOf("1", "NaN,0", "1,Infinity", "91,0", "0,-181", "1,", "1,2,", "1,2,-1",
            "1,2,0.5", "1,2,86401", "1,2,0,3")) {
            val error = assertThrows(InputError.Coordinate::class.java) {
                Route.parse("", "\n1,2\n$bad", "1", false)
            }
            assertEquals(3, error.line)
        }
    }

    @Test fun sizeAndSpeedLimits() {
        assertThrows(InputError.Empty::class.java) { Route.parse("", "\n ", "1", false) }
        val many = "1,2\n".repeat(MAX_POINTS)
        assertEquals(MAX_POINTS, Route.parse("", many, "0.1", false).points.size)
        assertThrows(InputError.Limit::class.java) { Route.parse("", many + "0,0", "100", false) }
        for (bad in listOf("", "0", "-1", "0.01", "NaN", "Infinity", "101")) {
            assertThrows(InputError.Speed::class.java) { Route.parse("", "0,0", bad, false) }
        }
    }

    @Test fun fixedPositionNeverAutoFinishes() {
        val track = Timeline(Route("", listOf(origin)))
        assertEquals(Fix(origin), track.at(Long.MAX_VALUE))
    }

    @Test fun waitsAndArrivesRegardlessOfSkippedTicks() {
        val start = origin.copy(waitSeconds = 2)
        val end = east.copy(waitSeconds = 1)
        val track = Timeline(Route("", listOf(start, end), 10.0))
        assertEquals(14.1195, track.duration, 0.001)
        assertEquals(Fix(start), track.at(1999))
        val moving = track.at(7560)
        assertEquals(0.0005, moving.point.lon, 0.000001)
        assertEquals(10f, moving.speed)
        assertEquals(90f, moving.bearing)
        assertEquals(Fix(end), track.at(14000))
        assertEquals(Fix(end, finished = true), track.at(15000))
    }

    @Test fun loopsAndRepeatedPointsAreBounded() {
        val same = Route("", listOf(origin, origin), loop = true)
        assertTrue(Timeline(same).at(0).finished)
        val waiting = origin.copy(waitSeconds = 1)
        val route = same.copy(points = listOf(waiting, origin, east), speed = 10.0)
        assertEquals(Fix(waiting), Timeline(route).at(12500))
        assertTrue(Timeline(route.copy(loop = false)).at(12500).finished)
    }

    @Test fun antimeridianTakesShortLeg() {
        val track = Timeline(Route("", listOf(Point(0.0, 179.999), Point(0.0, -179.999)), 10.0))
        assertEquals(22.239, track.duration, 0.001)
        assertTrue(kotlin.math.abs(track.at(11000).point.lon) > 179.9999)
        assertEquals(90f, track.at(11000).bearing)
    }
}
