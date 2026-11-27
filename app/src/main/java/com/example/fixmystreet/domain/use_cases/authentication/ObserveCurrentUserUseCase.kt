package com.example.fixmystreet.domain.use_cases.authentication

import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.domain.models.User
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = authRepository.currentUser
}