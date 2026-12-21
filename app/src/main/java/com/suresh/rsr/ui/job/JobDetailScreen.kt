package com.suresh.rsr.ui.job

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.data.model.UserRole
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentOrange
import com.suresh.rsr.ui.theme.AccentRed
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    navController: NavController,
    jobId: String,
    viewModel: JobDetailViewModel = viewModel()
) {
    val isDark      = isSystemInDarkTheme()
    val uiState     by viewModel.uiState.collectAsState()
    val userRole    by viewModel.userRole.collectAsState()
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val divider     = if (isDark) DividerDark else DividerLight
    val cardBg      = if (isDark) CardDark1 else White

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditSheet    by remember { mutableStateOf(false) }
    val editSheetState   = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(jobId) { viewModel.loadJob(jobId) }

    // Pop back after successful deletion
    LaunchedEffect(Unit) {
        viewModel.deleteSuccess.collect { navController.popBackStack() }
    }

    // Delete confirmation dialog
    if (showDeleteDialog && uiState.job != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Job Post?") },
            text = {
                Text(
                    "This job post will be permanently removed. " +
                    "All existing applications and historical records will be preserved.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteJob(jobId)
                }) {
                    Text("Delete", color = AccentRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Employer edit sheet
    if (showEditSheet && uiState.job != null) {
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = editSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            UploadSheetContent(
                onDismiss = { showEditSheet = false },
                editUpload = uiState.job
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Job Details",
                isDark = isDark,
                onBackClick = { navController.popBackStack() }
            )

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = if (isDark) BrightBlue else RichNavy)
                    }
                }
                uiState.error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.error.orEmpty(), color = TextSub)
                    }
                }
                uiState.job != null -> {
                    val job = checkNotNull(uiState.job)
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        item {
                            // Title section
                            Text(
                                job.displayTitle(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            if (!job.companyName.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Business, null, tint = TextSub, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(job.companyName.orEmpty(), fontSize = 13.sp, color = TextSub)
                                }
                            }
                            Spacer(Modifier.height(8.dp))

                            // Status chip
                            val (chipColor, chipLabel) = when {
                                job.isExpired() -> Pair(Color(0xFFE53935), "Applications Closed")
                                job.status == "inactive" -> Pair(Color(0xFF78909C), "Inactive")
                                else -> Pair(Color(0xFF2E7D32), "Accepting Applications")
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(chipColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(chipLabel, fontSize = 11.sp, color = chipColor, fontWeight = FontWeight.SemiBold)
                            }

                            // Employer attribution (visible to Admin only)
                            if (userRole == UserRole.ADMIN && !job.createdByEmployeeName.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.People, null, tint = TextSub, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Posted by: ${job.createdByEmployeeName}", fontSize = 11.sp, color = TextSub)
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Divider(divider)
                            Spacer(Modifier.height(16.dp))

                            // Key details grid
                            if (!job.location.isNullOrBlank())
                                DetailRow(Icons.Default.LocationOn, "Location", job.location.orEmpty(), textPrimary)
                            job.salaryDisplay()?.let {
                                DetailRow(Icons.Default.MonetizationOn, "Salary", it, textPrimary)
                            }
                            if (!job.employmentType.isNullOrBlank())
                                DetailRow(Icons.Default.Work, "Type", job.employmentType.orEmpty(), textPrimary)
                            if (!job.experience.isNullOrBlank())
                                DetailRow(Icons.Default.Star, "Experience", job.experience.orEmpty(), textPrimary)
                            if (!job.qualification.isNullOrBlank())
                                DetailRow(Icons.Default.CheckCircle, "Qualification", job.qualification.orEmpty(), textPrimary)
                            if (job.vacancies > 0)
                                DetailRow(Icons.Default.People, "Vacancies", "${job.vacancies}", textPrimary)
                            job.applicationDeadline?.let { dl ->
                                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dl))
                                DetailRow(Icons.Default.CalendarToday, "Deadline", dateStr, textPrimary)
                            }

                            // Application stats (visible to Admin and job owner)
                            val isOwner = userRole == UserRole.EMPLOYER && job.createdByEmployeeId == viewModel.currentUid
                            if (userRole == UserRole.ADMIN || isOwner) {
                                Spacer(Modifier.height(16.dp))
                                Divider(divider)
                                Spacer(Modifier.height(12.dp))
                                Text("Application Stats", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AccentOrange)
                                Spacer(Modifier.height(8.dp))
                                DetailRow(Icons.Default.People, "Total Applications", "${job.totalApplications}", textPrimary)
                                if (job.pendingApplications > 0)
                                    DetailRow(Icons.Default.Schedule, "Pending Review", "${job.pendingApplications}", textPrimary)
                                if (job.interviewScheduled > 0)
                                    DetailRow(Icons.Default.CalendarToday, "Interviews Scheduled", "${job.interviewScheduled}", textPrimary)
                            }

                            // Interview info
                            if (job.interviewDate != null || !job.interviewTime.isNullOrBlank()) {
                                Spacer(Modifier.height(16.dp))
                                Divider(divider)
                                Spacer(Modifier.height(12.dp))
                                Text("Interview Information", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AccentOrange)
                                Spacer(Modifier.height(8.dp))
                                job.interviewDate?.let { ts ->
                                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ts))
                                    DetailRow(Icons.Default.CalendarToday, "Date", dateStr, textPrimary)
                                }
                                job.interviewTime?.let { DetailRow(Icons.Default.Schedule, "Time", it, textPrimary) }
                                job.interviewAddress?.let { addr ->
                                    DetailRow(Icons.Default.LocationOn, "Venue", addr, textPrimary)
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Divider(divider)
                            Spacer(Modifier.height(12.dp))

                            // Description
                            Text("Job Description", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSub)
                            Spacer(Modifier.height(8.dp))
                            Text(job.description ?: "", fontSize = 14.sp, color = textPrimary, lineHeight = 22.sp)

                            // Skills
                            if (job.skills.isNotEmpty()) {
                                Spacer(Modifier.height(16.dp))
                                Text("Required Skills", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSub)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    job.skills.forEach { skill ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50.dp))
                                                .background((if (isDark) BrightBlue else RichNavy).copy(alpha = 0.1f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(skill, fontSize = 12.sp, color = if (isDark) BrightBlue else RichNavy)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(100.dp)) // bottom padding for button
                        }
                    }

                    // ── Role-aware bottom action bar ─────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) CardDark1 else White)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        val isOwner = userRole == UserRole.EMPLOYER &&
                                      job.createdByEmployeeId == viewModel.currentUid

                        when {
                            // ── Admin: Edit + Delete if own job, Delete only otherwise ──
                            userRole == UserRole.ADMIN -> {
                                val isAdminOwnJob = job.createdByEmployeeId == viewModel.currentUid
                                if (isAdminOwnJob) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        GradientButton(
                                            text = "Edit Job",
                                            brush = AppGradients.ctaButtonBrush(isDark),
                                            onClick = { showEditSheet = true },
                                            modifier = Modifier.weight(1f).height(52.dp),
                                            icon = Icons.Default.Edit
                                        )
                                        GradientButton(
                                            text = "Delete",
                                            brush = AppGradients.dangerBrush(isDark),
                                            onClick = { showDeleteDialog = true },
                                            modifier = Modifier.weight(1f).height(52.dp),
                                            icon = Icons.Default.Delete
                                        )
                                    }
                                } else {
                                    GradientButton(
                                        text = "Delete Job Post",
                                        brush = AppGradients.dangerBrush(isDark),
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        icon = Icons.Default.Delete
                                    )
                                }
                            }

                            // ── Employer owning this job: Edit + Delete ───────────
                            isOwner -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    GradientButton(
                                        text = "Edit Job",
                                        brush = AppGradients.ctaButtonBrush(isDark),
                                        onClick = { showEditSheet = true },
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        icon = Icons.Default.Edit
                                    )
                                    GradientButton(
                                        text = "Delete",
                                        brush = AppGradients.dangerBrush(isDark),
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        icon = Icons.Default.Delete
                                    )
                                }
                            }

                            // ── Employer viewing another employer's job: nothing ───
                            userRole == UserRole.EMPLOYER -> { /* read-only — no actions */ }

                            // ── Jobseeker / Guest: Apply Now ──────────────────────
                            else -> {
                                when {
                                    uiState.alreadyApplied -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF2E7D32).copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text("Already Applied", fontSize = 15.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                    job.isExpired() || job.status != "active" -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFFE53935).copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("Applications Closed", fontSize = 15.sp, color = Color(0xFFE53935), fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    else -> {
                                        GradientButton(
                                            text = "Apply Now",
                                            brush = AppGradients.ctaButtonBrush(isDark),
                                            onClick = {
                                                val currentUser = FirebaseAuth.getInstance().currentUser
                                                if (currentUser == null) {
                                                    navController.navigate(NavRoutes.UnifiedAuth.route(jobId = jobId))
                                                } else {
                                                    navController.navigate(NavRoutes.ResumeForm.route(jobId))
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(52.dp),
                                            icon = Icons.Default.Send
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String, textColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, null, tint = TextSub, modifier = Modifier.size(16.dp).padding(top = 1.dp))
        Spacer(Modifier.width(8.dp))
        Text("$label: ", fontSize = 13.sp, color = TextSub, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 13.sp, color = textColor, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Divider(color: Color) {
    Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(color))
}
