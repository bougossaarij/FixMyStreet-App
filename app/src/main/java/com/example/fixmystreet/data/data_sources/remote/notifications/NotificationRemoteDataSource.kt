package com.example.fixmystreet.data.data_sources.remote.notifications
import com.google.firebase.firestore.Source
import com.example.fixmystreet.data.data_sources.remote.FirestoreCollections
import com.example.fixmystreet.data.data_sources.remote.dto.NotificationDto
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class NotificationRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    fun observeNotifications(userId: String): Flow<List<NotificationDto>> = callbackFlow {
        val registration = notificationsOf(userId)
            .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .limit(MAX_NOTIFICATIONS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val notifications = snapshot?.documents.orEmpty().mapNotNull { document ->
                    document.toObject(NotificationDto::class.java)?.copy(id = document.id)
                }
                trySend(notifications)
            }
        awaitClose { registration.remove() }
    }

    suspend fun markAsRead(userId: String, notificationIds: List<String>) {
        if (notificationIds.isEmpty()) return

        val batch = firestore.batch()
        notificationIds.forEach { notificationId ->
            batch.update(notificationsOf(userId).document(notificationId), FIELD_READ, true)
        }
        withTimeout(WRITE_TIMEOUT_MS) { batch.commit().await() }
    }

    private fun notificationsOf(userId: String): CollectionReference =
        firestore.collection(FirestoreCollections.USERS)
            .document(userId)
            .collection(FirestoreCollections.NOTIFICATIONS)
    /** Lecture unique, sur le serveur (pas le cache) : sert à la vérification périodique. */
    suspend fun fetchNotifications(userId: String): List<NotificationDto> {
        val snapshot = withTimeout(QUERY_TIMEOUT_MS) {
            notificationsOf(userId)
                .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .limit(MAX_NOTIFICATIONS)
                .get(Source.SERVER)
                .await()
        }
        return snapshot.documents.mapNotNull { document ->
            document.toObject(NotificationDto::class.java)?.copy(id = document.id)
        }
    }
    private companion object {
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_READ = "read"
        const val MAX_NOTIFICATIONS = 50L
        const val WRITE_TIMEOUT_MS = 20_000L
        const val QUERY_TIMEOUT_MS = 15_000L
    }
}