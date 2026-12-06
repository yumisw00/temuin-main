package id.temuin.app.ui.profile

import id.temuin.app.data.repository.MyClaimHistoryItem
import id.temuin.app.data.repository.MyReportHistoryItem

/**
 * State untuk Layar 40 (Riwayat: Tab Laporan) & Layar 41 (Riwayat: Tab Klaim)
 * Memuat state loading, pagination, error, empty, dan success untuk kedua tab.
 */
data class ActivityHistoryUiState(
    val selectedTab: Int = 0, // 0: Laporan, 1: Klaim
    val isReportsLoading: Boolean = false,
    val isClaimsLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val reportsErrorMessage: String? = null,
    val claimsErrorMessage: String? = null,
    val reports: List<MyReportHistoryItem> = emptyList(),
    val claims: List<MyClaimHistoryItem> = emptyList(),
    val totalReportsCount: Int = 0,
    val totalClaimsCount: Int = 0,
    val hasMoreReports: Boolean = false,
    val hasMoreClaims: Boolean = false,
    val isLoadingMoreReports: Boolean = false,
    val isLoadingMoreClaims: Boolean = false,
    val claimToCancel: MyClaimHistoryItem? = null,
    val cancellingClaimId: String? = null,
    val openingChatReportId: String? = null,
    val pendingChatConversationId: String? = null,
    val snackbarMessage: String? = null
) {
    val isReportsEmpty: Boolean
        get() = !isReportsLoading && reportsErrorMessage == null && reports.isEmpty()

    val isClaimsEmpty: Boolean
        get() = !isClaimsLoading && claimsErrorMessage == null && claims.isEmpty()
}
