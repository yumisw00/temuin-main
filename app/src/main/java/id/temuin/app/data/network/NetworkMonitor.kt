package id.temuin.app.data.network

import kotlinx.coroutines.flow.Flow

interface NetworkMonitor {
    val isOnline: Flow<Boolean>
    val isCurrentlyOnline: Boolean
}
