package id.temuin.app.ui.home

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.model.ReportItem
import id.temuin.app.data.remote.ReportErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.AuthSessionStatus
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val reportRepository: ReportRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var allReports: List<ReportItem> = emptyList()

    init {
        observeSession()
        loadInitialData()
    }

    private fun observeSession() {
        viewModelScope.launch {
            authRepository.sessionStatus.collectLatest { status ->
                when (status) {
                    is AuthSessionStatus.Authenticated -> {
                        val name = status.email?.substringBefore("@")?.replace(".", " ")?.replaceFirstChar { it.uppercase() }
                            ?: context.getString(R.string.home_greeting_guest)
                        _uiState.update { it.copy(userName = name, isNotAuthenticated = false) }
                    }
                    is AuthSessionStatus.NotAuthenticated -> {
                        _uiState.update { it.copy(isNotAuthenticated = true) }
                    }
                    is AuthSessionStatus.Initializing -> {
                        // Tunggu inisialisasi
                    }
                }
            }
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val categoriesResult = reportRepository.getCategories()
            categoriesResult.onSuccess { categories ->
                _uiState.update { it.copy(categories = categories) }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat Beranda (Kategori): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
            }

            loadReportsInternal(isRefresh = false)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val categoriesResult = reportRepository.getCategories()
            categoriesResult.onSuccess { categories ->
                _uiState.update { it.copy(categories = categories) }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat Beranda (Kategori): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
            }
            loadReportsInternal(isRefresh = true)
        }
    }

    fun selectType(type: String) {
        val nextType = if (_uiState.value.selectedType == type && type != "all") "all" else type
        _uiState.update { state ->
            state.copy(
                selectedType = nextType,
                reports = applyFilters(allReports, nextType, state.selectedAreaFilter)
            )
        }
    }

    fun selectAreaFilter(filter: String) {
        _uiState.update { state ->
            state.copy(
                selectedAreaFilter = filter,
                reports = applyFilters(allReports, state.selectedType, filter)
            )
        }
    }

    private suspend fun loadReportsInternal(isRefresh: Boolean) {
        val result = reportRepository.getReports(
            type = null,
            limit = 50,
            offset = 0,
            sortDescending = true
        )

        result.fold(
            onSuccess = { items ->
                allReports = items
                val lostCount = items.count { it.type == "lost" }
                val foundCount = items.count { it.type == "found" }
                _uiState.update { state ->
                    state.copy(
                        reports = applyFilters(items, state.selectedType, state.selectedAreaFilter),
                        lostCount = lostCount,
                        foundCount = foundCount,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            },
            onFailure = { e ->
                Log.e("temuin", "Gagal muat Beranda: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                val errorRes = ReportErrorParser.parseErrorMessage(e)
                val message = context.getString(errorRes)
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = message
                    )
                }
            }
        )
    }

    private fun applyFilters(
        source: List<ReportItem>,
        selectedType: String,
        areaFilter: String
    ): List<ReportItem> {
        val byType = when (selectedType) {
            "lost", "found" -> source.filter { it.type == selectedType }
            else -> source
        }

        return when (areaFilter) {
            "today" -> {
                val today = Instant.now().atZone(JAKARTA_ZONE).toLocalDate()
                byType.filter { item ->
                    val instant = TimeUtils.parseInstant(item.eventAt.ifBlank { item.createdAt })
                    instant?.atZone(JAKARTA_ZONE)?.toLocalDate() == today
                }
            }
            "campus" -> {
                byType.filter { item ->
                    val loc = item.locationName.lowercase()
                    CAMPUS_KEYWORDS.any { keyword -> loc.contains(keyword) }
                }
            }
            "nearest" -> {
                byType.sortedByDescending { it.lat != null && it.lng != null }
            }
            else -> byType
        }
    }

    companion object {
        private val JAKARTA_ZONE = ZoneId.of("Asia/Jakarta")
        private val CAMPUS_KEYWORDS = listOf(
            "kampus", "gedung", "fakultas", "rektorat", "perpustakaan",
            "perpus", "kantin", "lab", "parkiran", "satpam", "gazebo", "auditorium", "ui"
        )
    }
}
