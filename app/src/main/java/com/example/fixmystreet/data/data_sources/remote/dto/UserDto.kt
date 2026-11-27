package com.example.fixmystreet.data.data_sources.remote.dto

import com.example.fixmystreet.domain.models.User

data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val photoUrl: String?
)

fun UserDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    photoUrl = photoUrl
)