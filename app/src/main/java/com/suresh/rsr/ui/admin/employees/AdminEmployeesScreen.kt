package com.suresh.rsr.ui.admin.employees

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.AppLogger
import com.suresh.rsr.data.model.Employee
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEmployersScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    viewModel: AdminEmployersViewModel = viewModel()
) {
    val isDark          = isSystemInDarkTheme()
    val employers       by viewModel.employers.collectAsState()
    val isLoading       by viewModel.isLoading.collectAsState()
    val isCreating      by viewModel.isCreating.collectAsState()
    val error           by viewModel.error.collectAsState()
    val nextEmployerId  by viewModel.nextEmployerId.collectAsState()
    val employerJobs    by viewModel.employerJobs.collectAsState()
    val isLoadingJobs   by viewModel.isLoadingJobs.collectAsState()
    val snackbar        = remember { SnackbarHostState() }
    var showSheet       by remember { mutableStateOf(false) }
    val sheetState      = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing       by viewModel.isEditing.collectAsState()
    val isDeleting      by viewModel.isDeleting.collectAsState()
    var editingEmployer by remember { mutableStateOf<Employee?>(null) }
    var deleteTarget    by remember { mutableStateOf<Employee?>(null) }
    var toggleTarget    by remember { mutableStateOf<Employee?>(null) }
    var kebabTarget     by remember { mutableStateOf<Employee?>(null) }
    var viewJobsTarget  by remember { mutableStateOf<Employee?>(null) }
    val editSheetState    = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val toggleSheetState  = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val deleteSheetState  = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val kebabSheetState   = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val viewJobsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager       = LocalFocusManager.current
    val density            = LocalDensity.current
    val imeBottom          = WindowInsets.ime.getBottom(density)
    val context            = androidx.compose.ui.platform.LocalContext.current

    // Secure screen — contains employer credentials (passwords)
    androidx.compose.runtime.DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE) }
    }

    // Reload every time this screen enters composition (tab switch, first open after seed, etc.)
    LaunchedEffect(Unit) {
        AppLogger.vm("AdminEmployers", "screen entered → load()")
        viewModel.load()
    }

    LaunchedEffect(Unit) {
        viewModel.createSuccess.collect {
            AppLogger.vm("AdminEmployers", "createSuccess → closing sheet")
            showSheet = false
            snackbar.showSnackbar("Employer created successfully!")
        }
    }
    LaunchedEffect(error) {
        error?.let { msg ->
            if (!showSheet) {
                AppLogger.vm("AdminEmployers", "error (sheet closed) → snackbar: $msg")
                snackbar.showSnackbar(msg)
                viewModel.clearError()
            } else {
                AppLogger.vm("AdminEmployers", "error (sheet open, shown inline): $msg")
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.editSuccess.collect {
            AppLogger.vm("AdminEmployers", "editSuccess → closing edit sheet")
            editingEmployer = null
            snackbar.showSnackbar("Employer updated successfully!")
        }
    }
    LaunchedEffect(Unit) {
        viewModel.deleteSuccess.collect { name ->
            AppLogger.vm("AdminEmployers", "deleteSuccess → removed: $name")
            snackbar.showSnackbar("$name removed successfully.")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Employers (${employers.size})",
                isDark = isDark,
                showLogo = true,
                onBackClick = if (isShellTab) null else ({ navController.popBackStack() })
            )

            when {
                isLoading -> ShimmerEmployerList(isDark = isDark)
                employers.isEmpty() -> EmptyStateBox(
                    icon = Icons.Default.People,
                    title = "No Employers Yet",
                    subtitle = "Tap + to create an employer account.\nThey will receive login credentials."
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(employers, key = { it.id ?: it.email }) { emp ->
                        EmployerCard(
                            employer = emp,
                            isDark = isDark,
                            onClick = {
                                viewModel.loadJobsForEmployer(emp.id ?: "")
                                viewJobsTarget = emp
                            },
                            onKebabClick = { kebabTarget = emp }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                AppLogger.sheet("CreateSheet: FAB tapped → opening")
                showSheet = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = if (isDark) BrightBlue else RichNavy
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Employer", tint = White)
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        )
    }

    // ── Kebab action sheet ───────────────────────────────────────────────────
    kebabTarget?.let { emp ->
        val isActive    = emp.status == "active"
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { kebabTarget = null },
            sheetState = kebabSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { kebabTarget = null }
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
                EmployerActionRow(Icons.Default.Edit, "Edit Employer", Color(0xFF1A73E8), isDark) {
                    kebabTarget = null; editingEmployer = emp
                }
                EmployerActionRow(
                    icon = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                    label = if (isActive) "Deactivate" else "Activate",
                    tint = if (isActive) Color(0xFFE65100) else Color(0xFF2E7D32),
                    isDark = isDark
                ) { kebabTarget = null; toggleTarget = emp }
                EmployerActionRow(Icons.Default.Delete, "Delete", AccentRed, isDark) {
                    kebabTarget = null; deleteTarget = emp
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── View Jobs sheet ──────────────────────────────────────────────────────
    viewJobsTarget?.let { emp ->
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        val divider     = if (isDark) DividerDark else DividerLight
        ModalBottomSheet(
            onDismissRequest = { viewJobsTarget = null },
            sheetState = viewJobsSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { viewJobsTarget = null }
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF0D47A1), Color(0xFF1A73E8)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emp.name.firstOrNull()?.uppercaseChar()?.toString() ?: "E", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(emp.name.ifBlank { "Unknown" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("${emp.totalJobsCreated} job(s) posted", fontSize = 12.sp, color = TextSub)
                    }
                }
                Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider))
                when {
                    isLoadingJobs -> Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), color = if (isDark) BrightBlue else RichNavy, strokeWidth = 2.5.dp)
                    }
                    employerJobs.isEmpty() -> Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No jobs posted yet", fontSize = 13.sp, color = TextSub)
                    }
                    else -> Column {
                        employerJobs.forEachIndexed { idx, job ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    viewJobsTarget = null
                                    navController.navigate(com.suresh.rsr.ui.navigation.NavRoutes.JobDetail.route(job.id))
                                }.padding(horizontal = 14.dp, vertical = 10.dp),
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
                            if (idx < employerJobs.lastIndex) {
                                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(0.5.dp).background(divider))
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Create Employee Sheet ────────────────────────────────────────────────
    // WHY BackHandler is INSIDE the sheet content:
    // ModalBottomSheet registers its own internal BackHandler (calls onDismissRequest).
    // Compose gives higher priority to BackHandlers registered deeper in the tree.
    // If we register ours outside the sheet, M3's internal handler fires first →
    // sheet dismisses immediately without checking keyboard state.
    // Registering ours inside the sheet content means it runs before M3's handler,
    // so we can dismiss the keyboard first and only close the sheet on the second press.
    if (showSheet) {
        AppLogger.sheet("CreateSheet: opened")
        ModalBottomSheet(
            onDismissRequest = {
                // Swipe-to-dismiss gesture — BackHandler handles back-button separately
                AppLogger.sheet("CreateSheet: swipe-dismissed  isCreating=$isCreating")
                if (!isCreating) { showSheet = false; viewModel.clearError() }
            },
            sheetState = sheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            // ↓ Registered inside sheet → higher priority than M3's internal BackHandler
            BackHandler {
                AppLogger.back("CreateSheet BackHandler fired  imeBottom=$imeBottom  isCreating=$isCreating")
                if (imeBottom > 0) {
                    AppLogger.keyboard("CreateSheet: keyboard visible → hide keyboard first")
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else if (!isCreating) {
                    AppLogger.sheet("CreateSheet: keyboard gone → dismiss sheet")
                    showSheet = false
                    viewModel.clearError()
                } else {
                    AppLogger.back("CreateSheet: isCreating=true, back ignored")
                }
            }
            CreateEmployerSheet(
                isDark = isDark,
                isCreating = isCreating,
                error = error,
                nextEmployerId = nextEmployerId,
                onDismiss = { showSheet = false },
                onCreate = { name, phone, pass ->
                    AppLogger.vm("AdminEmployers", "createEmployer name=$name phone=$phone")
                    viewModel.createEmployer(name, phone, pass)
                }
            )
        }
    }

    // ── Edit Employer Sheet ──────────────────────────────────────────────────
    editingEmployer?.let { emp ->
        AppLogger.sheet("EditSheet: opened for uid=${emp.id} name=${emp.name}")
        ModalBottomSheet(
            onDismissRequest = {
                AppLogger.sheet("EditSheet: swipe-dismissed  isEditing=$isEditing")
                if (!isEditing) { editingEmployer = null; viewModel.clearError() }
            },
            sheetState = editSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            // ↓ Same pattern — BackHandler inside sheet content for keyboard-first back
            BackHandler {
                AppLogger.back("EditSheet BackHandler fired  imeBottom=$imeBottom  isEditing=$isEditing")
                if (imeBottom > 0) {
                    AppLogger.keyboard("EditSheet: keyboard visible → hide keyboard first")
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else if (!isEditing) {
                    AppLogger.sheet("EditSheet: keyboard gone → dismiss sheet")
                    editingEmployer = null
                    viewModel.clearError()
                }
            }
            EditEmployerSheet(
                isDark = isDark,
                employer = emp,
                isEditing = isEditing,
                error = error,
                onDismiss = { editingEmployer = null; viewModel.clearError() },
                onSave = { name, phone ->
                    AppLogger.vm("AdminEmployers", "editEmployer uid=${emp.id} name=$name phone=$phone")
                    viewModel.editEmployer(emp.id ?: "", name, phone)
                }
            )
        }
    }

    // ── Toggle Status Confirmation Sheet ────────────────────────────────────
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
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) AccentRed.copy(alpha = 0.12f)
                                else Color(0xFF2E7D32).copy(alpha = 0.12f)
                            ),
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
                        "Deactivating ${emp.name} will block their access to all employer features. You can reactivate them at any time."
                    else
                        "Activating ${emp.name} will restore their access to employer features.",
                    fontSize = 14.sp, color = TextSub
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth().height(52.dp)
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
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        Text(
                            text = if (isActive) "Deactivate" else "Activate",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { toggleTarget = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancel", color = TextSub, fontSize = 15.sp) }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Delete Confirmation Sheet ────────────────────────────────────────────
    deleteTarget?.let { emp ->
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { if (!isDeleting) deleteTarget = null },
            sheetState = deleteSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { if (!isDeleting) deleteTarget = null }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(AccentRed.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = AccentRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Remove Employer?",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "This will permanently delete ${emp.name}'s account and remove all access. Historical jobs and applications are preserved. This cannot be undone.",
                    fontSize = 14.sp, color = TextSub
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth().height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(AccentRed, Color(0xFFB71C1C)))),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Button(
                        onClick = { viewModel.deleteEmployer(emp); deleteTarget = null },
                        enabled = !isDeleting,
                        modifier = Modifier.fillMaxSize(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        if (isDeleting) CircularProgressIndicator(
                            color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp
                        )
                        else Text("Delete", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { if (!isDeleting) deleteTarget = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancel", color = TextSub, fontSize = 15.sp) }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CreateEmployerSheet(
    isDark: Boolean,
    isCreating: Boolean,
    error: String?,
    nextEmployerId: String,
    onDismiss: () -> Unit,
    onCreate: (name: String, phone: String, pass: String) -> Unit
) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val fieldColors = appFieldColors(isDark)

    var name         by rememberSaveable { mutableStateOf("") }
    var phone        by rememberSaveable { mutableStateOf("") }
    var password     by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val nameFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(300)
        try { nameFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Text("Create Employer Account", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
        Text(
            "Employer logs in with their mobile number and the password you set here.",
            fontSize = 12.sp, color = TextSub
        )
        Spacer(Modifier.height(16.dp))

        error?.let {
            Text(it, color = AccentRed, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(value = name, onValueChange = { name = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester), singleLine = true,
            shape = RoundedCornerShape(12.dp), colors = fieldColors)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() } },
            label = { Text("Mobile Number (10 digits)") },
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp), colors = fieldColors)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Temp Password (min 8 chars + number)") },
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showPassword) "Hide" else "Show",
                        tint = TextSub, modifier = Modifier.size(20.dp)
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp), colors = fieldColors)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth().height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Button(
                onClick = { onCreate(name, phone, password) },
                enabled = !isCreating,
                modifier = Modifier.fillMaxSize(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent, disabledContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(14.dp), elevation = null
            ) {
                if (isCreating) CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                else Text("Create Employer", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EmployerCard(
    employer: Employee,
    isDark: Boolean,
    onClick: () -> Unit,
    onKebabClick: () -> Unit
) {
    val cardBg    = if (isDark) CardDark1 else White
    val metaColor = if (isDark) TextSub else Color(0xFF78909C)
    val isActive  = employer.status == "active"
    val statusColor = if (isActive) Color(0xFF69F0AE) else Color(0xFFFF8A80)
    val statusBg    = if (isActive) Color(0xFF34A853).copy(alpha = 0.22f) else Color(0xFFE53935).copy(alpha = 0.22f)
    val initial   = employer.name.firstOrNull()?.uppercaseChar()?.toString() ?: "E"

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
                if (employer.phone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null, tint = metaColor, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(employer.phone, fontSize = 12.sp, color = metaColor)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EmployerStatPill("${employer.totalJobsCreated}", "Jobs",   Icons.Default.Work,        Color(0xFF1A73E8), isDark)
                    EmployerStatPill("${employer.activeJobs}",        "Active", Icons.Default.CheckCircle, Color(0xFF2E7D32), isDark)
                    EmployerStatPill("${employer.totalApplicationsReceived}", "Apps", Icons.Default.Assignment, Color(0xFFFF6B2B), isDark)
                }
            }
        }
    }
}

@Composable
private fun EmployerStatPill(value: String, label: String, icon: ImageVector, color: Color, isDark: Boolean) {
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

@Composable
private fun EmployerActionRow(icon: ImageVector, label: String, tint: Color, isDark: Boolean, onClick: () -> Unit) {
    val textColor = if (isDark) TextOnDark else TextOnLight
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 14.dp),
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

@Composable
private fun EditEmployerSheet(
    isDark: Boolean,
    employer: Employee,
    isEditing: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String) -> Unit
) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val fieldColors = appFieldColors(isDark)

    var name  by rememberSaveable(employer.id) { mutableStateOf(employer.name) }
    var phone by rememberSaveable(employer.id) { mutableStateOf(employer.phone) }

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
        Text("ID: ${employer.employeeId}  •  ${employer.phone}", fontSize = 12.sp, color = TextSub)
        Spacer(Modifier.height(16.dp))

        error?.let {
            Text(it, color = AccentRed, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            shape = RoundedCornerShape(12.dp), colors = fieldColors
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = phone, onValueChange = { phone = it },
            label = { Text("Mobile Number") },
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp), colors = fieldColors
        )
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth().height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Button(
                onClick = { onSave(name, phone) },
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

// ── Shimmer skeleton for employer cards ──────────────────────────────────────

@Composable
private fun shimmerBrush(isDark: Boolean): Brush {
    val base    = if (isDark) Color(0xFF1A2A4A) else Color(0xFFE8ECF4)
    val shimmer = if (isDark) Color(0xFF2A3F6A) else Color(0xFFF5F7FC)
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateX by transition.animateFloat(
        initialValue  = -600f,
        targetValue   =  600f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    return Brush.linearGradient(
        colors = listOf(base, shimmer, base),
        start  = Offset(translateX, 0f),
        end    = Offset(translateX + 600f, 0f)
    )
}

@Composable
private fun ShimmerEmployerCard(isDark: Boolean) {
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
            // Header area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(brush)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.3f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                    }
                }
            }
            // Body skeleton
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(70.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(brush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShimmerEmployerList(isDark: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        items(4) { ShimmerEmployerCard(isDark = isDark) }
    }
}
