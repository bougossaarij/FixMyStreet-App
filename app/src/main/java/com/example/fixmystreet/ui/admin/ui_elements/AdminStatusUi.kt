package com.example.fixmystreet.ui.admin.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.components.labelRes

fun ReportStatus.adminIcon(): ImageVector = when (this) {
    ReportStatus.REPORTED -> Icons.Filled.Error
    ReportStatus.TAKEN_IN_CHARGE -> Icons.Filled.Schedule
    ReportStatus.IN_PROGRESS -> Icons.Filled.Settings
    ReportStatus.RESOLVED -> Icons.Filled.CheckCircle
}

@Composable
fun AdminStatusBadge(status: ReportStatus, modifier: Modifier = Modifier) {
    val color = status.badgeColor()

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color.copy(alpha = 0.15f).compositeOver(Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = status.adminIcon(),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(status.labelRes()),
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}