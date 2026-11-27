package com.example.fixmystreet.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fixmystreet.R
import com.example.fixmystreet.common.extensions.overlapTop
import com.example.fixmystreet.ui.components.BrandText
import com.example.fixmystreet.ui.theme.BackgroundOffWhite
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.Lavender
import com.example.fixmystreet.ui.theme.VioletDark
import com.example.fixmystreet.ui.theme.VioletPrimary

private data class DrawerItem(
    val screen: Screen,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

private val drawerItems = listOf(
    DrawerItem(Screen.Home, R.string.nav_home, Icons.Filled.Home),
    DrawerItem(Screen.ReportMap, R.string.nav_map, Icons.Filled.Map),
    DrawerItem(Screen.ReportList, R.string.nav_my_reports, Icons.AutoMirrored.Filled.ListAlt),
    DrawerItem(Screen.Notifications, R.string.nav_notifications, Icons.Filled.Notifications),
    DrawerItem(Screen.Profile, R.string.nav_profile, Icons.Filled.Person),
    DrawerItem(Screen.Settings, R.string.nav_settings, Icons.Filled.Settings),
    DrawerItem(Screen.About, R.string.nav_about, Icons.Filled.Info)
)

@Composable
fun AppDrawerContent(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp),
        drawerContainerColor = BackgroundOffWhite,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.drawer_skyline),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                DrawerHeader(onEditProfileClick = onEditProfileClick)

                Surface(
                    modifier = Modifier.overlapTop(28.dp),
                    shape = RoundedCornerShape(topStart = 32.dp),
                    color = BackgroundOffWhite
                ) {
                    DrawerMenu(
                        currentRoute = currentRoute,
                        onNavigate = onNavigate,
                        onLogoutClick = onLogoutClick
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerHeader(onEditProfileClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.drawer_header),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomEnd
        )

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 20.dp, top = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = null,
                    modifier = Modifier.size(76.dp)
                )
                Surface(
                    onClick = onEditProfileClick,
                    shape = RoundedCornerShape(12.dp),
                    color = Lavender,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.drawer_edit_profile),
                        tint = VioletPrimary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }

            BrandText(
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.drawer_version, rememberVersionName()),
                style = MaterialTheme.typography.bodyLarge,
                color = VioletDark
            )
        }
    }
}

@Composable
private fun DrawerMenu(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
    onLogoutClick: () -> Unit
) {
    val itemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = Lavender,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = VioletPrimary,
        selectedTextColor = VioletPrimary,
        unselectedIconColor = VioletDark,
        unselectedTextColor = VioletDark
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy((-2).dp)
    ) {
        drawerItems.forEach { item ->
            NavigationDrawerItem(
                label = { Text(text = stringResource(item.labelRes)) },
                selected = currentRoute == item.screen.route,
                onClick = { onNavigate(item.screen) },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                colors = itemColors,
                modifier = Modifier.height(44.dp)
            )
        }

        NavigationDrawerItem(
            label = { Text(text = stringResource(R.string.nav_logout)) },
            selected = false,
            onClick = onLogoutClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = itemColors,
            modifier = Modifier.height(44.dp)
        )
    }
}

@Composable
private fun rememberVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        @Suppress("DEPRECATION")
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 800)
@Composable
private fun AppDrawerContentPreview() {
    FixMyStreetTheme {
        AppDrawerContent(
            currentRoute = Screen.Home.route,
            onNavigate = {},
            onEditProfileClick = {},
            onLogoutClick = {}
        )
    }
}