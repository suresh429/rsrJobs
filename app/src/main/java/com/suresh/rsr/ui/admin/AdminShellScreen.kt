package com.suresh.rsr.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import com.suresh.rsr.ui.theme.RsrJobsTheme
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.White
import androidx.compose.foundation.clickable

private data class AdminNavItem(val label: String, val icon: ImageVector)

private val adminNavItems = listOf(
    AdminNavItem("Jobs",      Icons.Default.Home),
    AdminNavItem("Enquiries", Icons.Default.Shield),
    AdminNavItem("Settings",  Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShellScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Upload sheet state — owned at shell level
    var showUploadSheet by remember { mutableStateOf(false) }
    var uploadWasOpen   by remember { mutableStateOf(false) }
    var refreshTrigger  by remember { mutableIntStateOf(0) }
    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // When sheet closes after being open → trigger refresh in AdminMainScreen
    LaunchedEffect(showUploadSheet) {
        if (showUploadSheet) {
            uploadWasOpen = true
        } else if (uploadWasOpen) {
            uploadWasOpen = false
            refreshTrigger++
        }
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val barBg           = if (isDark) Color(0xFF0A1628) else Color(0xFFFFFFFF)
    val indicatorColor  = if (isDark) Color(0xFF1E3060) else Color(0xFFE8EDFF)
    val selectedColor   = if (isDark) Color(0xFF90CAFF) else Color(0xFF1A3A8F)
    val unselectedColor = if (isDark) Color(0xFF4A6080) else Color(0xFF9E9E9E)

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AdminMainScreen(
                    navController    = navController,
                    isShellTab       = true,
                    refreshTrigger   = refreshTrigger
                )
                1 -> ServiceEnquiriesScreen(navController = navController, isShellTab = true)
                2 -> ProfileScreen(navController = navController, isShellTab = true)
            }
        }

        // ── Bottom nav + center FAB ───────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth()) {

            NavigationBar(
                containerColor = barBg,
                tonalElevation = 0.dp,
                windowInsets   = WindowInsets.navigationBars
            ) {
                // Jobs
                val jobSelected = selectedTab == 0
                NavigationBarItem(
                    selected = jobSelected,
                    onClick  = { selectedTab = 0 },
                    icon     = { Icon(Icons.Default.Home, contentDescription = "Jobs") },
                    label    = {
                        Text("Jobs", fontSize = 11.sp,
                            fontWeight = if (jobSelected) FontWeight.SemiBold else FontWeight.Normal)
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = selectedColor,
                        selectedTextColor   = selectedColor,
                        indicatorColor      = indicatorColor,
                        unselectedIconColor = unselectedColor,
                        unselectedTextColor = unselectedColor
                    )
                )

                // Centre spacer — same weight as a nav item, reserved for FAB
                Spacer(modifier = Modifier.weight(1f))

                // Enquiries
                val enqSelected = selectedTab == 1
                NavigationBarItem(
                    selected = enqSelected,
                    onClick  = { selectedTab = 1 },
                    icon     = { Icon(Icons.Default.Shield, contentDescription = "Enquiries") },
                    label    = {
                        Text("Enquiries", fontSize = 11.sp,
                            fontWeight = if (enqSelected) FontWeight.SemiBold else FontWeight.Normal)
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = selectedColor,
                        selectedTextColor   = selectedColor,
                        indicatorColor      = indicatorColor,
                        unselectedIconColor = unselectedColor,
                        unselectedTextColor = unselectedColor
                    )
                )

                // Settings
                val setSelected = selectedTab == 2
                NavigationBarItem(
                    selected = setSelected,
                    onClick  = { selectedTab = 2 },
                    icon     = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label    = {
                        Text("Settings", fontSize = 11.sp,
                            fontWeight = if (setSelected) FontWeight.SemiBold else FontWeight.Normal)
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = selectedColor,
                        selectedTextColor   = selectedColor,
                        indicatorColor      = indicatorColor,
                        unselectedIconColor = unselectedColor,
                        unselectedTextColor = unselectedColor
                    )
                )
            }

            // Centre FAB — raised above the nav bar
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-22).dp)
                    .size(56.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(AppGradients.fabBrush(isDark))
                    .clickable { showUploadSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Job",
                    tint = White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    // ── Add Job BottomSheet ───────────────────────────────────────────────
    if (showUploadSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUploadSheet = false },
            sheetState       = uploadSheetState,
            containerColor   = if (isDark) CardDark1 else White
        ) {
            UploadSheetContent(
                onDismiss  = { showUploadSheet = false },
                editUpload = null
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminShellScreenPreview() {
    RsrJobsTheme {
        AdminShellScreen(navController = rememberNavController())
    }
}
