package com.example.fixmystreet.ui.map.ui_elements

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.map.state_holder.MapUiState
import com.example.fixmystreet.ui.map.state_holder.MapViewModel
import com.example.fixmystreet.ui.report_list.ui_elements.CategoryFilterRow
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun MapScreen(
    onReportClick: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { granted -> granted }) {
            viewModel.onLocateClick()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestLocation: () -> Unit = {
        val hasPermission = LOCATION_PERMISSIONS.any { permission ->
            ContextCompat.checkSelfPermission(context, permission) ==
                    PackageManager.PERMISSION_GRANTED
        }
        if (hasPermission) {
            viewModel.onLocateClick()
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    LaunchedEffect(Unit) {
        if (viewModel.uiState.value.userLocation == null) requestLocation()
    }

    MapContent(
        uiState = uiState,
        onCategorySelected = viewModel::onCategorySelected,
        onMarkerClick = viewModel::onMarkerClick,
        onMapClick = viewModel::onMapClick,
        onLocateClick = requestLocation,
        onRetryClick = viewModel::onRetryClick,
        onReportClick = onReportClick
    )
}

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

@Composable
private fun MapContent(
    uiState: MapUiState,
    onCategorySelected: (ReportCategory?) -> Unit,
    onMarkerClick: (String) -> Unit,
    onMapClick: () -> Unit,
    onLocateClick: () -> Unit,
    onRetryClick: () -> Unit,
    onReportClick: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        OsmMapView(
            reports = uiState.reports,
            userLocation = uiState.userLocation,
            recenterRequest = uiState.recenterRequest,
            onMarkerClick = onMarkerClick,
            onMapClick = onMapClick,
            modifier = Modifier.fillMaxSize()
        )

        MapTopPanel(
            uiState = uiState,
            onCategorySelected = onCategorySelected,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LocateButton(isLocating = uiState.isLocating, onClick = onLocateClick)

            uiState.selectedReport?.let { report ->
                MapReportCard(report = report, onClick = { onReportClick(report.id) })
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        uiState.errorMessageRes?.let { messageRes ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                ErrorState(messageRes = messageRes, onRetryClick = onRetryClick)
            }
        }
    }
}

@Composable
private fun MapTopPanel(
    uiState: MapUiState,
    onCategorySelected: (ReportCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = stringResource(R.string.map_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            CategoryFilterRow(
                selected = uiState.selectedCategory,
                onSelected = onCategorySelected
            )
            uiState.locationMessageRes?.let { messageRes ->
                Text(
                    text = stringResource(messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LocateButton(isLocating: Boolean, onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color.White,
        contentColor = VioletPrimary
    ) {
        if (isLocating) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = stringResource(R.string.map_locate)
            )
        }
    }
}