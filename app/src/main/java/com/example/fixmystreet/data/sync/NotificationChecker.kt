package com.example.fixmystreet.data.sync

import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.NotificationRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class NotificationChecker @Inject constructor(
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
    private val deliverer: NotificationDeliverer
) {

    /** Vérifie une fois s'il y a de nouvelles notifications, et les affiche. */
    suspend fun checkOnce() {
        val user = authRepository.currentUser.first() ?: return
        notificationRepository.refreshNotifications(user.id)
        // Même si la récupération échoue (pas de réseau), on affiche ce qui est déjà dans Room
        deliverer.deliverPending(user.id)
    }
}