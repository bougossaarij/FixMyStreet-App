package com.example.fixmystreet.ui.create_report.ui_elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.domain.models.ReportLocation
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun LocationSection(
    location: ReportLocation?,
    isLocating: Boolean,
    onLocateClick: () -> Unit,
    onAdjustClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locationText = when {
        isLocating -> stringResource(R.string.create_report_location_searching)
        location == null -> stringResource(R.string.create_report_location_undefined)
        location.address != null -> location.address
        else -> stringResource(
            R.string.create_report_location_coordinates,
            location.latitude,
            location.longitude
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = VioletPrimary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = locationText,
                style = MaterialTheme.typography.bodyLarge,
                color = if (location == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onAdjustClick) {
                Icon(
                    imageVector = Icons.Filled.Map,
                    contentDescription = stringResource(R.string.create_report_adjust),
                    tint = VioletPrimary
                )
            }

            if (isLocating) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                }
            } else {
                IconButton(onClick = onLocateClick) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = stringResource(R.string.create_report_locate),
                        tint = VioletPrimary
                    )
                }
            }
        }
    }
}