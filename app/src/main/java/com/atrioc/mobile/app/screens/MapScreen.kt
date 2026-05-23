package com.atrioc.mobile.app.screens

import android.Manifest
import android.R
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atrioc.mobile.app.data.DeviceStatus
import com.atrioc.mobile.app.data.viewmodels.DeviceViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.library.R as OsmR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(viewModel: DeviceViewModel, onDeviceClick: (String) -> Unit) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var currentLocation by remember { mutableStateOf<GeoPoint?>(null) }
  var hasLocationPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
      ) == PackageManager.PERMISSION_GRANTED
    )
  }

  val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasLocationPermission = granted
    if (granted) {
      getCurrentLocation(fusedLocationClient) { location ->
        currentLocation = location
      }
    }
  }

  LaunchedEffect(Unit) {
    if (!hasLocationPermission) {
      permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    } else {
      getCurrentLocation(fusedLocationClient) { location ->
        currentLocation = location
      }
    }
  }

  val isMapInitialized = remember {
    val sharedPreferences = context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
    Configuration.getInstance().load(context, sharedPreferences)

    Configuration.getInstance().userAgentValue = context.packageName
    true
  }

  val userLocationIcon: Drawable? = remember(context) {
    ContextCompat.getDrawable(context, R.drawable.presence_online)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    var mapView by remember { mutableStateOf<MapView?>(null) }

    DisposableEffect(Unit) {
      onDispose {
        mapView?.let { mv ->
          val currentZoom = mv.zoomLevelDouble
          val currentCenter = mv.mapCenter
          viewModel.saveMapState(currentZoom, currentCenter.latitude, currentCenter.longitude)
        }
      }
    }

    if (isMapInitialized) {
      AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
          MapView(ctx).apply {
            setMultiTouchControls(true)

            controller.setZoom(state.mapZoom)
            controller.setCenter(GeoPoint(state.mapCenterLat, state.mapCenterLon))

          }.also { mapView = it }
        },
        update = { mv ->
          mapView = mv
        }
      )
    }

    LaunchedEffect(mapView, state.devices, currentLocation) {
      mapView?.let { mv ->
        mv.overlays.clear()

        currentLocation?.let { location ->
          val locationMarker = Marker(mv).apply {
            position = location
            title = "Your Location"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            userLocationIcon?.let { icon = it }
          }
          mv.overlays.add(locationMarker)
        }

        state.devices.forEach { device ->
          device.location?.let { location ->
            val geoPoint = GeoPoint(location.latitude, location.longitude)
            val marker = Marker(mv).apply {
              position = geoPoint
              title = device.customName ?: device.serialNumber
              setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

              icon = getMarkerIconForStatus(context, device.status)

              setOnMarkerClickListener { _, _ ->
                onDeviceClick(device.id)
                true
              }
            }
            mv.overlays.add(marker)
          }
        }

        mv.invalidate()
      }
    }

    FloatingActionButton(
      onClick = {
        currentLocation?.let { location ->
          mapView?.controller?.animateTo(location)
        }
      },
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
    ) {
      Text("📍")
    }
  }
}

private fun getCurrentLocation(
  fusedLocationClient: FusedLocationProviderClient,
  onLocationReceived: (GeoPoint) -> Unit
) {
  try {
    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
      location?.let {
        onLocationReceived(GeoPoint(it.latitude, it.longitude))
      }
    }
  } catch (e: SecurityException) {
    // TODO: Handle permission denied
  }
}

private fun getMarkerIconForStatus(context: Context, status: DeviceStatus): Drawable? {
  val drawable = ContextCompat.getDrawable(context, OsmR.drawable.marker_default)?.mutate()

  val colorRes = when (status) {
    DeviceStatus.DEPLOYED -> android.R.color.holo_green_dark
    DeviceStatus.FIXING -> android.R.color.holo_orange_dark
    DeviceStatus.IN_STOCK -> android.R.color.holo_blue_dark
    DeviceStatus.DECOMMISSIONED -> android.R.color.darker_gray
  }

  val color = ContextCompat.getColor(context, colorRes)
  drawable?.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)

  return drawable
}