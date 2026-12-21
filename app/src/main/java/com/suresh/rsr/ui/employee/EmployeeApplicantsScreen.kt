package com.suresh.rsr.ui.employee

import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.suresh.rsr.data.model.APPLICATION_STATUSES
import com.suresh.rsr.data.model.toStatusLabel
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.navigation.NavRoutes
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
fun EmployerApplicantsScreen(
    navController: NavController,
    jobId: String = "all",
    viewModel: EmployerApplicantsViewModel = viewModel(),
    isShellTab: Boolean = false
) {
    val isDark          = isSystemInDarkTheme()
    val applications   by viewModel.applications.collectAsState()
    val isLoading      by viewModel.isLoading.collectAsState()
    val sessionExpired by viewModel.sessionExpired.collectAsState()
    val snackbarState  = remember { SnackbarHostState() }
    val context        = LocalContext.current

    DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    // Session expired (users/{uid} deleted) → navigate to login
    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            navController.navigate(com.suresh.rsr.ui.navigation.NavRoutes.UserMain.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(jobId) { viewModel.load(jobId) }

    LaunchedEffect(Unit) {
        viewModel.error.collect { msg ->
            if (msg != null) { snackbarState.showSnackbar(msg); viewModel.clearError() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = if (jobId == "all") "All Applicants" else "Applicants",
                isDark = isDark,
                showLogo = isShellTab,
                onBackClick = if (isShellTab) null else ({ navController.popBackStack() })
            )

            when {
                isLoading -> ShimmerApplicantList(isDark)
                applications.isEmpty() -> EmptyStateBox(
                    icon = Icons.Default.Assignment,
                    title = "No Applicants Yet",
                    subtitle = "Applications will appear here once\ncandidates apply to your jobs."
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                    contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(applications, key = { it.id ?: it.candidateId }) { app ->
                        val appId = app.id ?: return@items
                        ApplicantCard(
                            app = app,
                            isDark = isDark,
                            onStatusChange = { status -> viewModel.updateStatus(appId, status) },
                            onScheduleInterview = {
                                navController.navigate(NavRoutes.ScheduleInterview.route(appId))
                            }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        )
    }
}

@Composable
private fun ApplicantCard(
    app: Application,
    isDark: Boolean,
    onStatusChange: (String) -> Unit,
    onScheduleInterview: () -> Unit
) {
    val cardBg    = if (isDark) CardDark1 else White
    val divider   = if (isDark) DividerDark else DividerLight
    val metaColor = if (isDark) TextSub else Color(0xFF546E7A)
    val sdf       = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val context   = LocalContext.current
    var showStatusMenu by remember { mutableStateOf(false) }

    val (statusColor, statusBg) = when (app.status) {
        "applied"             -> Pair(Color(0xFF1A73E8), Color(0xFF1A73E8).copy(alpha = 0.15f))
        "under_review"        -> Pair(Color(0xFFFF9800), Color(0xFFFF9800).copy(alpha = 0.15f))
        "interview_scheduled" -> Pair(Color(0xFF9C27B0), Color(0xFF9C27B0).copy(alpha = 0.15f))
        "interview_completed" -> Pair(Color(0xFF00ACC1), Color(0xFF00ACC1).copy(alpha = 0.15f))
        "selected"            -> Pair(Color(0xFF2E7D32), Color(0xFF2E7D32).copy(alpha = 0.15f))
        "rejected"            -> Pair(Color(0xFFE53935), Color(0xFFE53935).copy(alpha = 0.15f))
        else                  -> Pair(Color(0xFF78909C), Color(0xFF78909C).copy(alpha = 0.15f))
    }

    val initial = app.name.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
    val showActionRow = app.status in listOf("applied", "under_review", "interview_scheduled")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
    ) {
        Column {
            // ── Gradient header ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1A73E8)))
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initial, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            app.name.ifBlank { "Applicant" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Work, null, tint = White.copy(alpha = 0.75f), modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(app.jobTitle, fontSize = 11.sp, color = White.copy(alpha = 0.85f))
                        }
                    }
                    // Status chip (tappable)
                    Box {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(statusBg)
                                .clickable { showStatusMenu = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                app.status.toStatusLabel(),
                                fontSize = 10.sp,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(
                            expanded = showStatusMenu,
                            onDismissRequest = { showStatusMenu = false }
                        ) {
                            APPLICATION_STATUSES.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s.toStatusLabel()) },
                                    onClick = { onStatusChange(s); showStatusMenu = false }
                                )
                            }
                        }
                    }
                }
            }

            // ── Body ─────────────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                // Phone + Email
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(app.phone, fontSize = 12.sp, color = metaColor, fontWeight = FontWeight.Medium)
                    if (app.email.isNotBlank()) {
                        Spacer(Modifier.width(14.dp))
                        Icon(Icons.Default.Email, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(app.email, fontSize = 12.sp, color = metaColor, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(0.6.dp).background(divider))
                Spacer(Modifier.height(6.dp))
                // Qualification + Experience
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(app.qualification, fontSize = 12.sp, color = metaColor)
                    Text("  •  ", fontSize = 12.sp, color = metaColor)
                    Text(app.experience, fontSize = 12.sp, color = metaColor)
                }
                Spacer(Modifier.height(6.dp))
                // Applied date
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "Applied: ${sdf.format(Date(app.appliedAt))}",
                        fontSize = 12.sp,
                        color = metaColor
                    )
                }

                // ── Action row ───────────────────────────────────────────
                if (showActionRow) {
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().height(0.6.dp).background(divider))
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Schedule Interview button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0D47A1).copy(alpha = 0.12f), Color(0xFF1A73E8).copy(alpha = 0.12f))
                                    )
                                )
                                .clickable { onScheduleInterview() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFF1A73E8),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (app.status == "interview_scheduled") "Update Interview"
                                    else "Schedule Interview",
                                    fontSize = 12.sp,
                                    color = Color(0xFF1A73E8),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        // Call FAB
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF2E7D32), Color(0xFF43A047)))
                                )
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${app.phone}"))
                                    context.startActivity(intent)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = "Call applicant",
                                tint = White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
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
private fun ShimmerApplicantCard(isDark: Boolean) {
    val brush  = shimmerBrush(isDark)
    val cardBg = if (isDark) CardDark1 else White
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
    ) {
        Column {
            // Gradient header skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1565C0))))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Box(Modifier.fillMaxWidth(0.45f).height(13.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.25f)))
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth(0.35f).height(10.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.18f)))
                    }
                    Box(Modifier.width(68.dp).height(22.dp).clip(RoundedCornerShape(50.dp)).background(Color.White.copy(alpha = 0.18f)))
                }
            }
            // Body skeleton
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Box(Modifier.fillMaxWidth(0.7f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(0.6.dp).background(if (isDark) DividerDark else DividerLight))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(0.55f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth(0.45f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
            }
        }
    }
}

@Composable
private fun ShimmerApplicantList(isDark: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(5) { ShimmerApplicantCard(isDark) }
    }
}
