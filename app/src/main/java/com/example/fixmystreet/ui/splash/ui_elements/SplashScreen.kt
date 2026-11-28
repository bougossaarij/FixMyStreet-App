package com.example.fixmystreet.ui.splash.ui_elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.ui.components.BrandText
import com.example.fixmystreet.ui.splash.state_holder.SplashViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import com.example.fixmystreet.ui.theme.Lavender
import com.example.fixmystreet.ui.theme.LavenderPale
import com.example.fixmystreet.ui.theme.VioletDark
import com.example.fixmystreet.ui.theme.VioletLight
import com.example.fixmystreet.ui.theme.VioletPrimary
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 1_000L

@Composable
fun SplashScreen(
    onLoggedIn: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        val loggedIn = isLoggedIn ?: return@LaunchedEffect
        delay(SPLASH_DELAY_MS)
        if (loggedIn) onLoggedIn() else onLoggedOut()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(VioletLight, Lavender, LavenderPale))
            )
    ) {
        Image(
            painter = painterResource(R.drawable.splash_city),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 96.dp),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.8f))

            Image(
                painter = painterResource(R.drawable.splash_logo),
                contentDescription = null,
                modifier = Modifier.height(130.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(12.dp))
            BrandText(
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 40.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.auth_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = VioletDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(2f))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(6.dp),
                color = VioletPrimary,
                trackColor = Lavender,
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelLarge,
                color = VioletDark
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SplashContentPreview() {
    FixMyStreetTheme {
        SplashContent()
    }
}
