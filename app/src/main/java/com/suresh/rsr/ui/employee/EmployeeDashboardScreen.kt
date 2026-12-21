package com.suresh.rsr.ui.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
fun EmployerDashboardScreen(
    navController: NavController,
    viewModel: EmployerDashboardViewModel = viewModel(),
    isShellTab: Boolean = false
) {
    val isDark      = isSystemInDarkTheme()
    val stats       by viewModel.stats.collectAsState()
    val isLoading   by viewModel.isLoading.collectAsState()
    val textPrimary = if (isDark) TextOnDark else TextOnLight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = if (stats.employerName.isNotBlank()) "Hi, ${stats.employerName.substringBefore(" ")}" else "Dashboard",
                isDark = isDark,
                showLogo = false
            )

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = if (isDark) BrightBlue else RichNavy)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Your Recruitment Summary", fontSize = 13.sp, color = TextSub, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Total Jobs",
                                value = stats.totalJobs.toString(),
                                icon = Icons.Default.Work,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFF1A73E8), Color(0xFF0D47A1))),
                                isDark = isDark
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Active Jobs",
                                value = stats.activeJobs.toString(),
                                icon = Icons.Default.CheckCircle,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A))),
                                isDark = isDark
                            )
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Total Views",
                                value = stats.totalViews.toString(),
                                icon = Icons.Default.RemoveRedEye,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFF9C27B0), Color(0xFF6A1B9A))),
                                isDark = isDark
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Applications",
                                value = stats.totalApplications.toString(),
                                icon = Icons.Default.People,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFFFF6B2B), Color(0xFFE65100))),
                                isDark = isDark
                            )
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Pending",
                                value = stats.pendingApplications.toString(),
                                icon = Icons.Default.Assignment,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFFFF9800), Color(0xFFE65100))),
                                isDark = isDark
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                label = "Interviews",
                                value = stats.interviewScheduled.toString(),
                                icon = Icons.Default.Schedule,
                                gradient = Brush.horizontalGradient(listOf(Color(0xFF00ACC1), Color(0xFF006064))),
                                isDark = isDark
                            )
                        }
                    }

                    item {
                        StatCard(
                            modifier = Modifier.fillMaxWidth(),
                            label = "Completed Interviews",
                            value = stats.interviewCompleted.toString(),
                            icon = Icons.Default.CheckCircle,
                            gradient = Brush.horizontalGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A))),
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    gradient: Brush,
    isDark: Boolean
) {
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, fontSize = 11.sp, color = White.copy(alpha = 0.85f))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = White)
        }
    }
}
