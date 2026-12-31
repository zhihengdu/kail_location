package com.kail.location.free

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import com.kail.location.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class FreeApplication : Application() {
    // The activity and foreground service share a process and one serialized history writer.
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    private val history by lazy { History(File(filesDir, "free-history-v1.json")) }
    val library = MutableStateFlow(Library())
    val playback = MutableStateFlow(Playback())

    override fun onCreate() {
        super.onCreate()
        editHistory { read() }
        io.launch {
            val locations = runCatching { legacyLocations() }
            val routes = runCatching {
                val prefs = getSharedPreferences("${packageName}_preferences", MODE_PRIVATE)
                legacyRoutes(prefs.getString("saved_routes", "[]") ?: "[]")
            }
            library.update { it.copy(locations = locations.getOrDefault(emptyList()),
                routes = routes.getOrDefault(emptyList()), legacyError = locations.isFailure || routes.isFailure) }
        }
    }

    fun editHistory(message: Int = 0, action: History.() -> List<Entry>) {
        io.launch {
            try {
                val entries = history.action().sortedByDescending { it.favorite }
                library.update { it.copy(entries = entries, message = message) }
            } catch (_: History.Full) {
                library.update { it.copy(message = R.string.history_full) }
            } catch (_: Exception) {
                library.update { it.copy(message = R.string.history_error) }
            }
        }
    }

    private fun legacyLocations(): List<Entry> {
        val file = getDatabasePath("HistoryLocation.db")
        if (!file.isFile) return emptyList()
        // Do not invoke the default corruption handler: it can delete the database.
        val db = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY) { }
        return db.use {
            it.rawQuery("""
                SELECT DB_COLUMN_LOCATION, DB_COLUMN_LATITUDE_WGS84, DB_COLUMN_LONGITUDE_WGS84,
                       DB_COLUMN_FAVORITE FROM HistoryLocation
                ORDER BY DB_COLUMN_FAVORITE DESC, DB_COLUMN_TIMESTAMP DESC LIMIT 100
            """, null).use { rows ->
                buildList {
                    while (rows.moveToNext()) {
                        val lat = rows.getString(1)?.toDoubleOrNull() ?: continue
                        val lon = rows.getString(2)?.toDoubleOrNull() ?: continue
                        if (lat !in -90.0..90.0 || lon !in -180.0..180.0) continue
                        val route = Route(rows.getString(0).orEmpty().take(MAX_NAME), listOf(Point(lat, lon)))
                        add(Entry(route, rows.getInt(3) != 0))
                    }
                }
            }
        }
    }
}

data class Library(
    val entries: List<Entry> = emptyList(),
    val locations: List<Entry> = emptyList(),
    val routes: List<Entry> = emptyList(),
    val legacyError: Boolean = false,
    val message: Int = 0,
)
