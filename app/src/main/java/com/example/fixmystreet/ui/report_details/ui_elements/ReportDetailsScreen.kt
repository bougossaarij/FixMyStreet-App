package com.example.fixmystreet.ui.report_details.ui_elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.toDisplayDate
import com.example.fixmystreet.common.extensions.toDisplayDateTime
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.domain.models.StatusHistoryEntry
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.components.ReportPhoto
import com.example.fixmystreet.ui.components.StatusAgeBadge
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.components.icon
import com.example.fixmystreet.ui.components.labelRes
import com.example.fixmystreet.ui.report_details.state_holder.ReportDetailsUiState
import com.example.fixmystreet.ui.report_details.state_holder.ReportDetailsViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.StatusResolved
import com.example.fixmystreet.ui.theme.VioletPrimary
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.ui.text.style.TextAlign
import com.example.fixmystreet.ui.theme.StatusReported
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.ButtonDefaults

@Composable
fun ReportDetailsScreen(
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    viewModel: ReportDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onBackClick()
        }
    }

    ReportDetailsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick,
        onSupportClick = viewModel::onSupportClick,
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onHistoryClick = onHistoryClick
    )
}

@Composable
private fun ReportDetailsContent(
    uiState: ReportDetailsUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onSupportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val report = uiState.report

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            report != null -> ReportDetailsBody(
                report = report,
                uiState = uiState,
                onSupportClick = onSupportClick,
                onDeleteClick = onDeleteClick,
                onHistoryClick = onHistoryClick
            )
            uiState.errorMessageRes != null -> ErrorState(
                messageRes = uiState.errorMessageRes,
                onRetryClick = onRetryClick,
                modifier = Modifier.align(Alignment.Center)
            )
            else -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        BackButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )

        if (uiState.showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = onDeleteDismiss,
                title = { Text(text = stringResource(R.string.report_delete_confirmation_title)) },
                text = { Text(text = stringResource(R.string.report_delete_confirmation_message)) },
                confirmButton = {
                    TextButton(onClick = onDeleteConfirm) {
                        Text(text = stringResource(R.string.report_delete), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDeleteDismiss) {
                        Text(text = stringResource(R.string.common_cancel))
                    }
                }
            )
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 4.dp,
        modifier = modifier.size(44.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReportDetailsBody(
    report: Report,
    uiState: ReportDetailsUiState,
    onSupportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            ReportPhoto(
                photoBase64 = report.photoBase64,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            )
            StatusAgeBadge(
                report = report,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = report.title, style = MaterialTheme.typography.headlineMedium)
            PlaceAndCategory(report = report)
            DescriptionSection(description = report.description)
            CitizensSection(supportersCount = report.supportersCount)
            SupportSection(
                uiState = uiState,
                supportersCount = report.supportersCount,
                onSupportClick = onSupportClick
            )
            DeleteSection(
                report = report,
                uiState = uiState,
                onDeleteClick = onDeleteClick
            )
            EstimateSection(estimate = report.estimatedResolution)
            StatusSummarySection(report = report, onHistoryClick = onHistoryClick)
        }
    }
}

@Composable
private fun SupportSection(
    uiState: ReportDetailsUiState,
    supportersCount: Int,
    onSupportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            uiState.isOwnReport -> Text(
                text = stringResource(R.string.details_own_report),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.hasSupported -> Surface(
                shape = RoundedCornerShape(28.dp),
                color = StatusResolved.copy(alpha = 0.12f).compositeOver(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StatusResolved
                    )
                    Spacer12()
                    Text(
                        text = stringResource(R.string.details_supported),
                        style = MaterialTheme.typography.titleMedium,
                        color = StatusResolved
                    )
                }
            }

            else -> Button(
                onClick = onSupportClick,
                enabled = !uiState.isSupporting,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSupporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = StatusReported,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer12()
                    Text(
                        text = "${stringResource(R.string.details_support_button)} ($supportersCount)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        uiState.supportErrorRes?.let { messageRes ->
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DeleteSection(
    report: Report,
    uiState: ReportDetailsUiState,
    onDeleteClick: () -> Unit
) {
    if (uiState.isOwnReport && report.status == ReportStatus.REPORTED) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (report.supportersCount <= 1) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    enabled = !uiState.isDeleting,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.report_delete),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.error_report_cannot_delete_supporters),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            uiState.deleteErrorRes?.let { messageRes ->
                Text(
                    text = stringResource(messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun Spacer12() {
    Spacer(modifier = Modifier.width(8.dp))
}

@Composable
private fun PlaceAndCategory(report: Report) {
    val place = report.location.address ?: stringResource(
        R.string.create_report_location_coordinates,
        report.location.latitude,
        report.location.longitude
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(text = place, style = MaterialTheme.typography.bodyLarge)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = report.category.icon(),
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "${stringResource(report.category.labelRes())} • ${report.createdAt.toDisplayDate()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DescriptionSection(description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.details_description_label),
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun CitizensSection(supportersCount: Int) {
    val resources = LocalContext.current.resources

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = LavenderPale
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = VioletPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = resources.getQuantityString(
                        R.plurals.details_citizens_reported,
                        supportersCount,
                        supportersCount
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (supportersCount > 1) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StatusResolved.copy(alpha = 0.12f).compositeOver(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StatusResolved
                    )
                    Text(
                        text = stringResource(R.string.details_shared_by_many),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun EstimateSection(estimate: ResolutionEstimate?) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.details_estimate_title),
                    style = MaterialTheme.typography.titleMedium
                )
                if (estimate != null) {
                    Text(
                        text = stringResource(
                            R.string.details_estimate_range,
                            estimate.minDays,
                            estimate.maxDays
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = StatusResolved
                    )
                    Text(
                        text = stringResource(R.string.details_estimate_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.details_estimate_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusSummarySection(report: Report, onHistoryClick: () -> Unit) {
    val lastChange = report.statusHistory.maxOfOrNull { it.timestamp } ?: report.createdAt

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.details_status_tracking),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onHistoryClick) {
                Text(
                    text = stringResource(R.string.details_view_history),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = report.status.badgeColor(),
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    text = stringResource(report.status.labelRes()),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = lastChange.toDisplayDateTime(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC, heightDp = 1200)
@Composable
private fun ReportDetailsContentPreview() {
    val createdAt = System.currentTimeMillis() - 10 * 86_400_000L
    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReportDetailsContent(
                uiState = ReportDetailsUiState(
                    isLoading = false,
                    report = Report(
                        id = "preview-1",
                        authorId = "user-1",
                        title = "Nid-de-poule dangereux",
                        description = "Nid-de-poule dangereux à proximité du carrefour.",
                        category = ReportCategory.ROADS,
                        status = ReportStatus.TAKEN_IN_CHARGE,
                        location = ReportLocation(36.8419, 10.1658, "Centre-ville, Tunis"),
                        photoBase64 = "",
                        createdAt = createdAt,
                        supportersCount = 27,
                        estimatedResolution = ResolutionEstimate(minDays = 3, maxDays = 5),
                        statusHistory = listOf(
                            StatusHistoryEntry(ReportStatus.REPORTED, createdAt),
                            StatusHistoryEntry(
                                ReportStatus.TAKEN_IN_CHARGE,
                                createdAt + 86_400_000L,
                                "Par les services municipaux"
                            )
                        )
                    )
                ),
                onBackClick = {},
                onRetryClick = {},
                onSupportClick = {},
                onDeleteClick = {},
                onDeleteDismiss = {},
                onDeleteConfirm = {},
                onHistoryClick = {}
            )
        }
    }
}
