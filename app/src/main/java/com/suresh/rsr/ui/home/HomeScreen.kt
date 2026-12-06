package com.suresh.rsr.ui.home

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.PaginationFooter
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentOrange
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val jobs = viewModel.jobs.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Store the full Upload object so the detail sheet shows correct data after view-count bump.
    var selectedUpload by remember { mutableStateOf<Upload?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    var doubleBackToExitPressedOnce by remember { mutableStateOf(false) }

    BackHandler {
        if (doubleBackToExitPressedOnce) {
            android.os.Process.killProcess(android.os.Process.myPid())
        } else {
            doubleBackToExitPressedOnce = true
            scope.launch {
                snackbarHostState.showSnackbar("Press BACK again to exit")
                delay(2000)
                doubleBackToExitPressedOnce = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            GradientTopBar(
                title = "RSR Jobs",
                isDark = isDark,
                showLogo = true,
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.Login.route) }) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = White)
                    }
                }
            )

            PullToRefreshBox(
                isRefreshing = jobs.loadState.refresh is LoadState.Loading,
                onRefresh = { jobs.refresh() },
                modifier = Modifier.weight(1f)
            ) {
                when {
                    jobs.loadState.refresh is LoadState.Loading && jobs.itemCount == 0 -> {
                        ShimmerJobList(isDark = isDark)
                    }
                    jobs.loadState.refresh is LoadState.Error && jobs.itemCount == 0 -> {
                        val error = (jobs.loadState.refresh as LoadState.Error).error
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = error.message ?: "Failed to load jobs",
                                color = TextSub,
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(32.dp)
                            )
                        }
                    }
                    jobs.loadState.refresh is LoadState.NotLoading && jobs.itemCount == 0 -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No Posts Added Today", color = TextSub, fontSize = 15.sp)
                        }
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
                                bottom = 90.dp
                            )
                        ) {
                            items(
                                count = jobs.itemCount,
                                key = { index -> jobs.peek(index)?.id ?: index }
                            ) { index ->
                                val upload = jobs[index]
                                if (upload != null) {
                                    JobCard(upload = upload, isDark = isDark, onClick = {
                                        viewModel.incrementViewCount(upload)
                                        // Optimistically show +1 in the detail sheet.
                                        selectedUpload = upload.copy(count = upload.count + 1)
                                        showBottomSheet = true
                                    })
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
            }
        }

        // Gradient FAB
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp)
                .size(58.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(AppGradients.fabBrush(isDark))
                .clickable {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:7702959468") }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Phone, contentDescription = "Call", tint = White, modifier = Modifier.size(26.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    if (showBottomSheet && selectedUpload != null) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            JobDetailSheet(upload = selectedUpload!!, isDark = isDark)
        }
    }
}

private val avatarGradients = listOf(
    listOf(Color(0xFF1B3A6B), Color(0xFF1A73E8)), // navy → blue
    listOf(Color(0xFFFF6B2B), Color(0xFFFF9A5C)), // orange → amber
    listOf(Color(0xFF1B6B3A), Color(0xFF34A853)), // dark green → green
    listOf(Color(0xFF6B1B6B), Color(0xFFAB47BC)), // purple → violet
    listOf(Color(0xFF6B1B1B), Color(0xFFE53935)), // dark red → red
    listOf(Color(0xFF1B5A6B), Color(0xFF00ACC1)), // teal dark → teal
    listOf(Color(0xFF4A3A1B), Color(0xFFFFA726)), // brown → amber
)

private fun avatarBrushFor(title: String?): List<Color> {
    val index = (title?.hashCode()?.let { Math.abs(it) } ?: 0) % avatarGradients.size
    return avatarGradients[index]
}

private fun jobInitials(title: String?): String {
    if (title.isNullOrBlank()) return "JB"
    val words = title.trim().split("\\s+".toRegex())
    return if (words.size >= 2)
        "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
    else
        title.take(2).uppercase()
}

@Composable
fun JobCard(upload: Upload, isDark: Boolean, onClick: () -> Unit) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val cardBg      = if (isDark) CardDark1 else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val initials    = jobInitials(upload.jobType)
    val avatarBrush = Brush.linearGradient(avatarBrushFor(upload.jobType))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(cardBg)
            .clickable { onClick() }
    ) {
        // Left accent bar — matches avatar gradient
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .background(Brush.verticalGradient(avatarBrushFor(upload.jobType)))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)) {

            // ── Header: avatar + title + date ──────────────────────────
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
            }

            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))
            Spacer(Modifier.height(8.dp))

            // ── Description + view more ───────────────────────────────
            Text(
                text = buildAnnotatedString {
                    val desc = upload.description ?: ""
                    append(desc)
                    append("  ")
                    withStyle(SpanStyle(
                        color = if (isDark) ElectricBlue else RichNavy,
                        fontWeight = FontWeight.SemiBold
                    )) { append("view more") }
                },
                fontSize = 12.sp,
                color = textPrimary.copy(alpha = 0.85f),
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun JobDetailSheet(upload: Upload, isDark: Boolean) {
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val dividerColor = if (isDark) DividerDark else DividerLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Job title
        Text(
            text = upload.jobType ?: "Job Opening",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) TextOnDark else RichNavy
        )

        Spacer(Modifier.height(12.dp))

        // Date row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, null, tint = TextSub, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("Posted on: ${upload.currentDate ?: ""}", fontSize = 12.sp, color = TextSub)
            Spacer(Modifier.width(16.dp))
            Icon(Icons.Default.RemoveRedEye, null, tint = AccentOrange, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("${upload.count} views", fontSize = 12.sp, color = AccentOrange)
        }

        Spacer(Modifier.height(14.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(dividerColor))
        Spacer(Modifier.height(14.dp))

        Text("Job Description", fontSize = 13.sp, color = TextSub, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        Text(
            text = upload.description ?: "",
            fontSize = 15.sp,
            color = textPrimary,
            lineHeight = 24.sp
        )

        Spacer(Modifier.height(28.dp))
    }
}
