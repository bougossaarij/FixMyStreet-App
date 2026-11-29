package com.example.fixmystreet.ui.navigation
import com.example.fixmystreet.ui.create_report.ui_elements.CreateReportScreen
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fixmystreet.R
import com.example.fixmystreet.ui.authentication.login.ui_elements.LoginScreen
import com.example.fixmystreet.ui.authentication.register.ui_elements.RegisterScreen
import com.example.fixmystreet.ui.home.ui_elements.HomeScreen
import com.example.fixmystreet.ui.navigation.state_holder.DrawerViewModel
import com.example.fixmystreet.ui.profile.ui_elements.ProfileScreen
import com.example.fixmystreet.ui.splash.ui_elements.SplashScreen
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ScaffoldDefaults
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.fixmystreet.ui.report_list.ui_elements.ReportListScreen
import com.example.fixmystreet.ui.report_details.ui_elements.ReportDetailsScreen
import com.example.fixmystreet.ui.report_details.ui_elements.ReportTrackingScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.ui.admin.ui_elements.AdminReportsScreen
import com.example.fixmystreet.ui.admin.ui_elements.AdminReportDetailsScreen
import com.example.fixmystreet.ui.map.ui_elements.MapScreen
import com.example.fixmystreet.ui.notifications.RequestNotificationPermissionEffect
import com.example.fixmystreet.ui.notifications.ui_elements.NotificationsScreen

// Écrans sur lesquels la barre du bas est visible (et le menu latéral utilisable)
private val bottomBarRoutes = setOf(
    Screen.Home.route,
    Screen.ReportMap.route,
    Screen.Notifications.route,
    Screen.Profile.route
)
private val adminRoutes = setOf(
    Screen.AdminReports.route,
    Screen.AdminReportDetails.route
)

private val entryRoutes = setOf(
    Screen.Splash.route,
    Screen.Login.route,
    Screen.Register.route
)

