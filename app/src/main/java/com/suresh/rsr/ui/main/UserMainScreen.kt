package com.suresh.rsr.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.AppUpdateViewModel
import com.suresh.rsr.ui.about.AboutScreen
import com.suresh.rsr.ui.components.AppUpdateSheet
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.services.ServicesScreen

private data class NavItem(val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem("Jobs",     Icons.Default.Work),
    NavItem("Services", Icons.Default.Shield),
    NavItem("About",    Icons.Default.Info)
)

@Composable
fun UserMainScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val updateViewModel: AppUpdateViewModel = viewModel()
    val showUpdate        by updateViewModel.showUpdate.collectAsState()
    val forceUpdate       by updateViewModel.forceUpdate.collectAsState()
    val latestVersionCode by updateViewModel.latestVersionCode.collectAsState()

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val barBg          = if (isDark) Color(0xFF0A1628) else Color(0xFFFFFFFF)
    val indicatorColor = if (isDark) Color(0xFF1E3060) else Color(0xFFE8EDFF)
    val selectedColor  = if (isDark) Color(0xFF90CAFF) else Color(0xFF1A3A8F)
    val unselectedColor = if (isDark) Color(0xFF4A6080) else Color(0xFF9E9E9E)

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> HomeScreen(navController = navController)
                1 -> ServicesScreen()
                2 -> AboutScreen()
            }
        }

        NavigationBar(
            containerColor = barBg,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            navItems.forEachIndexed { index, item ->
                val selected = selectedTab == index
                NavigationBarItem(
                    selected = selected,
                    onClick = { selectedTab = index },
                    icon = {
                        Icon(imageVector = item.icon, contentDescription = item.label)
                    },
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

    if (showUpdate) {
        AppUpdateSheet(
            onDismiss         = { updateViewModel.dismiss() },
            isMandatory       = forceUpdate,
            latestVersionCode = latestVersionCode
        )
    }
}
