package com.example.komtrackmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.komtrackmobile.ui.*
import com.example.komtrackmobile.ui.theme.AnimatedElegantBackground // Import komponen baru
import com.example.komtrackmobile.ui.theme.KomtrackMobileTheme
import com.example.komtrackmobile.utils.ThemeManager
import com.example.komtrackmobile.utils.TokenManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val themeManager = ThemeManager(applicationContext)

        setContent {
            // State Tema (Default False = Mode Terang/Ungu)
            var isDarkTheme by remember { mutableStateOf(themeManager.isDarkMode()) }

            KomtrackMobileTheme(darkTheme = isDarkTheme) {
                // --- KITA BUNGKUS DENGAN ANIMASI BACKGROUND DI SINI ---
                AnimatedElegantBackground(isDarkTheme = isDarkTheme) {

                    val navController = rememberNavController()
                    val tokenManager = TokenManager(applicationContext)
                    val startDestination = if (tokenManager.getToken() != null) "home" else "login"

                    NavHost(navController = navController, startDestination = startDestination) {

                        // --- AUTHENTICATION ---
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { navController.navigate("home") { popUpTo("login") { inclusive = true } } },
                                onRegisterClick = { navController.navigate("register") },
                                onForgotClick = { navController.navigate("forgot_password") }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = { navController.navigate("login") { popUpTo("register") { inclusive = true } } },
                                onBackToLogin = { navController.popBackStack() }
                            )
                        }
                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToConfirm = { email -> navController.navigate("reset_confirm/$email") }
                            )
                        }
                        composable(
                            "reset_confirm/{email}",
                            arguments = listOf(navArgument("email") { type = NavType.StringType })
                        ) { entry ->
                            val email = entry.arguments?.getString("email") ?: ""
                            ResetPasswordConfirmScreen(
                                email = email,
                                onBackToLogin = { navController.navigate("login") { popUpTo("login") { inclusive = true } } }
                            )
                        }

                        // --- HOME ---
                        composable("home") {
                            val homeViewModel: HomeViewModel = viewModel()
                            HomeScreen(
                                viewModel = homeViewModel,
                                onLogout = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                                onItemClick = { kegiatan -> navController.navigate("detail/${kegiatan.id}/${kegiatan.namaKegiatan}") },
                                onProfileClick = { navController.navigate("profile") },
                                onAboutClick = { navController.navigate("about") },
                                onAdminMonitorClick = { navController.navigate("admin_monitor") },
                                onAdminAnnounceClick = { navController.navigate("admin_announce") },
                                onAdminAddActivityClick = { navController.navigate("add_activity") },
                                onHistoryClick = { navController.navigate("history") },
                                onAnnouncementClick = { id -> navController.navigate("detail_announcement/$id") }
                            )
                        }

                        // --- PROFIL & EDIT ---
                        composable("profile") {
                            ProfileScreen(
                                onBack = { navController.popBackStack() },
                                onLogout = { navController.navigate("login") { popUpTo("home") { inclusive = true } } },
                                isDarkTheme = isDarkTheme,
                                onThemeChanged = { newStatus ->
                                    isDarkTheme = newStatus
                                    themeManager.setDarkMode(newStatus)
                                },
                                onEditProfileClick = { navController.navigate("edit_profile") },
                                onChangePasswordClick = { navController.navigate("change_password") }
                            )
                        }
                        composable("edit_profile") {
                            EditProfileScreen(onBack = { navController.popBackStack() })
                        }
                        composable("change_password") {
                            ChangePasswordScreen(onBack = { navController.popBackStack() })
                        }

                        // --- MONITORING USER ---
                        composable("admin_monitor") {
                            AdminDashboardScreen(
                                onBack = { navController.popBackStack() },
                                onUserClick = { id -> navController.navigate("user_detail/$id") }
                            )
                        }
                        composable(
                            "user_detail/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            val id = entry.arguments?.getLong("id") ?: 0L
                            UserDetailScreen(userId = id, onBack = { navController.popBackStack() })
                        }

                        // --- PENGUMUMAN ---
                        composable(
                            "detail_announcement/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { entry ->
                            val id = entry.arguments?.getInt("id") ?: 0
                            DetailAnnouncementScreen(
                                id = id,
                                onBack = { navController.popBackStack() },
                                onEditClick = { navController.navigate("edit_announcement/$id") }
                            )
                        }
                        composable(
                            "edit_announcement/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { entry ->
                            val id = entry.arguments?.getInt("id") ?: 0
                            EditAnnouncementScreen(id = id, onBack = { navController.popBackStack() })
                        }
                        composable("admin_announce") { CreateAnnouncementScreen(onBack = { navController.popBackStack() }) }

                        // --- KEGIATAN ---
                        composable(
                            "detail/{id}/{nama}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.IntType },
                                navArgument("nama") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            val nama = backStackEntry.arguments?.getString("nama") ?: ""
                            DetailScreen(
                                kegiatanId = id,
                                namaPlaceholder = nama,
                                onBack = { navController.popBackStack() },
                                onEditClick = { navController.navigate("edit_kegiatan/$id") }
                            )
                        }
                        composable(
                            "edit_kegiatan/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { entry ->
                            val id = entry.arguments?.getInt("id") ?: 0
                            EditActivityScreen(kegiatanId = id, onBack = { navController.popBackStack() })
                        }
                        composable("add_activity") { AddActivityScreen(onBack = { navController.popBackStack() }) }

                        // --- LAINNYA ---
                        composable("history") { HistoryScreen(onBack = { navController.popBackStack() }) }
                        composable("about") { AboutScreen(onBack = { navController.popBackStack() }) }
                    }
                }
            }
        }
    }
}