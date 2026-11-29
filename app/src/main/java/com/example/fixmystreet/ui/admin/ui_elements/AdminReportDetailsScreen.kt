package com.example.fixmystreet.ui.admin.ui_elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.toDisplayDateTime
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.admin.state_holder.AdminReportDetailsUiState
import com.example.fixmystreet.ui.admin.state_holder.AdminReportDetailsViewModel
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.components.ReportPhoto
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.components.formFieldColors
import com.example.fixmystreet.ui.components.icon
import com.example.fixmystreet.ui.components.labelRes
import com.example.fixmystreet.ui.theme.Lavender
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.StatusResolved
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun AdminReportDetailsScreen(
    onBackClick: () -> Unit,
    viewModel: AdminReportDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AdminReportDetailsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick,
        onStatusSelected = viewModel::onStatusSelected,
        onMinDaysChange = viewModel::onMinDaysChange,
        onMaxDaysChange = viewModel::onMaxDaysChange,
        onNoteChange = viewModel::onNoteChange,
        onSaveClick = viewModel::onSaveClick
    )
}

@Composable
private fun AdminReportDetailsContent(
    uiState: AdminReportDetailsUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onStatusSelected: (ReportStatus) -> Unit,
    onMinDaysChange: (String) -> Unit,
    onMaxDaysChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val report = uiState.report
    val errorRes = uiState.errorMessageRes

    Column(modifier = Modifier.fillMaxSize()) {
        AdminDetailsHeader(onBackClick = onBackClick)

        when {
            report != null -> AdminReportDetailsBody(
                report = report,
                uiState = uiState,
                onStatusSelected = onStatusSelected,
                onMinDaysChange = onMinDaysChange,
                onMaxDaysChange = onMaxDaysChange,
                onNoteChange = onNoteChange,
                onSaveClick = onSaveClick,
                modifier = Modifier.weight(1f)
            )

            errorRes != null -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ErrorState(
                    messageRes = errorRes,
                    onRetryClick = onRetryClick,
                    modifier = Modifier
                )
            }

            else -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun AdminDetailsHeader(onBackClick: () -> Unit) {
    AdminHeaderSurface {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = Color.White
                )
            }
            Text(
                text = stringResource(R.string.admin_details_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun AdminReportDetailsBody(
    report: Report,
    uiState: AdminReportDetailsUiState,
    onStatusSelected: (ReportStatus) -> Unit,
    onMinDaysChange: (String) -> Unit,
    onMaxDaysChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReportPhoto(
                photoBase64 = report.photoBase64,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            Text(text = report.title, style = MaterialTheme.typography.headlineSmall)
            ReportInfoRows(report = report)
            ReporterCard(report = report)
            DescriptionBlock(description = report.description)

            StatusEditCard(
                uiState = uiState,
                onStatusSelected = onStatusSelected,
                onMinDaysChange = onMinDaysChange,
                onMaxDaysChange = onMaxDaysChange,
                onNoteChange = onNoteChange
            )
        }
        SaveBar(uiState = uiState, onSaveClick = onSaveClick)
    }
}

// ============================ 5B ============================

@Composable
private fun ReportInfoRows(report: Report) {
    val place = report.location.address ?: stringResource(
        R.string.create_report_location_coordinates,
        report.location.latitude,
        report.location.longitude
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        InfoLine(
            imageVector = report.category.icon(),
            text = stringResource(report.category.labelRes())
        )
        InfoLine(imageVector = Icons.Filled.LocationOn, text = place)
        InfoLine(imageVector = Icons.Filled.DateRange, text = report.createdAt.toDisplayDateTime())
    }
}

@Composable
private fun InfoLine(imageVector: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = VioletPrimary,
            modifier = Modifier.size(20.dp)
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ReporterCard(report: Report) {
    val resources = LocalContext.current.resources

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LavenderPale,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.admin_reported_by),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.admin_citizen_label, report.authorId.take(6)),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = VioletPrimary
                )
                Text(
                    text = resources.getQuantityString(
                        R.plurals.admin_supporters_count,
                        report.supportersCount,
                        report.supportersCount
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun DescriptionBlock(description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.details_description_label),
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = description, style = MaterialTheme.typography.bodyLarge)
    }
}

// ============================ 5C ============================

@Composable
private fun StatusEditCard(
    uiState: AdminReportDetailsUiState,
    onStatusSelected: (ReportStatus) -> Unit,
    onMinDaysChange: (String) -> Unit,
    onMaxDaysChange: (String) -> Unit,
    onNoteChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LavenderPale,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(
                imageVector = Icons.Filled.Refresh,
                text = stringResource(R.string.admin_modify_status)
            )

            ReportStatus.entries.chunked(2).forEach { rowStatuses ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowStatuses.forEach { status ->
                        StatusOption(
                            status = status,
                            selected = uiState.selectedStatus == status,
                            onClick = { onStatusSelected(status) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (uiState.isStatusChanged) {
                OutlinedTextField(
                    value = uiState.note,
                    onValueChange = onNoteChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.admin_note_label)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = formFieldColors()
                )
            }

            SectionTitle(
                imageVector = Icons.Filled.Schedule,
                text = stringResource(R.string.details_estimate_title)
            )
            EstimateInputFields(
                minDaysText = uiState.minDaysText,
                maxDaysText = uiState.maxDaysText,
                onMinChange = onMinDaysChange,
                onMaxChange = onMaxDaysChange
            )
        }
    }
}

@Composable
private fun SectionTitle(imageVector: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(imageVector = imageVector, contentDescription = null, tint = VioletPrimary)
        Text(text = text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun StatusOption(
    status: ReportStatus,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = status.badgeColor()

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = if (selected) color.copy(alpha = 0.18f).compositeOver(Color.White) else Color.White,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) color else Lavender
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = status.adminIcon(),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(status.labelRes()),
                style = MaterialTheme.typography.labelLarge,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EstimateInputFields(
    minDaysText: String,
    maxDaysText: String,
    onMinChange: (String) -> Unit,
    onMaxChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = minDaysText,
            onValueChange = { onMinChange(it.filter { char -> char.isDigit() }) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            label = { Text(text = stringResource(R.string.admin_min_days)) },
            shape = RoundedCornerShape(12.dp),
            colors = formFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(
            value = maxDaysText,
            onValueChange = { onMaxChange(it.filter { char -> char.isDigit() }) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            label = { Text(text = stringResource(R.string.admin_max_days)) },
            shape = RoundedCornerShape(12.dp),
            colors = formFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
private fun SaveBar(uiState: AdminReportDetailsUiState, onSaveClick: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.saveErrorRes?.let { messageRes ->
                Text(
                    text = stringResource(messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (uiState.isSaved) {
                Text(
                    text = stringResource(R.string.admin_saved),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusResolved,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Button(
                onClick = onSaveClick,
                enabled = uiState.hasChanges && !uiState.isSaving,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.admin_save),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
