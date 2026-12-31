package com.kail.location.free

import org.json.JSONException
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HistoryTest {
    @get:Rule val temp = TemporaryFolder()
    private val file by lazy { File(temp.root, "history.json") }
    private val route = Route("步行 🧭", listOf(Point(1.0, 2.0), Point(3.5, 4.2, 4)), 2.0, true)

    @Test fun restartDedupFavoriteDelete() {
        val original = History(file)
        assertTrue(original.read().isEmpty())
        original.save(route)
        original.toggle(route)
        val other = route.copy(speed = 3.0)
        original.save(other)
        val reopened = History(file)
        assertEquals(listOf(Entry(other), Entry(route, true)), reopened.read())
        assertEquals(listOf(Entry(route, true), Entry(other)), reopened.save(route))
        assertEquals(listOf(Entry(route, true)), reopened.delete(other))
        assertEquals(listOf(Entry(route)), History(file).toggle(route))
    }

    @Test fun malformedFileIsNotOverwritten() {
        file.writeText("[not-json")
        assertThrows(JSONException::class.java) { History(file).save(route) }
        assertEquals("[not-json", file.readText())
    }

    @Test fun limitProtectsFavoritesEvenWhenFull() {
        val history = History(file)
        val entries = List(100) { route.copy(name = it.toString()) }
        for (item in entries) {
            history.save(item)
            if (item != entries[1]) history.toggle(item)
        }
        val updated = history.save(route)
        assertEquals(100, updated.size)
        assertFalse(updated.any { it.route == entries[1] })
        history.toggle(route)
        assertThrows(History.Full::class.java) { history.save(entries[1]) }
        assertTrue(history.read().all { it.favorite })
    }

    @Test fun previousRoutesUseApproximateWgs84AndKeepWait() {
        val record = legacyRoutes("""[{"startName":"A", "endName":"B", "isFavorite":true,
            "points":[{"lng":116.404,"lat":39.915,"wait":3},{"lng":116.405,"lat":39.916}]}]""").single()
        assertEquals("A → B", record.route.name)
        assertTrue(record.favorite)
        val first = record.route.points.first()
        assertEquals(39.9073, first.lat, 0.0001)
        assertEquals(116.3914, first.lon, 0.0001)
        assertEquals(3, first.waitSeconds)
        assertEquals(0, record.route.points.last().waitSeconds)
    }

    @Test fun invalidLegacyWaypointSkipsEntireRouteNotOtherRecords() {
        val valid = """{"lat":30, "lng":120}"""
        val records = legacyRoutes("""[{}, {"points":[${valid}]}, {"points":[${valid},{},${valid}]},
            {"points":[{"lat":0,"lng":1,"wait":-2}]}, {"points":[]}]""")
        assertEquals(1, records.single().route.points.size)
    }
}
