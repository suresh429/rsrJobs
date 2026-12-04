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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.ui.admin.upload.UploadSheetContent
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentOrange
import com.suresh.rsr.ui.theme.Amber400
import com.suresh.rsr.ui.theme.AmberDark
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.Blue500
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DarkText
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.Navy900
import com.suresh.rsr.ui.theme.Orange500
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
    val uploads by viewModel.uploads.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showUploadSheet by rememberSaveable { mutableStateOf(false) }
    val uploadSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "ADMIN",
            isDark = isDark,
            actions = {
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
                isLoading && uploads.isEmpty() -> {
                    ShimmerJobList(isDark = isDark)
                }
                uploads.isEmpty() -> {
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
                        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 88.dp
                        )
                    ) {
                        items(uploads.reversed()) { upload ->
                            AdminJobCard(
                                upload = upload,
                                isDark = isDark,
                                onDelete = { viewModel.deleteUpload(upload) }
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
                    .clickable { showUploadSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Post",
                    tint = White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }

    if (showUploadSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUploadSheet = false },
            sheetState = uploadSheetState,
            containerColor = if (isDark) com.suresh.rsr.ui.theme.CardDark1 else com.suresh.rsr.ui.theme.White
        ) {
            UploadSheetContent(onDismiss = { showUploadSheet = false })
        }
    }
}

private fun adminJobInitials(title: String?): String {
    if (title.isNullOrBlank()) return "JB"
    val words = title.trim().split("\\s+".toRegex())
    return if (words.size >= 2)
        "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
    else
        title.take(2).uppercase()
}

@Composable
fun AdminJobCard(upload: Upload, isDark: Boolean, onDelete: () -> Unit) {
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val cardBg       = if (isDark) CardDark1 else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val initials     = adminJobInitials(upload.jobType)
    val avatarBrush  = Brush.linearGradient(listOf(RichNavy, BrightBlue))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
    ) {
        // Orange top accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(AccentOrange, AccentOrange.copy(alpha = 0.3f))))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 18.dp, bottom = 14.dp)) {

            // ── Header: avatar + title + delete ───────────────────────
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

                // Delete button
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = com.suresh.rsr.ui.theme.Red500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)
                    .height(0.8.dp)
                    .background(dividerColor)
            )
            Spacer(Modifier.height(10.dp))

            // ── Description ───────────────────────────────────────────
            Text(
                text = upload.description ?: "",
                fontSize = 13.sp,
                color = textPrimary.copy(alpha = 0.85f),
                maxLines = 2,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp)
            )

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)
                    .height(0.8.dp)
                    .background(dividerColor)
            )
            Spacer(Modifier.height(10.dp))

            // ── Footer: views ─────────────────────────────────────────
            Row(
                modifier = Modifier.padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.RemoveRedEye,
                    contentDescription = null,
                    tint = if (isDark) AmberDark else Orange500,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${upload.count ?: "0"} views",
                    fontSize = 12.sp,
                    color = if (isDark) AmberDark else Orange500,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
