package com.suresh.rsr.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.suresh.rsr.ui.admin.leads.UserLeadsScreen
import com.suresh.rsr.ui.admin.login.LoginScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.splash.SplashScreen

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route
    ) {
        composable(NavRoutes.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(NavRoutes.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(NavRoutes.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(NavRoutes.AdminMain.route) {
            AdminMainScreen(navController = navController)
        }
        composable(NavRoutes.UserLeads.route) {
            UserLeadsScreen(navController = navController)
        }
        composable(NavRoutes.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}
