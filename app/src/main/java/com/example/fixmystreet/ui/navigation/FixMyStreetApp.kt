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

// Écrans sur lesquels la barre du bas est visible (et le menu latéral utilisable)
private val bottomBarRoutes = setOf(
    Screen.Home.route,
    Screen.ReportMap.route,
    Screen.Notifications.route,
    Screen.Profile.route
)

@Composable
fun FixMyStreetApp(
    drawerViewModel: DrawerViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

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
            contentWindowInsets = if (currentRoute == Screen.Splash.route || currentRoute == null) {
                WindowInsets(0, 0, 0, 0)
            } else {
                ScaffoldDefaults.contentWindowInsets
            },
            bottomBar = {
                if (currentRoute in bottomBarRoutes) {
                    FixMyStreetBottomBar(
                        currentRoute = currentRoute,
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
                        onLoggedIn = { navController.navigateToHomeFrom(Screen.Splash) },
                        onLoggedOut = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = { navController.navigateToHomeFrom(Screen.Login) },
                        onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                    )
                }
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = { navController.navigateToHomeFrom(Screen.Login) },
                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }
                composable(Screen.Home.route) {
                    HomeScreen(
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
                ) {
                    ReportDetailsScreen(onBackClick = { navController.popBackStack() })
                }
                composable(Screen.ReportMap.route) {
                    PlaceholderScreen(title = stringResource(R.string.nav_map))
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
                    PlaceholderScreen(title = stringResource(R.string.nav_notifications))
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

/** Ouvre l'accueil et retire de la pile l'écran d'où l'on vient (et tout ce qui est au-dessus). */
private fun NavHostController.navigateToHomeFrom(origin: Screen) {
    navigate(Screen.Home.route) {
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