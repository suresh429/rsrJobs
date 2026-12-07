package com.suresh.rsr.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.RsrJobsTheme
import com.suresh.rsr.ui.theme.White

// Pill height + top/bottom margin inside the nav container
private val NAV_CONTAINER_HEIGHT = 80.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShellScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    var showUploadSheet by remember { mutableStateOf(false) }
    var uploadWasOpen   by remember { mutableStateOf(false) }
    var refreshTrigger  by remember { mutableIntStateOf(0) }
    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(showUploadSheet) {
        if (showUploadSheet) {
            uploadWasOpen = true
        } else if (uploadWasOpen) {
            uploadWasOpen = false
            refreshTrigger++
        }
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    // Theme-aware nav colours (spec: #1769D2 primary, #E8F0FE selected bg)
    val pillBg          = if (isDark) Color(0xFF0D1B35)  else Color(0xFFFFFFFF)
    val pillBorder      = if (isDark) Color(0x18FFFFFF)  else Color(0x14000000)
    val indicatorColor  = if (isDark) Color(0xFF1E3060)  else Color(0xFFE8F0FE)
    val selectedColor   = if (isDark) Color(0xFF90CAFF)  else Color(0xFF1769D2)
    val unselectedIcon  = if (isDark) Color(0xFF8A9BB5)  else Color(0xFF252525)
    val unselectedLabel = if (isDark) Color(0xFF6A7B95)  else Color(0xFF555555)

    // Compute bottom padding for content so the pill never covers it
    val sysNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomPad = sysNavBottom + NAV_CONTAINER_HEIGHT

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Content — padded so last item is always above the pill ────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(WindowInsets.navigationBars)
                .padding(bottom = contentBottomPad)
        ) {
            when (selectedTab) {
                0 -> AdminMainScreen(
                    navController  = navController,
                    isShellTab     = true,
                    refreshTrigger = refreshTrigger
                )
                1 -> ServiceEnquiriesScreen(navController = navController, isShellTab = true)
                2 -> ProfileScreen(navController = navController, isShellTab = true)
            }
        }

        // ── Floating nav row ──────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Pill — left-aligned
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .shadow(elevation = 10.dp, shape = RoundedCornerShape(50.dp), clip = false)
                    .clip(RoundedCornerShape(50.dp))
                    .background(pillBg)
                    .border(0.5.dp, pillBorder, RoundedCornerShape(50.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavPillItem(
                    icon            = Icons.Default.Home,
                    label           = "Jobs",
                    selected        = selectedTab == 0,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 0 }
                )
                NavPillItem(
                    icon            = Icons.Default.Shield,
                    label           = "Enquiries",
                    selected        = selectedTab == 1,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 1 }
                )
                NavPillItem(
                    icon            = Icons.Default.Settings,
                    label           = "Settings",
                    selected        = selectedTab == 2,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 2 }
                )
            }

            // Add Job FAB — right-aligned, separate circle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(52.dp)
                    .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(AppGradients.fabBrush(isDark))
                    .clickable { showUploadSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.Add,
                    contentDescription = "Add Job",
                    tint               = White,
                    modifier           = Modifier.size(24.dp)
                )
            }
        }
    }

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

@Composable
private fun NavPillItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    selectedColor: Color,
    unselectedIcon: Color,
    unselectedLabel: Color,
    indicatorColor: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue    = if (selected) indicatorColor else Color.Transparent,
        animationSpec  = tween(durationMillis = 250),
        label          = "pillBg"
    )
    val iconColor by animateColorAsState(
        targetValue   = if (selected) selectedColor else unselectedIcon,
        animationSpec = tween(durationMillis = 250),
        label         = "pillIcon"
    )
    val labelColor by animateColorAsState(
        targetValue   = if (selected) selectedColor else unselectedLabel,
        animationSpec = tween(durationMillis = 250),
        label         = "pillLabel"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = iconColor,
                modifier           = Modifier.size(20.dp)
            )
            Text(
                text       = label,
                fontSize   = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color      = labelColor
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
