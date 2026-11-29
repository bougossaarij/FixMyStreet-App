package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.data_sources.local.NotificationLocalDataSource
import com.example.fixmystreet.data.data_sources.local.entities.NotificationEntity
import com.example.fixmystreet.data.data_sources.local.entities.toDomain
import com.example.fixmystreet.data.data_sources.local.entities.toEntity
import com.example.fixmystreet.data.data_sources.remote.notifications.NotificationRemoteDataSource
import com.example.fixmystreet.data.repositories.models.NotificationException
import com.example.fixmystreet.domain.models.AppNotification
import com.google.firebase.firestore.FirebaseFirestoreException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class NotificationRepositoryImpl @Inject constructor(
    private val remoteDataSource: NotificationRemoteDataSource,
    private val localDataSource: NotificationLocalDataSource
) : NotificationRepository {

    /** Les écrans lisent Room ; Firestore alimente Room en arrière-plan. */
    override fun observeNotifications(userId: String): Flow<Resource<List<AppNotification>>> =
        channelFlow {
            val syncState = MutableStateFlow<NotificationSyncState>(NotificationSyncState.Syncing)

            launch {
                remoteDataSource.observeNotifications(userId)
                    .catch { error -> syncState.value = NotificationSyncState.Failed(error) }
                    .collect { dtos ->
                        localDataSource.save(userId, dtos.map { it.toEntity(userId) })
                        syncState.value = NotificationSyncState.Synced
                    }
            }

            combine<List<NotificationEntity>, NotificationSyncState, Resource<List<AppNotification>>>(
                localDataSource.observe(userId),
                syncState
            ) { entities, sync ->
                when {
                    entities.isNotEmpty() -> Resource.Success(entities.map { it.toDomain() })
                    sync is NotificationSyncState.Failed ->
                        Resource.Error(throwable = sync.error.toNotificationException())
                    sync is NotificationSyncState.Syncing -> Resource.Loading
                    else -> Resource.Success(emptyList())
                }
            }.collect { resource -> send(resource) }
        }

    override suspend fun markAsRead(userId: String, notificationId: String): Resource<Unit> =
        safeUpdate {
            // Room d'abord : l'écran change tout de suite, même sans réseau
            localDataSource.markRead(userId, listOf(notificationId))
            remoteDataSource.markAsRead(userId, listOf(notificationId))
        }

    override suspend fun markAllAsRead(userId: String): Resource<Unit> =
        safeUpdate {
            val unreadIds = localDataSource.getUnreadIds(userId)
            localDataSource.markAllRead(userId)
            remoteDataSource.markAsRead(userId, unreadIds)
        }
    override suspend fun refreshNotifications(userId: String): Resource<Unit> =
        safeUpdate {
            val notifications = remoteDataSource.fetchNotifications(userId)
            localDataSource.save(userId, notifications.map { it.toEntity(userId) })
        }

    override suspend fun getUnnotified(userId: String): List<AppNotification> =
        localDataSource.getUnnotified(userId).map { it.toDomain() }

    override suspend fun markNotified(notificationIds: List<String>) {
        localDataSource.markNotified(notificationIds)
    }

    private suspend fun safeUpdate(block: suspend () -> Unit): Resource<Unit> =
        try {
            block()
            Resource.Success(Unit)
        } catch (e: TimeoutCancellationException) {
            Resource.Error(throwable = NotificationException.NetworkError)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toNotificationException())
        }

    private fun Throwable.toNotificationException(): NotificationException = when (this) {
        is NotificationException -> this
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> NotificationException.PermissionDenied
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> NotificationException.NetworkError
            else -> NotificationException.Unknown
        }
        else -> NotificationException.Unknown
    }
}

private sealed interface NotificationSyncState {
    data object Syncing : NotificationSyncState
    data object Synced : NotificationSyncState
    data class Failed(val error: Throwable) : NotificationSyncState
}