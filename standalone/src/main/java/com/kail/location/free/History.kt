package com.kail.location.free

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

data class Entry(val route: Route, val favorite: Boolean = false)

// The caller serializes all reads and edits. Never overwrite an unreadable history file.
class History(private val file: File) {
    fun read(): List<Entry> {
        if (!file.exists()) return emptyList()
        val array = JSONArray(file.readText())
        return List(array.length()) { i ->
            val json = array.getJSONObject(i)
            val route = Route.parse(json.getString("name"), json.getString("coordinates"),
                json.getString("speed"), json.getBoolean("loop"))
            Entry(route, json.getBoolean("favorite"))
        }
    }

    fun save(route: Route): List<Entry> {
        val current = read()
        val entry = current.find { it.route == route } ?: Entry(route)
        val next = (current - entry).toMutableList()
        if (next.size >= 100) {
            val oldest = next.indexOfLast { !it.favorite }
            if (oldest < 0) throw Full()
            next.removeAt(oldest)
        }
        return write(listOf(entry) + next)
    }

    class Full : Exception()

    fun toggle(route: Route) = write(read().map { if (it.route == route) it.copy(favorite = !it.favorite) else it })
    fun delete(route: Route) = write(read().filterNot { it.route == route })

    private fun write(entries: List<Entry>): List<Entry> {
        val json = JSONArray()
        for ((route, favorite) in entries) {
            json.put(JSONObject().put("name", route.name).put("coordinates", route.coordinates())
                .put("speed", route.speed.toString()).put("loop", route.loop).put("favorite", favorite))
        }
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeText(json.toString())
        Files.move(temp.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        return entries
    }
}
