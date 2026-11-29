package com.example.fixmystreet.ui.navigation.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.domain.use_cases.authentication.LogoutUseCase
import com.example.fixmystreet.domain.use_cases.authentication.ObserveAdminRoleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DrawerViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    observeAdminRole: ObserveAdminRoleUseCase
) : ViewModel() {

    /**
     * Rôle de l'utilisateur connecté pour la navigation :
     * null = pas encore connu, true = administrateur, false = citoyen.
     */
    val isAdmin: StateFlow<Boolean?> = observeAdminRole()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    // Événement ponctuel : la déconnexion est terminée
    private val loggedOutChannel = Channel<Unit>(Channel.BUFFERED)
    val loggedOutEvents: Flow<Unit> = loggedOutChannel.receiveAsFlow()

    fun onLogoutClick() {
        viewModelScope.launch {
            logoutUseCase()
            loggedOutChannel.send(Unit)
        }
    }
}