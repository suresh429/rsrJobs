package com.suresh.rsr.ui.candidate

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.services.ServicesScreen

private data class CandidateNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val candidateNavItems = listOf(
    CandidateNavItem("Jobs",            Icons.Filled.Work,          Icons.Outlined.Work),
    CandidateNavItem("Services",        Icons.Filled.Shield,        Icons.Outlined.Shield),
    CandidateNavItem("My Applications", Icons.Filled.Assignment,    Icons.Outlined.Assignment),
    CandidateNavItem("Profile",         Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
)

@Composable
fun CandidateMainScreen(navController: NavController, startTab: Int = 0) {
    val isDark = isSystemInDarkTheme()
    var selectedTab  by rememberSaveable { mutableIntStateOf(startTab) }
    var tab0Trigger  by rememberSaveable { mutableIntStateOf(0) }
    var tab1Trigger  by rememberSaveable { mutableIntStateOf(0) }
    var tab2Trigger  by rememberSaveable { mutableIntStateOf(0) }

    // Increment the scroll-to-top/reload trigger every time a tab becomes active.
    // This lets each tab screen reload fresh data on re-entry (same pattern as EmployerShellScreen).
    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            0 -> tab0Trigger++
            1 -> tab1Trigger++
            2 -> tab2Trigger++
        }
    }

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
                candidateNavItems.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            when (index) {
                                0 -> if (selectedTab == 0) tab0Trigger++ else selectedTab = 0
                                1 -> if (selectedTab == 1) tab1Trigger++ else selectedTab = 1
                                2 -> if (selectedTab == 2) tab2Trigger++ else selectedTab = 2
                                3 -> selectedTab = 3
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
                2 -> MyApplicationsScreen(navController = navController, isShellTab = true, scrollToTopTrigger = tab2Trigger)
                3 -> CandidateProfileScreen(navController = navController, isShellTab = true)
            }
        }
    }
}
