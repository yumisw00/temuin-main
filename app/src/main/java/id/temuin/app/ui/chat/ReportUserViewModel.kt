package id.temuin.app.ui.chat

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.ChatErrorParser
import id.temuin.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportUserViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val userId: String = checkNotNull(savedStateHandle["userId"]) {
        "userId is required"
    }

    val conversationId: String? = savedStateHandle["conversationId"]

    private val _uiState = MutableStateFlow(ReportUserUiState())
    val uiState: StateFlow<ReportUserUiState> = _uiState.asStateFlow()

    init {
        loadTargetUser()
    }

    private fun loadTargetUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingUser = true) }
            val profileResult = chatRepository.getUserProfile(userId)
            val convResult = if (!conversationId.isNullOrBlank()) {
                chatRepository.getConversationDetail(conversationId)
            } else null

            profileResult.fold(
                onSuccess = { profileData ->
                    val subtitle = convResult?.getOrNull()?.let {
                        "• ${it.otherUserRole} ${it.report.title}"
                    } ?: "• Pengguna temu.in"

                    _uiState.update {
                        it.copy(
                            isLoadingUser = false,
                            targetUser = profileData.profile,
                            targetUserAvatarUrl = profileData.avatarUrl,
                            contextSubtitle = subtitle
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Laporkan Pengguna: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update { it.copy(isLoadingUser = false) }
                }
            )
        }
    }

    fun onReasonSelected(reason: String) {
        _uiState.update { it.copy(selectedReason = reason, errorMessage = null) }
    }

    fun onDetailsChanged(details: String) {
        if (details.length <= 250) {
            _uiState.update { it.copy(details = details) }
        }
    }

    fun submitReportAndBlock() {
        val state = _uiState.value
        if (state.selectedReason.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = context.getString(R.string.report_user_error_reason_empty))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            // 1. Simpan laporan jika belum berhasil
            if (!state.isReportSaved) {
                val reportResult = chatRepository.reportUser(
                    reportedUserId = userId,
                    conversationId = conversationId,
                    reason = state.selectedReason,
                    details = state.details
                )

                if (reportResult.isFailure) {
                    val errorRes = ChatErrorParser.parseErrorMessage(
                        reportResult.exceptionOrNull() ?: Exception()
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = context.getString(R.string.report_user_error_report_failed)
                        )
                    }
                    return@launch
                } else {
                    _uiState.update { it.copy(isReportSaved = true) }
                }
            }

            // 2. Simpan blokir jika belum berhasil
            if (!_uiState.value.isBlockSaved) {
                val blockResult = chatRepository.blockUser(userId)
                if (blockResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = context.getString(R.string.report_user_error_block_failed)
                        )
                    }
                    return@launch
                } else {
                    _uiState.update { it.copy(isBlockSaved = true) }
                }
            }

            // Keduanya sukses
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    isSuccess = true,
                    errorMessage = null
                )
            }
        }
    }
}