private val citizenRoutes = setOf(
    Screen.Home.route,
    Screen.ReportList.route,
    Screen.MyReports.route,
    Screen.ReportDetails.route,
    Screen.ReportTracking.route,
    Screen.ReportMap.route,
    Screen.CreateReport.route,
    Screen.Notifications.route,
    Screen.Profile.route,
    Screen.Settings.route,
    Screen.About.route
)
@Composable
fun FixMyStreetApp(
    pendingReportId: String?,
    onPendingReportHandled: () -> Unit,
    drawerViewModel: DrawerViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val unreadNotificationsCount by drawerViewModel.unreadNotificationsCount
        .collectAsStateWithLifecycle()
    RequestNotificationPermissionEffect(enabled = currentRoute == Screen.Home.route)

    // Ouvre le signalement d'une notification touchée, dès que l'utilisateur est dans l'app
    LaunchedEffect(pendingReportId, currentRoute) {
        val reportId = pendingReportId
        if (reportId != null && currentRoute != null && currentRoute !in entryRoutes) {
            navController.navigate(Screen.ReportDetails.createRoute(reportId))
            onPendingReportHandled()
        }
    }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val isAdmin by drawerViewModel.isAdmin.collectAsStateWithLifecycle()

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    LaunchedEffect(Unit) {
        drawerViewModel.loggedOutEvents.collect {
            drawerState.close()
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
    // Choisit l'espace selon le rôle, et empêche de passer d'un espace à l'autre
    LaunchedEffect(isAdmin, currentRoute) {
        val admin = isAdmin ?: return@LaunchedEffect
        when {
            currentRoute == Screen.RoleGate.route ->
                navController.navigate(
                    if (admin) Screen.AdminReports.route else Screen.Home.route
                ) {
                    popUpTo(Screen.RoleGate.route) { inclusive = true }
                }

            admin && currentRoute in citizenRoutes ->
                navController.navigate(Screen.AdminReports.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }

            !admin && currentRoute in adminRoutes ->
                navController.navigate(Screen.Home.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen || currentRoute in bottomBarRoutes,
        drawerContent = {
            AppDrawerContent(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    scope.launch { drawerState.close() }
                    navController.navigateFromDrawer(screen)
                },
                onEditProfileClick = {
                    scope.launch { drawerState.close() }
                    navController.navigateToTopLevel(Screen.Profile)
                },
                onLogoutClick = drawerViewModel::onLogoutClick
            )
        }
    ) {
        Scaffold(
            contentWindowInsets = if (
                currentRoute == Screen.Splash.route ||
                currentRoute == null ||
                currentRoute in adminRoutes
            ) {
                WindowInsets(0, 0, 0, 0)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            bottomBar = {
                if (currentRoute in bottomBarRoutes) {
                    FixMyStreetBottomBar(
                        currentRoute = currentRoute,
                        unreadNotificationsCount = unreadNotificationsCount,
                        onDestinationClick = { screen ->
                            navController.navigateToTopLevel(screen)
                        },
                        onCreateReportClick = {
                            navController.navigate(Screen.CreateReport.route)
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onLoggedIn = { navController.navigateToRoleGateFrom(Screen.Splash) },                        onLoggedOut = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = { navController.navigateToRoleGateFrom(Screen.Login) },                        onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                    )
                }
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = { navController.navigateToRoleGateFrom(Screen.Login) },                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }
                composable(Screen.RoleGate.route) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                composable(Screen.AdminReports.route) {
                    AdminReportsScreen(
                        onReportClick = { reportId ->
                            navController.navigate(Screen.AdminReportDetails.createRoute(reportId))
                        },
                        onLogoutClick = drawerViewModel::onLogoutClick
                    )
                }
                composable(
                    route = Screen.AdminReportDetails.route,
                    arguments = listOf(navArgument(REPORT_ID_ARG) { type = NavType.StringType })
                ) {
                    AdminReportDetailsScreen(onBackClick = { navController.popBackStack() })
                }
                composable(Screen.Home.route) {
                    HomeScreen(
                        unreadNotificationsCount = unreadNotificationsCount,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onNotificationsClick = {
                            navController.navigateToTopLevel(Screen.Notifications)
                        },
                        onCreateReportClick = {
                            navController.navigate(Screen.CreateReport.route)
                        },
                        onSeeAllClick = { navController.navigate(Screen.ReportList.route) },
                        onReportClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        }
                    )
                }
                composable(Screen.ReportList.route) {
                    ReportListScreen(
                        onlyMine = false,
                        onBackClick = { navController.popBackStack() },
                        onReportClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        }
                    )
                }
                composable(Screen.MyReports.route) {
                    ReportListScreen(
                        onlyMine = true,
                        onBackClick = { navController.popBackStack() },
                        onReportClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        }
                    )
                }
                composable(
                    route = Screen.ReportDetails.route,
                    arguments = listOf(navArgument(REPORT_ID_ARG) { type = NavType.StringType })
                ) { backStackEntry ->
                    val reportId = backStackEntry.arguments?.getString(REPORT_ID_ARG).orEmpty()
                    ReportDetailsScreen(
                        onBackClick = { navController.popBackStack() },
                        onHistoryClick = {
                            navController.navigate(Screen.ReportTracking.createRoute(reportId))
                        }
                    )
                }
                composable(
                    route = Screen.ReportTracking.route,
                    arguments = listOf(navArgument(REPORT_ID_ARG) { type = NavType.StringType })
                ) {
                    ReportTrackingScreen(onBackClick = { navController.popBackStack() })
                }
                composable(Screen.ReportMap.route) {
                    MapScreen(
                        onReportClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        }
                    )
                }
                composable(Screen.CreateReport.route) {
                    CreateReportScreen(
                        onBackClick = { navController.popBackStack() },
                        onReportCreated = { navController.popBackStack() },
                        onSimilarReportClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        }
                    )
                }
                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        onNotificationClick = { reportId ->
                            navController.navigate(Screen.ReportDetails.createRoute(reportId))
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onLoggedOut = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Settings.route) {
                    PlaceholderScreen(title = stringResource(R.string.nav_settings))
                }
                composable(Screen.About.route) {
                    PlaceholderScreen(title = stringResource(R.string.nav_about))
                }
            }
        }
    }
}

/** Ouvre l'écran de passage (qui choisit l'espace selon le rôle) et retire l'écran d'origine. */
private fun NavHostController.navigateToRoleGateFrom(origin: Screen) {
    navigate(Screen.RoleGate.route) {
        popUpTo(origin.route) { inclusive = true }
    }
}
private fun NavHostController.navigateToTopLevel(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Les écrans de la barre du bas gardent leur état ; les autres s'ouvrent par-dessus. */
private fun NavHostController.navigateFromDrawer(screen: Screen) {
    if (screen.route in bottomBarRoutes) {
        navigateToTopLevel(screen)
    } else {
        navigate(screen.route) { launchSingleTop = true }
    }
}