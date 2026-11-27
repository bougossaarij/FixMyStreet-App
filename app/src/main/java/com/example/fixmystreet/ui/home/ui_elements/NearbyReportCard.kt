package com.example.fixmystreet.ui.home.ui_elements

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.ui.components.badgeColor
import com.example.fixmystreet.ui.components.labelRes
import com.example.fixmystreet.ui.home.state_holder.NearbyReportItem
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.StatusReported
import com.example.fixmystreet.ui.theme.VioletPrimary

@Composable
fun NearbyReportCard(
    item: NearbyReportItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box {
            // Photo d'exemple. Les vraies photos (item.photoUrl) seront chargées avec
            // Coil quand on ajoutera les signalements réels.
            Image(
                painter = painterResource(R.drawable.sample_pothole),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentScale = ContentScale.Crop
            )
            StatusAgeBadge(
                item = item,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            )
        }

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge
            )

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
                    text = stringResource(
                        R.string.home_place_distance,
                        item.placeName,
                        item.distanceMeters
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            InfoRow(item = item)
        }
    }
}

@Composable
private fun StatusAgeBadge(item: NearbyReportItem, modifier: Modifier = Modifier) {
    val resources = LocalContext.current.resources
    val statusLabel = stringResource(item.status.labelRes())
    val ageLabel = resources.getQuantityString(
        R.plurals.days_count,
        item.ageInDays,
        item.ageInDays
    )

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = item.status.badgeColor()
    ) {
        Text(
            text = "$statusLabel • $ageLabel",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InfoRow(item: NearbyReportItem) {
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
                iconTint = VioletPrimary,
                value = item.supportersCount.toString(),
                label = stringResource(R.string.home_citizens_label)
            )

            item.estimatedResolution?.let { estimate ->
                InfoItem(
                    icon = Icons.Filled.Schedule,
                    iconTint = VioletPrimary,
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
                    text = item.supportersCount.toString(),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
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