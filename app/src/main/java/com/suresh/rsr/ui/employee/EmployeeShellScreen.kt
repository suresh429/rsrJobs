package com.suresh.rsr.ui.employee

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.ContactMail
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.White

private data class EmployerNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val employerNavItems = listOf(
    EmployerNavItem("Jobs",      Icons.Filled.Work,        Icons.Outlined.Work),
    EmployerNavItem("Enquiries", Icons.Filled.ContactMail, Icons.Outlined.ContactMail),
    EmployerNavItem("Settings",  Icons.Filled.Settings,    Icons.Outlined.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployerShellScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showUploadSheet by remember { mutableStateOf(false) }
    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var tab0Trigger by rememberSaveable { mutableIntStateOf(0) }
    var tab1Trigger by rememberSaveable { mutableIntStateOf(0) }
    var tab2Trigger by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            0 -> tab0Trigger++
            1 -> tab1Trigger++
            2 -> tab2Trigger++
        }
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    LaunchedEffect(Unit) {
        JobsRefreshBus.events.collect {
            showUploadSheet = false
            selectedTab = 0
        }
    }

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
                employerNavItems.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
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
                    onClick = { showUploadSheet = true },
                    containerColor = if (isDark) Color(0xFF1769D2) else Color(0xFF1769D2)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Post Job",
                        tint = White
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
                0 -> EmployerJobsScreen(
                    navController = navController,
                    isShellTab = true,
                    scrollToTopTrigger = tab0Trigger
                )
                1 -> EmployerApplicantsScreen(
                    navController = navController,
                    jobId = "all",
                    isShellTab = true
                )
                2 -> ProfileScreen(
                    navController = navController,
                    isShellTab = true,
                    scrollToTopTrigger = tab2Trigger
                )
            }
        }
    }

    if (showUploadSheet) {
        val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
        val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
        val density = androidx.compose.ui.platform.LocalDensity.current
        val imeBottom = WindowInsets.ime.getBottom(density)
        ModalBottomSheet(
            onDismissRequest = { showUploadSheet = false },
            sheetState = uploadSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler {
                if (imeBottom > 0) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    showUploadSheet = false
                }
            }
            UploadSheetContent(onDismiss = { showUploadSheet = false }, editUpload = null)
        }
    }
}
