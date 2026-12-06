package id.temuin.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.R
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuinTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ComingSoonUiState(
    val title: String = "",
    val description: String = ""
)

@HiltViewModel
class ComingSoonViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ComingSoonUiState())
    val uiState: StateFlow<ComingSoonUiState> = _uiState.asStateFlow()

    fun setTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }
}

@Composable
fun ComingSoonScreen(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    selectedTab: TemuNavTab? = null,
    onTabSelected: ((TemuNavTab) -> Unit)? = null
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = title,
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            if (selectedTab != null && onTabSelected != null) {
                TemuBottomNav(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected
                )
            }
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(color = TemuInputBg, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HourglassEmpty,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = TemuBlue
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            Text(
                text = stringResource(id = R.string.coming_soon_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            Text(
                text = stringResource(id = R.string.coming_soon_subtitle, title),
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ComingSoonScreenPreview() {
    TemuinTheme {
        ComingSoonScreen(
            title = "Chat",
            onNavigateBack = {}
        )
    }
}
