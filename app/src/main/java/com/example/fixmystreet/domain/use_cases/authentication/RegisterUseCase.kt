package com.example.fixmystreet.domain.use_cases.authentication

import com.example.fixmystreet.common.Resource
import com.example.fixmystreet.common.utils.InputValidator
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.models.AuthException
import com.example.fixmystreet.domain.models.User
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Resource<User> {

        val cleanName = fullName.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty()) {
            return Resource.Error(
                throwable = AuthException.EmptyName
            )
        }

        if (!InputValidator.isValidEmail(cleanEmail)) {
            return Resource.Error(
                throwable = AuthException.InvalidEmail
            )
        }

        if (!InputValidator.isValidPassword(password)) {
            return Resource.Error(
                throwable = AuthException.WeakPassword
            )
        }

        if (password != confirmPassword) {
            return Resource.Error(
                throwable = AuthException.PasswordMismatch
            )
        }

        return authRepository.signUp(
            cleanName,
            cleanEmail,
            password
        )
    }
}