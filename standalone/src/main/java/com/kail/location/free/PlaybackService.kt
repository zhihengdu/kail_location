package com.kail.location.free

import android.Manifest
import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationManager.GPS_PROVIDER
import android.location.provider.ProviderProperties
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import androidx.core.location.LocationManagerCompat
import com.kail.location.R

private const val CHANNEL = "gps_test"
private const val START = "start"
private const val STOP = "stop"

data class Playback(val route: Route? = null, val fix: Fix? = null, val status: Int = R.string.idle)

enum class Requirement(val label: Int) {
    LOCATION(R.string.need_location), NOTIFICATIONS(R.string.need_notifications),
    GPS(R.string.need_gps), MOCK(R.string.need_mock),
}

@Suppress("DEPRECATION") // checkOpNoThrow is available throughout the supported API range.
fun Context.missingRequirement(): Requirement? {
    if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        return Requirement.LOCATION
    }
    val notifications = getSystemService(NotificationManager::class.java)!!
    if (!notifications.areNotificationsEnabled() ||
        notifications.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) {
        return Requirement.NOTIFICATIONS
    }
    if (!LocationManagerCompat.isLocationEnabled(getSystemService(LocationManager::class.java)!!)) {
        return Requirement.GPS
    }
    val ops = getSystemService(AppOpsManager::class.java)!!
    if (ops.checkOpNoThrow(AppOpsManager.OPSTR_MOCK_LOCATION, Process.myUid(), packageName) != AppOpsManager.MODE_ALLOWED) {
        return Requirement.MOCK
    }
    return null
}

class PlaybackService : Service() {
    private val app get() = application as FreeApplication
    private val locations by lazy { getSystemService(LocationManager::class.java)!! }
    private val handler = Handler(Looper.getMainLooper())
    private var installed = false
    private lateinit var timeline: Timeline
    private var startedAt = 0L

    companion object {
        // Only an explicit action in the visible activity can provide a route. No persisted
        // session, exported start intent, automatic restart, or coordinates in notifications.
        fun start(context: Context, route: Route) {
            val state = (context.applicationContext as FreeApplication).playback
            if (state.value.route != null) return
            try {
                val missing = context.missingRequirement()
                if (missing != null) {
                    state.value = Playback(status = missing.label)
                    return
                }
                state.value = Playback(route, status = R.string.starting)
                context.startForegroundService(Intent(context, PlaybackService::class.java).setAction(START))
            } catch (_: RuntimeException) {
                state.value = Playback(status = R.string.playback_error)
            }
        }
    }

    override fun onBind(intent: Intent?) = null

    @Suppress("DEPRECATION") // The public provider overload shared by API 27 and newer.
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val route = app.playback.value.route
        if (intent?.action != START || route == null) {
            finish(R.string.stopped)
        } else if (!installed) {
            try {
                startForeground(1, notification())
                val missing = missingRequirement()
                if (missing != null) {
                    finish(missing.label)
                    return START_NOT_STICKY
                }
                timeline = Timeline(route)
                locations.addTestProvider(GPS_PROVIDER, false, true, false, false, false, true, true,
                    ProviderProperties.POWER_USAGE_LOW, ProviderProperties.ACCURACY_FINE)
                installed = true
                locations.setTestProviderEnabled(GPS_PROVIDER, true)
                startedAt = SystemClock.elapsedRealtime()
                tick()
            } catch (_: RuntimeException) {
                finish(R.string.playback_error)
            }
        }
        return START_NOT_STICKY
    }

    private fun tick() {
        try {
            val missing = missingRequirement()
            if (missing != null) return finish(missing.label)
            val current = app.playback.value
            val route = current.route ?: return finish(R.string.stopped)
            val fix = timeline.at(SystemClock.elapsedRealtime() - startedAt)
            locations.setTestProviderLocation(GPS_PROVIDER, Location(GPS_PROVIDER).apply {
                latitude = fix.point.lat
                longitude = fix.point.lon
                accuracy = 5f
                speed = fix.speed
                bearing = fix.bearing
                time = System.currentTimeMillis()
                elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            })
            if (current.fix == null) app.editHistory { save(route) }
            app.playback.value = Playback(route, fix, R.string.playing)
            handler.postDelayed({ if (fix.finished) finish(R.string.completed) else tick() }, 500L)
        } catch (_: RuntimeException) {
            finish(R.string.playback_error)
        }
    }

    private fun cleanup(reason: Int) {
        handler.removeCallbacksAndMessages(null)
        var status = reason
        if (installed) {
            installed = false
            try {
                locations.removeTestProvider(GPS_PROVIDER)
            } catch (_: RuntimeException) {
                status = R.string.cleanup_error
            }
        }
        app.playback.value = Playback(status = status)
    }

    private fun finish(reason: Int) {
        cleanup(reason)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (installed) cleanup(R.string.stopped)
        super.onDestroy()
    }

    private fun notification(): Notification {
        getSystemService(NotificationManager::class.java)!!.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.channel), NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 0, Intent(this, PlaybackService::class.java)
            .setAction(STOP), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle(getString(R.string.playing))
            .setContentText(getString(R.string.notice))
            .setContentIntent(open)
            .setOngoing(true)
            .apply { if (Build.VERSION.SDK_INT >= 31) setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE) }
            .addAction(Notification.Action.Builder(null, getString(R.string.stop), stop).build())
            .build()
    }
}
