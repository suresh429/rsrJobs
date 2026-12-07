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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.ui.admin.enquiries.ServiceEnquiriesScreen
import com.suresh.rsr.ui.admin.main.AdminMainScreen
import com.suresh.rsr.ui.admin.profile.ProfileScreen
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.RsrJobsTheme
import com.suresh.rsr.ui.theme.White


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShellScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    var showUploadSheet by remember { mutableStateOf(false) }
    var uploadWasOpen   by remember { mutableStateOf(false) }
    var refreshTrigger  by remember { mutableIntStateOf(0) }
    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var tab0Trigger by remember { mutableIntStateOf(0) }
    var tab1Trigger by remember { mutableIntStateOf(0) }
    var tab2Trigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(showUploadSheet) {
        if (showUploadSheet) uploadWasOpen = true
        else if (uploadWasOpen) { uploadWasOpen = false; refreshTrigger++ }
    }

    // After job create/edit succeeds → close sheet and go to Jobs tab
    LaunchedEffect(Unit) {
        JobsRefreshBus.events.collect {
            showUploadSheet = false
            selectedTab = 0
        }
    }

    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            0 -> tab0Trigger++
            1 -> tab1Trigger++
            2 -> tab2Trigger++
        }
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val pillBg         = if (isDark) Color(0xFF0D1B35) else Color(0xFFF0F2F5)
    val pillBorder     = if (isDark) Color(0x22FFFFFF) else Color(0x20000000)
    val indicatorColor = if (isDark) Color(0xFF1E3060) else Color(0xFFD0E4FF)
    val selectedColor  = if (isDark) Color(0xFF64B5F6) else Color(0xFF1056C0)
    val unselectedIcon = if (isDark) Color(0xFF8A9BB5) else Color(0xFF252525)
    val unselectedLbl  = if (isDark) Color(0xFF6A7B95) else Color(0xFF555555)
    val fabColor       = if (isDark) Color(0xFF1769D2) else Color(0xFF1769D2)

    Box(modifier = Modifier.fillMaxSize()) {

        // Content — full screen, nav floats on top
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> AdminMainScreen(navController = navController, isShellTab = true, refreshTrigger = refreshTrigger, scrollToTopTrigger = tab0Trigger)
                1 -> ServiceEnquiriesScreen(navController = navController, isShellTab = true, scrollToTopTrigger = tab1Trigger)
                2 -> ProfileScreen(navController = navController, isShellTab = true, scrollToTopTrigger = tab2Trigger)
            }
        }

        // ── Full-width nav: [pill expands] [FAB at right end] ─────────────
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pill stretches to fill remaining space
            Row(
                modifier = Modifier
                    .weight(1f)
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(50.dp), clip = false)
                    .clip(RoundedCornerShape(50.dp))
                    .background(pillBg)
                    .border(0.5.dp, pillBorder, RoundedCornerShape(50.dp))
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavPillItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Home, label = "Jobs",
                    selected = selectedTab == 0,
                    selectedColor = selectedColor, unselectedIcon = unselectedIcon,
                    unselectedLabel = unselectedLbl, indicatorColor = indicatorColor,
                    onClick = { selectedTab = 0 }
                )
                NavPillItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Shield, label = "Enquiries",
                    selected = selectedTab == 1,
                    selectedColor = selectedColor, unselectedIcon = unselectedIcon,
                    unselectedLabel = unselectedLbl, indicatorColor = indicatorColor,
                    onClick = { selectedTab = 1 }
                )
                NavPillItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Settings, label = "Settings",
                    selected = selectedTab == 2,
                    selectedColor = selectedColor, unselectedIcon = unselectedIcon,
                    unselectedLabel = unselectedLbl, indicatorColor = indicatorColor,
                    onClick = { selectedTab = 2 }
                )
            }

            // Add Job — solid blue circle
            Box(
                modifier = Modifier
                    .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(fabColor)
                    .clickable { showUploadSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Job",
                    tint = White,
                    modifier = Modifier.size(24.dp)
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
            UploadSheetContent(onDismiss = { showUploadSheet = false }, editUpload = null)
        }
    }
}

@Composable
private fun NavPillItem(
    modifier: Modifier = Modifier,
    icon: ImageVector, label: String, selected: Boolean,
    selectedColor: Color, unselectedIcon: Color,
    unselectedLabel: Color, indicatorColor: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) indicatorColor else Color.Transparent,
        animationSpec = tween(300), label = "bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) selectedColor else unselectedIcon,
        animationSpec = tween(300), label = "icon"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) selectedColor else unselectedLabel,
        animationSpec = tween(300), label = "label"
    )
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(bgColor)
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(16.dp))
            Text(label, fontSize = 10.sp, maxLines = 1, softWrap = false, fontWeight = FontWeight.Medium, color = labelColor)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminShellScreenPreview() {
    RsrJobsTheme { AdminShellScreen(navController = rememberNavController()) }
}
