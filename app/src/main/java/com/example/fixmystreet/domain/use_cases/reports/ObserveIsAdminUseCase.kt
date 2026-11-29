package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.data.repositories.AdminRepository
import com.example.fixmystreet.data.repositories.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class ObserveIsAdminUseCase @Inject constructor(
    private val adminRepository: AdminRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Boolean> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user == null) flowOf(false) else adminRepository.observeIsAdmin(user.id)
        }
}