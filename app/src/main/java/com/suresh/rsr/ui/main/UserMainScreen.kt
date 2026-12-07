package com.suresh.rsr.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.suresh.rsr.AppUpdateViewModel
import com.suresh.rsr.ui.about.AboutScreen
import com.suresh.rsr.ui.components.AppUpdateSheet
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.services.ServicesScreen
import com.suresh.rsr.ui.theme.RsrJobsTheme

private val NAV_CONTAINER_HEIGHT = 80.dp

@Composable
fun UserMainScreen(navController: NavController) {
    val updateViewModel: AppUpdateViewModel = viewModel()
    val showUpdate        by updateViewModel.showUpdate.collectAsState()
    val forceUpdate       by updateViewModel.forceUpdate.collectAsState()
    val latestVersionCode by updateViewModel.latestVersionCode.collectAsState()

    UserMainScreenContent(
        navController = navController,
        showUpdate = showUpdate,
        forceUpdate = forceUpdate,
        latestVersionCode = latestVersionCode,
        onDismiss = { updateViewModel.dismiss() }
    )
}

@Composable
fun UserMainScreenContent(
    navController: NavController,
    showUpdate: Boolean,
    forceUpdate: Boolean,
    latestVersionCode: Int,
    onDismiss: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    // Theme-aware nav colours
    val pillBg         = if (isDark) Color(0xFF0D1B35) else Color(0xFFFFFFFF)
    val indicatorColor  = if (isDark) Color(0xFF1E3060)  else Color(0xFFE8F0FE)
    val selectedColor   = if (isDark) Color(0xFF90CAFF)  else Color(0xFF1769D2)
    val unselectedIcon  = if (isDark) Color(0xFF8A9BB5)  else Color(0xFF252525)
    val unselectedLabel = if (isDark) Color(0xFF6A7B95)  else Color(0xFF555555)

    val sysNavBottom     = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomPad = sysNavBottom + NAV_CONTAINER_HEIGHT

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Content — padded so the pill never covers it ──────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(WindowInsets.navigationBars)
                .padding(bottom = contentBottomPad)
        ) {
            when (selectedTab) {
                0 -> if (isPreview) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Jobs Screen", color = if (isDark) Color.White else Color.Black)
                    }
                } else {
                    HomeScreen(navController = navController)
                }
                1 -> if (isPreview) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Services Screen", color = if (isDark) Color.White else Color.Black)
                    }
                } else {
                    ServicesScreen()
                }
                2 -> AboutScreen()
            }
        }

        // ── Full-width nav: [pill expands] [Call FAB at right end] ──────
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
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(50.dp), clip = false)
                    .clip(RoundedCornerShape(50.dp))
                    .background(pillBg)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserNavPillItem(
                    icon            = Icons.Default.Work,
                    label           = "Jobs",
                    selected        = selectedTab == 0,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 0 }
                )
                UserNavPillItem(
                    icon            = Icons.Default.Shield,
                    label           = "Services",
                    selected        = selectedTab == 1,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 1 }
                )
                UserNavPillItem(
                    icon            = Icons.Default.Info,
                    label           = "About",
                    selected        = selectedTab == 2,
                    selectedColor   = selectedColor,
                    unselectedIcon  = unselectedIcon,
                    unselectedLabel = unselectedLabel,
                    indicatorColor  = indicatorColor,
                    onClick         = { selectedTab = 2 }
                )
            }

            // Call FAB — solid blue circle
            val context = androidx.compose.ui.platform.LocalContext.current
            Box(
                modifier = Modifier
                    .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1769D2))
                    .clickable {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_DIAL,
                            android.net.Uri.parse("tel:${com.suresh.rsr.Constants.COMPANY_PHONE}")
                        )
                        context.startActivity(intent)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Default.Phone,
                    contentDescription = "Call Us",
                    tint               = Color.White,
                    modifier           = Modifier.size(24.dp)
                )
            }
        }
    }

    if (showUpdate) {
        AppUpdateSheet(
            onDismiss         = onDismiss,
            isMandatory       = forceUpdate,
            latestVersionCode = latestVersionCode
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UserMainScreenPreview() {
    RsrJobsTheme {
        UserMainScreenContent(
            navController = rememberNavController(),
            showUpdate = false,
            forceUpdate = false,
            latestVersionCode = 1,
            onDismiss = {}
        )
    }
}

@Composable
private fun UserNavPillItem(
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
        targetValue   = if (selected) indicatorColor else Color.Transparent,
        animationSpec = tween(durationMillis = 250),
        label         = "userPillBg"
    )
    val iconColor by animateColorAsState(
        targetValue   = if (selected) selectedColor else unselectedIcon,
        animationSpec = tween(durationMillis = 250),
        label         = "userPillIcon"
    )
    val labelColor by animateColorAsState(
        targetValue   = if (selected) selectedColor else unselectedLabel,
        animationSpec = tween(durationMillis = 250),
        label         = "userPillLabel"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = label,
            tint               = iconColor,
            modifier           = Modifier.size(18.dp)
        )
        Text(
            text       = label,
            fontSize   = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color      = labelColor
        )
    }
}
