package com.example.fixmystreet.ui.notifications.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.AppNotification
import com.example.fixmystreet.domain.models.NotificationType
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.ui.components.ErrorState
import com.example.fixmystreet.ui.notifications.state_holder.NotificationsUiState
import com.example.fixmystreet.ui.notifications.state_holder.NotificationsViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun NotificationsScreen(
    onNotificationClick: (reportId: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsContent(
        uiState = uiState,
        onNotificationClick = { notification ->
            viewModel.onNotificationClick(notification.id)
            onNotificationClick(notification.reportId)
        },
        onMarkAllClick = viewModel::onMarkAllClick,
        onRetryClick = viewModel::onRetryClick,
        onBackClick = onBackClick
    )
}

@Composable
private fun NotificationsContent(
    uiState: NotificationsUiState,
    onNotificationClick: (AppNotification) -> Unit,
    onMarkAllClick: () -> Unit,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotificationsTopBar(onBackClick = onBackClick)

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

                uiState.notifications.isEmpty() -> Text(
                    text = stringResource(R.string.notifications_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = uiState.notifications, key = { it.id }) { notification ->
                        NotificationItem(
                            notification = notification,
                            onClick = { onNotificationClick(notification) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }

        if (uiState.hasUnread) {
            MarkAllReadButton(onClick = onMarkAllClick)
        }
    }
}

@Composable
private fun NotificationsTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back)
            )
        }
        Icon(
            imageVector = Icons.Filled.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.nav_notifications),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun MarkAllReadButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = LavenderPale,
            contentColor = VioletPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(52.dp)
    ) {
        Icon(imageVector = Icons.Filled.Check, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.notifications_mark_all_read),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC, heightDp = 800)
@Composable
private fun NotificationsContentPreview() {
    val now = System.currentTimeMillis()
    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NotificationsContent(
                uiState = NotificationsUiState(
                    isLoading = false,
                    notifications = listOf(
                        AppNotification(
                            id = "1",
                            type = NotificationType.STATUS_CHANGED,
                            reportId = "r1",
                            reportTitle = "Nid-de-poule dangereux",
                            status = ReportStatus.RESOLVED,
                            estimate = null,
                            createdAt = now - 4 * 86_400_000L,
                            isRead = false
                        ),
                        AppNotification(
                            id = "2",
                            type = NotificationType.ESTIMATE_CHANGED,
                            reportId = "r2",
                            reportTitle = "Lampadaire en panne",
                            status = null,
                            estimate = ResolutionEstimate(minDays = 3, maxDays = 5),
                            createdAt = now - 2 * 86_400_000L,
                            isRead = false
                        ),
                        AppNotification(
                            id = "3",
                            type = NotificationType.STATUS_CHANGED,
                            reportId = "r1",
                            reportTitle = "Nid-de-poule dangereux",
                            status = ReportStatus.TAKEN_IN_CHARGE,
                            estimate = null,
                            createdAt = now - 86_400_000L,
                            isRead = true
                        )
                    )
                ),
                onNotificationClick = {},
                onMarkAllClick = {},
                onRetryClick = {},
                onBackClick = {}
            )
        }
    }
}
