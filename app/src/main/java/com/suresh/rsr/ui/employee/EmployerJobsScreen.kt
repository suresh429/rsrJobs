package com.suresh.rsr.ui.employee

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Work
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.ui.admin.main.AdminJobCard
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.PaginationFooter
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.ElectricBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

/**
 * Employer's own job posts — shows only jobs where createdByEmployeeId == uid.
 * Provides Edit (opens UploadSheetContent) and Delete actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployerJobsScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    scrollToTopTrigger: Int = 0,
    viewModel: EmployerJobsViewModel = viewModel()
) {
    val isDark          = isSystemInDarkTheme()
    val jobs            = viewModel.jobs.collectAsLazyPagingItems()
    val snackbarState   = remember { SnackbarHostState() }
    val listState       = rememberLazyListState()

    var kebabJob      by remember { mutableStateOf<Job?>(null) }
    var editJob       by remember { mutableStateOf<Job?>(null) }
    var deleteJob     by remember { mutableStateOf<Job?>(null) }
    var pendingScrollToTop by remember { mutableStateOf(false) }

    val kebabSheetState  = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState   = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val deleteSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager       = LocalFocusManager.current
    val density            = LocalDensity.current
    val imeBottom          = WindowInsets.ime.getBottom(density)

    // Scroll to top after refresh settles
    LaunchedEffect(jobs.loadState.refresh, pendingScrollToTop) {
        if (pendingScrollToTop && jobs.loadState.refresh is LoadState.NotLoading) {
            listState.scrollToItem(0)
            pendingScrollToTop = false
        }
    }

    // Scroll to top when tab is re-selected
    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.scrollToItem(0)
    }

    // Refresh + scroll when any job is created/updated
    LaunchedEffect(Unit) {
        JobsRefreshBus.events.collect {
            jobs.refresh()
            pendingScrollToTop = true
        }
    }

    // Refresh after delete
    LaunchedEffect(Unit) {
        viewModel.jobDeleted.collect { jobs.refresh() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "My Job Posts",
            isDark = isDark,
            showLogo = true
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                jobs.loadState.refresh is LoadState.Loading && jobs.itemCount == 0 -> {
                    ShimmerJobList(isDark = isDark)
                }
                jobs.itemCount == 0 -> {
                    EmptyStateBox(
                        icon = Icons.Default.Work,
                        title = "No Jobs Posted Yet",
                        subtitle = "Tap the + button to post your first job listing."
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        items(
                            count = jobs.itemCount,
                            key = { index -> jobs.peek(index)?.id ?: index }
                        ) { index ->
                            val job = jobs[index]
                            if (job != null) {
                                AdminJobCard(
                                    upload = job,
                                    isDark = isDark,
                                    onKebab = { kebabJob = job },
                                    onClick = { job.id?.let { navController.navigate(NavRoutes.JobDetail.route(it)) } }
                                )
                            }
                        }
                        item {
                            PaginationFooter(
                                appendState = jobs.loadState.append,
                                onRetry = { jobs.retry() },
                                isDark = isDark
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

    // Employer kebab sheet — Edit + Delete
    if (kebabJob != null) {
        ModalBottomSheet(
            onDismissRequest = { kebabJob = null },
            sheetState = kebabSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            EmployerKebabSheet(
                isDark = isDark,
                onEdit = { editJob = kebabJob; kebabJob = null },
                onDelete = { deleteJob = kebabJob; kebabJob = null }
            )
        }
    }

    // Delete confirmation sheet
    if (deleteJob != null) {
        val textPrimary = if (isDark) TextOnDark else TextOnLight
        ModalBottomSheet(
            onDismissRequest = { deleteJob = null },
            sheetState = deleteSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler { deleteJob = null }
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentRed.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text("Delete Job Post?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "This job will be permanently removed. Applications will be preserved for historical records.",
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
                        onClick = { deleteJob?.id?.let { viewModel.deleteJob(it) }; deleteJob = null },
                        modifier = Modifier.fillMaxSize(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp), elevation = null
                    ) {
                        Text("Delete", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { deleteJob = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancel", color = TextSub, fontSize = 15.sp) }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Edit sheet — keyboard back handler: first back dismisses keyboard, second closes sheet
    if (editJob != null) {
        ModalBottomSheet(
            onDismissRequest = { editJob = null },
            sheetState = editSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            BackHandler {
                if (imeBottom > 0) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    editJob = null
                }
            }
            UploadSheetContent(
                onDismiss = { editJob = null },
                editUpload = editJob
            )
        }
    }
}

@Composable
private fun EmployerKebabSheet(isDark: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dividerColor = if (isDark) DividerDark else DividerLight
    val textPrimary  = if (isDark) TextOnDark else TextOnLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        // Edit row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEdit() }
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) ElectricBlue.copy(alpha = 0.15f) else RichNavy.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, null, tint = if (isDark) ElectricBlue else RichNavy, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Edit Job Post", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                Text("Update job details", fontSize = 12.sp, color = TextSub)
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).padding(horizontal = 24.dp).background(dividerColor))

        // Delete row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onDelete() }
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentRed.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Delete Job Post", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AccentRed)
                Text("This action cannot be undone", fontSize = 12.sp, color = TextSub)
            }
        }
    }
}
