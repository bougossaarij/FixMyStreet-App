package com.example.fixmystreet

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.fixmystreet.common.constants.NotificationConstants
import com.example.fixmystreet.ui.navigation.FixMyStreetApp
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** Signalement à ouvrir, quand l'app a été lancée en touchant une notification. */
    private val pendingReportId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Après une rotation, l'intent d'origine existe encore : on ne ré-ouvre pas le signalement
        if (savedInstanceState == null) {
            pendingReportId.value = intent.reportIdExtra()
        }

        setContent {
            FixMyStreetTheme {
                FixMyStreetApp(
                    pendingReportId = pendingReportId.value,
                    onPendingReportHandled = { pendingReportId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.reportIdExtra()?.let { reportId -> pendingReportId.value = reportId }
    }

    private fun Intent?.reportIdExtra(): String? =
        this?.getStringExtra(NotificationConstants.EXTRA_REPORT_ID)
}