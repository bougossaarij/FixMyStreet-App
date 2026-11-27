package com.example.fixmystreet.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")

    data object ReportList : Screen("report_list")
    data object Settings : Screen("settings")
    data object About : Screen("about")
    data object ReportMap : Screen("map")
    data object CreateReport : Screen("create_report")
    data object Notifications : Screen("notifications")
    data object Profile : Screen("profile")
}