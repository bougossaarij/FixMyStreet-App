package com.example.fixmystreet.ui.admin.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.admin.state_holder.AdminReportsUiState
import com.example.fixmystreet.ui.admin.state_holder.AdminReportsViewModel
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.report_list.ui_elements.StatusFilterRow
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun AdminReportsScreen(
    onReportClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: AdminReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Recompte les statistiques à chaque retour sur cet écran (après une modification, par exemple)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshStats()
    }

    AdminReportsContent(
        uiState = uiState,
        onReportClick = onReportClick,
        onLogoutClick = onLogoutClick,
        onStatusSelected = viewModel::onStatusSelected,
        onLoadMoreClick = viewModel::onLoadMoreClick,
        onRetryClick = viewModel::onRetryClick
    )
}

@Composable
private fun AdminReportsContent(
    uiState: AdminReportsUiState,
    onReportClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onStatusSelected: (ReportStatus?) -> Unit,
    onLoadMoreClick: () -> Unit,
    onRetryClick: () -> Unit
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val errorRes = uiState.errorMessageRes

    Column(modifier = Modifier.fillMaxSize()) {
        AdminReportsHeader(onLogoutClick = onLogoutClick)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp + bottomInset),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AdminStatsRow(
                    stats = uiState.stats,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                Text(
                    text = stringResource(R.string.admin_all_reports),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                StatusFilterRow(
                    selected = uiState.selectedStatus,
                    onSelected = onStatusSelected
                )
            }

            if (uiState.reports.isNotEmpty()) {
                items(uiState.reports, key = { it.id }) { report ->
                    AdminReportCard(
                        report = report,
                        onClick = { onReportClick(report.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                if (uiState.canLoadMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = onLoadMoreClick,
                                enabled = !uiState.isLoading
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(text = stringResource(R.string.admin_load_more))
                                }
                            }
                        }
                    }
                }
            } else if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (errorRes != null) {
                item {
                    ErrorState(
                        messageRes = errorRes,
                        onRetryClick = onRetryClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    Text(
                        text = stringResource(R.string.report_list_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminReportsHeader(onLogoutClick: () -> Unit) {
    AdminHeaderSurface {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = VioletPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.admin_header_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.admin_header_welcome),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            IconButton(onClick = onLogoutClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.profile_logout),
                    tint = Color.White
                )
            }
        }
    }
}