package com.example.fixmystreet.ui.navigation

const val REPORT_ID_ARG = "reportId"

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")

    data object ReportList : Screen("report_list")
    data object MyReports : Screen("my_reports")
    data object ReportDetails : Screen("report_details/{$REPORT_ID_ARG}") {
        fun createRoute(reportId: String) = "report_details/$reportId"
    }
    data object ReportTracking : Screen("report_tracking/{$REPORT_ID_ARG}") {
        fun createRoute(reportId: String) = "report_tracking/$reportId"
    }
    data object Settings : Screen("settings")
    data object About : Screen("about")
    data object ReportMap : Screen("map")
    data object CreateReport : Screen("create_report")
    data object Notifications : Screen("notifications")
    data object Profile : Screen("profile")

    data object RoleGate : Screen("role_gate")
    data object AdminReports : Screen("admin_reports")
    data object AdminReportDetails : Screen("admin_report/{$REPORT_ID_ARG}") {
        fun createRoute(reportId: String) = "admin_report/$reportId"
    }
}
