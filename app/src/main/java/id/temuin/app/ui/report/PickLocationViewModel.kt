package id.temuin.app.ui.report

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.repository.ReportDraftRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class PickLocationViewModel @Inject constructor(
    private val reportDraftRepository: ReportDraftRepository
) : ViewModel() {

    private val campusLocations = listOf(
        "Lobby Gedung Utama Rektorat",
        "Perpustakaan Pusat Lt. 1",
        "Kantin Fakultas Teknik",
        "Pos Satpam Pintu Masuk Utama",
        "Gedung Serbaguna Kampus",
        "Area Parkir Timur Motor",
        "Masjid Kampus Lt. Dasar"
    )

    private val _uiState = MutableStateFlow(
        PickLocationUiState(
            locationQuery = reportDraftRepository.draft.value.locationName,
            selectedLocation = reportDraftRepository.draft.value.locationName,
            suggestedLocations = campusLocations,
            canConfirm = reportDraftRepository.draft.value.locationName.isNotBlank()
        )
    )
    val uiState: StateFlow<PickLocationUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        val filtered = if (query.isBlank()) {
            campusLocations
        } else {
            campusLocations.filter { it.contains(query, ignoreCase = true) }
        }
        _uiState.update {
            it.copy(
                locationQuery = query,
                selectedLocation = query,
                suggestedLocations = filtered,
                canConfirm = query.trim().length in 2..200
            )
        }
    }

    fun onSelectSuggestion(location: String) {
        _uiState.update {
            it.copy(
                locationQuery = location,
                selectedLocation = location,
                canConfirm = true
            )
        }
    }

    fun confirmSelection(onConfirmed: () -> Unit) {
        val s = _uiState.value
        val draft = reportDraftRepository.draft.value
        reportDraftRepository.updateDetail(
            title = draft.title,
            categoryId = draft.categoryId,
            categoryName = draft.categoryName,
            locationName = s.selectedLocation.trim(),
            description = draft.description,
            custodyNote = draft.custodyNote,
            eventDateMillis = draft.eventDateMillis,
            eventHour = draft.eventHour,
            eventMinute = draft.eventMinute
        )
        onConfirmed()
    }
}
