package com.example.fixmystreet.ui.navigation.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.use_cases.authentication.LogoutUseCase
import com.example.fixmystreet.domain.use_cases.authentication.ObserveAdminRoleUseCase
import com.example.fixmystreet.domain.use_cases.notifications.DeliverNewNotificationsUseCase
import com.example.fixmystreet.domain.use_cases.notifications.ObserveNotificationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DrawerViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    observeNotifications: ObserveNotificationsUseCase,
    private val deliverNewNotifications: DeliverNewNotificationsUseCase,
    observeAdminRole: ObserveAdminRoleUseCase
) : ViewModel() {

    val isAdmin: StateFlow<Boolean?> = observeAdminRole()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    // Une seule écoute Firestore, partagée par le compteur et par l'affichage système
    private val notifications = observeNotifications()
        .shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

    /** Nombre de notifications non lues, affiché sur la cloche et sur l'onglet Notifications. */
    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { resource ->
            (resource as? Resource.Success)?.data?.count { notification -> !notification.isRead } ?: 0
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    // Événement ponctuel : la déconnexion est terminée
    private val loggedOutChannel = Channel<Unit>(Channel.BUFFERED)
    val loggedOutEvents: Flow<Unit> = loggedOutChannel.receiveAsFlow()

    init {
        // Chaque nouvelle notification reçue est affichée dans la barre d'état
        viewModelScope.launch {
            notifications.collect { resource ->
                if (resource is Resource.Success) deliverNewNotifications()
            }
        }
    }

    fun onLogoutClick() {
        viewModelScope.launch {
            logoutUseCase()
            loggedOutChannel.send(Unit)
        }
    }
}