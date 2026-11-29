package com.example.fixmystreet.ui.map.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.Report
import com.example.fixmystreet.domain.models.ReportCategory
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.domain.models.ReportStatus
import com.example.fixmystreet.domain.models.ResolutionEstimate
import com.example.fixmystreet.ui.components.ReportPhoto
import com.example.fixmystreet.ui.components.StatusAgeBadge
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun MapReportCard(
    report: Report,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReportPhoto(
                photoBase64 = report.photoBase64,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusAgeBadge(report = report)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CardInfo(
                        icon = Icons.Filled.Groups,
                        text = report.supportersCount.toString()
                    )
                    report.estimatedResolution?.let { estimate ->
                        CardInfo(
                            icon = Icons.Filled.Schedule,
                            text = stringResource(
                                R.string.home_estimate_days,
                                estimate.minDays,
                                estimate.maxDays
                            )
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = VioletPrimary
            )
        }
    }
}

@Composable
private fun CardInfo(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VioletPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun MapReportCardPreview() {
    FixMyStreetTheme {
        MapReportCard(
            report = Report(
                id = "preview-1",
                authorId = "user-1",
                title = "Nid-de-poule dangereux",
                description = "",
                category = ReportCategory.ROADS,
                status = ReportStatus.REPORTED,
                location = ReportLocation(36.8419, 10.1658, "Centre-ville"),
                photoBase64 = "",
                createdAt = System.currentTimeMillis() - 10 * 86_400_000L,
                supportersCount = 27,
                estimatedResolution = ResolutionEstimate(minDays = 3, maxDays = 5)
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}