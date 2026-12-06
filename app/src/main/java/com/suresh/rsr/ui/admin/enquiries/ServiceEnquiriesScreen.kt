package com.suresh.rsr.ui.admin.enquiries

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.suresh.rsr.data.model.ServiceEnquiry
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ServiceEnquiriesScreen(
    navController: NavController,
    viewModel: ServiceEnquiriesViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val enquiries by viewModel.enquiries.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "Service Enquiries",
            isDark = isDark,
            showLogo = true,
            onBackClick = { navController.popBackStack() },
            actions = {
                IconButton(onClick = { viewModel.load() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = White)
                }
            }
        )

        Box(modifier = Modifier.weight(1f)) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF1A73E8)
                    )
                }
                enquiries.isEmpty() -> {
                    Text(
                        text = "No enquiries yet",
                        modifier = Modifier.align(Alignment.Center),
                        color = TextSub,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            start = 12.dp, end = 12.dp, top = 10.dp, bottom = 20.dp
                        )
                    ) {
                        items(enquiries, key = { it.id ?: it.createdAt.toString() }) { enquiry ->
                            EnquiryCard(
                                enquiry = enquiry,
                                isDark = isDark,
                                onDelete = { enquiry.id?.let { viewModel.delete(it) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnquiryCard(enquiry: ServiceEnquiry, isDark: Boolean, onDelete: () -> Unit) {
    val cardBg = if (isDark) CardDark1 else White
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val divider = if (isDark) DividerDark else DividerLight
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(Date(enquiry.createdAt))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
    ) {
        // Top accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.TopCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))
                    )
                )
        )

        Column(modifier = Modifier.padding(14.dp)) {

            // Subject + delete
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A73E8).copy(alpha = if (isDark) 0.25f else 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Shield, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = enquiry.subject,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF90CAFF) else RichNavy,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(dateStr, fontSize = 10.sp, color = TextSub)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null, tint = Color(0xFFE53935), modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(divider))
            Spacer(Modifier.height(10.dp))

            // Contact info
            InfoRow(Icons.Default.Person, enquiry.name, textPrimary)
            Spacer(Modifier.height(4.dp))
            InfoRow(Icons.Default.Email, enquiry.email, textPrimary)
            Spacer(Modifier.height(4.dp))
            InfoRow(Icons.Default.Phone, enquiry.phone, textPrimary)

            if (enquiry.message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(divider))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = enquiry.message,
                    fontSize = 13.sp,
                    color = textPrimary.copy(alpha = 0.8f),
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = TextSub, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(value, fontSize = 13.sp, color = textColor)
    }
}
