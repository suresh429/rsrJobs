package com.suresh.rsr.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.suresh.rsr.ui.about.AboutScreen
import com.suresh.rsr.ui.home.HomeScreen
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub

private data class BottomNavItem(val label: String, val icon: ImageVector)

private val navItems = listOf(
    BottomNavItem("Jobs",  Icons.Default.Work),
    BottomNavItem("About", Icons.Default.Info)
)

@Composable
fun UserMainScreen(navController: NavController) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    // Nav bar colors — matches the reference image: white bg, grey pill, dark icons
    val barBg      = if (isDark) Color(0xFF0F1E3D) else Color(0xFFFFFFFF)
    val pillBg     = if (isDark) Color(0xFF1A2A4A) else Color(0xFFEEEEEE)
    val iconActive  = if (isDark) Color(0xFFE8EDF5) else Color(0xFF111111)
    val iconInactive = if (isDark) Color(0xFF4A6080) else Color(0xFF9E9E9E)
    val labelActive  = if (isDark) Color(0xFFE8EDF5) else Color(0xFF111111)
    val labelInactive = if (isDark) Color(0xFF4A6080) else Color(0xFF9E9E9E)

    Column(modifier = Modifier.fillMaxSize()) {
        // ── Content ───────────────────────────────────────────────────
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> HomeScreen(navController = navController)
                1 -> AboutScreen()
            }
        }

        // ── Bottom nav bar ────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 12.dp, spotColor = Color.Black.copy(alpha = 0.12f))
                .background(barBg)
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                navItems.forEachIndexed { index, item ->
                    val selected = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            ) { selectedTab = index },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Pill highlight wrapping icon
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (selected) pillBg else Color.Transparent,
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) iconActive else iconInactive,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) labelActive else labelInactive
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun remember(block: () -> androidx.compose.foundation.interaction.MutableInteractionSource) =
    androidx.compose.runtime.remember { block() }
