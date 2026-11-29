package com.example.fixmystreet.domain.use_cases.notifications

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.NotificationRepository
import com.example.fixmystreet.domain.models.AppNotification
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class ObserveNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Resource<List<AppNotification>>> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user == null) {
                flowOf<Resource<List<AppNotification>>>(Resource.Success(emptyList()))
            } else {
                notificationRepository.observeNotifications(user.id)
            }
        }
}