package com.suresh.rsr.ui.admin.leads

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.data.model.UserLeads
import com.suresh.rsr.ui.components.EmptyStateBox
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.Amber400
import com.suresh.rsr.ui.theme.AmberDark
import com.suresh.rsr.ui.theme.Blue500
import com.suresh.rsr.ui.theme.DarkText
import com.suresh.rsr.ui.theme.Navy900
import com.suresh.rsr.ui.theme.Orange500
import com.suresh.rsr.ui.theme.OrangeDark
import com.suresh.rsr.ui.theme.Slate700
import com.suresh.rsr.ui.theme.SlateText

@Composable
fun UserLeadsScreen(
    navController: NavController,
    viewModel: UserLeadsViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val leads by viewModel.leads.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedLead by remember { mutableStateOf<UserLeads?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "User Leads",
            isDark = isDark,
            onBackClick = { navController.popBackStack() }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            when {
                isLoading && leads.isEmpty() -> ShimmerLeadList(isDark)
                leads.isEmpty() -> {
                    EmptyStateBox(
                        icon = Icons.Default.Person,
                        title = "No Leads Found",
                        subtitle = "Job applications submitted by users\nwill appear here."
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        items(leads) { lead ->
                            LeadCard(lead = lead, isDark = isDark, onClick = { selectedLead = lead })
                        }
                    }
                }
            }
        }
    }

    selectedLead?.let { lead ->
        LeadDialog(
            lead = lead,
            isDark = isDark,
            onDismiss = { selectedLead = null },
            onReview = { reviewMsg ->
                val updated = lead.copy(reviewMsg = reviewMsg)
                viewModel.updateLead(updated)
                selectedLead = null
            },
            onDelete = {
                lead.id?.let { viewModel.deleteLead(it) }
                selectedLead = null
            }
        )
    }
}

@Composable
private fun shimmerBrush(isDark: Boolean): Brush {
    val base    = if (isDark) Color(0xFF1A2A4A) else Color(0xFFE8ECF4)
    val shimmer = if (isDark) Color(0xFF2A3F6A) else Color(0xFFF5F7FC)
    val t by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -600f, targetValue = 600f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "x"
    )
    return Brush.linearGradient(listOf(base, shimmer, base), Offset(t, 0f), Offset(t + 600f, 0f))
}

@Composable
private fun ShimmerLeadCard(isDark: Boolean) {
    val brush = shimmerBrush(isDark)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(AppGradients.cardBrush(isDark))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(brush))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth(0.5f).height(14.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.width(80.dp).height(18.dp).clip(RoundedCornerShape(6.dp)).background(brush))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth(0.4f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                Spacer(Modifier.height(5.dp))
                Box(Modifier.fillMaxWidth(0.55f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                Spacer(Modifier.height(5.dp))
                Box(Modifier.fillMaxWidth(0.6f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(brush))
            }
        }
    }
}

@Composable
private fun ShimmerLeadList(isDark: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(12.dp),
        userScrollEnabled = false
    ) {
        items(6) { ShimmerLeadCard(isDark) }
    }
}

@Composable
fun LeadCard(lead: UserLeads, isDark: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(AppGradients.cardBrush(isDark))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDark) OrangeDark.copy(alpha = 0.2f)
                        else Orange500.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isDark) AmberDark else Orange500,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.name ?: "Unknown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isDark) DarkText else Navy900
                )
                Spacer(modifier = Modifier.height(2.dp))

                // Job type badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AppGradients.badgeBrush(isDark))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = lead.jobType ?: "",
                        fontSize = 11.sp,
                        color = com.suresh.rsr.ui.theme.White,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lead.date ?: "",
                    fontSize = 12.sp,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Phone: ${lead.phone ?: ""}",
                    fontSize = 12.sp,
                    color = SlateText
                )
                Text(
                    text = "Email: ${lead.email ?: ""}",
                    fontSize = 12.sp,
                    color = SlateText
                )
                if (!lead.reviewMsg.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Review: ${lead.reviewMsg}",
                        fontSize = 12.sp,
                        color = if (isDark) Amber400 else Orange500
                    )
                }
            }
        }
    }
}

@Composable
fun LeadDialog(
    lead: UserLeads,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onReview: (String) -> Unit,
    onDelete: () -> Unit
) {
    var reviewMsg by rememberSaveable { mutableStateOf(lead.reviewMsg ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) com.suresh.rsr.ui.theme.Slate800 else com.suresh.rsr.ui.theme.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Review / Delete",
                fontWeight = FontWeight.Bold,
                color = if (isDark) DarkText else Navy900
            )
        },
        text = {
            Column {
                Text(
                    text = "Name: ${lead.name ?: ""}",
                    fontSize = 13.sp,
                    color = SlateText
                )
                Text(
                    text = "Job Type: ${lead.jobType ?: ""}",
                    fontSize = 13.sp,
                    color = SlateText
                )
                Text(
                    text = "Phone: ${lead.phone ?: ""}",
                    fontSize = 13.sp,
                    color = SlateText
                )
                Text(
                    text = "Email: ${lead.email ?: ""}",
                    fontSize = 13.sp,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = reviewMsg,
                    onValueChange = { reviewMsg = it },
                    label = { Text("Review Message") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = appFieldColors(isDark)
                )
            }
        },
        confirmButton = {
            Row {
                GradientButton(
                    text = "Delete",
                    brush = AppGradients.dangerBrush(isDark),
                    onClick = { onDelete() },
                    modifier = Modifier.width(100.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                GradientButton(
                    text = "Review",
                    brush = AppGradients.ctaButtonBrush(isDark),
                    onClick = {
                        if (reviewMsg.isNotBlank()) {
                            onReview(reviewMsg)
                        }
                    },
                    modifier = Modifier.width(100.dp)
                )
            }
        },
        dismissButton = {
            GradientButton(
                text = "Cancel",
                brush = AppGradients.appBarBrush(isDark),
                onClick = onDismiss,
                modifier = Modifier.width(100.dp)
            )
        }
    )
}
