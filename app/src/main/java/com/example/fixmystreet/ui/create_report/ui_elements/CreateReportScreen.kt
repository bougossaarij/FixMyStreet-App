
package com.example.fixmystreet.ui.create_report.ui_elements

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.fixmystreet.R
import com.example.fixmystreet.common.constants.ReportConstants
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.ui.components.formFieldColors
import com.example.fixmystreet.ui.create_report.ReportPhotoSource
import com.example.fixmystreet.ui.create_report.state_holder.CreateReportUiState
import com.example.fixmystreet.ui.create_report.state_holder.CreateReportViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme

@Composable
fun CreateReportScreen(
    onBackClick: () -> Unit,
    onReportCreated: () -> Unit,
    onSimilarReportClick: (String) -> Unit,
    viewModel: CreateReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // URI temporaire de la photo sélectionnée
    var pendingGalleryUri by remember {
        mutableStateOf<String?>(null)
    }

    // Permission pour accéder aux métadonnées GPS de la photo originale
    val mediaLocationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            val uri = pendingGalleryUri

            if (uri != null) {
                // On traite la photo même si la permission est refusée.
                // L'extraction GPS pourra simplement échouer.
                viewModel.onPhotoSelected(uri)
            }

            pendingGalleryUri = null
        }

    // Permission de localisation du téléphone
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

    // Observer la soumission du signalement
    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            onReportCreated()
        }
    }

    CreateReportContent(
        uiState = uiState,
        onBackClick = onBackClick,

        onPhotoSelected = { uri, source ->
            when (source) {

                ReportPhotoSource.CAMERA -> {
                    viewModel.onPhotoSelected(uri)
                    requestLocation()
                }

                ReportPhotoSource.GALLERY -> {
                    pendingGalleryUri = uri

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        mediaLocationPermissionLauncher.launch(
                            Manifest.permission.ACCESS_MEDIA_LOCATION
                        )
                    } else {
                        viewModel.onPhotoSelected(uri)
                        pendingGalleryUri = null
                    }
                }
            }
        },

        onTitleChange = viewModel::onTitleChange,
        onCategorySelected = viewModel::onCategorySelected,
        onDescriptionChange = viewModel::onDescriptionChange,
        onLocateClick = requestLocation,
        onSimilarReportClick = onSimilarReportClick,
        onSubmitClick = viewModel::onSubmitClick
    )
}

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

@Composable
private fun CreateReportContent(
    uiState: CreateReportUiState,
    onBackClick: () -> Unit,
    onPhotoSelected: (String, ReportPhotoSource) -> Unit,
    onTitleChange: (String) -> Unit,
    onCategorySelected: (ReportCategory) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onLocateClick: () -> Unit,
    onSimilarReportClick: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CreateReportTopBar(onBackClick = onBackClick)

        ReportPhotoSection(
            photoUri = uiState.photoUri,
            onPhotoSelected = onPhotoSelected
        )

        SectionLabel(text = stringResource(R.string.create_report_label_title))

        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isSubmitting,
            singleLine = true,
            placeholder = {
                Text(text = stringResource(R.string.create_report_title_hint))
            },
            shape = RoundedCornerShape(16.dp),
            colors = formFieldColors()
        )

        SectionLabel(text = stringResource(R.string.create_report_label_category))

        CategoryDropdown(
            selected = uiState.category,
            onSelected = onCategorySelected
        )

        SectionLabel(text = stringResource(R.string.create_report_label_description))

        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isSubmitting,
            minLines = 4,
            maxLines = 6,
            placeholder = {
                Text(text = stringResource(R.string.create_report_description_hint))
            },
            supportingText = {
                Text(
                    text = stringResource(
                        R.string.create_report_counter,
                        uiState.description.length,
                        ReportConstants.MAX_DESCRIPTION_LENGTH
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = formFieldColors()
        )

        SectionLabel(text = stringResource(R.string.create_report_label_location))

        LocationSection(
            location = uiState.location,
            isLocating = uiState.isLocating,
            onLocateClick = onLocateClick
        )
        if (uiState.similarReports.isNotEmpty()) {
            SimilarReportsSection(
                reports = uiState.similarReports,
                onReportClick = onSimilarReportClick
            )
        }

        uiState.errorMessageRes?.let { messageRes ->
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SubmitButton(
            isSubmitting = uiState.isSubmitting,
            onClick = onSubmitClick
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CreateReportTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back)
            )
        }

        Text(
            text = stringResource(R.string.create_report_title),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun SubmitButton(
    isSubmitting: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSubmitting,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.create_report_submit),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC, heightDp = 1100)
@Composable
private fun CreateReportContentPreview() {
    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CreateReportContent(
                uiState = CreateReportUiState(
                    title = "Nid-de-poule dangereux",
                    description = "Nid-de-poule dangereux à proximité du carrefour.",
                    category = ReportCategory.ROADS
                ),
                onBackClick = {},
                onPhotoSelected = { _, _ -> },
                onTitleChange = {},
                onCategorySelected = {},
                onDescriptionChange = {},
                onLocateClick = {},
                onSimilarReportClick = {},
                onSubmitClick = {}
            )
        }
    }
}
