package com.suresh.rsr.ui.candidate

import android.view.WindowManager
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.data.model.Application
import com.suresh.rsr.data.model.toStatusLabel
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyApplicationsScreen(
    navController: NavController,
    viewModel: MyApplicationsViewModel = viewModel(),
    isShellTab: Boolean = false,
    scrollToTopTrigger: Int = 0
) {
    val isDark       = isSystemInDarkTheme()
    val applications by viewModel.applications.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()
    val error        by viewModel.error.collectAsState()
    val context      = LocalContext.current

    // Reload every time the tab is re-entered (scrollToTopTrigger increments on each tab switch).
    // The ViewModel's init already does the first load; skip trigger == 0 to avoid a double fetch.
    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) viewModel.load()
    }

    // FLAG_SECURE
    DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "My Applications",
                isDark = isDark,
                onBackClick = if (isShellTab) null else ({ navController.popBackStack() })
            )

            when {
                isLoading -> ShimmerApplicationList(isDark)
                error != null -> {
                    EmptyStateBox(
                        icon = Icons.Default.Assignment,
                        title = "Couldn't Load Applications",
                        subtitle = "Check your internet connection and try again."
                    )
                }
                applications.isEmpty() -> {
                    EmptyStateBox(
                        icon = Icons.Default.Assignment,
                        title = "No Applications Yet",
                        subtitle = "Browse jobs and apply to see your\napplications here."
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(applications, key = { it.id ?: it.jobId }) { app ->
                            ApplicationCard(app, isDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(app: Application, isDark: Boolean) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val cardBg      = if (isDark) CardDark1 else White
    val divider     = if (isDark) DividerDark else DividerLight
    val metaColor   = if (isDark) TextSub else Color(0xFF78909C)
    val sdf         = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    val (statusColor, statusBg) = statusColors(app.status)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.jobTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    if (app.companyName.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Work, null, tint = metaColor, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(app.companyName, fontSize = 12.sp, color = metaColor)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(app.status.toStatusLabel(), fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider))
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, null, tint = metaColor, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("Applied: ${sdf.format(Date(app.appliedAt))}", fontSize = 11.sp, color = metaColor)
            }

            // Interview info
            if (app.status == "interview_scheduled" && app.interviewDate != null) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A73E8).copy(alpha = 0.08f))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Interview Scheduled", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A73E8))
                        Spacer(Modifier.height(4.dp))
                        app.interviewDate?.let { ts ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarToday, null, tint = metaColor, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(sdf.format(Date(ts)), fontSize = 12.sp, color = textPrimary)
                                app.interviewTime?.let { time ->
                                    Spacer(Modifier.width(10.dp))
                                    Icon(Icons.Default.Schedule, null, tint = metaColor, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(time, fontSize = 12.sp, color = textPrimary)
                                }
                            }
                        }
                        app.interviewAddress?.let { addr ->
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.LocationOn, null, tint = metaColor, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(addr, fontSize = 12.sp, color = textPrimary)
                            }
                        }
                    }
                }
            } else if (app.status == "interview_scheduled") {
                Spacer(Modifier.height(6.dp))
                Text("Interview schedule will be shared soon.", fontSize = 11.sp, color = metaColor)
            }
        }
    }
}

@Composable
private fun shimmerBrush(isDark: Boolean): Brush {
    val base    = if (isDark) Color(0xFF1A2A4A) else Color(0xFFE8ECF4)
    val shimmer = if (isDark) Color(0xFF2A3F6A) else Color(0xFFF5F7FC)
    val t by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -600f, targetValue = 600f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "x"
    )
    return Brush.linearGradient(listOf(base, shimmer, base), Offset(t, 0f), Offset(t + 600f, 0f))
}

@Composable
private fun ShimmerApplicationCard(isDark: Boolean) {
    val brush  = shimmerBrush(isDark)
    val cardBg = if (isDark) CardDark1 else White
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(Modifier.fillMaxWidth(0.65f).height(14.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth(0.42f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                }
                Box(Modifier.width(72.dp).height(22.dp).clip(RoundedCornerShape(50.dp)).background(brush))
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(0.8.dp).background(if (isDark) DividerDark else DividerLight))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth(0.5f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
        }
    }
}

@Composable
private fun ShimmerApplicationList(isDark: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(5) { ShimmerApplicationCard(isDark) }
    }
}

private fun statusColors(status: String): Pair<Color, Color> = when (status) {
    "applied"             -> Pair(Color(0xFF1A73E8), Color(0xFF1A73E8).copy(alpha = 0.1f))
    "under_review"        -> Pair(Color(0xFFFF9800), Color(0xFFFF9800).copy(alpha = 0.1f))
    "interview_scheduled" -> Pair(Color(0xFF9C27B0), Color(0xFF9C27B0).copy(alpha = 0.1f))
    "interview_completed" -> Pair(Color(0xFF00ACC1), Color(0xFF00ACC1).copy(alpha = 0.1f))
    "selected"            -> Pair(Color(0xFF2E7D32), Color(0xFF2E7D32).copy(alpha = 0.12f))
    "rejected"            -> Pair(Color(0xFFE53935), Color(0xFFE53935).copy(alpha = 0.1f))
    else                  -> Pair(Color(0xFF78909C), Color(0xFF78909C).copy(alpha = 0.1f))
}
