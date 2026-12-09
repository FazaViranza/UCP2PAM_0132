package com.example.ucp2pam_0132.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0132.data.local.TokenManager
import com.example.ucp2pam_0132.data.remote.RetrofitClient
import com.example.ucp2pam_0132.data.remote.dto.HewanRequest
import com.example.ucp2pam_0132.data.repository.AuthRepository
import com.example.ucp2pam_0132.data.repository.HewanRepository
import com.example.ucp2pam_0132.presentation.auth.LoginScreen
import com.example.ucp2pam_0132.presentation.auth.LoginViewModel
import com.example.ucp2pam_0132.presentation.auth.RegisterScreen
import com.example.ucp2pam_0132.presentation.auth.RegisterViewModel
import com.example.ucp2pam_0132.presentation.dashboard.DashboardScreen
import com.example.ucp2pam_0132.presentation.hewan.HewanDetailScreen
import com.example.ucp2pam_0132.presentation.hewan.HewanFormScreen
import com.example.ucp2pam_0132.presentation.hewan.HewanListScreen
import com.example.ucp2pam_0132.presentation.hewan.HewanViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val context = LocalContext.current.applicationContext
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    // API service
    val apiService = remember {
        RetrofitClient.getApiService(context)
    }

    // Token manager
    val tokenManager = remember {
        TokenManager(context)
    }

    // Repository
    val authRepository = remember {
        AuthRepository(apiService, tokenManager)
    }

    val hewanRepository = remember {
        HewanRepository(apiService, tokenManager)
    }

    // ViewModel
    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(authRepository)
    )

    val registerViewModel: RegisterViewModel = viewModel(
        factory = RegisterViewModelFactory(authRepository)
    )

    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModelFactory(hewanRepository)
    )

    val hewanUiState by hewanViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN
        composable("login") {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") {
                            inclusive = true
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // REGISTER
        composable("register") {
            RegisterScreen(
                viewModel = registerViewModel,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") {
                            inclusive = true
                        }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // DASHBOARD
        composable("dashboard") {
            LaunchedEffect(Unit) {
                hewanViewModel.loadHewan()
            }

            DashboardScreen(
                username = "Pengguna",
                totalHewan = hewanUiState.hewanList.size,
                onManageHewan = {
                    navController.navigate("hewan_list")
                },
                onLogout = {
                    scope.launch {
                        authRepository.logout()

                        navController.navigate("login") {
                            popUpTo("dashboard") {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        // DAFTAR HEWAN
        composable("hewan_list") {
            HewanListScreen(
                viewModel = hewanViewModel,
                onAddHewan = {
                    hewanViewModel.clearMessages()
                    navController.navigate("hewan_form")
                },
                onHewanClick = { id ->
                    navController.navigate("hewan_detail/$id")
                }
            )
        }

        // DETAIL HEWAN
        composable(
            route = "hewan_detail/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id")
                ?: return@composable

            HewanDetailScreen(
                id = id,
                viewModel = hewanViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onEdit = { hewanId ->
                    hewanViewModel.clearMessages()
                    navController.navigate("hewan_form/$hewanId")
                },
                onDeleteSuccess = {
                    navController.popBackStack()
                }
            )
        }

        // TAMBAH HEWAN
        composable("hewan_form") {

            LaunchedEffect(hewanUiState.successMessage) {
                if (hewanUiState.successMessage != null) {
                    hewanViewModel.clearMessages()
                    navController.popBackStack()
                }
            }

            HewanFormScreen(
                hewan = null,
                jenisOptions = hewanUiState.hewanList.map {
                    it.jenis
                },
                isSaving = hewanUiState.isSaving,
                onSave = { request: HewanRequest ->
                    hewanViewModel.createHewan(request)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // EDIT HEWAN
        composable(
            route = "hewan_form/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id")
                ?: return@composable

            LaunchedEffect(id) {
                hewanViewModel.loadHewanById(id)
            }

            LaunchedEffect(hewanUiState.successMessage) {
                if (hewanUiState.successMessage != null) {
                    hewanViewModel.clearMessages()
                    navController.popBackStack()
                }
            }

            val selectedHewan = hewanUiState.selectedHewan

            if (selectedHewan == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                HewanFormScreen(
                    hewan = selectedHewan,
                    jenisOptions = hewanUiState.hewanList.map {
                        it.jenis
                    },
                    isSaving = hewanUiState.isSaving,
                    onSave = { request ->
                        hewanViewModel.updateHewan(id, request)
                    },
                    onBack = {
                        hewanViewModel.clearSelectedHewan()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

// FACTORY LOGIN
private class LoginViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// FACTORY REGISTER
private class RegisterViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// FACTORY HEWAN
private class HewanViewModelFactory(
    private val repository: HewanRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HewanViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}