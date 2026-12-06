package id.temuin.app.data.repository

import kotlinx.coroutines.flow.Flow

interface PermissionPreferencesRepository {
    val hasCompletedPermissionOnboarding: Flow<Boolean>
    suspend fun setPermissionOnboardingCompleted(completed: Boolean)
}
