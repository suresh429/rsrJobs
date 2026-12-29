package com.suresh.rsr.ui.main

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.AppUpdateViewModel
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.Constants
import com.suresh.rsr.ui.about.AboutScreen
import com.suresh.rsr.ui.components.AppUpdateSheet
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.services.ServicesScreen

private data class UserNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val guestNavItems = listOf(
    UserNavItem("Jobs",     Icons.Filled.Work,          Icons.Outlined.Work),
    UserNavItem("Services", Icons.Filled.Shield,        Icons.Outlined.Shield),
    UserNavItem("About",    Icons.Filled.Info,          Icons.Outlined.Info),
    UserNavItem("Account",  Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
)

@Composable
fun UserMainScreen(navController: NavController) {
    val updateViewModel: AppUpdateViewModel = viewModel()
    val showUpdate        by updateViewModel.showUpdate.collectAsState()
    val forceUpdate       by updateViewModel.forceUpdate.collectAsState()
    val latestVersionCode by updateViewModel.latestVersionCode.collectAsState()

    val isDark  = isSystemInDarkTheme()
    val context = LocalContext.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var tab0Trigger by rememberSaveable { mutableIntStateOf(0) }
    var tab1Trigger by rememberSaveable { mutableIntStateOf(0) }
    var tab2Trigger by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val selectedColor   = if (isDark) Color(0xFF64B5F6) else Color(0xFF1056C0)
    val unselectedColor = if (isDark) Color(0xFF8A9BB5) else Color(0xFF6B7280)
    val navBarBg        = if (isDark) Color(0xFF0D1B35) else Color(0xFFFFFFFF)
    val indicatorColor  = if (isDark) Color(0xFF1E3060) else Color(0xFFD0E4FF)

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBar(
                containerColor = navBarBg,
                tonalElevation = androidx.compose.ui.unit.Dp.Unspecified
            ) {
                guestNavItems.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            when (index) {
                                3 -> {
                                    // If already signed in, go to CandidateMain instead of login
                                    if (FirebaseAuth.getInstance().currentUser != null) {
                                        navController.navigate(NavRoutes.CandidateMain.route()) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(NavRoutes.UnifiedAuth.route())
                                    }
                                }
                                0 -> if (selectedTab == 0) tab0Trigger++ else selectedTab = 0
                                1 -> if (selectedTab == 1) tab1Trigger++ else selectedTab = 1
                                2 -> if (selectedTab == 2) tab2Trigger++ else selectedTab = 2
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = selectedColor,
                            selectedTextColor   = selectedColor,
                            unselectedIconColor = unselectedColor,
                            unselectedTextColor = unselectedColor,
                            indicatorColor      = indicatorColor
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Constants.COMPANY_PHONE}"))
                        context.startActivity(intent)
                    },
                    containerColor = Color(0xFF1769D2)
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = "Call Us", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (selectedTab) {
                0 -> HomeScreen(navController = navController, scrollToTopTrigger = tab0Trigger, isShellTab = true)
                1 -> ServicesScreen(navController = navController, scrollToTopTrigger = tab1Trigger)
                2 -> AboutScreen(navController = navController, scrollToTopTrigger = tab2Trigger)
            }
        }
    }

    if (showUpdate) {
        AppUpdateSheet(
            onDismiss         = { updateViewModel.dismiss() },
            isMandatory       = forceUpdate,
            latestVersionCode = latestVersionCode
        )
    }
}
