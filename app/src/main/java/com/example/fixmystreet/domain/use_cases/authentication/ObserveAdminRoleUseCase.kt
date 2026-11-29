package com.example.fixmystreet.domain.use_cases.authentication

import com.example.fixmystreet.data.repositories.AdminRepository
import com.example.fixmystreet.data.repositories.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/**
 * Rôle de l'utilisateur connecté, pour choisir l'espace à afficher :
 * - null : pas d'utilisateur, ou rôle pas encore lu (il faut attendre) ;
 * - true : administrateur ;
 * - false : citoyen.
 */
class ObserveAdminRoleUseCase @Inject constructor(
    private val adminRepository: AdminRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Boolean?> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user == null) {
                flowOf<Boolean?>(null)
            } else {
                flow<Boolean?> {
                    // On repart de « inconnu » à chaque nouvel utilisateur
                    emit(null)
                    emitAll(adminRepository.observeIsAdmin(user.id))
                }
            }
        }
}