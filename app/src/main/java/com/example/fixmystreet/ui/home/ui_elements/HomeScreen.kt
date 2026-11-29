package com.example.fixmystreet.ui.home.ui_elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.overlapTop
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStats
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.components.ReportCard
import com.example.fixmystreet.ui.home.state_holder.HomeUiState
import com.example.fixmystreet.ui.home.state_holder.HomeViewModel
import com.example.fixmystreet.ui.theme.BackgroundOffWhite
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.StatusInProgress
import com.example.fixmystreet.ui.theme.StatusResolved
import com.example.fixmystreet.ui.theme.VioletDark
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun HomeScreen(
    unreadNotificationsCount: Int,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCreateReportClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onReportClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState.copy(unreadNotificationsCount = unreadNotificationsCount),
        onMenuClick = onMenuClick,
        onNotificationsClick = onNotificationsClick,
        onCreateReportClick = onCreateReportClick,
        onSeeAllClick = onSeeAllClick,
        onReportClick = onReportClick,
        onRetryClick = viewModel::onRetryClick
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCreateReportClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onReportClick: (String) -> Unit,
    onRetryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(LavenderPale, BackgroundOffWhite)))
            .verticalScroll(rememberScrollState())
    ) {
        HomeTopBar(
            unreadCount = uiState.unreadNotificationsCount,
            onMenuClick = onMenuClick,
            onNotificationsClick = onNotificationsClick
        )

        GreetingHeader(firstName = uiState.firstName)

        StatsRow(
            stats = uiState.stats,
            modifier = Modifier
                .overlapTop(40.dp)
                .padding(horizontal = 16.dp)
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ReportProblemButton(onClick = onCreateReportClick)

            NearbySection(
                uiState = uiState,
                onSeeAllClick = onSeeAllClick,
                onReportClick = onReportClick,
                onRetryClick = onRetryClick
            )
        }
    }
}

@Composable
private fun GreetingHeader(firstName: String) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.home_illustration),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (firstName.isBlank()) {
                    stringResource(R.string.home_greeting_anonymous)
                } else {
                    stringResource(R.string.home_greeting, firstName)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = VioletDark
            )
            Text(
                text = stringResource(R.string.home_greeting_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = VioletPrimary
            )
        }
    }
}

@Composable
private fun StatsRow(stats: ReportStats, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HomeStatCard(
            icon = Icons.Filled.Campaign,
            value = stats.total,
            label = stringResource(R.string.home_stat_reports),
            iconTint = VioletPrimary,
            textColor = VioletDark,
            containerColor = Color.White,
            modifier = Modifier.weight(1f)
        )
        HomeStatCard(
            icon = Icons.Filled.CheckCircle,
            value = stats.resolved,
            label = stringResource(R.string.home_stat_resolved),
            iconTint = StatusResolved,
            textColor = StatusResolved,
            containerColor = StatusResolved.copy(alpha = 0.12f).compositeOver(Color.White),
            modifier = Modifier.weight(1f)
        )
        HomeStatCard(
            icon = Icons.Filled.Schedule,
            value = stats.inProgress,
            label = stringResource(R.string.home_stat_in_progress),
            iconTint = StatusInProgress,
            textColor = StatusInProgress,
            containerColor = StatusInProgress.copy(alpha = 0.12f).compositeOver(Color.White),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ReportProblemButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(32.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Icon(imageVector = Icons.Filled.CameraAlt, contentDescription = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.home_report_problem),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null
        )
    }
}

@Composable
private fun NearbySection(
    uiState: HomeUiState,
    onSeeAllClick: () -> Unit,
    onReportClick: (String) -> Unit,
    onRetryClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.home_nearby_title),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onSeeAllClick) {
                Text(
                    text = stringResource(R.string.home_see_all),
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

        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            uiState.errorMessageRes != null -> ErrorState(
                messageRes = uiState.errorMessageRes,
                onRetryClick = onRetryClick,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.nearbyReports.isEmpty() -> Text(
                text = stringResource(R.string.home_no_reports),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            else -> uiState.nearbyReports.forEach { nearby ->
                ReportCard(
                    report = nearby.report,
                    onClick = { onReportClick(nearby.report.id) },
                    distanceMeters = nearby.distanceMeters,
                    showCategoryRow = false
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun HomeContentPreview() {
    FixMyStreetTheme {
        HomeContent(
            uiState = HomeUiState(
                firstName = "Ahmed",
                stats = ReportStats(total = 12, resolved = 8, inProgress = 4),
                nearbyReports = listOf(
                    NearbyReport(
                        report = Report(
                            id = "preview-1",
                            authorId = "user-1",
                            title = "Nid-de-poule dangereux",
                            description = "Nid-de-poule dangereux à proximité du carrefour.",
                            category = ReportCategory.ROADS,
                            status = ReportStatus.REPORTED,
                            location = ReportLocation(36.8419, 10.1658, "Centre-ville"),
                            photoBase64 = "",
                            createdAt = System.currentTimeMillis() - 10 * 86_400_000L,
                            supportersCount = 27,
                            estimatedResolution = ResolutionEstimate(minDays = 3, maxDays = 5)
                        ),
                        distanceMeters = 250
                    )
                ),
                isLoading = false,
                unreadNotificationsCount = 2
            ),
            onMenuClick = {},
            onNotificationsClick = {},
            onCreateReportClick = {},
            onSeeAllClick = {},
            onReportClick = {},
            onRetryClick = {}
        )
    }
}