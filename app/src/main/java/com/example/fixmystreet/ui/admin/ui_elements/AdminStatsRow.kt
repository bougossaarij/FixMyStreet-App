package com.example.fixmystreet.ui.admin.ui_elements

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.AdminReportStats
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun AdminStatsRow(stats: AdminReportStats?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            icon = Icons.Filled.Campaign,
            tint = VioletPrimary,
            value = stats?.total,
            labelRes = R.string.admin_stat_total,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = ReportStatus.REPORTED.adminIcon(),
            tint = ReportStatus.REPORTED.badgeColor(),
            value = stats?.reported,
            labelRes = R.string.admin_stat_reported,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = ReportStatus.TAKEN_IN_CHARGE.adminIcon(),
            tint = ReportStatus.TAKEN_IN_CHARGE.badgeColor(),
            value = stats?.takenInCharge,
            labelRes = R.string.admin_stat_taken_in_charge,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = ReportStatus.IN_PROGRESS.adminIcon(),
            tint = ReportStatus.IN_PROGRESS.badgeColor(),
            value = stats?.inProgress,
            labelRes = R.string.admin_stat_in_progress,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = ReportStatus.RESOLVED.adminIcon(),
            tint = ReportStatus.RESOLVED.badgeColor(),
            value = stats?.resolved,
            labelRes = R.string.admin_stat_resolved,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    tint: Color,
    value: Int?,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.10f).compositeOver(Color.White)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value?.toString() ?: "–",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2
            )
        }
    }
}