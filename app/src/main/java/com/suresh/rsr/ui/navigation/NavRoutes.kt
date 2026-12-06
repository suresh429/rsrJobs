package com.suresh.rsr.ui.navigation

sealed class NavRoutes(val route: String) {
    object Splash    : NavRoutes("splash")
    object UserMain  : NavRoutes("user_main")   // bottom-nav shell for user side
    object Home      : NavRoutes("home")        // kept for internal reference
    object Login     : NavRoutes("login")
    object AdminMain : NavRoutes("admin_main")
    object UserLeads : NavRoutes("user_leads")
    object Profile   : NavRoutes("profile")
}
