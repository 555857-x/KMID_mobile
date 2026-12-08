package com.pad24.kmidmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pad24.kmidmobile.data.remote.ApiClient
import com.pad24.kmidmobile.ui.components.KmidTopBar
import com.pad24.kmidmobile.ui.navigation.KmidDrawer
import com.pad24.kmidmobile.ui.navigation.Routes
import com.pad24.kmidmobile.ui.navigation.Screen
import com.pad24.kmidmobile.ui.screens.AboutScreen
import com.pad24.kmidmobile.ui.screens.ActivitiesScreen
import com.pad24.kmidmobile.ui.screens.BerandaScreen
import com.pad24.kmidmobile.ui.screens.BeritaDetailScreen
import com.pad24.kmidmobile.ui.screens.BeritaScreen
import com.pad24.kmidmobile.ui.screens.ImpactScreen
import com.pad24.kmidmobile.ui.screens.InformationScreen
import com.pad24.kmidmobile.ui.screens.JoinScreen
import com.pad24.kmidmobile.ui.screens.PortalPendaftarScreen
import com.pad24.kmidmobile.ui.screens.auth.LoginScreen
import com.pad24.kmidmobile.ui.screens.auth.LupaSandiScreen
import com.pad24.kmidmobile.ui.screens.auth.OtpScreen
import com.pad24.kmidmobile.ui.screens.auth.RegisterScreen
import com.pad24.kmidmobile.ui.screens.auth.SandiBaruScreen
import com.pad24.kmidmobile.ui.theme.KmidTheme
import com.pad24.kmidmobile.ui.viewmodel.AuthEvent
import com.pad24.kmidmobile.ui.viewmodel.AuthViewModel
import com.pad24.kmidmobile.ui.viewmodel.AuthViewModel.Companion.PURPOSE_REGISTER
import com.pad24.kmidmobile.ui.viewmodel.AuthViewModel.Companion.PURPOSE_RESET
import kotlinx.coroutines.launch

/**
 * MainActivity: menu hamburger berisi Beranda, About, Activities, Impact, Information, Berita, Join KMID, Portal Pendaftar.
 * Tiap menu adalah layar Compose di dalam satu NavHost. Data diambil dari API Laravel lewat ApiClient.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(this)
        enableEdgeToEdge()
        setContent { KmidTheme { KmidApp() } }
    }
}

@androidx.compose.runtime.Composable
fun KmidApp() {
    val nav = rememberNavController()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val loggedIn by ApiClient.loggedIn.collectAsStateWithLifecycle()
    val authVm: AuthViewModel = viewModel() // dipakai untuk logout dari menu

    fun go(screen: Screen) {
        scope.launch { drawer.close() }
        if (current == screen.route) return
        nav.navigate(screen.route) {
            popUpTo(Screen.Beranda.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val onJoin: () -> Unit = {
        scope.launch { drawer.close() }
        go(Screen.PortalPendaftar)
    }

    /** Setelah login/daftar berhasil: buang layar auth dari back stack, buka Portal Pendaftar. */
    fun afterLogin() {
        nav.navigate(Screen.PortalPendaftar.route) {
            popUpTo(Screen.Beranda.route)
            launchSingleTop = true
        }
    }

    LaunchedEffect(Unit) {
        authVm.events.collect { if (it is AuthEvent.LoggedOut) go(Screen.Beranda) }
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            KmidDrawer(
                current = current,
                onNavigate = ::go,
                onClose = { scope.launch { drawer.close() } },
                onJoinClick = onJoin,
                loggedIn = loggedIn,
                userName = ApiClient.tokens.userName,
                onLoginClick = { go(Screen.Login) },
                onLogoutClick = { scope.launch { drawer.close() }; authVm.logout() },
            )
        },
    ) {
        Scaffold(
            containerColor = Color.White,
            topBar = { KmidTopBar(onMenuClick = { scope.launch { drawer.open() } }) },
        ) { padding ->
            NavHost(nav, startDestination = Screen.Beranda.route, modifier = Modifier.padding(padding)) {
                composable(Screen.Beranda.route) {
                    BerandaScreen(onJoinClick = onJoin, onNavigate = ::go)
                }
                composable(Screen.About.route) { AboutScreen(onNavigate = ::go) }
                composable(Screen.Activities.route) {
                    ActivitiesScreen(onNavigate = ::go, onOpenBerita = { nav.navigate(Routes.beritaDetail(it)) })
                }
                composable(Screen.Impact.route) {
                    ImpactScreen(onNavigate = ::go, onOpenBerita = { nav.navigate(Routes.beritaDetail(it)) })
                }
                composable(Screen.Information.route) {
                    InformationScreen(
                        onNavigate = ::go,
                        onJoinClick = onJoin,
                        onOpenBerita = { nav.navigate(Routes.beritaDetail(it)) },
                    )
                }
                composable(Screen.Join.route) { JoinScreen(onNavigate = ::go) }
                composable(Screen.PortalPendaftar.route) {
                    PortalPendaftarScreen(onNavigate = ::go, onLoginClick = { go(Screen.Login) })
                }

                // ---------- Berita ----------
                composable(Screen.Berita.route) {
                    BeritaScreen(onNavigate = ::go, onOpenBerita = { nav.navigate(Routes.beritaDetail(it)) })
                }
                composable(Routes.BERITA_DETAIL) { entry ->
                    BeritaDetailScreen(
                        slug = entry.arguments?.getString("slug").orEmpty(),
                        onNavigate = ::go,
                        onOpenBerita = { nav.navigate(Routes.beritaDetail(it)) },
                    )
                }

                // ---------- Auth ----------
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoggedIn = ::afterLogin,
                        onRegisterClick = { nav.navigate(Screen.Register.route) },
                        onForgotClick = { nav.navigate(Screen.LupaSandi.route) },
                    )
                }
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onOtpSent = { email -> nav.navigate(Routes.otp(PURPOSE_REGISTER, email)) },
                        onLoginClick = { nav.popBackStack() },
                    )
                }
                composable(Screen.LupaSandi.route) {
                    LupaSandiScreen(onOtpSent = { email -> nav.navigate(Routes.otp(PURPOSE_RESET, email)) })
                }
                composable(Routes.OTP) { entry ->
                    OtpScreen(
                        email = entry.arguments?.getString("email").orEmpty(),
                        purpose = entry.arguments?.getString("purpose") ?: PURPOSE_REGISTER,
                        onRegisterVerified = ::afterLogin,
                        onResetVerified = { token -> nav.navigate(Routes.sandiBaru(token)) },
                    )
                }
                composable(Routes.SANDI_BARU) { entry ->
                    SandiBaruScreen(
                        resetToken = entry.arguments?.getString("token").orEmpty(),
                        onDone = {
                            nav.navigate(Screen.Login.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                    )
                }
            }
        }
    }
}
