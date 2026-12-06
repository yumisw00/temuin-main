package id.temuin.app.ui.report

data class PickLocationUiState(
    val locationQuery: String = "",
    val selectedLocation: String = "",
    val suggestedLocations: List<String> = emptyList(),
    val isSearching: Boolean = false,
    val canConfirm: Boolean = false
)
