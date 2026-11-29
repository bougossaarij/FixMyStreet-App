package com.example.fixmystreet.ui.report_details.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.domain.models.StatusHistoryEntry
import com.example.fixmystreet.domain.use_cases.reports.GetStatusTimelineUseCase
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.components.ticketNumber
import com.example.fixmystreet.ui.report_details.state_holder.ReportTrackingUiState
import com.example.fixmystreet.ui.report_details.state_holder.ReportTrackingViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun ReportTrackingScreen(
    onBackClick: () -> Unit,
    viewModel: ReportTrackingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReportTrackingContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick
    )
}

@Composable
private fun ReportTrackingContent(
    uiState: ReportTrackingUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit
) {
    val report = uiState.report

    Column(modifier = Modifier.fillMaxSize()) {
        TrackingTopBar(onBackClick = onBackClick)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                report != null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    TicketCard(report = report)
                    StatusTimeline(steps = uiState.steps)
                    EstimateSection(estimate = report.estimatedResolution)
                }

                uiState.errorMessageRes != null -> ErrorState(
                    messageRes = uiState.errorMessageRes,
                    onRetryClick = onRetryClick,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun TrackingTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back)
            )
        }
        Text(
            text = stringResource(R.string.tracking_title),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun TicketCard(report: Report) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LavenderPale,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.tracking_ticket, report.ticketNumber()),
                style = MaterialTheme.typography.titleLarge,
                color = VioletPrimary
            )
            Text(
                text = report.title,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC, heightDp = 1000)
@Composable
private fun ReportTrackingContentPreview() {
    val createdAt = System.currentTimeMillis() - 3 * 86_400_000L
    val report = Report(
        id = "k3p9xa7d2f",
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

    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReportTrackingContent(
                uiState = ReportTrackingUiState(
                    isLoading = false,
                    report = report,
                    steps = GetStatusTimelineUseCase().invoke(report)
                ),
                onBackClick = {},
                onRetryClick = {}
            )
        }
    }
}