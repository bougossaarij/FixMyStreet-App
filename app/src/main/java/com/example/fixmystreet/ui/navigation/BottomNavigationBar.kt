package com.example.fixmystreet.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R

private data class BottomBarDestination(
    val screen: Screen,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
)

private val leftDestinations = listOf(
    BottomBarDestination(Screen.Home, R.string.nav_home, Icons.Filled.Home),
    BottomBarDestination(Screen.ReportMap, R.string.nav_map, Icons.Filled.Place)
)

private val rightDestinations = listOf(
    BottomBarDestination(
        Screen.Notifications,
        R.string.nav_notifications,
        Icons.Filled.Notifications
    ),
    BottomBarDestination(Screen.Profile, R.string.nav_profile, Icons.Filled.Person)
)

@Composable
fun FixMyStreetBottomBar(
    currentRoute: String?,
    unreadNotificationsCount: Int,
    onDestinationClick: (Screen) -> Unit,
    onCreateReportClick: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        leftDestinations.forEach { destination ->
            BottomBarItem(
                destination = destination,
                selected = currentRoute == destination.screen.route,
                badgeCount = 0,
                onClick = { onDestinationClick(destination.screen) }
            )
        }

        CreateReportItem(onClick = onCreateReportClick)

        rightDestinations.forEach { destination ->
            BottomBarItem(
                destination = destination,
                selected = currentRoute == destination.screen.route,
                badgeCount = if (destination.screen == Screen.Notifications) {
                    unreadNotificationsCount
                } else {
                    0
                },
                onClick = { onDestinationClick(destination.screen) }
            )
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    destination: BottomBarDestination,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge { Text(text = badgeCount.toString()) }
                    }
                }
            ) {
                Icon(imageVector = destination.icon, contentDescription = null)
            }
        },
        label = { Text(text = stringResource(destination.labelRes)) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun RowScope.CreateReportItem(onClick: () -> Unit) {
    NavigationBarItem(
        selected = false,
        onClick = onClick,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.nav_create_report),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
    )
}
