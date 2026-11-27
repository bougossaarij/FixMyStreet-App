package com.example.fixmystreet.domain.use_cases.authentication

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.utils.InputValidator
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.models.AuthException
import com.example.fixmystreet.domain.models.User
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(
        email: String,
        password: String
    ): Resource<User> {

        val cleanEmail = email.trim()

        if (!InputValidator.isValidEmail(cleanEmail)) {
            return Resource.Error(
                throwable = AuthException.InvalidEmail
            )
        }

        if (password.isBlank()) {
            return Resource.Error(
                throwable = AuthException.EmptyPassword
            )
        }

        return authRepository.signIn(cleanEmail, password)
    }
}