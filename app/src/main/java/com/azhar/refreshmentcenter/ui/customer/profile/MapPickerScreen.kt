package com.azhar.refreshmentcenter.ui.customer.profile

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.preference.PreferenceManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.theme.*
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * In-app OpenStreetMap (osmdroid) location picker.
 *
 *  - Renders an OSM map inside Compose via [AndroidView].
 *  - Shows a "my location" overlay (blue arrow) after permission is granted.
 *  - Top search bar uses OpenStreetMap Nominatim for free, no-key place autocomplete.
 *  - Tap anywhere on the map to drop a marker; address resolved via Android Geocoder,
 *    falling back to Nominatim reverse-geocoding when Geocoder is unavailable.
 *  - "Use this address" returns the resolved address back to the caller.
 */
@SuppressLint("MissingPermission")
@Composable
fun MapPickerScreen(
    initialAddress: String? = null,
    onBack: () -> Unit,
    onPicked: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // osmdroid requires user-agent + cache setup.
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            load(context, PreferenceManager.getDefaultSharedPreferences(context))
            userAgentValue = context.packageName
        }
    }

    // Default center: Lahore, Pakistan.
    val defaultPoint = remember { GeoPoint(31.5497, 74.3436) }
    var marker by remember { mutableStateOf<GeoPoint?>(null) }
    var selectedAddress by remember { mutableStateOf(initialAddress.orEmpty()) }
    var query by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<NominatimResult>>(emptyList()) }
    var showSuggestions by remember { mutableStateOf(false) }
    var resolving by remember { mutableStateOf(false) }

    // Hold a reference to the MapView so callbacks can move the camera & markers.
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    val markerOverlayRef = remember { mutableStateOf<Marker?>(null) }
    val myLocationOverlayRef = remember { mutableStateOf<MyLocationNewOverlay?>(null) }

    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Updates the on-map pin (creates the overlay lazily).
    fun moveMarker(p: GeoPoint) {
        val view = mapViewRef.value ?: return
        val m = markerOverlayRef.value ?: Marker(view).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            view.overlays.add(this)
            markerOverlayRef.value = this
        }
        m.position = p
        view.invalidate()
    }

    fun flyTo(p: GeoPoint, zoom: Double = 16.0) {
        mapViewRef.value?.controller?.animateTo(p, zoom, 800L)
    }

    suspend fun reverseGeocode(p: GeoPoint): String = withContext(Dispatchers.IO) {
        // 1) Try Android's built-in Geocoder first.
        runCatching {
            val g = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            g.getFromLocation(p.latitude, p.longitude, 1)?.firstOrNull()
        }.getOrNull()?.let { a ->
            val lines = (0..a.maxAddressLineIndex).mapNotNull { a.getAddressLine(it) }
            val out = lines.joinToString(", ").ifBlank {
                listOfNotNull(a.featureName, a.subLocality, a.locality, a.adminArea, a.countryName)
                    .joinToString(", ")
            }
            if (out.isNotBlank()) return@withContext out
        }
        // 2) Fallback to Nominatim reverse geocoding.
        runCatching { nominatimReverse(p.latitude, p.longitude) }.getOrNull()
            ?: "Lat: ${"%.5f".format(p.latitude)}, Lng: ${"%.5f".format(p.longitude)}"
    }

    fun setMarkerAndResolve(p: GeoPoint) {
        marker = p
        moveMarker(p)
        scope.launch {
            resolving = true
            selectedAddress = reverseGeocode(p)
            resolving = false
        }
    }

    fun jumpToCurrent() {
        scope.launch {
            try {
                val loc = fused.lastLocation.await() ?: return@launch
                val here = GeoPoint(loc.latitude, loc.longitude)
                flyTo(here, 17.0)
                setMarkerAndResolve(here)
            } catch (_: Exception) { /* ignore */ }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            myLocationOverlayRef.value?.enableMyLocation()
            jumpToCurrent()
        }
    }

    fun requestLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            myLocationOverlayRef.value?.enableMyLocation()
            jumpToCurrent()
        } else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(Unit) { requestLocation() }

    // Debounced search-as-you-type via Nominatim.
    LaunchedEffect(query) {
        if (query.length < 3) {
            suggestions = emptyList(); showSuggestions = false
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(350)
        val res = runCatching {
            withContext(Dispatchers.IO) { nominatimSearch(query) }
        }.getOrDefault(emptyList())
        suggestions = res
        showSuggestions = res.isNotEmpty()
    }

    Column(Modifier.fillMaxSize().background(NavyDeep)) {
        // Header
        Row(
            Modifier.fillMaxWidth().background(NavyPrimary).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(
                "Pick delivery location", color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        }

        // Map + overlays
        Box(Modifier.weight(1f).fillMaxWidth()) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(13.0)
                        controller.setCenter(defaultPoint)

                        // Tap to pick.
                        val tap = MapEventsOverlay(object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                p?.let { setMarkerAndResolve(it) }
                                return true
                            }
                            override fun longPressHelper(p: GeoPoint?): Boolean = false
                        })
                        overlays.add(0, tap)

                        // My-location blue arrow overlay.
                        val locOverlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this).apply {
                            enableMyLocation()
                        }
                        overlays.add(locOverlay)
                        myLocationOverlayRef.value = locOverlay

                        mapViewRef.value = this
                    }
                },
                update = { /* nothing to update from compose state */ },
                onRelease = { view ->
                    view.onDetach()
                    mapViewRef.value = null
                }
            )

            // Top search bar overlay
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp)
            ) {
                Surface(
                    color = Color.White, shape = RoundedCornerShape(12.dp),
                    tonalElevation = 4.dp, shadowElevation = 4.dp
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = NavyDeep)
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search a place or address") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = NavyDeep,
                                unfocusedTextColor = NavyDeep
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (query.isNotEmpty()) {
                            IconButton(onClick = {
                                query = ""; suggestions = emptyList(); showSuggestions = false
                            }) { Icon(Icons.Default.Clear, null, tint = NavyDeep) }
                        }
                    }
                }
                if (showSuggestions) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = Color.White, shape = RoundedCornerShape(12.dp),
                        tonalElevation = 4.dp, shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            suggestions.take(6).forEach { s ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showSuggestions = false
                                            query = s.displayName.substringBefore(",")
                                            val p = GeoPoint(s.lat, s.lon)
                                            marker = p
                                            selectedAddress = s.displayName
                                            moveMarker(p)
                                            flyTo(p, 17.0)
                                        }
                                        .padding(12.dp)
                                ) {
                                    Text(s.displayName, color = NavyDeep)
                                }
                                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            // My-location FAB (bottom-right)
            FloatingActionButton(
                onClick = { requestLocation() },
                containerColor = OrangePrimary,
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.MyLocation, null) }
        }

        // Bottom action panel
        Surface(color = NavyPrimary, tonalElevation = 6.dp) {
            Column(Modifier.padding(16.dp)) {
                Text("Selected location", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(NavyCard).padding(12.dp)
                ) {
                    when {
                        resolving -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = OrangePrimary, strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Resolving address…", color = Color.White)
                        }
                        marker != null -> Column {
                            Text(selectedAddress.ifBlank { "—" }, color = Color.White)
                            Spacer(Modifier.height(4.dp))
                            marker?.let {
                                Text(
                                    "Lat: ${"%.5f".format(it.latitude)},  " +
                                            "Lng: ${"%.5f".format(it.longitude)}",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        else -> Text(
                            "Tap on the map or use the search bar above.",
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                AppPrimaryButton(
                    text = "Use this address",
                    onClick = { if (selectedAddress.isNotBlank()) onPicked(selectedAddress) }
                )
            }
        }
    }
}

/* ----------------------------------------------------------- */
/*  Nominatim helpers (free OpenStreetMap geocoding service)   */
/* ----------------------------------------------------------- */

internal data class NominatimResult(
    val displayName: String,
    val lat: Double,
    val lon: Double
)

private const val NOMINATIM = "https://nominatim.openstreetmap.org"

private fun httpGet(url: String): String? {
    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000; readTimeout = 8000
        requestMethod = "GET"
        setRequestProperty("User-Agent", "AlMadinaRefreshmentCenter/1.0 (Android)")
        setRequestProperty("Accept", "application/json")
    }
    return try {
        if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() }
        else null
    } finally {
        conn.disconnect()
    }
}

internal fun nominatimSearch(query: String): List<NominatimResult> {
    val q = URLEncoder.encode(query, "UTF-8")
    val body = httpGet("$NOMINATIM/search?q=$q&format=json&limit=6&addressdetails=0") ?: return emptyList()
    val arr = JSONArray(body)
    return (0 until arr.length()).mapNotNull { i ->
        val o = arr.optJSONObject(i) ?: return@mapNotNull null
        NominatimResult(
            displayName = o.optString("display_name"),
            lat = o.optString("lat").toDoubleOrNull() ?: return@mapNotNull null,
            lon = o.optString("lon").toDoubleOrNull() ?: return@mapNotNull null
        )
    }
}

internal fun nominatimReverse(lat: Double, lon: Double): String? {
    val body = httpGet("$NOMINATIM/reverse?lat=$lat&lon=$lon&format=json&zoom=18&addressdetails=0")
        ?: return null
    val o = org.json.JSONObject(body)
    val s = o.optString("display_name")
    return s.ifBlank { null }
}
