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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.services.ServicesViewModel
import com.suresh.rsr.ui.theme.Blue500
import com.suresh.rsr.ui.theme.Navy900
import com.suresh.rsr.ui.theme.Slate700
import com.suresh.rsr.ui.theme.White
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel(),
    enquiryViewModel: ServicesViewModel = viewModel()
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

    // Enquiry sheet state
    var showEnquirySheet by remember { mutableStateOf(false) }
    var enquirySubject by remember { mutableStateOf("") }
    val enquirySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isSubmitting by enquiryViewModel.isSubmitting.collectAsState()

    LaunchedEffect(Unit) {
        enquiryViewModel.submitSuccess.collect {
            showEnquirySheet = false
            snackbarHostState.showSnackbar("Enquiry sent successfully!")
        }
    }
    LaunchedEffect(Unit) {
        enquiryViewModel.submitError.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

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
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(
                                start = 8.dp,
                                end = 8.dp,
                                top = 8.dp,
                                bottom = 80.dp  // clears the FAB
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
            JobDetailSheet(
                upload = selectedUpload!!,
                isDark = isDark,
                onEnquiry = {
                    showBottomSheet = false
                    enquirySubject = selectedUpload?.jobType ?: ""
                    showEnquirySheet = true
                }
            )
        }
    }

    if (showEnquirySheet) {
        ModalBottomSheet(
            onDismissRequest = { showEnquirySheet = false },
            sheetState = enquirySheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            JobEnquiryForm(
                subject = enquirySubject,
                isDark = isDark,
                isSubmitting = isSubmitting,
                onSubmit = { name, email, phone, message ->
                    enquiryViewModel.submitEnquiry(name, email, phone, enquirySubject, message)
                }
            )
        }
    }
}

private val avatarGradients = listOf(
    listOf(Color(0xFF1A73E8), Color(0xFF0D47A1)),
    listOf(Color(0xFFFF6B2B), Color(0xFFE65100)),
    listOf(Color(0xFF34A853), Color(0xFF1B6B3A)),
    listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A)),
    listOf(Color(0xFFE53935), Color(0xFFB71C1C)),
    listOf(Color(0xFF00ACC1), Color(0xFF006064)),
    listOf(Color(0xFFFFA726), Color(0xFFE65100)),
)

private fun avatarColorsFor(title: String?): List<Color> {
    val index = (title?.hashCode()?.let { Math.abs(it) } ?: 0) % avatarGradients.size
    return avatarGradients[index]
}

private fun jobFirstLetter(title: String?): String {
    if (title.isNullOrBlank()) return "J"
    return title.trim().first().uppercaseChar().toString()
}

@Composable
fun JobCard(upload: Upload, isDark: Boolean, onClick: () -> Unit) {
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val cardBg       = if (isDark) CardDark1 else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val metaColor    = if (isDark) TextSub else Color(0xFF78909C)
    val accentColors = avatarColorsFor(upload.jobType)
    val accentBrush  = Brush.linearGradient(accentColors)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .clickable { onClick() }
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

            // ── Header row: avatar + title + company ──────────────────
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
                        text = jobFirstLetter(upload.jobType),
                        color = White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = upload.jobType ?: "Job Opening",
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
                        Text("Visakhapatnam, AP", fontSize = 11.sp, color = metaColor)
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

            // ── Footer: date + views + View Details ───────────────────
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentBrush)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("View Details", fontSize = 11.sp, color = White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(3.dp))
                    Icon(Icons.Default.ArrowForward, null, tint = White, modifier = Modifier.size(11.dp))
                }
            }
        }
    }
}

@Composable
fun JobDetailSheet(upload: Upload, isDark: Boolean, onEnquiry: () -> Unit) {
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val dividerColor = if (isDark) DividerDark else DividerLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Text(
            text = upload.jobType ?: "Job Opening",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) TextOnDark else RichNavy
        )

        Spacer(Modifier.height(12.dp))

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

        Spacer(Modifier.height(20.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(dividerColor))
        Spacer(Modifier.height(16.dp))

        // Enquiry button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))
                    )
                )
                .clickable { onEnquiry() },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Send, contentDescription = null, tint = White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Send Enquiry", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun JobEnquiryForm(
    subject: String,
    isDark: Boolean,
    isSubmitting: Boolean,
    onSubmit: (name: String, email: String, phone: String, message: String) -> Unit
) {
    var name    by rememberSaveable { mutableStateOf("") }
    var email   by rememberSaveable { mutableStateOf("") }
    var phone   by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }

    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor   = if (isDark) Slate700 else White,
        unfocusedContainerColor = if (isDark) Slate700 else White,
        focusedBorderColor      = if (isDark) Blue500 else Navy900,
        unfocusedBorderColor    = if (isDark) Blue500.copy(alpha = 0.5f) else Navy900.copy(alpha = 0.4f),
        focusedLabelColor       = if (isDark) Blue500 else Navy900,
        unfocusedLabelColor     = if (isDark) Blue500.copy(alpha = 0.7f) else Navy900.copy(alpha = 0.6f),
        disabledContainerColor  = if (isDark) Slate700.copy(alpha = 0.6f) else Color(0xFFF5F5F5),
        disabledBorderColor     = if (isDark) Blue500.copy(alpha = 0.3f) else Navy900.copy(alpha = 0.2f),
        disabledLabelColor      = TextSub,
        disabledTextColor       = textPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Send Enquiry",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Text(
            text = subject,
            fontSize = 13.sp,
            color = Color(0xFF1A73E8),
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(4.dp))

        // Subject (read-only)
        OutlinedTextField(
            value = subject,
            onValueChange = {},
            label = { Text("Service / Subject") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            singleLine = true,
            colors = fieldColors
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = fieldColors
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Mobile Number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = fieldColors
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            maxLines = 4,
            colors = fieldColors
        )

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFE53935), Color(0xFFB71C1C)))
                )
                .clickable(enabled = !isSubmitting) {
                    onSubmit(name, email, phone, message)
                },
            contentAlignment = Alignment.Center
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Send, null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("SEND ENQUIRY", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = White)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
