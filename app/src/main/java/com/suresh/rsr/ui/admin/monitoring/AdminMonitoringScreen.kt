package com.suresh.rsr.ui.admin.monitoring

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.navigation.NavRoutes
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMonitoringScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    scrollToTopTrigger: Int = 0,
    onViewAllEmployers: () -> Unit = {},
    viewModel: AdminMonitoringViewModel = viewModel()
) {
    val isDark     = isSystemInDarkTheme()
    val metrics    by viewModel.metrics.collectAsState()
    val employers  by viewModel.employers.collectAsState()
    val isLoading  by viewModel.isLoading.collectAsState()
    val error      by viewModel.error.collectAsState()
    val isEditing  by viewModel.isEditing.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()
    val listState  = rememberLazyListState()
    val snackbar   = remember { SnackbarHostState() }

    // Sheet targets
    var viewJobsTarget by remember { mutableStateOf<EmployerSummary?>(null) }
    var kebabTarget    by remember { mutableStateOf<EmployerSummary?>(null) }
    var editTarget     by remember { mutableStateOf<EmployerSummary?>(null) }
    var toggleTarget   by remember { mutableStateOf<EmployerSummary?>(null) }
    var deleteTarget   by remember { mutableStateOf<EmployerSummary?>(null) }

    val jobsSheetState   = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val actionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState   = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val toggleSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val deleteSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.scrollToItem(0)
    }
    LaunchedEffect(Unit) {
        viewModel.editSuccess.collect {
            editTarget = null
            snackbar.showSnackbar("Employer updated successfully!")
        }
    }
    LaunchedEffect(Unit) {
        viewModel.deleteSuccess.collect { name ->
            deleteTarget = null
            snackbar.showSnackbar("$name removed successfully.")
        }
    }
    LaunchedEffect(error) {
        error?.let { snackbar.showSnackbar(it) }
    }

    // Keep view jobs sheet in sync with latest employer state
    val sheetEmployer = viewJobsTarget?.uid?.let { uid -> employers.find { it.uid == uid } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Dashboard",
                isDark = isDark,
                showLogo = true,
                onBackClick = if (isShellTab) null else ({ navController.popBackStack() }),
                actions = {
                    IconButton(onClick = { viewModel.load() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = White)
                    }
                }
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    isLoading -> ShimmerJobList(isDark = isDark)

                    error != null -> EmptyStateBox(
                        icon = Icons.Default.People,
                        title = "Unable to Load Data",
                        subtitle = "Tap refresh to try again.",
                        iconTint = Color(0xFFE53935),
                        iconBg = Color(0xFFE53935).copy(alpha = 0.1f)
                    )

                    else -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { MetricsSummaryRow(metrics = metrics, isDark = isDark) }

                        item {
                            Text(
                                "Employer Activity",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSub,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        }

                        if (employers.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isDark) CardDark1 else White)
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier.size(56.dp).clip(CircleShape)
                                                .background(Color(0xFF1A73E8).copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.People, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(28.dp))
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Text("No Employers Found", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (isDark) TextOnDark else TextOnLight)
                                        Spacer(Modifier.height(4.dp))
                                        Text("Employer accounts created by Admin\nwill appear here.", fontSize = 13.sp, color = TextSub, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    }
                                }
                            }
                        } else {
                            items(employers.take(3), key = { it.uid }) { employer ->
                                EmployerCard(
                                    employer = employer,
                                    isDark = isDark,
                                    onClick = {
                                        if (employer.jobs == null) viewModel.loadEmployerJobs(employer.uid)
                                        viewJobsTarget = employer
                                    },
                                    onKebabClick = { kebabTarget = employer }
                                )
                            }

                            if (employers.size > 3) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF1A73E8).copy(alpha = 0.08f))
                                            .clickable { onViewAllEmployers() }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("View All Employers", fontSize = 13.sp, color = Color(0xFF1A73E8), fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        )
    }

    // ── View Jobs bottom sheet ───────────────────────────────────────────────
    if (sheetEmployer != null) {
        ModalBottomSheet(
            onDismissRequest = { viewJobsTarget = null },
            sheetState = jobsSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            EmployerJobsSheet(
                employer = sheetEmployer,
                isDark = isDark,
                onJobClick = { jobId ->
                    viewJobsTarget = null
                    navController.navigate(NavRoutes.JobDetail.route(jobId))
                }
            )
        }
    }

    // ── Kebab action sheet ───────────────────────────────────────────────────
    kebabTarget?.let { emp ->
        val isActive    = emp.status == "active"
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { kebabTarget = null },
            sheetState = actionSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { kebabTarget = null }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp)
            ) {
                // Sheet handle area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF0D47A1), Color(0xFF1A73E8)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emp.name.firstOrNull()?.uppercaseChar()?.toString() ?: "E", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(emp.name.ifBlank { "Employer" }, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                }
                Box(Modifier.fillMaxWidth().height(0.6.dp).background(if (isDark) DividerDark else DividerLight))

                ActionRow(icon = Icons.Default.Edit, label = "Edit Employer", tint = Color(0xFF1A73E8), isDark = isDark) {
                    kebabTarget = null; editTarget = emp
                }
                ActionRow(
                    icon = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                    label = if (isActive) "Deactivate" else "Activate",
                    tint = if (isActive) Color(0xFFE65100) else Color(0xFF2E7D32),
                    isDark = isDark
                ) { kebabTarget = null; toggleTarget = emp }
                ActionRow(icon = Icons.Default.Delete, label = "Delete", tint = AccentRed, isDark = isDark) {
                    kebabTarget = null; deleteTarget = emp
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Edit sheet ───────────────────────────────────────────────────────────
    editTarget?.let { emp ->
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        val fieldColors = appFieldColors(isDark)
        var name  by rememberSaveable(emp.uid) { mutableStateOf(emp.name) }
        var phone by rememberSaveable(emp.uid) { mutableStateOf(emp.phone) }
        ModalBottomSheet(
            onDismissRequest = { if (!isEditing) { editTarget = null; viewModel.clearError() } },
            sheetState = editSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { if (!isEditing) { editTarget = null; viewModel.clearError() } }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text("Edit Employer", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                Text("ID: ${emp.employeeId}  •  ${emp.email}", fontSize = 12.sp, color = TextSub)
                Spacer(Modifier.height(16.dp))
                error?.let { Text(it, color = AccentRed, fontSize = 13.sp); Spacer(Modifier.height(8.dp)) }
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp), colors = fieldColors
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Mobile Number") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp), colors = fieldColors
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Button(
                        onClick = { viewModel.editEmployer(emp.uid, name, phone) },
                        enabled = !isEditing,
                        modifier = Modifier.fillMaxSize(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent, disabledContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        if (isEditing) CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        else Text("Save Changes", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Toggle status confirmation sheet ─────────────────────────────────────
    toggleTarget?.let { emp ->
        val isActive    = emp.status == "active"
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { toggleTarget = null },
            sheetState = toggleSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { toggleTarget = null }
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape)
                            .background(if (isActive) AccentRed.copy(alpha = 0.12f) else Color(0xFF2E7D32).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isActive) AccentRed else Color(0xFF2E7D32),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = if (isActive) "Deactivate Employer?" else "Activate Employer?",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (isActive)
                        "Deactivating ${emp.name} will block their access to all employer features."
                    else
                        "Activating ${emp.name} will restore their access to employer features.",
                    fontSize = 14.sp, color = TextSub
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (isActive) listOf(AccentRed, Color(0xFFB71C1C))
                                else listOf(Color(0xFF2E7D32), Color(0xFF43A047))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Button(
                        onClick = { viewModel.toggleStatus(emp); toggleTarget = null },
                        modifier = Modifier.fillMaxSize(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        Text(
                            text = if (isActive) "Deactivate" else "Activate",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { toggleTarget = null }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = TextSub, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Delete confirmation sheet ─────────────────────────────────────────────
    deleteTarget?.let { emp ->
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { if (!isDeleting) deleteTarget = null },
            sheetState = deleteSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { if (!isDeleting) deleteTarget = null }
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(CircleShape)
                            .background(AccentRed.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text("Remove Employer?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "This will permanently delete ${emp.name}'s account. Historical jobs and applications are preserved. This cannot be undone.",
                    fontSize = 14.sp, color = TextSub
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(AccentRed, Color(0xFFB71C1C)))),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Button(
                        onClick = { viewModel.deleteEmployer(emp.uid, emp.name); deleteTarget = null },
                        enabled = !isDeleting,
                        modifier = Modifier.fillMaxSize(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent, disabledContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        if (isDeleting) CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        else Text("Delete", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { if (!isDeleting) deleteTarget = null }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = TextSub, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ── Summary Metrics Row ──────────────────────────────────────────────────────

@Composable
private fun MetricsSummaryRow(metrics: MonitoringMetrics, isDark: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Employers",
                value = "${metrics.totalEmployers}",
                icon = Icons.Default.People,
                gradient = Brush.horizontalGradient(listOf(Color(0xFF1A73E8), Color(0xFF0D47A1)))
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Total Jobs",
                value = "${metrics.totalJobs}",
                icon = Icons.Default.Work,
                gradient = Brush.horizontalGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A)))
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Active Jobs",
                value = "${metrics.activeJobs}",
                icon = Icons.Default.CheckCircle,
                gradient = Brush.horizontalGradient(listOf(Color(0xFF00ACC1), Color(0xFF006064)))
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Expired Jobs",
                value = "${metrics.expiredJobs}",
                icon = Icons.Default.Timer,
                gradient = Brush.horizontalGradient(listOf(Color(0xFFE53935), Color(0xFFB71C1C)))
            )
        }
        MetricCard(
            modifier = Modifier.fillMaxWidth(),
            label = "Total Applications",
            value = "${metrics.totalApplications}",
            icon = Icons.Default.Assignment,
            gradient = Brush.horizontalGradient(listOf(Color(0xFFFF6B2B), Color(0xFFE65100)))
        )
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    gradient: Brush
) {
    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Box(
            modifier = Modifier.size(80.dp).clip(CircleShape)
                .background(White.copy(alpha = 0.07f)).align(Alignment.BottomEnd)
        )
        Column {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
                    .background(White.copy(alpha = 0.18f)).padding(7.dp)
            ) {
                Icon(icon, null, tint = White, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = White, letterSpacing = (-0.5).sp)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 12.sp, color = White.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
        }
    }
}

// ── Employer Card ────────────────────────────────────────────────────────────

@Composable
private fun EmployerCard(
    employer: EmployerSummary,
    isDark: Boolean,
    onClick: () -> Unit,
    onKebabClick: () -> Unit
) {
    val cardBg      = if (isDark) CardDark1 else White
    val metaColor   = if (isDark) TextSub else Color(0xFF78909C)
    val isActive    = employer.status == "active"
    val statusColor = if (isActive) Color(0xFF69F0AE) else Color(0xFFFF8A80)
    val statusBg    = if (isActive) Color(0xFF34A853).copy(alpha = 0.22f) else Color(0xFFE53935).copy(alpha = 0.22f)
    val initial     = employer.name.firstOrNull()?.uppercaseChar()?.toString() ?: "E"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .clickable { onClick() }
    ) {
        Column {
            // ── Gradient header ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1A73E8))))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                            .background(White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initial, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(employer.name.ifBlank { "Unknown" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White, maxLines = 1)
                        if (employer.employeeId.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(employer.employeeId, fontSize = 11.sp, color = White.copy(alpha = 0.7f))
                        }
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(statusBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(if (isActive) "Active" else "Inactive", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
                    }
                    IconButton(onClick = { onKebabClick() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, null, tint = White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // ── Contact + Stats ──────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, null, tint = metaColor, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(employer.email, fontSize = 12.sp, color = metaColor, maxLines = 1)
                }
                if (employer.phone.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null, tint = metaColor, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(employer.phone, fontSize = 12.sp, color = metaColor)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill("${employer.totalJobsCreated}", "Jobs",   Icons.Default.Work,        Color(0xFF1A73E8), isDark)
                    StatPill("${employer.activeJobs}",        "Active", Icons.Default.CheckCircle, Color(0xFF2E7D32), isDark)
                    StatPill("${employer.totalApplications}", "Apps",   Icons.Default.Assignment,  Color(0xFFFF6B2B), isDark)
                }
            }
        }
    }
}

// ── Shared stat pill (icon + value + label, fully rounded) ──────────────────

@Composable
private fun StatPill(value: String, label: String, icon: ImageVector, color: Color, isDark: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = if (isDark) 0.18f else 0.10f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(Modifier.width(3.dp))
            Text(label, fontSize = 11.sp, color = color.copy(alpha = 0.8f))
        }
    }
}

// ── Action row for kebab sheet ────────────────────────────────────────────────

@Composable
private fun ActionRow(icon: ImageVector, label: String, tint: Color, isDark: Boolean, onClick: () -> Unit) {
    val textColor = if (isDark) TextOnDark else TextOnLight
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(label, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = TextSub, modifier = Modifier.size(16.dp))
    }
}

// ── Bottom sheet job list ────────────────────────────────────────────────────

@Composable
private fun EmployerJobsSheet(
    employer: EmployerSummary,
    isDark: Boolean,
    onJobClick: (String) -> Unit
) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val divider     = if (isDark) DividerDark else DividerLight

    Column(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF0D47A1), Color(0xFF1A73E8)))),
                contentAlignment = Alignment.Center
            ) {
                Text(employer.name.firstOrNull()?.uppercaseChar()?.toString() ?: "E", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(employer.name.ifBlank { "Unknown" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                Text("${employer.totalJobsCreated} job(s) posted", fontSize = 12.sp, color = TextSub)
            }
        }

        Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider))

        when {
            employer.isLoadingJobs -> Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), color = if (isDark) BrightBlue else RichNavy, strokeWidth = 2.5.dp)
            }
            employer.jobs.isNullOrEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No jobs posted yet", fontSize = 13.sp, color = TextSub)
            }
            else -> Column {
                employer.jobs.forEachIndexed { idx, job ->
                    EmployerJobRow(job = job, isDark = isDark, textPrimary = textPrimary, onClick = { onJobClick(job.id) })
                    if (idx < employer.jobs.lastIndex) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(0.5.dp).background(divider))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployerJobRow(
    job: EmployerJobSummary,
    isDark: Boolean,
    textPrimary: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(job.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (job.location.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = TextSub, modifier = Modifier.size(10.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(job.location, fontSize = 11.sp, color = TextSub)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Text("${job.totalApplications} apps", fontSize = 11.sp, color = TextSub, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF1A73E8).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(16.dp))
        }
    }
}
