package id.temuin.app.ui.claim

import android.net.Uri
import id.temuin.app.data.model.ReportDetail

data class SubmitClaimUiState(
    val reportId: String = "",
    val reportDetail: ReportDetail? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val answers: Map<String, String> = emptyMap(), // questionId -> answer
    val evidenceUri: Uri? = null,
    val evidenceBytes: ByteArray? = null,
    val isAgreed: Boolean = false,
    val errorMessage: String? = null,
    val submitSuccessClaimId: String? = null,
    val isNotAuthenticated: Boolean = false
) {
    val canSubmit: Boolean
        get() {
            if (isSubmitting || isLoading) return false
            if (!isAgreed) return false
            val questions = reportDetail?.questions.orEmpty()
            if (questions.isEmpty()) return isAgreed
            // Semua pertanyaan harus terisi
            val allAnswered = questions.all { q ->
                answers[q.id]?.trim()?.isNotEmpty() == true
            }
            // Foto bukti wajib
            val hasEvidence = evidenceBytes != null && evidenceBytes.isNotEmpty()
            return allAnswered && hasEvidence
        }
}
