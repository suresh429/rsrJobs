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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentAmber
import com.suresh.rsr.ui.theme.AccentOrange
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.CardDark2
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
    val uploads by viewModel.uploads.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    // Always derive from live list so view count stays in sync
    val selectedUpload = uploads.find { it.id == selectedId }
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
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.Login.route) }) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = White)
                    }
                }
            )

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f)
            ) {
                when {
                    isLoading && uploads.isEmpty() -> {
                        ShimmerJobList(isDark = isDark)
                    }
                    !isLoading && errorMessage != null && uploads.isEmpty() -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(errorMessage ?: "", color = TextSub, textAlign = TextAlign.Center,
                                fontSize = 15.sp, modifier = Modifier.padding(32.dp))
                        }
                    }
                    !isLoading && uploads.isEmpty() -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No Posts Added Today", color = TextSub, fontSize = 15.sp)
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp)
                        ) {
                            items(uploads.reversed()) { upload ->
                                JobCard(upload = upload, isDark = isDark, onClick = {
                                    viewModel.incrementViewCount(upload)
                                    selectedId = upload.id
                                    showBottomSheet = true
                                })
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
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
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
    val avatarBrush = Brush.linearGradient(listOf(RichNavy, BrightBlue))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .clickable { onClick() }
    ) {
        // Orange top accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(AccentOrange, AccentOrange.copy(alpha = 0.3f))))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp)) {

            // ── Header: avatar + title + date ──────────────────────────
            Row(verticalAlignment = Alignment.Top) {

                // Square letter avatar
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(avatarBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Job title
                    Text(
                        text = upload.jobType ?: "Job Opening",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    // Date below title
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = TextSub,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = upload.currentDate ?: "",
                            fontSize = 11.sp,
                            color = TextSub
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))
            Spacer(Modifier.height(10.dp))

            // ── Description ───────────────────────────────────────────
            Text(
                text = upload.description ?: "",
                fontSize = 13.sp,
                color = textPrimary.copy(alpha = 0.85f),
                maxLines = 2,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))
            Spacer(Modifier.height(10.dp))

            // ── Footer: views + CTA ───────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.RemoveRedEye,
                        contentDescription = null,
                        tint = TextSub,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${upload.count ?: "0"} views",
                        fontSize = 12.sp,
                        color = TextSub
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue)))
                        .clickable { onClick() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View Details",
                            color = White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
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
            Text("${upload.count ?: "0"} views", fontSize = 12.sp, color = AccentOrange)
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
