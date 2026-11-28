package com.example.fixmystreet.ui.report_list.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.NearbyReport
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.components.ReportCard
import com.example.fixmystreet.ui.components.formFieldColors
import com.example.fixmystreet.ui.report_list.state_holder.ReportListUiState
import com.example.fixmystreet.ui.report_list.state_holder.ReportListViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme

@Composable
fun ReportListScreen(
    onlyMine: Boolean,
    onBackClick: () -> Unit,
    onReportClick: (String) -> Unit,
    viewModel: ReportListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(onlyMine) { viewModel.setOnlyMine(onlyMine) }

    ReportListContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onStatusSelected = viewModel::onStatusSelected,
        onRetryClick = viewModel::onRetryClick,
        onReportClick = onReportClick
    )
}

@Composable
private fun ReportListContent(
    uiState: ReportListUiState,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (ReportCategory?) -> Unit,
    onStatusSelected: (ReportStatus?) -> Unit,
    onRetryClick: () -> Unit,
    onReportClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ReportListTopBar(onlyMine = uiState.onlyMine, onBackClick = onBackClick)

        SearchField(
            query = uiState.query,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        CategoryFilterRow(
            selected = uiState.selectedCategory,
            onSelected = onCategorySelected,
            modifier = Modifier.padding(top = 8.dp)
        )
        StatusFilterRow(
            selected = uiState.selectedStatus,
            onSelected = onStatusSelected
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                uiState.errorMessageRes != null -> ErrorState(
                    messageRes = uiState.errorMessageRes,
                    onRetryClick = onRetryClick,
                    modifier = Modifier.align(Alignment.Center)
                )

                uiState.reports.isEmpty() -> Text(
                    text = stringResource(R.string.report_list_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(items = uiState.reports, key = { nearby -> nearby.report.id }) { nearby ->
                        ReportCard(
                            report = nearby.report,
                            distanceMeters = nearby.distanceMeters,
                            onClick = { onReportClick(nearby.report.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportListTopBar(onlyMine: Boolean, onBackClick: () -> Unit) {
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
            text = stringResource(
                if (onlyMine) R.string.nav_my_reports else R.string.home_nearby_title
            ),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(text = stringResource(R.string.report_list_search_hint)) },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.report_list_clear_search)
                    )
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        colors = formFieldColors()
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC, heightDp = 800)
@Composable
private fun ReportListContentPreview() {
    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReportListContent(
                uiState = ReportListUiState(
                    isLoading = false,
                    reports = listOf(
                        NearbyReport(
                            report = Report(
                                id = "preview-1",
                                authorId = "user-1",
                                title = "Nid-de-poule dangereux",
                                description = "Nid-de-poule dangereux à proximité du carrefour.",
                                category = ReportCategory.ROADS,
                                status = ReportStatus.REPORTED,
                                location = ReportLocation(36.8419, 10.1658, "Centre-ville, Tunis"),
                                photoBase64 = "",
                                createdAt = System.currentTimeMillis() - 10 * 86_400_000L,
                                supportersCount = 27,
                                estimatedResolution = ResolutionEstimate(minDays = 3, maxDays = 5)
                            ),
                            distanceMeters = 250
                        )
                    )
                ),
                onBackClick = {},
                onQueryChange = {},
                onCategorySelected = {},
                onStatusSelected = {},
                onRetryClick = {},
                onReportClick = {}
            )
        }
    }
}
