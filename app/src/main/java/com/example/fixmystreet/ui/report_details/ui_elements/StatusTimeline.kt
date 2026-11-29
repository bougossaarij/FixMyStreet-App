package com.example.fixmystreet.ui.report_details.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.toDisplayDateTime
import com.example.fixmystreet.domain.models.TimelineStep
import com.example.fixmystreet.domain.models.TimelineStepState
import com.example.fixmystreet.ui.components.timelineLabelRes
import com.example.fixmystreet.ui.theme.Lavender
import com.example.fixmystreet.ui.theme.StatusInProgress
import com.example.fixmystreet.ui.theme.StatusResolved

@Composable
fun StatusTimeline(
    steps: List<TimelineStep>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, step ->
            TimelineRow(step = step, isLast = index == steps.lastIndex)
        }
    }
}

@Composable
private fun TimelineRow(step: TimelineStep, isLast: Boolean) {
    val isPending = step.state == TimelineStepState.PENDING

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TimelineIcon(state = step.state)
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(
                            if (step.state == TimelineStepState.DONE) StatusResolved else Lavender
                        )
                )
            }
        }

        Column(
            modifier = Modifier.padding(bottom = if (isLast) 0.dp else 22.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(step.status.timelineLabelRes()),
                style = MaterialTheme.typography.titleMedium,
                color = if (isPending) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = step.timestamp?.toDisplayDateTime()
                    ?: stringResource(R.string.tracking_pending),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            step.note?.let { note ->
                Text(text = note, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun TimelineIcon(state: TimelineStepState) {
    when (state) {
        TimelineStepState.DONE -> Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = StatusResolved,
            modifier = Modifier.size(30.dp)
        )

        TimelineStepState.CURRENT -> Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = StatusInProgress,
            modifier = Modifier.size(30.dp)
        )

        TimelineStepState.PENDING -> Box(
            modifier = Modifier
                .size(30.dp)
                .padding(3.dp)
                .border(width = 2.dp, color = Lavender, shape = CircleShape)
        )
    }
}