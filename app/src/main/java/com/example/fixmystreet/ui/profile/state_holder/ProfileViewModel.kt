package com.example.fixmystreet.ui.profile.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.domain.use_cases.authentication.LogoutUseCase
import com.example.fixmystreet.domain.use_cases.authentication.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = observeCurrentUser()
        .map { user -> ProfileUiState(user = user) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState()
        )

    private val loggedOutChannel = Channel<Unit>(Channel.BUFFERED)
    val loggedOutEvents: Flow<Unit> = loggedOutChannel.receiveAsFlow()

    fun onLogoutClick() {
        viewModelScope.launch {
            logoutUseCase()
            loggedOutChannel.send(Unit)
        }
    }
}
