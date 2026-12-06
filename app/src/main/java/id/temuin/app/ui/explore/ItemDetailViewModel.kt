package id.temuin.app.ui.explore

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.remote.ReportErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.AuthSessionStatus
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val reportRepository: ReportRepository,
    private val chatRepository: ChatRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.ItemDetail? = runCatching {
        savedStateHandle.toRoute<Route.ItemDetail>()
    }.getOrNull()

    private val reportId = routeData?.reportId.orEmpty()

    private val _uiState = MutableStateFlow(ItemDetailUiState(reportId = reportId))
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    init {
        observeSession()
        _uiState.update { it.copy(currentUserId = authRepository.getCurrentUserId()) }
        loadDetail()
    }

    private fun observeSession() {
        viewModelScope.launch {
            authRepository.sessionStatus.collectLatest { status ->
                if (status is AuthSessionStatus.NotAuthenticated) {
                    _uiState.update { it.copy(isNotAuthenticated = true) }
                }
            }
        }
    }

    fun loadDetail() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val convId = chatRepository.findConversationByReportId(reportId).getOrNull()
            val result = reportRepository.getReportDetail(reportId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            detail = detail,
                            conversationId = convId,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Detail Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ReportErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            conversationId = convId,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }

    fun refresh() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val convId = chatRepository.findConversationByReportId(reportId).getOrNull()
            val result = reportRepository.getReportDetail(reportId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            detail = detail,
                            conversationId = convId,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Detail Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ReportErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            conversationId = convId,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }
}
