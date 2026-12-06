package id.temuin.app.ui.report

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.model.Category
import id.temuin.app.data.repository.ReportDraftRepository
import id.temuin.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    private val reportDraftRepository: ReportDraftRepository,
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    init {
        loadDraftAndCategories()
    }

    private fun loadDraftAndCategories() {
        val draft = reportDraftRepository.draft.value
        val cal = Calendar.getInstance()

        _uiState.update { current ->
            current.copy(
                type = draft.type ?: "found",
                title = draft.title,
                categoryId = draft.categoryId,
                categoryName = draft.categoryName,
                eventDateMillis = draft.eventDateMillis,
                eventHour = draft.eventHour,
                eventMinute = draft.eventMinute,
                locationName = draft.locationName,
                description = draft.description,
                custodyNote = draft.custodyNote,
                canProceed = draft.isStep2Valid
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true) }
            val result = reportRepository.getCategories()
            result.onSuccess { categories ->
                _uiState.update { current ->
                    // Jika belum ada kategori terpilih dan categories ada, jika kategori draft belum ada, bisa pilih pertama
                    val selectedCategory = categories.find { it.id == current.categoryId }
                    current.copy(
                        categories = categories,
                        isLoadingCategories = false,
                        categoryId = selectedCategory?.id ?: current.categoryId,
                        categoryName = selectedCategory?.name ?: current.categoryName
                    )
                }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat Buat Laporan (Kategori): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                _uiState.update { it.copy(isLoadingCategories = false) }
            }
        }
    }

    fun onTitleChange(title: String) {
        val error = when {
            title.isBlank() -> "Judul laporan tidak boleh kosong"
            title.trim().length < 3 -> "Judul minimal 3 karakter"
            title.trim().length > 120 -> "Judul maksimal 120 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                title = title,
                titleError = error
            )
        }
        checkCanProceed()
        syncToDraft()
    }

    fun onCategorySelect(category: Category) {
        _uiState.update {
            it.copy(
                categoryId = category.id,
                categoryName = category.name,
                categoryError = null
            )
        }
        checkCanProceed()
        syncToDraft()
    }

    fun onLocationChange(location: String) {
        val error = when {
            location.isBlank() -> "Lokasi tidak boleh kosong"
            location.trim().length < 2 -> "Lokasi minimal 2 karakter"
            location.trim().length > 200 -> "Lokasi maksimal 200 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                locationName = location,
                locationError = error
            )
        }
        checkCanProceed()
        syncToDraft()
    }

    fun onDescriptionChange(desc: String) {
        val error = when {
            desc.isBlank() -> "Deskripsi tidak boleh kosong"
            desc.trim().length < 10 -> "Deskripsi minimal 10 karakter"
            desc.length > MAX_DESCRIPTION_LENGTH -> "Deskripsi maksimal $MAX_DESCRIPTION_LENGTH karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                description = desc,
                descriptionError = error
            )
        }
        checkCanProceed()
        syncToDraft()
    }

    fun onCustodyNoteChange(note: String) {
        val error = if (note.length > 300) "Catatan penitipan maksimal 300 karakter" else null
        _uiState.update {
            it.copy(
                custodyNote = note,
                custodyError = error
            )
        }
        checkCanProceed()
        syncToDraft()
    }

    fun openDatePicker() {
        _uiState.update { it.copy(showDatePicker = true) }
    }

    fun dismissDatePicker() {
        _uiState.update { it.copy(showDatePicker = false) }
    }

    fun onDateSelected(millis: Long) {
        _uiState.update {
            it.copy(
                eventDateMillis = millis,
                showDatePicker = false
            )
        }
        syncToDraft()
    }

    fun openTimePicker() {
        _uiState.update { it.copy(showTimePicker = true) }
    }

    fun dismissTimePicker() {
        _uiState.update { it.copy(showTimePicker = false) }
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        _uiState.update {
            it.copy(
                eventHour = hour,
                eventMinute = minute,
                showTimePicker = false
            )
        }
        syncToDraft()
    }

    private fun checkCanProceed() {
        val s = _uiState.value
        val isValid = s.title.trim().length in 3..120 &&
                s.categoryId != null &&
                s.locationName.trim().length in 2..200 &&
                s.description.trim().length in 10..MAX_DESCRIPTION_LENGTH &&
                (s.custodyNote.isBlank() || s.custodyNote.length <= 300)
        _uiState.update { it.copy(canProceed = isValid) }
    }

    private fun syncToDraft() {
        val s = _uiState.value
        reportDraftRepository.updateDetail(
            title = s.title,
            categoryId = s.categoryId,
            categoryName = s.categoryName,
            locationName = s.locationName,
            description = s.description,
            custodyNote = s.custodyNote,
            eventDateMillis = s.eventDateMillis,
            eventHour = s.eventHour,
            eventMinute = s.eventMinute
        )
    }

    fun validateAndProceed(onValid: () -> Unit) {
        val s = _uiState.value
        var hasError = false

        if (s.title.trim().length < 3) {
            _uiState.update { it.copy(titleError = "Judul minimal 3 karakter") }
            hasError = true
        }
        if (s.categoryId == null) {
            _uiState.update { it.copy(categoryError = "Pilih kategori barang") }
            hasError = true
        }
        if (s.locationName.trim().length < 2) {
            _uiState.update { it.copy(locationError = "Lokasi minimal 2 karakter") }
            hasError = true
        }
        if (s.description.trim().length < 10) {
            _uiState.update { it.copy(descriptionError = "Deskripsi minimal 10 karakter") }
            hasError = true
        }

        if (!hasError) {
            syncToDraft()
            onValid()
        }
    }

    companion object {
        const val MAX_DESCRIPTION_LENGTH = 2000
    }
}
