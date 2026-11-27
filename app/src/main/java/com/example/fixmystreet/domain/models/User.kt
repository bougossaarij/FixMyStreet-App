package com.example.fixmystreet.domain.models

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val photoUrl: String? = null
)
