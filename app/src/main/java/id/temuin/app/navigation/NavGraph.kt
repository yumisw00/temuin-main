package id.temuin.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.temuin.app.ui.auth.ForgotPasswordScreen
import id.temuin.app.ui.auth.LoginScreen
import id.temuin.app.ui.auth.NewPasswordScreen
import id.temuin.app.ui.auth.OtpRecoveryScreen
import id.temuin.app.ui.auth.OtpRegisterScreen
import id.temuin.app.ui.auth.RegisterScreen
import id.temuin.app.ui.auth.SplashScreen
import id.temuin.app.ui.chat.ChatRoomScreen
import id.temuin.app.ui.chat.ConversationListScreen
import id.temuin.app.ui.chat.ReportUserScreen
import id.temuin.app.ui.chat.UserProfileScreen
import id.temuin.app.ui.claim.ClaimStatusScreen
import id.temuin.app.ui.claim.IncomingClaimsScreen
import id.temuin.app.ui.claim.ManageReportScreen
import id.temuin.app.ui.claim.ScanQrScreen
import id.temuin.app.ui.claim.SubmitClaimScreen
import id.temuin.app.ui.common.ComingSoonScreen
import id.temuin.app.ui.common.NoConnectionScreen
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.explore.ExploreMapScreen
import id.temuin.app.ui.explore.ExploreScreen
import id.temuin.app.ui.explore.ItemDetailScreen
import id.temuin.app.ui.explore.SearchResultScreen
import id.temuin.app.ui.home.HomeScreen
import id.temuin.app.ui.notification.NotificationScreen
import id.temuin.app.ui.permission.CameraPermissionScreen
import id.temuin.app.ui.permission.LocationPermissionScreen
import id.temuin.app.ui.permission.NotificationPermissionScreen
import id.temuin.app.ui.profile.ActivityHistoryScreen
import id.temuin.app.ui.profile.EditProfileScreen
import id.temuin.app.ui.profile.IdentityVerificationScreen
import id.temuin.app.ui.profile.ProfileScreen
import id.temuin.app.ui.report.PickLocationScreen
import id.temuin.app.ui.report.ReportDetailScreen
import id.temuin.app.ui.report.ReportSuccessScreen
import id.temuin.app.ui.report.ReportTypePhotoScreen
import id.temuin.app.ui.report.ReportValidationScreen
import id.temuin.app.ui.settings.SecurityPrivacyScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TemuNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    networkStatusViewModel: NetworkStatusViewModel = hiltViewModel()
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // Pantau status online hanya pada area setelah login (Home dan seterusnya)
    val isUnauthenticatedOrSystem = currentRoute == null ||
            currentRoute.contains("Route.Splash") ||
            currentRoute.contains("Route.Login") ||
            currentRoute.contains("Route.Register") ||
            currentRoute.contains("Route.OtpRegister") ||
            currentRoute.contains("Route.ForgotPassword") ||
            currentRoute.contains("Route.OtpRecovery") ||
            currentRoute.contains("Route.NewPassword") ||
            currentRoute.contains("Route.PermissionLocation") ||
            currentRoute.contains("Route.PermissionCamera") ||
            currentRoute.contains("Route.PermissionNotification") ||
            currentRoute.contains("Route.NoConnection")

    val isAuthenticatedArea = !isUnauthenticatedOrSystem

    LaunchedEffect(isAuthenticatedArea) {
        if (isAuthenticatedArea) {
            networkStatusViewModel.networkMonitor.isOnline.collectLatest { isOnline ->
                if (!isOnline) {
                    delay(3000)
                    navController.navigate(Route.NoConnection)
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Route.Splash,
        modifier = modifier
    ) {
        // Layar 01: Splash
        composable<Route.Splash> {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Splash) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Splash) { inclusive = true }
                    }
                }
            )
        }

        // Layar 02: Masuk (Login)
        composable<Route.Login> {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Route.Register)
                },
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Route.ForgotPassword)
                }
            )
        }

        // Layar 03: Daftar Akun
        composable<Route.Register> {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Register) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Register) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(Route.PermissionLocation) {
                        popUpTo(Route.Register) { inclusive = true }
                    }
                },
                onNavigateToOtp = { email ->
                    navController.navigate(Route.OtpRegister(target = email))
                }
            )
        }

        // Layar 04: Verifikasi OTP Pendaftaran
        composable<Route.OtpRegister> {
            OtpRegisterScreen(
                onNavigateBack = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(Route.PermissionLocation) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                }
            )
        }

        // Layar 05: Lupa Kata Sandi
        composable<Route.ForgotPassword> {
            ForgotPasswordScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToOtpRecovery = { email ->
                    navController.navigate(Route.OtpRecovery(target = email))
                }
            )
        }

        // Layar 06: Verifikasi OTP Pemulihan Sandi
        composable<Route.OtpRecovery> {
            OtpRecoveryScreen(
                onNavigateBack = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToNewPassword = {
                    navController.navigate(Route.NewPassword)
                },
                onCancelRecovery = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                }
            )
        }

        // Layar 07: Buat Kata Sandi Baru
        composable<Route.NewPassword> {
            NewPasswordScreen(
                onNavigateBack = {
                    // Keluar sebelum selesai → cancel recovery dan ke Login
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                }
            )
        }

        // Layar 08: Izin Lokasi
        composable<Route.PermissionLocation> {
            LocationPermissionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(Route.PermissionCamera)
                }
            )
        }

        // Layar 09: Izin Kamera
        composable<Route.PermissionCamera> {
            CameraPermissionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(Route.PermissionNotification)
                }
            )
        }

        // Layar 10: Izin Notifikasi
        composable<Route.PermissionNotification> {
            NotificationPermissionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.PermissionLocation) { inclusive = true }
                    }
                }
            )
        }

        // Layar 11: Koneksi Terputus
        composable<Route.NoConnection> {
            NoConnectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        fun onBottomTabSelected(tab: TemuNavTab) {
            when (tab) {
                TemuNavTab.BERANDA -> {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Home) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                TemuNavTab.JELAJAH -> {
                    navController.navigate(Route.Explore) {
                        launchSingleTop = true
                    }
                }
                TemuNavTab.LAPOR -> {
                    navController.navigate(Route.ReportType) {
                        launchSingleTop = true
                    }
                }
                TemuNavTab.CHAT -> {
                    navController.navigate(Route.ConversationList) {
                        popUpTo(Route.Home)
                        launchSingleTop = true
                    }
                }
                TemuNavTab.PROFIL -> {
                    navController.navigate(Route.Profile) {
                        popUpTo(Route.Home)
                        launchSingleTop = true
                    }
                }
            }
        }

        // Layar 12: Beranda
        composable<Route.Home> {
            HomeScreen(
                onNavigateToExplore = {
                    navController.navigate(Route.Explore)
                },
                onNavigateToSearchResult = { query, categoryId, categoryName ->
                    navController.navigate(
                        Route.SearchResult(
                            query = query,
                            categoryId = categoryId,
                            categoryName = categoryName
                        )
                    )
                },
                onNavigateToItemDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId = reportId))
                },
                onNavigateToNotifications = {
                    navController.navigate(Route.Notifications)
                },
                onNavigateToTab = ::onBottomTabSelected,
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                }
            )
        }

        // Layar 13: Jelajah Barang
        composable<Route.Explore> {
            ExploreScreen(
                onNavigateToItemDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId = reportId))
                },
                onNavigateToNotifications = {
                    navController.navigate(Route.Notifications)
                },
                onNavigateToComingSoon = { title ->
                    navController.navigate(Route.ComingSoon(title))
                },
                onNavigateToTab = ::onBottomTabSelected,
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                },
                onNavigateToMap = {
                    navController.navigate(Route.ExploreMap)
                }
            )
        }

        // Layar 14: Jelajah (Peta) - Placeholder Tahap 8
        composable<Route.ExploreMap> {
            ExploreMapScreen(
                onSwitchToList = {
                    navController.popBackStack()
                },
                onNavigateToNotifications = {
                    navController.navigate(Route.Notifications)
                },
                onNavigateToTab = ::onBottomTabSelected
            )
        }

        // Layar 15 & 16: Hasil Pencarian / Kategori & Layar 18: Kosong
        composable<Route.SearchResult> {
            SearchResultScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToItemDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId = reportId))
                },
                onNavigateToReport = {
                    navController.navigate(Route.ReportType)
                },
                onNavigateToComingSoon = { title ->
                    navController.navigate(Route.ComingSoon(title))
                },
                onNavigateToTab = ::onBottomTabSelected,
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                }
            )
        }

        // Layar 19: Detail Barang
        composable<Route.ItemDetail> {
            ItemDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onClaimClick = { reportId ->
                    navController.navigate(Route.SubmitClaim(reportId))
                },
                onManageClick = { reportId ->
                    navController.navigate(Route.ManageReport(reportId))
                },
                onChatClick = { title ->
                    navController.navigate(Route.ComingSoon(title))
                },
                onNavigateToChatRoom = { conversationId ->
                    navController.navigate(Route.ChatRoom(conversationId))
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                }
            )
        }

        // Tahap 4: Buat Laporan - Langkah 1 (Jenis & Foto)
        composable<Route.ReportType> {
            ReportTypePhotoScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(Route.ReportDetail)
                }
            )
        }

        // Tahap 4: Buat Laporan - Langkah 2 (Detail)
        composable<Route.ReportDetail> {
            ReportDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateNext = {
                    navController.navigate(Route.ReportValidation)
                }
            )
        }

        // Tahap 4: Buat Laporan - Langkah 3 (Validasi)
        composable<Route.ReportValidation> {
            ReportValidationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onPublishSuccess = { reportId ->
                    navController.navigate(Route.ReportSuccess(reportId = reportId)) {
                        popUpTo(Route.ReportType) { inclusive = true }
                    }
                }
            )
        }

        // Tahap 4: Pilih Lokasi
        composable<Route.PickLocation> {
            PickLocationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Tahap 4: Konfirmasi Laporan (Sukses)
        composable<Route.ReportSuccess> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ReportSuccess>()
            ReportSuccessScreen(
                onNavigateToDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId = reportId)) {
                        popUpTo(Route.ReportSuccess(reportId = route.reportId)) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                }
            )
        }

        // Tahap 5: Klaim, Kelola Laporan, QR
        composable<Route.SubmitClaim> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.SubmitClaim>()
            SubmitClaimScreen(
                onNavigateBack = { navController.popBackStack() },
                onClaimSubmitted = { claimId ->
                    navController.navigate(Route.ClaimStatus(claimId)) {
                        popUpTo(Route.SubmitClaim(route.reportId)) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(Route.Home) { inclusive = true }
                    }
                }
            )
        }

        composable<Route.ClaimStatus> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ClaimStatus>()
            ClaimStatusScreen(
                onNavigateBack = { navController.popBackStack() },
                onScanQr = { claimId ->
                    navController.navigate(Route.ScanQr(claimId))
                },
                onOpenChat = { _ ->
                    navController.navigate(Route.ConversationList)
                }
            )
        }

        composable<Route.ManageReport> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ManageReport>()
            ManageReportScreen(
                onNavigateBack = { navController.popBackStack() },
                onViewClaims = { reportId ->
                    navController.navigate(Route.IncomingClaims(reportId))
                },
                onOpenChat = { _ ->
                    navController.navigate(Route.ConversationList)
                }
            )
        }

        composable<Route.IncomingClaims> {
            IncomingClaimsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToChatRoom = { conversationId ->
                    navController.navigate(Route.ChatRoom(conversationId))
                }
            )
        }

        composable<Route.ScanQr> {
            ScanQrScreen(
                onNavigateBack = { navController.popBackStack() },
                onHandoverCompleted = {
                    navController.popBackStack()
                }
            )
        }

        // Tahap 6: Chat
        composable<Route.ConversationList> {
            ConversationListScreen(
                onNavigateToChatRoom = { conversationId ->
                    navController.navigate(Route.ChatRoom(conversationId))
                },
                onNavigateToTab = ::onBottomTabSelected
            )
        }

        composable<Route.ChatRoom> {
            ChatRoomScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToItemDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId))
                },
                onNavigateToUserProfile = { userId ->
                    navController.navigate(Route.UserProfile(userId))
                },
                onNavigateToReportUser = { userId, conversationId ->
                    navController.navigate(Route.ReportUser(userId = userId, conversationId = conversationId))
                }
            )
        }

        composable<Route.UserProfile> {
            UserProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<Route.ReportUser> {
            ReportUserScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Tahap 7: Layar 37 Profil Saya
        composable<Route.Profile> {
            ProfileScreen(
                onNavigateToLogin = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToHistory = {
                    navController.navigate(Route.ActivityHistory(initialTab = 0))
                },
                onNavigateToEditProfile = {
                    navController.navigate(Route.EditProfile)
                },
                onNavigateToIdentityVerification = {
                    navController.navigate(Route.IdentityVerification)
                },
                onNavigateToSecurity = {
                    navController.navigate(Route.SecurityPrivacy)
                },
                onNavigateToComingSoon = { title ->
                    navController.navigate(Route.ComingSoon(title))
                },
                onNavigateToNotifications = {
                    navController.navigate(Route.Notifications)
                },
                onNavigateToTab = ::onBottomTabSelected
            )
        }

        // Tahap 7: Layar 38 Ubah Data Pribadi
        composable<Route.EditProfile> {
            EditProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }

        // Tahap 7: Layar 39 Verifikasi Identitas
        composable<Route.IdentityVerification> {
            IdentityVerificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Tahap 7: Layar 42 Keamanan & Privasi
        composable<Route.SecurityPrivacy> {
            SecurityPrivacyScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToComingSoon = { title ->
                    navController.navigate(Route.ComingSoon(title))
                }
            )
        }

        // Tahap 7: Layar 40 & 41 Riwayat Aktivitas
        composable<Route.ActivityHistory> {
            ActivityHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToManageReport = { reportId ->
                    navController.navigate(Route.ManageReport(reportId))
                },
                onNavigateToClaimStatus = { claimId ->
                    navController.navigate(Route.ClaimStatus(claimId))
                },
                onNavigateToScanQr = { claimId ->
                    navController.navigate(Route.ScanQr(claimId))
                },
                onNavigateToChatRoom = { conversationId ->
                    navController.navigate(Route.ChatRoom(conversationId))
                }
            )
        }

        // Tahap 7: Layar 44 Notifikasi
        composable<Route.Notifications> {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToIncomingClaims = { reportId ->
                    navController.navigate(Route.IncomingClaims(reportId = reportId))
                },
                onNavigateToClaimStatus = { claimId ->
                    navController.navigate(Route.ClaimStatus(claimId = claimId))
                },
                onNavigateToManageReport = { reportId ->
                    navController.navigate(Route.ManageReport(reportId = reportId))
                },
                onNavigateToItemDetail = { reportId ->
                    navController.navigate(Route.ItemDetail(reportId = reportId))
                },
                onNavigateToChatRoom = { conversationId ->
                    navController.navigate(Route.ChatRoom(conversationId = conversationId))
                }
            )
        }

        // Layar Bersama: Segera Hadir (Placeholder Chat, Profil, Notifikasi, dsb)
        composable<Route.ComingSoon> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ComingSoon>()
            val selectedTab = when (route.title) {
                "Buat Laporan" -> TemuNavTab.LAPOR
                "Chat" -> TemuNavTab.CHAT
                "Profil" -> TemuNavTab.PROFIL
                else -> null
            }
            ComingSoonScreen(
                title = route.title,
                onNavigateBack = {
                    navController.popBackStack()
                },
                selectedTab = selectedTab,
                onTabSelected = ::onBottomTabSelected
            )
        }
    }
}
