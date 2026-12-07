package com.suresh.rsr.ui.admin.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator // used by seed button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.paging.PagingData
import kotlinx.coroutines.flow.flowOf
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.PaginationFooter
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.ElectricBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.RsrJobsTheme
import com.suresh.rsr.ui.theme.SlateText
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    refreshTrigger: Int = 0,
    scrollToTopTrigger: Int = 0,
    viewModel: AdminViewModel? = null
) {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    if (isPreview) {
        val sampleUploads = listOf(
            Upload(
                id = "1",
                currentDate = "05 Dec 2026",
                jobType = "Android Developer",
                description = "Looking for an experienced Android developer with Jetpack Compose experience.",
                url = "",
                count = 12,
                createdAt = System.currentTimeMillis()
            )
        )
        val pagingData = PagingData.from(sampleUploads)
        val lazyPagingItems = flowOf(pagingData).collectAsLazyPagingItems()
        val snackbarHostState = remember { SnackbarHostState() }
        AdminMainScreenContent(
            navController = navController,
            isShellTab = isShellTab,
            jobs = lazyPagingItems,
            isSeeding = false,
            snackbarHostState = snackbarHostState,
            onSeedMockData = {},
            onDeleteJob = {}
        )
        return
    }

    val vm: AdminViewModel = viewModel()
    val jobs = vm.jobs.collectAsLazyPagingItems()
    val isSeeding by vm.isSeeding.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    var pendingScrollToTop by remember { mutableStateOf(false) }

    // Scroll to top once the refresh load finishes (not before — Paging 3 restores position otherwise)
    LaunchedEffect(jobs.loadState.refresh, pendingScrollToTop) {
        if (pendingScrollToTop && jobs.loadState.refresh is LoadState.NotLoading) {
            listState.scrollToItem(0)
            pendingScrollToTop = false
        }
    }

    // Refresh when shell-level upload sheet closes
    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            jobs.refresh()
            pendingScrollToTop = true
        }
    }

    // Scroll to top when tab is re-selected
    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.scrollToItem(0)
    }

    // Refresh + scroll to top when any job is added or edited
    LaunchedEffect(Unit) {
        com.suresh.rsr.data.JobsRefreshBus.events.collect {
            jobs.refresh()
            pendingScrollToTop = true
        }
    }

    // Refresh after delete.
    LaunchedEffect(Unit) {
        vm.jobDeleted.collect { jobs.refresh() }
    }

    // Refresh after seed completes.
    LaunchedEffect(Unit) {
        vm.seedDone.collect {
            jobs.refresh()
            snackbarHostState.showSnackbar("50 mock jobs added!")
        }
    }

    AdminMainScreenContent(
        navController = navController,
        isShellTab = isShellTab,
        jobs = jobs,
        isSeeding = isSeeding,
        snackbarHostState = snackbarHostState,
        listState = listState,
        onSeedMockData = { vm.seedMockData() },
        onDeleteJob = { id -> vm.deleteJob(id) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreenContent(
    navController: NavController,
    isShellTab: Boolean = false,
    jobs: androidx.paging.compose.LazyPagingItems<Upload>,
    isSeeding: Boolean,
    snackbarHostState: SnackbarHostState,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    onSeedMockData: () -> Unit,
    onDeleteJob: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()

    var showUploadSheet by rememberSaveable { mutableStateOf(false) }
    var editUpload by remember { mutableStateOf<Upload?>(null) }
    var kebabUpload by remember { mutableStateOf<Upload?>(null) }
    var uploadSheetWasOpen by remember { mutableStateOf(false) }

    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val kebabSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Refresh the paged list whenever the upload/edit sheet is closed after being open.
    LaunchedEffect(showUploadSheet) {
        if (showUploadSheet) {
            uploadSheetWasOpen = true
        } else if (uploadSheetWasOpen) {
            uploadSheetWasOpen = false
            jobs.refresh()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "Admin Portal",
            isDark = isDark,
            showLogo = true,
            actions = {
                if (!isShellTab) {
                    IconButton(onClick = {
                        navController.navigate(NavRoutes.ServiceEnquiries.route)
                    }) {
                        Icon(Icons.Default.Shield, contentDescription = "Service Enquiries", tint = White)
                    }
                }
                if (!isShellTab) {
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate(NavRoutes.Login.route) {
                            popUpTo(NavRoutes.AdminMain.route) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = White)
                    }
                }
            }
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
                        title = "No Job Posts Yet",
                        subtitle = "Tap the + button below to post\nyour first job listing."
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(
                            start = 8.dp,
                            end = 8.dp,
                            top = 8.dp,
                            bottom = 100.dp
                        )
                    ) {
                        items(
                            count = jobs.itemCount,
                            key = { index -> jobs.peek(index)?.id ?: index }
                        ) { index ->
                            val upload = jobs[index]
                            if (upload != null) {
                                AdminJobCard(
                                    upload = upload,
                                    isDark = isDark,
                                    onKebab = { kebabUpload = upload }
                                )
                            }
                        }

                        // Pagination footer: shimmer / error+retry / end-of-list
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
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }

    if (showUploadSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUploadSheet = false },
            sheetState = uploadSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            UploadSheetContent(
                onDismiss = { showUploadSheet = false; editUpload = null },
                editUpload = editUpload
            )
        }
    }

    // Kebab action sheet
    if (kebabUpload != null) {
        ModalBottomSheet(
            onDismissRequest = { kebabUpload = null },
            sheetState = kebabSheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            KebabSheetContent(
                isDark = isDark,
                onEdit = {
                    editUpload = kebabUpload
                    kebabUpload = null
                    showUploadSheet = true
                },
                onDelete = {
                    kebabUpload?.id?.let { id -> onDeleteJob(id) }
                    kebabUpload = null
                }
            )
        }
    }
}

