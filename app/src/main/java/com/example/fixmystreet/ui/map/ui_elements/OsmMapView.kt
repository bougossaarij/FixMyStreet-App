
package com.example.fixmystreet.ui.map.ui_elements

import android.content.Context
import android.graphics.Point
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.fixmystreet.common.constants.MapConstants
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.theme.BlueAccent
import java.io.File
import kotlin.math.hypot
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@Composable
fun OsmMapView(
    reports: List<Report>,
    userLocation: ReportLocation?,
    recenterRequest: Int,
    onMarkerClick: (String) -> Unit,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnMarkerClick by rememberUpdatedState(onMarkerClick)
    val currentOnMapClick by rememberUpdatedState(onMapClick)
    val currentReports by rememberUpdatedState(reports)
    val currentUserLocation by rememberUpdatedState(userLocation)

    val mapView = remember {
        configureOsmdroid(context)

        MapView(context).apply {
            setTileSource(CartoTileSource())
            setMultiTouchControls(true)

            zoomController.setVisibility(
                CustomZoomButtonsController.Visibility.NEVER
            )

            minZoomLevel = 4.0

            controller.setZoom(MapConstants.DEFAULT_ZOOM)
            controller.setCenter(
                GeoPoint(
                    MapConstants.DEFAULT_LATITUDE,
                    MapConstants.DEFAULT_LONGITUDE
                )
            )

            overlays.add(
                MapEventsOverlay(
                    object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(
                            p: GeoPoint?
                        ): Boolean {
                            currentOnMapClick()
                            return true
                        }

                        override fun longPressHelper(
                            p: GeoPoint?
                        ): Boolean = false
                    }
                )
            )
        }
    }

    val statusIcons = remember {
        ReportStatus.entries.associateWith { status ->
            MapPinFactory.create(
                context,
                status.badgeColor().toArgb(),
                status.pinSymbol()
            )
        }
    }

    val userIcon = remember {
        MapPinFactory.create(
            context,
            BlueAccent.toArgb(),
            PinSymbol.NONE
        )
    }

    // Fonction qui redessine les éléments de la carte.
    val renderMap = {
        renderMapOverlays(
            mapView = mapView,
            reports = currentReports,
            userLocation = currentUserLocation,
            statusIcons = statusIcons,
            userIcon = userIcon,
            context = context,
            onMarkerClick = currentOnMarkerClick
        )
    }

    // Actualisation automatique après déplacement ou zoom.
    DisposableEffect(mapView) {
        val mapListener = object : MapListener {

            override fun onScroll(event: ScrollEvent?): Boolean {
                renderMap()
                return false
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                renderMap()
                return false
            }
        }

        mapView.addMapListener(mapListener)

        onDispose {
            mapView.removeMapListener(mapListener)
        }
    }

    // Gestion du cycle de vie de la carte.
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // Recentrer la carte sur la position de l'utilisateur.
    LaunchedEffect(recenterRequest) {
        if (recenterRequest > 0 && userLocation != null) {
            mapView.controller.setZoom(MapConstants.LOCATE_ZOOM)

            mapView.controller.animateTo(
                GeoPoint(
                    userLocation.latitude,
                    userLocation.longitude
                )
            )
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = {
            renderMap()
        }
    )
}

// Dessiner la position de l'utilisateur et les signalements.
private fun renderMapOverlays(
    mapView: MapView,
    reports: List<Report>,
    userLocation: ReportLocation?,
    statusIcons: Map<ReportStatus, Drawable>,
    userIcon: Drawable,
    context: Context,
    onMarkerClick: (String) -> Unit
) {
    // Supprimer les anciens marqueurs et cercles.
    mapView.overlays.removeAll { overlay ->
        overlay is Marker || overlay is Polygon
    }

    // Position et précision GPS de l'utilisateur.
    if (userLocation != null) {
        val point = GeoPoint(
            userLocation.latitude,
            userLocation.longitude
        )

        mapView.overlays.add(
            Polygon().apply {
                points = Polygon.pointsAsCircle(
                    point,
                    MapConstants.USER_ACCURACY_RADIUS_METERS
                )

                fillPaint.color =
                    BlueAccent.copy(alpha = 0.2f).toArgb()

                outlinePaint.color =
                    BlueAccent.copy(alpha = 0.5f).toArgb()

                outlinePaint.strokeWidth = 2f
            }
        )

        mapView.overlays.add(
            Marker(mapView).apply {
                position = point
                icon = userIcon

                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_CENTER
                )

                setOnMarkerClickListener { _, _ -> true }
            }
        )
    }

    // Ajouter les clusters et les marqueurs des signalements.
    addReportMarkers(
        mapView = mapView,
        reports = reports,
        statusIcons = statusIcons,
        context = context,
        onMarkerClick = onMarkerClick
    )

    mapView.invalidate()
}

