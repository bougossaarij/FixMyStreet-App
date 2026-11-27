package com.example.fixmystreet.ui.profile.ui_elements
import com.example.fixmystreet.domain.models.User
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fixmystreet.R
import com.example.fixmystreet.ui.profile.state_holder.ProfileUiState
import com.example.fixmystreet.ui.profile.state_holder.ProfileViewModel
import com.example.fixmystreet.ui.theme.FixMyStreetTheme

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loggedOutEvents.collect { onLoggedOut() }
    }

    ProfileContent(
        uiState = uiState,
        onLogoutClick = viewModel::onLogoutClick
    )
}

@Composable
private fun ProfileContent(
    uiState: ProfileUiState,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        uiState.user?.let { user ->
            if (user.fullName.isNotBlank()) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.profile_logout))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC)
@Composable
private fun ProfileContentPreview() {
    FixMyStreetTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileContent(
                uiState = ProfileUiState(
                    user = User(id = "1", fullName = "Ahmed Benali", email = "ahmed@email.com")
                ),
                onLogoutClick = {}
            )
        }
    }
}
