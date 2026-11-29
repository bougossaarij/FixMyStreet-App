package com.example.fixmystreet.data.data_sources.remote.users

import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class UserRoleRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    /** Vrai si l'utilisateur a un document dans la collection « admins ». */
    fun observeIsAdmin(userId: String): Flow<Boolean> = callbackFlow {
        val registration = firestore.collection(COLLECTION_ADMINS)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("AdminCheck", "Lecture admins/$userId échouée", error)
                    trySend(false)
                    close()
                    return@addSnapshotListener
                }
                android.util.Log.d(
                    "AdminCheck",
                    "uid=$userId existe=${snapshot?.exists()} cache=${snapshot?.metadata?.isFromCache}"
                )
                trySend(snapshot?.exists() == true)
            }
        awaitClose { registration.remove() }
    }

    private companion object {
        const val COLLECTION_ADMINS = "admins"
    }
}