package id.temuin.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.TemuWordmark
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuSplashLogoShape
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.destination) {
        when (uiState.destination) {
            SplashDestination.Home -> onNavigateToHome()
            SplashDestination.Login -> onNavigateToLogin()
            SplashDestination.None -> Unit
        }
    }

    SplashContent(modifier = modifier)
}

/** Lengkungan putih dengan sudut atas elips (lebih lebar daripada tinggi), seperti di desain. */
private class DomeShape(
    private val cornerHeight: Dp = 120.dp,
    private val cornerWidthFraction: Float = 0.45f
) : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val ry = with(density) { cornerHeight.toPx() }.coerceAtMost(size.height)
        val rx = size.width * cornerWidthFraction
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, ry)
            arcTo(Rect(0f, 0f, 2 * rx, 2 * ry), 180f, 90f, false)
            lineTo(size.width - rx, 0f)
            arcTo(Rect(size.width - 2 * rx, 0f, size.width, 2 * ry), 270f, 90f, false)
            lineTo(size.width, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun SplashContent(
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(TemuBlue, TemuBlueDark)
                )
            )
    ) {
        val screenWidth = maxWidth
        val logoSize = TemuDimens.SplashLogoBoxSize
        // Pusat logo (dan lingkaran) berada di sekitar 44,7% tinggi layar, sesuai desain
        val logoTop = maxHeight * 0.447f - logoSize / 2

        // Logo + 3 teks, semuanya mengikuti posisi logo
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = logoTop)
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Lingkaran digambar di belakang logo, pusatnya otomatis sama dengan pusat logo
            Box(
                modifier = Modifier
                    .size(logoSize)
                    .drawBehind {
                        drawCircle(
                            color = TemuWhite.copy(alpha = 0.035f),
                            radius = (screenWidth * 0.49f).toPx(),
                            center = center
                        )
                        drawCircle(
                            color = TemuWhite.copy(alpha = 0.07f),
                            radius = (screenWidth * 0.36f).toPx(),
                            center = center
                        )
                        drawCircle(
                            color = TemuWhite.copy(alpha = 0.22f),
                            radius = (screenWidth * 0.23f).toPx(),
                            center = center
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(TemuDimens.SplashLogoBoxSize),
                    shape = TemuSplashLogoShape,
                    color = TemuWhite
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(TemuDimens.SplashLogoPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_app),
                            contentDescription = stringResource(id = R.string.cd_logo),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(TemuCardShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            TemuWordmark(
                showPin = false,
                darkText = false,
                fontSize = MaterialTheme.typography.displayLarge.fontSize
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            Text(
                text = stringResource(id = R.string.splash_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuWhite
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing6))

            Text(
                text = stringResource(id = R.string.splash_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TemuWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        // Lengkungan putih di bawah
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = DomeShape(cornerHeight = 120.dp, cornerWidthFraction = 0.45f),
            color = TemuWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        top = TemuDimens.Spacing36,
                        bottom = TemuDimens.Spacing28,
                        start = TemuDimens.Spacing32,
                        end = TemuDimens.Spacing32
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.splash_tagline_quote),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TemuBlue,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                LinearProgressIndicator(
                    progress = { 0.65f },
                    modifier = Modifier
                        .width(180.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(TemuDimens.Spacing2)),
                    color = TemuBlue,
                    trackColor = TemuInputBg,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // Versi dan status: masing-masing 2 baris bertumpuk, berdampingan di tengah
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.splash_app_version),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Medium,
                        color = TemuTextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp,
                        maxLines = 2
                    )

                    Text(
                        text = stringResource(id = R.string.splash_connecting_status),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Medium,
                        color = TemuBlue,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Preview(name = "SplashScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun SplashScreenPreview() {
    TemuinTheme {
        SplashContent()
    }
}