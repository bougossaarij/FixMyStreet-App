package com.example.fixmystreet.di

import com.example.fixmystreet.data.sync.NotificationPresenter
import com.example.fixmystreet.ui.notifications.SystemNotificationPresenter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    @Singleton
    abstract fun bindNotificationPresenter(
        systemNotificationPresenter: SystemNotificationPresenter
    ): NotificationPresenter
}