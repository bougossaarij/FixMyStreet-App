package com.example.fixmystreet.data.data_sources.remote.authentication

import com.example.fixmystreet.data.data_sources.remote.dto.UserDto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRemoteDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    val currentUser: Flow<UserDto?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDto())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): UserDto {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val user = result.user ?: error("Utilisateur introuvable après la connexion")
        return user.toDto()
    }

    suspend fun signUp(fullName: String, email: String, password: String): UserDto {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: error("Utilisateur introuvable après l'inscription")

        val profileUpdate = UserProfileChangeRequest.Builder()
            .setDisplayName(fullName)
            .build()
        user.updateProfile(profileUpdate).await()

        return UserDto(
            id = user.uid,
            fullName = fullName,
            email = email,
            photoUrl = null
        )
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    suspend fun sendPasswordReset(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    private fun FirebaseUser.toDto(): UserDto = UserDto(
        id = uid,
        fullName = displayName.orEmpty(),
        email = email.orEmpty(),
        photoUrl = photoUrl?.toString()
    )
}
