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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Shield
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
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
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
import com.suresh.rsr.ui.theme.SlateText
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    navController: NavController,
    viewModel: AdminViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val jobs = viewModel.jobs.collectAsLazyPagingItems()
    val isSeeding by viewModel.isSeeding.collectAsState()

    var showUploadSheet by rememberSaveable { mutableStateOf(false) }
    var editUpload by remember { mutableStateOf<Upload?>(null) }
    var kebabUpload by remember { mutableStateOf<Upload?>(null) }
    var uploadSheetWasOpen by remember { mutableStateOf(false) }

    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val kebabSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    // Refresh after delete.
    LaunchedEffect(Unit) {
        viewModel.jobDeleted.collect { jobs.refresh() }
    }

    // Refresh after seed completes.
    LaunchedEffect(Unit) {
        viewModel.seedDone.collect {
            jobs.refresh()
            snackbarHostState.showSnackbar("50 mock jobs added!")
        }
    }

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
                // ── Seed button (remove once pagination is verified) ──────────
                IconButton(
                    onClick = { viewModel.seedMockData() },
                    enabled = !isSeeding
                ) {
                    if (isSeeding) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = "Seed test data",
                            tint = White
                        )
                    }
                }
                // ─────────────────────────────────────────────────────────────
                IconButton(onClick = {
                    navController.navigate(NavRoutes.ServiceEnquiries.route)
                }) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Service Enquiries",
                        tint = White
                    )
                }
                IconButton(onClick = {
                    navController.navigate(NavRoutes.UserLeads.route)
                }) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Leads",
                        tint = White
                    )
                }
                IconButton(onClick = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.AdminMain.route) { inclusive = true }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout",
                        tint = White
                    )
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
                    Text(
                        text = "No Posts Added",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        color = SlateText,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(
                            start = 8.dp,
                            end = 8.dp,
                            top = 8.dp,
                            bottom = 88.dp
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

            // Gradient FAB
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .size(56.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(AppGradients.fabBrush(isDark))
                    .clickable { editUpload = null; showUploadSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Post",
                    tint = White,
                    modifier = Modifier.size(24.dp)
                )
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
                    kebabUpload?.id?.let { id -> viewModel.deleteJob(id) }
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
    listOf(Color(0xFF1B3A6B), Color(0xFF1A73E8)),
    listOf(Color(0xFFFF6B2B), Color(0xFFFF9A5C)),
    listOf(Color(0xFF1B6B3A), Color(0xFF34A853)),
    listOf(Color(0xFF6B1B6B), Color(0xFFAB47BC)),
    listOf(Color(0xFF6B1B1B), Color(0xFFE53935)),
    listOf(Color(0xFF1B5A6B), Color(0xFF00ACC1)),
    listOf(Color(0xFF4A3A1B), Color(0xFFFFA726)),
)

private fun adminAvatarBrushFor(title: String?) =
    adminAvatarGradients[(title?.hashCode()?.let { Math.abs(it) } ?: 0) % adminAvatarGradients.size]

private fun adminJobInitials(title: String?): String {
    if (title.isNullOrBlank()) return "JB"
    val words = title.trim().split("\\s+".toRegex())
    return if (words.size >= 2)
        "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
    else
        title.take(2).uppercase()
}

@Composable
fun AdminJobCard(upload: Upload, isDark: Boolean, onKebab: () -> Unit) {
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val cardBg       = if (isDark) CardDark1 else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val initials     = adminJobInitials(upload.jobType)
    val avatarColors = adminAvatarBrushFor(upload.jobType)
    val avatarBrush  = Brush.linearGradient(avatarColors)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
    ) {
        // Left accent bar — matches avatar gradient
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .background(Brush.verticalGradient(avatarColors))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 10.dp)) {

            // ── Header: avatar + title + kebab ───────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {

                // Square letter avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(avatarBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Job title
                    Text(
                        text = upload.jobType ?: "Job Opening",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Date + Views pills side by side
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(40.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF1B3A6B), Color(0xFF1A73E8))))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarToday, null, tint = White, modifier = Modifier.size(8.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(upload.currentDate ?: "", fontSize = 8.sp, color = White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(40.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFF6B2B), Color(0xFFFF9A5C))))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.RemoveRedEye, null, tint = White, modifier = Modifier.size(8.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${upload.count} views", fontSize = 8.sp, color = White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Kebab icon
                IconButton(onClick = onKebab) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)
                    .height(0.8.dp)
                    .background(dividerColor)
            )
            Spacer(Modifier.height(8.dp))

            // ── Description ───────────────────────────────────────────
            Text(
                text = upload.description ?: "",
                fontSize = 12.sp,
                color = textPrimary.copy(alpha = 0.85f),
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
    }
}
