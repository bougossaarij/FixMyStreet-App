package com.example.fixmystreet.data.repositories

import kotlinx.coroutines.flow.Flow

interface AdminRepository {

    fun observeIsAdmin(userId: String): Flow<Boolean>
}