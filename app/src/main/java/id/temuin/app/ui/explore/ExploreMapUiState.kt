package id.temuin.app.ui.explore

data class ExploreMapUiState(
    val query: String = "",
    val selectedType: String = "all",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isEmpty: Boolean
        get() = query.isBlank()
}
