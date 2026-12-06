package id.temuin.app.data.remote

import android.content.Context
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SharedPreferencesSessionManager(
    private val context: Context
) : SessionManager {

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun saveSession(session: UserSession) {
        withContext(Dispatchers.IO) {
            val serialized = json.encodeToString(session)
            prefs.edit().putString(KEY_SESSION, serialized).apply()
        }
    }

    override suspend fun loadSession(): UserSession? {
        return withContext(Dispatchers.IO) {
            val serialized = prefs.getString(KEY_SESSION, null) ?: return@withContext null
            runCatching {
                json.decodeFromString<UserSession>(serialized)
            }.getOrNull()
        }
    }

    override suspend fun deleteSession() {
        withContext(Dispatchers.IO) {
            prefs.edit().remove(KEY_SESSION).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "temuin_supabase_auth"
        private const val KEY_SESSION = "session_data"
    }
}
