package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.auth.AuthViewModel
import com.example.myapplication.ui.auth.ForgotPasswordScreen
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.auth.RegisterScreen

object AuthRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
}

@Composable
fun AuthNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = AuthRoutes.LOGIN) {
        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onRegisterClick = { navController.navigate(AuthRoutes.REGISTER) },
                onForgotPasswordClick = { navController.navigate(AuthRoutes.FORGOT_PASSWORD) }
            )
        }
        composable(AuthRoutes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                onSendEmailClick = { email -> authViewModel.sendPasswordResetEmail(email) },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
