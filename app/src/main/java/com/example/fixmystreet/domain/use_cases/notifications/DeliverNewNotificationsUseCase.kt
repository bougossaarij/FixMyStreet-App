package com.example.fixmystreet.domain.use_cases.notifications

import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.sync.NotificationDeliverer
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class DeliverNewNotificationsUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val deliverer: NotificationDeliverer
) {
    suspend operator fun invoke() {
        val user = authRepository.currentUser.first() ?: return
        deliverer.deliverPending(user.id)
    }
}