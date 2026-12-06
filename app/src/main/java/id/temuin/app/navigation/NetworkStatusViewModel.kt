package id.temuin.app.navigation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.network.NetworkMonitor
import javax.inject.Inject

@HiltViewModel
class NetworkStatusViewModel @Inject constructor(
    val networkMonitor: NetworkMonitor
) : ViewModel()