@Composable
private fun KebabSheetContent(isDark: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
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
                Icon(Icons.Default.Edit, contentDescription = null,
                    tint = if (isDark) ElectricBlue else RichNavy,
                    modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Edit Post", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                Text("Update job title or description", fontSize = 12.sp, color = TextSub)
            }
        }

        // Divider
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
                    .background(com.suresh.rsr.ui.theme.Red500.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Delete, contentDescription = null,
                    tint = com.suresh.rsr.ui.theme.Red500,
                    modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Delete Post", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = com.suresh.rsr.ui.theme.Red500)
                Text("This action cannot be undone", fontSize = 12.sp, color = TextSub)
            }
        }
    }
}

private val adminAvatarGradients = listOf(
    listOf(Color(0xFF1A73E8), Color(0xFF0D47A1)),
    listOf(Color(0xFFFF6B2B), Color(0xFFE65100)),
    listOf(Color(0xFF34A853), Color(0xFF1B6B3A)),
    listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A)),
    listOf(Color(0xFFE53935), Color(0xFFB71C1C)),
    listOf(Color(0xFF00ACC1), Color(0xFF006064)),
    listOf(Color(0xFFFFA726), Color(0xFFE65100)),
)

private fun adminAvatarColorsFor(title: String?): List<Color> {
    val index = (title?.hashCode()?.let { Math.abs(it) } ?: 0) % adminAvatarGradients.size
    return adminAvatarGradients[index]
}

private fun adminJobFirstLetter(title: String?): String {
    if (title.isNullOrBlank()) return "J"
    return title.trim().first().uppercaseChar().toString()
}

@Composable
fun AdminJobCard(upload: Upload, isDark: Boolean, onKebab: () -> Unit) {
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val cardBg       = if (isDark) CardDark1 else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val metaColor    = if (isDark) TextSub else Color(0xFF78909C)
    val accentColors = adminAvatarColorsFor(upload.jobType)
    val accentBrush  = Brush.linearGradient(accentColors)
    val title        = (upload.jobType ?: "Job Opening").split(" ").joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }
    val location     = (upload.location ?: "Visakhapatnam, AP").split(" ").joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
    ) {
        // Top accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.TopCenter)
                .background(accentBrush)
        )

        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 14.dp)) {

            // ── Header row: avatar + title + company + tag ────────────
            Row(verticalAlignment = Alignment.Top) {

                // Circle avatar with single letter
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = adminJobFirstLetter(upload.jobType),
                        color = White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Work, null, tint = metaColor, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("RSR Consultancy", fontSize = 12.sp, color = metaColor)
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = metaColor, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(location, fontSize = 11.sp, color = metaColor)
                    }
                }

                // "Full Time" tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColors.first().copy(alpha = if (isDark) 0.25f else 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Full Time",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColors.first()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))
            Spacer(Modifier.height(10.dp))

            // ── Description preview ───────────────────────────────────
            Text(
                text = upload.description ?: "",
                fontSize = 13.sp,
                color = textPrimary.copy(alpha = 0.75f),
                maxLines = 2,
                lineHeight = 19.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            // ── Footer: date + views + kebab ──────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CalendarToday, null, tint = metaColor, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(upload.currentDate ?: "", fontSize = 11.sp, color = metaColor)

                Spacer(Modifier.width(14.dp))

                Icon(Icons.Default.RemoveRedEye, null, tint = metaColor, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("${upload.count} views", fontSize = 11.sp, color = metaColor)

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = onKebab,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = metaColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminMainScreenPreview() {
    RsrJobsTheme {
        val sampleUploads = listOf(
            Upload(
                id = "1",
                currentDate = "05 Dec 2026",
                jobType = "Android Developer",
                description = "Looking for an experienced Android developer with Jetpack Compose experience.",
                url = "",
                count = 12,
                createdAt = System.currentTimeMillis()
            ),
            Upload(
                id = "2",
                currentDate = "06 Dec 2026",
                jobType = "Flutter Developer",
                description = "Looking for a Flutter developer for cross-platform mobile app development.",
                url = "",
                count = 8,
                createdAt = System.currentTimeMillis() - 3600000
            )
        )
        val pagingData = PagingData.from(sampleUploads)
        val lazyPagingItems = flowOf(pagingData).collectAsLazyPagingItems()
        val snackbarHostState = remember { SnackbarHostState() }

        AdminMainScreenContent(
            navController = rememberNavController(),
            isShellTab = false,
            jobs = lazyPagingItems,
            isSeeding = false,
            snackbarHostState = snackbarHostState,
            onSeedMockData = {},
            onDeleteJob = {}
        )
    }
}
