package com.example.fixmystreet.ui.notifications.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.use_cases.notifications.MarkAllNotificationsAsReadUseCase
import com.example.fixmystreet.domain.use_cases.notifications.MarkNotificationAsReadUseCase
import com.example.fixmystreet.domain.use_cases.notifications.ObserveNotificationsUseCase
import com.example.fixmystreet.ui.notifications.toNotificationMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val observeNotifications: ObserveNotificationsUseCase,
    private val markNotificationAsRead: MarkNotificationAsReadUseCase,
    private val markAllNotificationsAsRead: MarkAllNotificationsAsReadUseCase
) : ViewModel() {

    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<NotificationsUiState> = retryCount
        .flatMapLatest { observeNotifications() }
        .map { resource ->
            when (resource) {
                Resource.Loading -> NotificationsUiState(isLoading = true)
                is Resource.Error -> NotificationsUiState(
                    isLoading = false,
                    errorMessageRes = resource.throwable.toNotificationMessageRes()
                )
                is Resource.Success -> NotificationsUiState(
                    isLoading = false,
                    notifications = resource.data
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationsUiState()
        )

    fun onNotificationClick(notificationId: String) {
        viewModelScope.launch { markNotificationAsRead(notificationId) }
    }

    fun onMarkAllClick() {
        viewModelScope.launch { markAllNotificationsAsRead() }
    }

    fun onRetryClick() {
        retryCount.update { it + 1 }
    }
}