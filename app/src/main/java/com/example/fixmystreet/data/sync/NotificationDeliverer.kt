package com.example.fixmystreet.data.sync

import com.example.fixmystreet.data.repositories.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class NotificationDeliverer @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val presenter: NotificationPresenter
) {

    // L'écoute en direct et le worker peuvent arriver en même temps : un seul à la fois
    private val mutex = Mutex()

    suspend fun deliverPending(userId: String) {
        mutex.withLock {
            val pending = notificationRepository.getUnnotified(userId)
            if (pending.isEmpty()) return

            val now = System.currentTimeMillis()
            val recent = pending.filter { notification -> now - notification.createdAt <= MAX_AGE_MS }

            // Si l'affichage est impossible (permission refusée), on ne marque rien :
            // elles s'afficheront dès que ce sera possible.
            val displayed = recent.isEmpty() || presenter.show(recent)
            if (displayed) {
                // Les anciennes sont marquées sans être affichées, pour éviter une avalanche
                notificationRepository.markNotified(pending.map { it.id })
            }
        }
    }

    private companion object {
        const val MAX_AGE_MS = 24 * 60 * 60 * 1000L
    }
}