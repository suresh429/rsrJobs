package com.suresh.rsr.ui.navigation

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.suresh.rsr.AppLogger
import com.suresh.rsr.ui.admin.AdminShellScreen
import com.suresh.rsr.ui.admin.employees.AdminEmployersScreen
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.leads.UserLeadsScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.apply.ResumeFormScreen
import com.suresh.rsr.ui.auth.CandidateAuthScreen
import com.suresh.rsr.ui.auth.EmployerLoginScreen
import com.suresh.rsr.ui.auth.ForgotPasswordScreen
import com.suresh.rsr.ui.auth.UnifiedAuthScreen
import com.suresh.rsr.ui.candidate.CandidateMainScreen
import com.suresh.rsr.ui.candidate.MyApplicationsScreen
import com.suresh.rsr.ui.components.InternetBanner
import com.suresh.rsr.ui.employee.EmployerApplicantsScreen
import com.suresh.rsr.ui.employee.EmployerShellScreen
import com.suresh.rsr.ui.employee.ScheduleInterviewScreen
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.job.JobDetailScreen
import com.suresh.rsr.ui.main.UserMainScreen
import com.suresh.rsr.ui.splash.SplashScreen

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current

    val isOnline by produceState(initialValue = true) {
        val cm = context.getSystemService(ConnectivityManager::class.java)

        fun hasValidatedNetwork(): Boolean =
            cm.activeNetwork?.let { net ->
                cm.getNetworkCapabilities(net)?.let { caps ->
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                }
            } ?: false

        value = hasValidatedNetwork()

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { value = true }
            override fun onLost(network: Network) {
                // Only mark offline if no other validated network is still available.
                // onLost fires for one network even when another (e.g. mobile data) is active.
                if (!hasValidatedNetwork()) value = false
            }
        }

        cm.registerNetworkCallback(request, callback)
        awaitDispose { cm.unregisterNetworkCallback(callback) }
    }

    // Log every destination change for real-device tracing
    DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, dest, args ->
            AppLogger.nav("→ ${dest.route}  args=$args")
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        NavHost(
            navController = navController,
            startDestination = NavRoutes.Splash.route
        ) {

            // ── Splash ────────────────────────────────────────────────────────
            composable(NavRoutes.Splash.route) {
                SplashScreen(navController = navController)
            }

            // ── Guest / Public ────────────────────────────────────────────────
            composable(NavRoutes.UserMain.route) {
                UserMainScreen(navController = navController)
            }
            composable(NavRoutes.Home.route) {
                HomeScreen(navController = navController)
            }

            // ── Auth (Unified) ─────────────────────────────────────────────────
            composable(
                route = NavRoutes.UnifiedAuth.route,
                arguments = listOf(
                    androidx.navigation.navArgument("jobId") {
                        defaultValue = "none"
                        nullable = false
                    }
                )
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: "none"
                UnifiedAuthScreen(
                    navController = navController,
                    jobId = jobId
                )
            }
            composable(NavRoutes.ForgotPassword.route) {
                ForgotPasswordScreen(navController = navController)
            }

            // ── Candidate ─────────────────────────────────────────────────────
            composable(
                route = NavRoutes.CandidateMain.route,
                arguments = listOf(
                    androidx.navigation.navArgument("startTab") { defaultValue = 0 }
                )
            ) { backStackEntry ->
                val startTab = backStackEntry.arguments?.getInt("startTab") ?: 0
                CandidateMainScreen(navController = navController, startTab = startTab)
            }
            // Legacy route — forward to UnifiedAuth
            composable(NavRoutes.CandidateAuth.route) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: "none"
                UnifiedAuthScreen(
                    navController = navController,
                    jobId = jobId
                )
            }
            composable(NavRoutes.JobDetail.route) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                JobDetailScreen(navController = navController, jobId = jobId)
            }
            composable(NavRoutes.ResumeForm.route) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                ResumeFormScreen(navController = navController, jobId = jobId)
            }
            composable(NavRoutes.MyApplications.route) {
                MyApplicationsScreen(navController = navController)
            }

            // ── Admin ─────────────────────────────────────────────────────────
            // Legacy Login route — forward to UnifiedAuth
            composable(NavRoutes.Login.route) {
                UnifiedAuthScreen(navController = navController)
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
            composable(NavRoutes.AdminEmployers.route) {
                AdminEmployersScreen(navController = navController)
            }

            // ── Employee ──────────────────────────────────────────────────────
            composable(NavRoutes.EmployerLogin.route) {
                EmployerLoginScreen(navController = navController)
            }
            composable(NavRoutes.EmployerShell.route) {
                EmployerShellScreen(navController = navController)
            }
            composable(NavRoutes.EmployerApplicants.route) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: "all"
                EmployerApplicantsScreen(navController = navController, jobId = jobId)
            }
            composable(NavRoutes.ScheduleInterview.route) { backStackEntry ->
                val applicationId = backStackEntry.arguments?.getString("applicationId") ?: ""
                ScheduleInterviewScreen(navController = navController, applicationId = applicationId)
            }
        }

        InternetBanner(
            isOnline = isOnline,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
