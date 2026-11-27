package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.domain.models.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /**
     * Émet l'utilisateur connecté, ou null s'il n'y en a pas.
     */
    val currentUser: Flow<User?>

    suspend fun signIn(
        email: String,
        password: String
    ): Resource<User>

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String
    ): Resource<User>

    suspend fun signOut()

    suspend fun sendPasswordReset(
        email: String
    ): Resource<Unit>
}