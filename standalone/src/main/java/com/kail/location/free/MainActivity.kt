package com.kail.location.free

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kail.location.R
import com.kail.location.views.theme.DarkBlueAlt
import com.kail.location.views.theme.LightBlueAlt
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = LightBlueAlt)
                else lightColorScheme(primary = DarkBlueAlt)
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize()) { Home(application as FreeApplication) }
            }
        }
    }
}

@Composable
private fun Home(app: FreeApplication) {
    val playback by app.playback.collectAsStateWithLifecycle()
    val library by app.library.collectAsStateWithLifecycle()
    val active = playback.route != null
    val context = LocalContext.current
    var inHistory by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf(playback.route?.name.orEmpty()) }
    var coords by rememberSaveable { mutableStateOf(playback.route?.coordinates().orEmpty()) }
    var speed by rememberSaveable { mutableStateOf((playback.route?.speed ?: DEFAULT_SPEED).toString()) }
    var loop by rememberSaveable { mutableStateOf(playback.route?.loop ?: false) }
    var error by remember { mutableStateOf("") }

    fun submit(play: Boolean) {
        try {
            val route = Route.parse(name, coords, speed, loop)
            error = ""
            if (play) PlaybackService.start(context, route) else app.editHistory(R.string.saved) { save(route) }
        } catch (e: InputError) {
            error = when (e) {
                is InputError.Coordinate -> context.getString(R.string.bad_line, e.line)
                is InputError.Limit -> context.getString(R.string.too_many, MAX_POINTS)
                is InputError.Empty -> context.getString(R.string.empty)
                is InputError.Speed -> context.getString(R.string.bad_speed)
            }
        }
    }

    LaunchedEffect(library.message) {
        if (library.message != 0) {
            Toast.makeText(context, library.message, Toast.LENGTH_LONG).show()
            app.library.update { it.copy(message = 0) }
        }
    }
    Column(Modifier.safeDrawingPadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(playback.status), color = MaterialTheme.colorScheme.primary)
            playback.fix?.let {
                Text(stringResource(R.string.position, it.point.lat, it.point.lon, it.speed))
            }
        }
        TabRow(selectedTabIndex = if (inHistory) 1 else 0) {
            Tab(!inHistory, { inHistory = false }, text = { Text(stringResource(R.string.editor)) })
            Tab(inHistory, { inHistory = true }, text = { Text(stringResource(R.string.history)) })
        }
        Box(Modifier.weight(1f)) {
            if (inHistory) {
                Records(app, library, !active) { route ->
                    name = route.name
                    coords = route.coordinates()
                    speed = route.speed.toString()
                    loop = route.loop
                    error = ""
                    inHistory = false
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it.take(MAX_NAME) }, Modifier.fillMaxWidth(),
                        enabled = !active, singleLine = true, label = { Text(stringResource(R.string.name)) })
                    OutlinedTextField(coords, { if (it.length <= 40000) coords = it; error = "" },
                        Modifier.fillMaxWidth(), enabled = !active, minLines = 3, maxLines = 8,
                        label = { Text(stringResource(R.string.coords)) },
                        placeholder = { Text("31.2304, 121.4737, 2") })
                    Text(stringResource(R.string.hint, MAX_POINTS), style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(speed, { speed = it.take(12); error = "" }, Modifier.weight(1f),
                            enabled = !active, singleLine = true, label = { Text(stringResource(R.string.speed)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.loop))
                        Switch(loop, { loop = it }, Modifier.padding(start = 8.dp), enabled = !active)
                    }
                    if (coords.isBlank() && !active) {
                        TextButton(onClick = { coords = "31.2304, 121.4737, 1\n31.23045, 121.47374, 1" }) {
                            Text(stringResource(R.string.example))
                        }
                    }
                    Text(stringResource(R.string.setup), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (error.isNotEmpty() && !inHistory) {
            Text(error, Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.error)
        }
        if (active) {
            Button(onClick = { context.stopService(Intent(context, PlaybackService::class.java)) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.stop))
            }
        } else if (!inHistory) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { submit(false) }) { Text(stringResource(R.string.save)) }
                StartButton(Modifier.weight(1f)) { submit(true) }
            }
        }
    }
}

@Composable
private fun StartButton(modifier: Modifier, start: () -> Unit) {
    val context = LocalContext.current
    var missing by remember { mutableStateOf(context.missingRequirement()) }
    var askedLocation by rememberSaveable { mutableStateOf(false) }
    var askedNotifications by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        missing = context.missingRequirement()
    }
    LifecycleResumeEffect(Unit) {
        missing = context.missingRequirement()
        onPauseOrDispose { }
    }
    fun settings(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: RuntimeException) {
            Toast.makeText(context, R.string.no_settings, Toast.LENGTH_LONG).show()
        }
    }
    Button(modifier = modifier, onClick = {
        when (missing) {
            Requirement.LOCATION -> if (!askedLocation) {
                askedLocation = true
                launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            } else settings(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
            Requirement.NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= 33 && !askedNotifications) {
                askedNotifications = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else settings(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            Requirement.GPS -> settings(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            Requirement.MOCK -> settings(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            null -> start()
        }
    }) { Text(stringResource(missing?.label ?: R.string.start)) }
}

@Composable
private fun Records(app: FreeApplication, library: Library, editable: Boolean, load: (Route) -> Unit) {
    var deleting by remember { mutableStateOf<Route?>(null) }
    deleting?.let { route ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text(stringResource(R.string.confirm)) },
            confirmButton = { TextButton(onClick = {
                app.editHistory { delete(route) }
                deleting = null
            }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } })
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(stringResource(R.string.history_hint)) }
        if (library.legacyError) item { Text(stringResource(R.string.legacy_error)) }
        for ((heading, entries) in listOf(0 to library.entries, R.string.old_locations to library.locations,
            R.string.old_routes to library.routes)) {
            if (heading != 0 && entries.isNotEmpty()) item { Text(stringResource(heading)) }
            items(entries) { (route, favorite) ->
                val first = route.points.first()
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        if (route.name.isNotBlank()) Text(route.name, style = MaterialTheme.typography.titleMedium)
                        Text((if (favorite) "★ " else "") + stringResource(R.string.summary, route.points.size, first.lat, first.lon))
                        Row {
                            TextButton(onClick = { load(route) }, enabled = editable) { Text(stringResource(R.string.load)) }
                            if (heading == 0) {
                                TextButton(onClick = { app.editHistory { toggle(route) } }) {
                                    Text(stringResource(if (favorite) R.string.unfavorite else R.string.favorite))
                                }
                                TextButton(onClick = { deleting = route }) { Text(stringResource(R.string.delete)) }
                            }
                        }
                    }
                }
            }
        }
    }
}
