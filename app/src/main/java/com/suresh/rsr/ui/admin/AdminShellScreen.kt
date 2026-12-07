package com.suresh.rsr.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen

private data class AdminNavItem(val label: String, val icon: ImageVector)

private val adminNavItems = listOf(
    AdminNavItem("Jobs",       Icons.Default.Home),
    AdminNavItem("Enquiries",  Icons.Default.Shield),
    AdminNavItem("Settings",   Icons.Default.Settings)
)

@Composable
fun AdminShellScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val barBg           = if (isDark) Color(0xFF0A1628) else Color(0xFFFFFFFF)
    val indicatorColor  = if (isDark) Color(0xFF1E3060) else Color(0xFFE8EDFF)
    val selectedColor   = if (isDark) Color(0xFF90CAFF) else Color(0xFF1A3A8F)
    val unselectedColor = if (isDark) Color(0xFF4A6080) else Color(0xFF9E9E9E)

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AdminMainScreen(navController = navController, isShellTab = true)
                1 -> ServiceEnquiriesScreen(navController = navController, isShellTab = true)
                2 -> ProfileScreen(navController = navController, isShellTab = true)
            }
        }

        NavigationBar(
            containerColor = barBg,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            adminNavItems.forEachIndexed { index, item ->
                val selected = selectedTab == index
                NavigationBarItem(
                    selected = selected,
                    onClick = { selectedTab = index },
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor    = selectedColor,
                        selectedTextColor    = selectedColor,
                        indicatorColor       = indicatorColor,
                        unselectedIconColor  = unselectedColor,
                        unselectedTextColor  = unselectedColor
                    )
                )
            }
        }
    }
}
