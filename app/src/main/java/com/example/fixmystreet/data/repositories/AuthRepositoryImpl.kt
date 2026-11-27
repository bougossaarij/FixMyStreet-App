package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.data.data_sources.remote.authentication.AuthRemoteDataSource
import com.example.fixmystreet.data.data_sources.remote.dto.toDomain
import com.example.fixmystreet.data.repositories.models.AuthException
import com.example.fixmystreet.domain.models.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource
) : AuthRepository {

    override val currentUser: Flow<User?> =
        remoteDataSource.currentUser.map { dto ->
            dto?.toDomain()
        }

    override suspend fun signIn(
        email: String,
        password: String
    ): Resource<User> =
        safeAuthCall {
            remoteDataSource.signIn(email, password).toDomain()
        }

    override suspend fun signUp(
        fullName: String,
        email: String,
        password: String
    ): Resource<User> =
        safeAuthCall {
            remoteDataSource.signUp(fullName, email, password).toDomain()
        }

    override suspend fun signOut() {
        remoteDataSource.signOut()
    }

    override suspend fun sendPasswordReset(
        email: String
    ): Resource<Unit> =
        safeAuthCall {
            remoteDataSource.sendPasswordReset(email)
        }

    private suspend fun <T> safeAuthCall(
        block: suspend () -> T
    ): Resource<T> =
        try {
            Resource.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(throwable = e.toAuthException())
        }

    private fun Exception.toAuthException(): AuthException =
        when (this) {
            is FirebaseAuthWeakPasswordException ->
                AuthException.WeakPassword

            is FirebaseAuthInvalidCredentialsException ->
                AuthException.InvalidCredentials

            is FirebaseAuthInvalidUserException ->
                AuthException.InvalidCredentials

            is FirebaseAuthUserCollisionException ->
                AuthException.EmailAlreadyInUse

            is FirebaseNetworkException ->
                AuthException.NetworkError

            else ->
                AuthException.Unknown
        }
}