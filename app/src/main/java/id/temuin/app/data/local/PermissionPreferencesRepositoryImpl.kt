package id.temuin.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.repository.PermissionPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "temuin_preferences")

@Singleton
class PermissionPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PermissionPreferencesRepository {

    private object PreferencesKeys {
        val PERMISSION_ONBOARDING_COMPLETED = booleanPreferencesKey("permission_onboarding_completed")
    }

    override val hasCompletedPermissionOnboarding: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.PERMISSION_ONBOARDING_COMPLETED] ?: false
        }

    override suspend fun setPermissionOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PERMISSION_ONBOARDING_COMPLETED] = completed
        }
    }
}
