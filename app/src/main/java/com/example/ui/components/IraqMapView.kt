package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.Governorate
import com.example.data.IraqLocations
import com.example.data.MapPickTarget
import com.example.data.MapPoint
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MapLand
import com.example.ui.theme.MapWater
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-Iraq Interactive Map featuring:
 * 1) Real OpenStreetMap (Leaflet) covering ALL of Iraq down to street level (online)
 * 2) Built-in complete vector map of ALL 18 Iraqi governorates with real Iraq border,
 *    Tigris & Euphrates rivers, and intercity highways (instant offline fallback).
 */
@Composable
fun IraqInteractiveMap(
    pickup: MapPoint,
    dropoff: MapPoint,
    extraStop: MapPoint?,
    pickTarget: MapPickTarget,
    onMapTap: (lat: Double, lng: Double) -> Unit,
    onCancelPick: () -> Unit,
    onGpsClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCaptainMarkerProgress: Float? = null,
    interactive: Boolean = true,
    focusTarget: Pair<Double, Double>? = null,
    focusZoom: Int? = null,
    onGovernorateJump: ((Governorate) -> Unit)? = null
) {
    var useOsmMap by remember { mutableStateOf(true) }
    var osmFailed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .background(MapLand)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
    ) {
        if (useOsmMap && !osmFailed) {
            IraqLeafletWebView(
                pickup = pickup,
                dropoff = dropoff,
                extraStop = extraStop,
                showCaptainMarkerProgress = showCaptainMarkerProgress,
                interactive = interactive,
                focusTarget = focusTarget,
                focusZoom = focusZoom,
                onMapTap = onMapTap,
                onLoadError = { osmFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            IraqOfflineVectorMap(
                pickup = pickup,
                dropoff = dropoff,
                extraStop = extraStop,
                pickTarget = pickTarget,
                showCaptainMarkerProgress = showCaptainMarkerProgress,
                interactive = interactive,
                onMapTap = onMapTap,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top pick-mode banner OR top controls bar
        if (pickTarget != MapPickTarget.NONE) {
            val label = when (pickTarget) {
                MapPickTarget.PICKUP -> "انقر على أي مكان في العراق لتحديد الانطلاق"
                MapPickTarget.DROPOFF -> "انقر على أي مكان في العراق لتحديد الوصول"
                MapPickTarget.STOP -> "انقر على الخريطة لتحديد نقطة التوقف"
                MapPickTarget.NONE -> ""
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp, start = 12.dp, end = 12.dp),
                shape = RoundedCornerShape(50),
                color = SlateInk,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CardWhite
                    )
                    IconButton(onClick = onCancelPick) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إلغاء التحديد",
                            tint = AmberBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else if (interactive) {
            // Map mode toggle pill (OSM Live Iraq / Offline Vector Iraq) + Governorate badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardWhite.copy(alpha = 0.95f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(0.8.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(AmberBright, CircleShape)
                        )
                        Text(
                            text = "خرائط العراق الكاملة (${IraqLocations.governorates.size} محافظة)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SlateInk
                        )
                    }
                }

                Surface(
                    onClick = {
                        osmFailed = false
                        useOsmMap = !useOsmMap
                    },
                    shape = RoundedCornerShape(50),
                    color = if (useOsmMap && !osmFailed) SlateInk else AmberSoft,
                    shadowElevation = 3.dp,
                    modifier = Modifier.testTag("map_layer_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (useOsmMap && !osmFailed) Icons.Default.Public else Icons.Default.Layers,
                            contentDescription = "تبديل نوع الخريطة",
                            tint = if (useOsmMap && !osmFailed) AmberBright else AmberDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (useOsmMap && !osmFailed) "شوارع OSM" else "خريطة أوفلاين",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (useOsmMap && !osmFailed) CardWhite else AmberDark
                        )
                    }
                }
            }
        }

        // Bottom quick governorate jump chips + GPS button
        if (interactive) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CardWhite,
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .shadow(4.dp, CircleShape)
                            .border(1.5.dp, AmberBright, CircleShape)
                    ) {
                        IconButton(
                            onClick = onGpsClick,
                            modifier = Modifier.testTag("map_gps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "موقعي الحالي GPS",
                                tint = AmberDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (onGovernorateJump != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IraqLocations.quickJumpGovernorates.forEach { gov ->
                            val isActive = pickup.district == gov.name
                            Surface(
                                onClick = { onGovernorateJump(gov) },
                                shape = RoundedCornerShape(50),
                                color = if (isActive) AmberBright else CardWhite.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, if (isActive) AmberDark else BorderSoft),
                                shadowElevation = 2.dp,
                                modifier = Modifier.testTag("jump_gov_${gov.id}")
                            ) {
                                Text(
                                    text = gov.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun IraqLeafletWebView(
    pickup: MapPoint,
    dropoff: MapPoint,
    extraStop: MapPoint?,
    showCaptainMarkerProgress: Float?,
    interactive: Boolean,
    focusTarget: Pair<Double, Double>?,
    focusZoom: Int?,
    onMapTap: (Double, Double) -> Unit,
    onLoadError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    val initialHtml = remember {
        buildIraqLeafletHtml()
    }

    LaunchedEffect(pageLoaded, pickup, dropoff, extraStop, showCaptainMarkerProgress) {
        if (!pageLoaded) return@LaunchedEffect
        val stopArgs = if (extraStop != null) "${extraStop.lat},${extraStop.lng}" else "null,null"
        val capProgress = showCaptainMarkerProgress?.toString() ?: "null"
        webViewRef?.evaluateJavascript(
            "if(window.updateRoute){window.updateRoute(${pickup.lat},${pickup.lng},${dropoff.lat},${dropoff.lng},$stopArgs,$capProgress);}",
            null
        )
    }

    LaunchedEffect(pageLoaded, focusTarget, focusZoom) {
        if (!pageLoaded || focusTarget == null) return@LaunchedEffect
        val zoom = focusZoom ?: 11
        webViewRef?.evaluateJavascript(
            "if(window.focusMap){window.focusMap(${focusTarget.first},${focusTarget.second},$zoom);}",
            null
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    setSupportZoom(interactive)
                }
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url ?: return false
                        if (url.scheme == "sikka" && url.host == "pick") {
                            val lat = url.getQueryParameter("lat")?.toDoubleOrNull()
                            val lng = url.getQueryParameter("lng")?.toDoubleOrNull()
                            if (lat != null && lng != null) {
                                onMapTap(lat, lng)
                            }
                            return true
                        }
                        if (url.scheme == "sikka" && url.host == "error") {
                            onLoadError()
                            return true
                        }
                        return true
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        pageLoaded = true
                    }
                }
                loadDataWithBaseURL(
                    "https://sikka.local/",
                    initialHtml,
                    "text/html",
                    "UTF-8",
                    null
                )
                webViewRef = this
            }
        },
        modifier = modifier
    )
}

private fun buildIraqLeafletHtml(): String {
    val govMarkersJs = IraqLocations.governorates.joinToString(",") { gov ->
        """{name:"${gov.name}",lat:${gov.centerLat},lng:${gov.centerLng}}"""
    }
    return """
<!DOCTYPE html>
<html dir="rtl" lang="ar">
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
<style>
  html, body, #map { margin:0; padding:0; width:100%; height:100%; background:#F3F1EC; font-family: sans-serif; }
  .gov-label { background:rgba(255,255,255,0.88); border:1px solid #E2E8F0; border-radius:10px; padding:1px 6px; font-size:11px; font-weight:700; color:#0F172A; white-space:nowrap; box-shadow:0 1px 3px rgba(0,0,0,0.12); }
  .pickup-dot { width:18px; height:18px; background:#F59E0B; border:3px solid #FFFFFF; border-radius:50%; box-shadow:0 0 0 5px rgba(245,158,11,0.35), 0 2px 6px rgba(0,0,0,0.3); }
  .dropoff-dot { width:18px; height:18px; background:#0F172A; border:3px solid #FFFFFF; border-radius:5px; box-shadow:0 2px 6px rgba(0,0,0,0.35); }
  .stop-dot { width:15px; height:15px; background:#16A34A; border:3px solid #FFFFFF; border-radius:50%; box-shadow:0 2px 5px rgba(0,0,0,0.28); }
  .captain-dot { width:20px; height:20px; background:#0F172A; border:3px solid #F59E0B; border-radius:50%; box-shadow:0 0 0 6px rgba(15,23,42,0.22); }
  .leaflet-control-attribution { font-size:9px !important; opacity:0.65; }
</style>
</head>
<body>
<div id="map"></div>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js" onerror="window.location.href='sikka://error'"></script>
<script>
  if (typeof L === 'undefined') {
    window.location.href = 'sikka://error';
  } else {
    var map = L.map('map', {
      center: [33.22, 44.36],
      zoom: 6,
      minZoom: 5,
      maxZoom: 18,
      zoomControl: false,
      maxBounds: [[28.0, 37.5], [38.5, 50.0]]
    });

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '© OpenStreetMap العراق'
    }).addTo(map);

    var govs = [$govMarkersJs];
    govs.forEach(function(g) {
      L.marker([g.lat, g.lng], {
        icon: L.divIcon({
          className: '',
          html: '<div class="gov-label">' + g.name + '</div>',
          iconSize: null
        }),
        interactive: true
      }).on('click', function() {
        window.location.href = 'sikka://pick?lat=' + g.lat + '&lng=' + g.lng;
      }).addTo(map);
    });

    var pickupMarker = null;
    var dropoffMarker = null;
    var stopMarker = null;
    var captainMarker = null;
    var routeLine = null;

    map.on('click', function(e) {
      window.location.href = 'sikka://pick?lat=' + e.latlng.lat.toFixed(5) + '&lng=' + e.latlng.lng.toFixed(5);
    });

    window.focusMap = function(lat, lng, zoom) {
      map.flyTo([lat, lng], zoom || 12, { duration: 0.9 });
    };

    window.updateRoute = function(pLat, pLng, dLat, dLng, sLat, sLng, capProgress) {
      if (pickupMarker) map.removeLayer(pickupMarker);
      if (dropoffMarker) map.removeLayer(dropoffMarker);
      if (stopMarker) map.removeLayer(stopMarker);
      if (captainMarker) map.removeLayer(captainMarker);
      if (routeLine) map.removeLayer(routeLine);

      pickupMarker = L.marker([pLat, pLng], {
        icon: L.divIcon({ className: '', html: '<div class="pickup-dot"></div>', iconSize: [24,24], iconAnchor: [12,12] })
      }).addTo(map);

      dropoffMarker = L.marker([dLat, dLng], {
        icon: L.divIcon({ className: '', html: '<div class="dropoff-dot"></div>', iconSize: [24,24], iconAnchor: [12,12] })
      }).addTo(map);

      var pts = [[pLat, pLng]];
      if (sLat !== null && sLng !== null) {
        stopMarker = L.marker([sLat, sLng], {
          icon: L.divIcon({ className: '', html: '<div class="stop-dot"></div>', iconSize: [20,20], iconAnchor: [10,10] })
        }).addTo(map);
        pts.push([sLat, sLng]);
      }
      pts.push([dLat, dLng]);

      routeLine = L.polyline(pts, {
        color: '#D9A02E',
        weight: 5,
        dashArray: '10, 8'
      }).addTo(map);

      if (capProgress !== null) {
        var cLat = dLat + (pLat - dLat) * capProgress;
        var cLng = dLng + (pLng - dLng) * capProgress;
        captainMarker = L.marker([cLat, cLng], {
          icon: L.divIcon({ className: '', html: '<div class="captain-dot"></div>', iconSize: [26,26], iconAnchor: [13,13] })
        }).addTo(map);
      }

      var bounds = L.latLngBounds(pts);
      map.fitBounds(bounds, { padding: [36, 36], maxZoom: 13 });
    };
  }
</script>
</body>
</html>
""".trimIndent()
}

@Composable
private fun IraqOfflineVectorMap(
    pickup: MapPoint,
    dropoff: MapPoint,
    extraStop: MapPoint?,
    pickTarget: MapPickTarget,
    showCaptainMarkerProgress: Float?,
    interactive: Boolean,
    onMapTap: (lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1.05f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    val textMeasurer = rememberTextMeasurer()

    val infiniteTransition = rememberInfiniteTransition(label = "iraq_map_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    fun toScreen(lat: Double, lng: Double, size: Size): Offset {
        val normX = ((lng - IraqLocations.MIN_LNG) / (IraqLocations.MAX_LNG - IraqLocations.MIN_LNG)).toFloat()
        val normY = (1.0 - (lat - IraqLocations.MIN_LAT) / (IraqLocations.MAX_LAT - IraqLocations.MIN_LAT)).toFloat()
        val baseX = normX * size.width
        val baseY = normY * size.height
        val cx = size.width / 2f
        val cy = size.height / 2f
        return Offset(
            x = cx + (baseX - cx) * scale + panOffset.x,
            y = cy + (baseY - cy) * scale + panOffset.y
        )
    }

    fun toLatLng(screen: Offset, size: Size): Pair<Double, Double> {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseX = cx + (screen.x - cx - panOffset.x) / scale
        val baseY = cy + (screen.y - cy - panOffset.y) / scale
        val normX = (baseX / size.width).coerceIn(0.02f, 0.98f)
        val normY = (baseY / size.height).coerceIn(0.02f, 0.98f)
        val lng = IraqLocations.MIN_LNG + normX * (IraqLocations.MAX_LNG - IraqLocations.MIN_LNG)
        val lat = IraqLocations.MAX_LAT - normY * (IraqLocations.MAX_LAT - IraqLocations.MIN_LAT)
        return lat to lng
    }

    // Approximate real border polygon of Iraq
    val iraqBorder = remember {
        listOf(
            37.38 to 42.36, 37.14 to 42.80, 37.30 to 43.90, 37.12 to 44.78,
            36.60 to 44.95, 35.80 to 45.95, 35.15 to 46.15, 34.45 to 45.55,
            33.30 to 46.05, 32.35 to 47.20, 31.30 to 47.68, 30.00 to 48.55,
            29.95 to 47.95, 30.05 to 47.10, 29.10 to 46.50, 29.22 to 44.70,
            30.25 to 43.45, 31.10 to 41.80, 32.15 to 39.20, 32.60 to 38.79,
            33.40 to 38.80, 34.40 to 41.20, 36.10 to 41.22, 37.05 to 42.35
        )
    }

    // Tigris River (دجلة)
    val tigris = remember {
        listOf(
            37.06 to 42.37, 36.34 to 43.13, 35.46 to 43.28, 34.60 to 43.68,
            34.19 to 43.87, 33.32 to 44.39, 32.51 to 45.82, 31.84 to 47.15, 31.00 to 47.44
        )
    }

    // Euphrates River (الفرات)
    val euphrates = remember {
        listOf(
            34.40 to 41.07, 34.10 to 42.38, 33.63 to 42.83, 33.42 to 43.30,
            33.35 to 43.78, 32.46 to 44.42, 31.99 to 44.92, 31.32 to 45.28,
            31.04 to 46.25, 31.00 to 47.44, 30.50 to 47.82, 29.97 to 48.47
        )
    }

    Box(modifier = modifier.background(Color(0xFFE7EEF5))) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(interactive) {
                    if (!interactive) return@pointerInput
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.95f, 4.0f)
                        val maxPanX = size.width * 0.65f
                        val maxPanY = size.height * 0.65f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                            y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                        )
                    }
                }
                .pointerInput(pickTarget, scale, panOffset, interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { tapOffset ->
                        val (lat, lng) = toLatLng(tapOffset, Size(size.width.toFloat(), size.height.toFloat()))
                        onMapTap(lat, lng)
                    }
                }
        ) {
            // 1. Iraq Country Polygon
            val borderPath = Path().apply {
                val p0 = toScreen(iraqBorder[0].first, iraqBorder[0].second, size)
                moveTo(p0.x, p0.y)
                for (i in 1 until iraqBorder.size) {
                    val p = toScreen(iraqBorder[i].first, iraqBorder[i].second, size)
                    lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(borderPath, color = MapLand)
            drawPath(borderPath, color = AmberGold.copy(alpha = 0.65f), style = Stroke(width = 4f, join = StrokeJoin.Round))

            // 2. Subtle Persian Gulf water in far SE
            drawCircle(
                color = MapWater,
                radius = 52f * scale,
                center = toScreen(29.3, 48.6, size)
            )

            // 3. Intercity Highways
            val highways = listOf(
                listOf(36.87 to 42.99, 36.35 to 43.16, 35.47 to 44.39, 33.32 to 44.37),
                listOf(36.19 to 44.01, 35.56 to 45.44, 33.75 to 44.64, 33.32 to 44.37),
                listOf(33.32 to 44.37, 32.46 to 44.42, 31.99 to 44.33, 31.32 to 45.28, 31.04 to 46.26, 30.51 to 47.78),
                listOf(33.32 to 44.37, 32.51 to 45.82, 31.84 to 47.14, 30.51 to 47.78),
                listOf(33.32 to 44.37, 33.43 to 43.31, 33.04 to 40.28),
                listOf(33.32 to 44.37, 32.62 to 44.02, 31.99 to 44.33)
            )
            highways.forEach { road ->
                val p = Path().apply {
                    val start = toScreen(road[0].first, road[0].second, size)
                    moveTo(start.x, start.y)
                    for (i in 1 until road.size) {
                        val pt = toScreen(road[i].first, road[i].second, size)
                        lineTo(pt.x, pt.y)
                    }
                }
                drawPath(p, color = CardWhite, style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            // 4. Tigris & Euphrates Rivers
            listOf(tigris, euphrates).forEach { river ->
                val rPath = Path().apply {
                    val start = toScreen(river[0].first, river[0].second, size)
                    moveTo(start.x, start.y)
                    for (i in 1 until river.size) {
                        val pt = toScreen(river[i].first, river[i].second, size)
                        lineTo(pt.x, pt.y)
                    }
                }
                drawPath(rPath, color = MapWater, style = Stroke(width = 4f * scale.coerceAtMost(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            // 5. All 18 Governorate Markers & Arabic Labels
            IraqLocations.governorates.forEachIndexed { idx, gov ->
                val pt = toScreen(gov.centerLat, gov.centerLng, size)
                val isCapital = gov.id == "baghdad"
                drawCircle(
                    color = if (isCapital) AmberBright else SlateInk.copy(alpha = 0.7f),
                    radius = if (isCapital) 6.5f else 4.2f,
                    center = pt
                )
                val showLabel = scale > 1.3f || isCapital || idx % 2 == 0
                if (showLabel && pt.x in 10f..(size.width - 20f) && pt.y in 18f..(size.height - 20f)) {
                    val label = textMeasurer.measure(
                        text = gov.name,
                        style = TextStyle(
                            fontSize = if (isCapital) 10.sp else 8.5.sp,
                            fontWeight = if (isCapital) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isCapital) AmberDark else SlateMuted
                        )
                    )
                    drawText(label, topLeft = Offset(pt.x - label.size.width / 2f, pt.y + 6f))
                }
            }

            // 6. Gliding demo vehicles around major hubs
            listOf(33.31 to 44.36, 30.51 to 47.78, 36.19 to 44.01, 31.99 to 44.33).forEachIndexed { i, (lat, lng) ->
                val pt = toScreen(lat + sin(drift + i) * 0.12, lng + cos(drift + i) * 0.14, size)
                drawCircle(color = AmberBright.copy(alpha = 0.85f), radius = 5f, center = pt)
            }

            // 7. Route polyline (Pickup -> Stop -> Dropoff)
            val pStart = toScreen(pickup.lat, pickup.lng, size)
            val pEnd = toScreen(dropoff.lat, dropoff.lng, size)
            val pStop = extraStop?.let { toScreen(it.lat, it.lng, size) }

            val routePath = Path().apply {
                moveTo(pStart.x, pStart.y)
                if (pStop != null) {
                    lineTo(pStop.x, pStop.y)
                }
                lineTo(pEnd.x, pEnd.y)
            }
            drawPath(
                path = routePath,
                color = AmberGold,
                style = Stroke(
                    width = 5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), phase = -pulse * 50f)
                )
            )

            if (showCaptainMarkerProgress != null) {
                val t = showCaptainMarkerProgress.coerceIn(0f, 1f)
                val cx = pEnd.x + (pStart.x - pEnd.x) * t
                val cy = pEnd.y + (pStart.y - pEnd.y) * t
                drawCircle(color = SlateInk, radius = 12f, center = Offset(cx, cy))
                drawCircle(color = AmberBright, radius = 7f, center = Offset(cx, cy))
            }

            if (pStop != null) {
                drawCircle(color = CardWhite, radius = 11f, center = pStop)
                drawCircle(color = SuccessGreen, radius = 7f, center = pStop)
            }

            // Dropoff pin
            drawRoundRect(
                color = SlateInk,
                topLeft = Offset(pEnd.x - 10f, pEnd.y - 10f),
                size = Size(20f, 20f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(color = CardWhite, radius = 4f, center = pEnd)

            // Pickup pulsing pin
            drawCircle(
                color = AmberBright.copy(alpha = 0.35f * (1f - pulse)),
                radius = 12f + pulse * 22f,
                center = pStart
            )
            drawCircle(color = CardWhite, radius = 12f, center = pStart)
            drawCircle(color = AmberBright, radius = 8f, center = pStart)
        }

        // Recenter button for offline vector map
        if (interactive) {
            Surface(
                shape = CircleShape,
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 48.dp)
                    .border(1.dp, BorderSoft, CircleShape)
            ) {
                IconButton(
                    onClick = {
                        scale = 1.05f
                        panOffset = Offset.Zero
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = "عرض كل العراق",
                        tint = SlateInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
