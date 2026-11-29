package com.example.fixmystreet.data.repositories

import com.example.fixmystreet.data.data_sources.remote.users.UserRoleRemoteDataSource
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class AdminRepositoryImpl @Inject constructor(
    private val userRoleRemoteDataSource: UserRoleRemoteDataSource
) : AdminRepository {

    override fun observeIsAdmin(userId: String): Flow<Boolean> =
        userRoleRemoteDataSource.observeIsAdmin(userId)
}