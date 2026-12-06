package id.temuin.app.ui.explore

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.ReportErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.AuthSessionStatus
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val reportRepository: ReportRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeSession()
        loadInitialData()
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

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val categoriesResult = reportRepository.getCategories()
            categoriesResult.onSuccess { categories ->
                _uiState.update { it.copy(categories = categories) }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat Jelajah (Kategori): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
            }
            fetchReports(isRefresh = false)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            fetchReports(isRefresh = true)
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce search
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            fetchReports(isRefresh = false)
        }
    }

    fun selectType(type: String) {
        if (_uiState.value.selectedType == type) return
        _uiState.update { it.copy(selectedType = type, isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            fetchReports(isRefresh = false)
        }
    }

    fun showFilterSheet() {
        _uiState.update { it.copy(isFilterSheetVisible = true) }
    }

    fun hideFilterSheet() {
        _uiState.update { it.copy(isFilterSheetVisible = false) }
    }

    fun applyFilter(criteria: FilterCriteria) {
        _uiState.update {
            it.copy(
                selectedType = criteria.type ?: "all",
                selectedCategoryId = criteria.categoryId,
                sortDescending = criteria.sortDescending,
                dateFromMillis = criteria.dateFromMillis,
                dateToMillis = criteria.dateToMillis,
                isFilterSheetVisible = false,
                isLoading = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            fetchReports(isRefresh = false)
        }
    }

    fun resetFilter() {
        _uiState.update {
            it.copy(
                query = "",
                selectedType = "all",
                selectedCategoryId = null,
                sortDescending = true,
                dateFromMillis = null,
                dateToMillis = null,
                isLoading = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            fetchReports(isRefresh = false)
        }
    }

    private suspend fun fetchReports(isRefresh: Boolean) {
        val state = _uiState.value
        val result = reportRepository.getReports(
            type = if (state.selectedType == "all") null else state.selectedType,
            categoryId = state.selectedCategoryId,
            query = state.query.ifBlank { null },
            limit = 20,
            offset = 0,
            sortDescending = state.sortDescending
        )

        result.fold(
            onSuccess = { items ->
                val filtered = items.filter { item ->
                    val instantMillis = TimeUtils.parseInstant(item.eventAt.ifBlank { item.createdAt })?.toEpochMilli()
                    val passFrom = state.dateFromMillis == null || (instantMillis != null && instantMillis >= state.dateFromMillis)
                    val passTo = state.dateToMillis == null || (instantMillis != null && instantMillis <= state.dateToMillis + DAY_MILLIS)
                    passFrom && passTo
                }
                _uiState.update {
                    it.copy(
                        reports = filtered,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            },
            onFailure = { e ->
                Log.e("temuin", "Gagal muat Jelajah: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                val errorRes = ReportErrorParser.parseErrorMessage(e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = context.getString(errorRes)
                    )
                }
            }
        )
    }

    companion object {
        private const val DAY_MILLIS = 86_400_000L
    }
}
