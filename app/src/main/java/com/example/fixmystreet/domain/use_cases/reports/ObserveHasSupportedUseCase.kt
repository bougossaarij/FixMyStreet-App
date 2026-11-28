package com.example.fixmystreet.domain.use_cases.reports

import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class ObserveHasSupportedUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(reportId: String): Flow<Boolean> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user == null) {
                flowOf(false)
            } else {
                reportRepository.observeHasSupported(reportId, user.id)
            }
        }
}