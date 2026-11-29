package com.example.fixmystreet.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.ageInDays
import com.example.fixmystreet.common.extensions.toDisplayDate
import androidx.compose.ui.text.style.TextOverflow
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.StatusReported
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun ReportCard(
    report: Report,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    distanceMeters: Int? = null,
    showCategoryRow: Boolean = true
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box {
            ReportPhoto(
                photoBase64 = report.photoBase64,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )
            StatusAgeBadge(
                report = report,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            )
        }

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = report.title, style = MaterialTheme.typography.titleLarge)
            if (showCategoryRow) {
                CategoryAndDateRow(report = report)
            }
            LocationRow(report = report, distanceMeters = distanceMeters)
            InfoRow(report = report)
        }
    }
}

@Composable
fun StatusAgeBadge(report: Report, modifier: Modifier = Modifier) {
    val resources = LocalContext.current.resources
    val days = report.createdAt.ageInDays()
    val ageLabel = if (days == 0) {
        stringResource(R.string.report_age_today)
    } else {
        resources.getQuantityString(R.plurals.days_count, days, days)
    }

    val label = if (report.isPendingSync) {
        stringResource(R.string.report_pending_sync)
    } else {
        "${stringResource(report.status.labelRes())} • $ageLabel"
    }
    val color = if (report.isPendingSync) VioletPrimary else report.status.badgeColor()

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CategoryAndDateRow(report: Report) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = report.category.icon(),
                contentDescription = null,
                tint = VioletPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(report.category.labelRes()),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = report.createdAt.toDisplayDate(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LocationRow(report: Report, distanceMeters: Int?) {
    val place = report.location.address ?: stringResource(
        R.string.create_report_location_coordinates,
        report.location.latitude,
        report.location.longitude
    )
    val label = if (distanceMeters != null) {
        "$place • ${formatDistance(distanceMeters)}"
    } else {
        place
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = VioletPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun formatDistance(meters: Int): String =
    if (meters < 1000) {
        stringResource(R.string.report_distance_m, meters)
    } else {
        stringResource(R.string.report_distance_km, meters / 1000.0)
    }

@Composable
private fun InfoRow(report: Report) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = LavenderPale
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            InfoItem(
                icon = Icons.Filled.Groups,
                value = report.supportersCount.toString(),
                label = stringResource(R.string.home_citizens_label)
            )

            report.estimatedResolution?.let { estimate ->
                InfoItem(
                    icon = Icons.Filled.Schedule,
                    value = stringResource(
                        R.string.home_estimate_days,
                        estimate.minDays,
                        estimate.maxDays
                    ),
                    label = stringResource(R.string.home_estimate_label)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = StatusReported,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = report.supportersCount.toString(),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun InfoItem(icon: ImageVector, value: String, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VioletPrimary,
            modifier = Modifier.size(22.dp)
        )
        Column {
            Text(text = value, style = MaterialTheme.typography.titleMedium)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}