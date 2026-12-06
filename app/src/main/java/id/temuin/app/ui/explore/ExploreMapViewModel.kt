package id.temuin.app.ui.explore

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ExploreMapViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreMapUiState())
    val uiState: StateFlow<ExploreMapUiState> = _uiState.asStateFlow()

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun selectType(type: String) {
        _uiState.update { it.copy(selectedType = type) }
    }
}
