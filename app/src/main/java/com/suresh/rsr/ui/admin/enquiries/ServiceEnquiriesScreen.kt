package com.suresh.rsr.ui.admin.enquiries

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.data.model.ServiceEnquiry
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.ShimmerJobList
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
fun ServiceEnquiriesScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    scrollToTopTrigger: Int = 0,
    viewModel: ServiceEnquiriesViewModel? = null
) {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    val isDark = isSystemInDarkTheme()
    val vm: ServiceEnquiriesViewModel? = if (isPreview) null else viewModel()
    val enquiries = if (isPreview) emptyList() else vm!!.enquiries.collectAsState().value
    val isLoading = if (isPreview) false else vm!!.isLoading.collectAsState().value
    val error     = if (isPreview) null else vm!!.error.collectAsState().value
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    androidx.compose.runtime.LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.scrollToItem(0)
    }

    // Group enquiries by service subject
    val grouped = enquiries.groupBy { it.subject }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(com.suresh.rsr.ui.theme.AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "Enquiries",
            isDark = isDark,
            showLogo = true,
            onBackClick = if (isShellTab) null else ({ navController.popBackStack() }),
            actions = {
                IconButton(onClick = { if (!isPreview) vm?.load() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = White)
                }
            }
        )

        Box(modifier = Modifier.weight(1f)) {
            when {
                isLoading -> ShimmerJobList(isDark = isDark)

                error != null -> {
                    EmptyStateBox(
                        icon = Icons.Default.Shield,
                        title = "Unable to Load Enquiries",
                        subtitle = "Something went wrong while fetching data.\nTap refresh to try again.",
                        iconTint = Color(0xFFE53935),
                        iconBg = Color(0xFFE53935).copy(alpha = 0.1f)
                    )
                }

                enquiries.isEmpty() -> {
                    EmptyStateBox(
                        icon = Icons.Default.Shield,
                        title = "No Enquiries Yet",
                        subtitle = "Service enquiries submitted by users\nwill appear here."
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(
                            start = 12.dp, end = 12.dp, top = 10.dp, bottom = 100.dp
                        )
                    ) {
                        items(grouped.entries.toList(), key = { it.key }) { (subject, users) ->
                            ServiceGroupCard(
                                subject = subject,
                                users = users,
                                isDark = isDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceGroupCard(
    subject: String,
    users: List<ServiceEnquiry>,
    isDark: Boolean
) {
    val cardBg  = if (isDark) CardDark1 else White
    val divider = if (isDark) DividerDark else DividerLight
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
    ) {
        // Top accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.TopCenter)
                .background(Brush.horizontalGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))))
        )

        Column {
            // ── Service header row (always visible, tap to expand) ────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shield icon badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A73E8).copy(alpha = if (isDark) 0.25f else 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF1A73E8),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF90CAFF) else RichNavy,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    // User count badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (users.size > 1) Color(0xFFE53935).copy(alpha = 0.12f)
                                else Color(0xFF1A73E8).copy(alpha = 0.1f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${users.size} ${if (users.size == 1) "enquiry" else "enquiries"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (users.size > 1) Color(0xFFE53935) else Color(0xFF1A73E8)
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                                  else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSub,
                    modifier = Modifier.size(22.dp)
                )
            }

            // ── Expandable user list ──────────────────────────────────
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.8.dp)
                            .background(divider)
                    )
                    users.forEachIndexed { index, enquiry ->
                        UserEnquiryRow(
                            enquiry = enquiry,
                            isDark = isDark,
                            textPrimary = textPrimary
                        )
                        if (index < users.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .height(0.8.dp)
                                    .background(divider)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserEnquiryRow(
    enquiry: ServiceEnquiry,
    isDark: Boolean,
    textPrimary: Color
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Name initial circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = enquiry.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                color = White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = enquiry.name.ifBlank { "Unknown" },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textPrimary
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = enquiry.phone.ifBlank { "—" },
                fontSize = 12.sp,
                color = TextSub
            )
            if (enquiry.message.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = enquiry.message,
                    fontSize = 11.sp,
                    color = TextSub,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        // Call button
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A))))
                .clickable {
                    if (enquiry.phone.isNotBlank()) {
                        context.startActivity(
                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${enquiry.phone}"))
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Phone,
                contentDescription = "Call",
                tint = White,
                modifier = Modifier.size(18.dp)
            )
        }

    }
}
