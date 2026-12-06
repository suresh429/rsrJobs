package com.suresh.rsr.ui.navigation

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.suresh.rsr.ui.admin.AdminShellScreen
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.leads.UserLeadsScreen
import com.suresh.rsr.ui.admin.login.LoginScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.components.InternetBanner
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.main.UserMainScreen
import com.suresh.rsr.ui.splash.SplashScreen

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current

    // Real-time connectivity using NetworkCallback (API 24+, non-deprecated).
    // Starts with the actual current state so the banner never flashes at launch when online.
    val isOnline by produceState(initialValue = true) {
        val cm = context.getSystemService(ConnectivityManager::class.java)

        // Resolve the real initial state before registering the callback.
        value = cm.activeNetwork?.let { net ->
            cm.getNetworkCapabilities(net)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } ?: false

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { value = true  }
            override fun onLost(network: Network)      { value = false }
        }

        cm.registerNetworkCallback(request, callback)
        awaitDispose { cm.unregisterNetworkCallback(callback) }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ── All screens ──────────────────────────────────────────────
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Splash.route
        ) {
            composable(NavRoutes.Splash.route) {
                SplashScreen(navController = navController)
            }
            composable(NavRoutes.UserMain.route) {
                UserMainScreen(navController = navController)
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
            composable(NavRoutes.AdminShell.route) {
                AdminShellScreen(navController = navController)
            }
            composable(NavRoutes.UserLeads.route) {
                UserLeadsScreen(navController = navController)
            }
            composable(NavRoutes.Profile.route) {
                ProfileScreen(navController = navController)
            }
            composable(NavRoutes.ServiceEnquiries.route) {
                ServiceEnquiriesScreen(navController = navController)
            }
        }

        // ── Connectivity banner — overlays every screen from the top ─
        InternetBanner(
            isOnline = isOnline,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
