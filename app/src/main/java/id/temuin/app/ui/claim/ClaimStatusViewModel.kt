package id.temuin.app.ui.claim

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.remote.ClaimErrorParser
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClaimStatusViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val claimRepository: ClaimRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.ClaimStatus? = runCatching {
        savedStateHandle.toRoute<Route.ClaimStatus>()
    }.getOrNull()

    private val claimId: String = routeData?.claimId.orEmpty()

    private val _uiState = MutableStateFlow(ClaimStatusUiState(claimId = claimId))
    val uiState: StateFlow<ClaimStatusUiState> = _uiState.asStateFlow()

    init {
        loadClaim()
    }

    fun loadClaim() {
        if (claimId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = claimRepository.getClaimDetail(claimId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            claimDetail = detail,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Status Klaim: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }

    fun setCancelDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showCancelDialog = visible) }
    }

    fun cancelClaim() {
        if (claimId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, showCancelDialog = false, errorMessage = null) }
            val result = claimRepository.cancelClaim(claimId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            cancelSuccess = true
                        )
                    }
                    loadClaim()
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }
}
