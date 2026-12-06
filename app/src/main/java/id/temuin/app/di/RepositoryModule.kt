package id.temuin.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.temuin.app.data.local.PermissionPreferencesRepositoryImpl
import id.temuin.app.data.network.ConnectivityNetworkMonitor
import id.temuin.app.data.network.NetworkMonitor
import id.temuin.app.data.remote.AuthRepositoryImpl
import id.temuin.app.data.remote.ChatRepositoryImpl
import id.temuin.app.data.remote.ClaimRepositoryImpl
import id.temuin.app.data.remote.IdentityVerificationRepositoryImpl
import id.temuin.app.data.remote.NotificationRepositoryImpl
import id.temuin.app.data.remote.ProfileRepositoryImpl
import id.temuin.app.data.remote.ReportRepositoryImpl
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.data.repository.IdentityVerificationRepository
import id.temuin.app.data.repository.NotificationRepository
import id.temuin.app.data.repository.PermissionPreferencesRepository
import id.temuin.app.data.repository.ProfileRepository
import id.temuin.app.data.repository.ReportDraftRepository
import id.temuin.app.data.repository.ReportDraftRepositoryImpl
import id.temuin.app.data.repository.ReportRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPermissionPreferencesRepository(
        impl: PermissionPreferencesRepositoryImpl
    ): PermissionPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: ConnectivityNetworkMonitor
    ): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindReportRepository(
        impl: ReportRepositoryImpl
    ): ReportRepository

    @Binds
    @Singleton
    abstract fun bindReportDraftRepository(
        impl: ReportDraftRepositoryImpl
    ): ReportDraftRepository

    @Binds
    @Singleton
    abstract fun bindClaimRepository(
        impl: ClaimRepositoryImpl
    ): ClaimRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        impl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindIdentityVerificationRepository(
        impl: IdentityVerificationRepositoryImpl
    ): IdentityVerificationRepository
}
