package com.example.fixmystreet.di
import com.example.fixmystreet.data.repositories.AdminRepository
import com.example.fixmystreet.data.repositories.AdminRepositoryImpl
import com.example.fixmystreet.data.repositories.AuthRepositoryImpl
import com.example.fixmystreet.data.repositories.AuthRepository
import com.example.fixmystreet.data.repositories.LocationRepository
import com.example.fixmystreet.data.repositories.LocationRepositoryImpl
import com.example.fixmystreet.data.repositories.ReportRepository
import com.example.fixmystreet.data.repositories.ReportRepositoryImpl
import com.example.fixmystreet.data.repositories.NotificationRepository
import com.example.fixmystreet.data.repositories.NotificationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(
        reportRepositoryImpl: ReportRepositoryImpl
    ): ReportRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        locationRepositoryImpl: LocationRepositoryImpl
    ): LocationRepository
    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        adminRepositoryImpl: AdminRepositoryImpl
    ): AdminRepository
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository
}