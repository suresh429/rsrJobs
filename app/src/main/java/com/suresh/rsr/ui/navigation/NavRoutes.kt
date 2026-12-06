package com.suresh.rsr.ui.navigation

sealed class NavRoutes(val route: String) {
    object Splash            : NavRoutes("splash")
    object UserMain          : NavRoutes("user_main")
    object Home              : NavRoutes("home")
    object Login             : NavRoutes("login")
    object AdminMain         : NavRoutes("admin_main")
    object AdminShell        : NavRoutes("admin_shell")
    object UserLeads         : NavRoutes("user_leads")
    object Profile           : NavRoutes("profile")
    object ServiceEnquiries  : NavRoutes("service_enquiries")
}
