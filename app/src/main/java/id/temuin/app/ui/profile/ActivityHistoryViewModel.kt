package id.temuin.app.ui.profile

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.ClaimErrorParser
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.data.repository.MyClaimHistoryItem
import id.temuin.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityHistoryViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val claimRepository: ClaimRepository,
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val initialTab: Int = savedStateHandle["initialTab"] ?: 0

    private val _uiState = MutableStateFlow(
        ActivityHistoryUiState(
            selectedTab = initialTab,
            isReportsLoading = true,
            isClaimsLoading = true
        )
    )
    val uiState: StateFlow<ActivityHistoryUiState> = _uiState.asStateFlow()

    private val pageSize: Long = 10L

    init {
        loadReports()
        loadClaims()
    }

    fun setTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun loadReports(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isReportsLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    reportsErrorMessage = null
                )
            }
            val result = profileRepository.getMyReports(limit = pageSize, offset = 0)
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isReportsLoading = false,
                            isRefreshing = false,
                            reports = res.items,
                            totalReportsCount = res.totalCount,
                            hasMoreReports = res.items.size < res.totalCount,
                            reportsErrorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Riwayat Aktivitas (Laporan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isReportsLoading = false,
                            isRefreshing = false,
                            reportsErrorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    fun loadMoreReports() {
        val currentState = _uiState.value
        if (!currentState.hasMoreReports || currentState.isLoadingMoreReports || currentState.isReportsLoading) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreReports = true) }
            val currentCount = currentState.reports.size.toLong()
            val result = profileRepository.getMyReports(limit = pageSize, offset = currentCount)
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        val updatedList = it.reports + res.items
                        it.copy(
                            isLoadingMoreReports = false,
                            reports = updatedList,
                            totalReportsCount = res.totalCount,
                            hasMoreReports = updatedList.size < res.totalCount
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Riwayat Aktivitas (Laporan Lanjutan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update { it.copy(isLoadingMoreReports = false) }
                }
            )
        }
    }

    fun loadClaims(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isClaimsLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    claimsErrorMessage = null
                )
            }
            val result = profileRepository.getMyClaims(limit = pageSize, offset = 0)
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isClaimsLoading = false,
                            isRefreshing = false,
                            claims = res.items,
                            totalClaimsCount = res.totalCount,
                            hasMoreClaims = res.items.size < res.totalCount,
                            claimsErrorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Riwayat Aktivitas (Klaim): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isClaimsLoading = false,
                            isRefreshing = false,
                            claimsErrorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    fun loadMoreClaims() {
        val currentState = _uiState.value
        if (!currentState.hasMoreClaims || currentState.isLoadingMoreClaims || currentState.isClaimsLoading) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreClaims = true) }
            val currentCount = currentState.claims.size.toLong()
            val result = profileRepository.getMyClaims(limit = pageSize, offset = currentCount)
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        val updatedList = it.claims + res.items
                        it.copy(
                            isLoadingMoreClaims = false,
                            claims = updatedList,
                            totalClaimsCount = res.totalCount,
                            hasMoreClaims = updatedList.size < res.totalCount
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Riwayat Aktivitas (Klaim Lanjutan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update { it.copy(isLoadingMoreClaims = false) }
                }
            )
        }
    }

    fun refresh() {
        loadReports(isRefresh = true)
        loadClaims(isRefresh = true)
    }

    fun retry() {
        if (_uiState.value.selectedTab == 0) {
            loadReports()
        } else {
            loadClaims()
        }
    }

    fun requestCancelClaim(claim: MyClaimHistoryItem) {
        if (_uiState.value.cancellingClaimId != null) return
        _uiState.update { it.copy(claimToCancel = claim) }
    }

    fun dismissCancelClaimDialog() {
        if (_uiState.value.cancellingClaimId != null) return
        _uiState.update { it.copy(claimToCancel = null) }
    }

    fun confirmCancelClaim() {
        val target = _uiState.value.claimToCancel ?: return
        if (_uiState.value.cancellingClaimId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(cancellingClaimId = target.id, claimToCancel = null) }
            val result = claimRepository.cancelClaim(target.id)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            cancellingClaimId = null,
                            snackbarMessage = context.getString(R.string.history_cancel_claim_success)
                        )
                    }
                    loadClaims(isRefresh = true)
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal batalkan klaim: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            cancellingClaimId = null,
                            snackbarMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }

    fun openChatForReport(reportId: String) {
        if (_uiState.value.openingChatReportId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(openingChatReportId = reportId) }
            val result = chatRepository.findConversationByReportId(reportId)
            result.fold(
                onSuccess = { conversationId ->
                    if (!conversationId.isNullOrBlank()) {
                        _uiState.update {
                            it.copy(
                                openingChatReportId = null,
                                pendingChatConversationId = conversationId
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                openingChatReportId = null,
                                snackbarMessage = context.getString(R.string.chat_notice_no_conversation)
                            )
                        }
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal cari percakapan dari Riwayat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            openingChatReportId = null,
                            snackbarMessage = context.getString(R.string.chat_notice_no_conversation)
                        )
                    }
                }
            )
        }
    }

    fun onChatNavigated() {
        _uiState.update { it.copy(pendingChatConversationId = null) }
    }

    fun showArchiveComingSoon() {
        _uiState.update {
            it.copy(snackbarMessage = context.getString(R.string.history_archive_coming_soon))
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