// Créer les marqueurs individuels ou les clusters.
private fun addReportMarkers(
    mapView: MapView,
    reports: List<Report>,
    statusIcons: Map<ReportStatus, Drawable>,
    context: Context,
    onMarkerClick: (String) -> Unit
) {
    val maxDistancePx =
        60.0 * context.resources.displayMetrics.density

    val clusters = groupReportsByScreenDistance(
        mapView = mapView,
        reports = reports,
        maxDistancePx = maxDistancePx
    )

    clusters.forEach { cluster ->

        if (cluster.reports.size == 1) {
            // Un seul signalement : marqueur normal.
            val report = cluster.reports.first()

            mapView.overlays.add(
                Marker(mapView).apply {
                    position = GeoPoint(
                        report.location.latitude,
                        report.location.longitude
                    )

                    icon = statusIcons[report.status]

                    setAnchor(
                        Marker.ANCHOR_CENTER,
                        Marker.ANCHOR_CENTER
                    )

                    setOnMarkerClickListener { _, _ ->
                        onMarkerClick(report.id)
                        true
                    }
                }
            )
        } else {
            // Plusieurs signalements : marqueur avec compteur.
            mapView.overlays.add(
                Marker(mapView).apply {
                    position = GeoPoint(
                        cluster.centerLatitude,
                        cluster.centerLongitude
                    )

                    icon = MapPinFactory.createCluster(
                        context,
                        cluster.reports.size
                    )

                    setAnchor(
                        Marker.ANCHOR_CENTER,
                        Marker.ANCHOR_CENTER
                    )

                    setOnMarkerClickListener { marker, _ ->

                        val newZoom = (mapView.zoomLevelDouble + 3.0)
                            .coerceAtMost(20.0)

                        mapView.controller.animateTo(
                            marker.position,
                            newZoom,
                            700L
                        )

                        true
                    }

                }
            )
        }
    }
}

// Regrouper les signalements proches sur l'écran.
private fun groupReportsByScreenDistance(
    mapView: MapView,
    reports: List<Report>,
    maxDistancePx: Double
): List<ReportCluster> {

    val projection = mapView.projection
    val clusters = mutableListOf<MutableList<Report>>()
    val clusterPoints = mutableListOf<Point>()

    reports.forEach { report ->
        val point = GeoPoint(
            report.location.latitude,
            report.location.longitude
        )

        val screenPoint = projection.toPixels(point, Point())

        val existingIndex = clusterPoints.indexOfFirst { existing ->
            hypot(
                (screenPoint.x - existing.x).toDouble(),
                (screenPoint.y - existing.y).toDouble()
            ) <= maxDistancePx
        }

        if (existingIndex >= 0) {
            clusters[existingIndex].add(report)
        } else {
            clusters.add(mutableListOf(report))
            clusterPoints.add(screenPoint)
        }
    }

    return clusters.map { ReportCluster(it) }
}

/*
 * Configuration osmdroid et cache local.
 */
private fun configureOsmdroid(context: Context) {
    val basePath = File(context.cacheDir, "osmdroid")

    Configuration.getInstance().apply {
        userAgentValue = "FixMyStreet/1.0 (com.example.fixmystreet)"
        osmdroidBasePath = basePath
        osmdroidTileCache = File(basePath, "tiles")
    }
}

private fun ReportStatus.pinSymbol(): PinSymbol = when (this) {
    ReportStatus.REPORTED -> PinSymbol.EXCLAMATION

    ReportStatus.TAKEN_IN_CHARGE,
    ReportStatus.IN_PROGRESS -> PinSymbol.DOTS

    ReportStatus.RESOLVED -> PinSymbol.CHECK
}
