package com.example.fixmystreet.domain.use_cases.notifications

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.NotificationRepository
import com.example.fixmystreet.data.repositories.models.NotificationException
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class MarkAllNotificationsAsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Resource<Unit> {
        val user = authRepository.currentUser.first()
            ?: return Resource.Error(throwable = NotificationException.NotAuthenticated)
        return notificationRepository.markAllAsRead(user.id)
    }
}