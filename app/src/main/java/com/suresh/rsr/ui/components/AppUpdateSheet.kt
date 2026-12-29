package com.suresh.rsr.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateSheet(
    onDismiss: () -> Unit,
    isMandatory: Boolean = false,
    latestVersionCode: Int = 0
) {
    val isDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isMandatory }
    )

    BackHandler(enabled = isMandatory) {}

    ModalBottomSheet(
        onDismissRequest = { if (!isMandatory) onDismiss() },
        sheetState = sheetState,
        containerColor = if (isDark) CardDark1 else White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Update icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(AppGradients.fabBrush(isDark)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "New Version Available!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextOnDark else TextOnLight
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isMandatory)
                    "This update is required to continue using RSR Jobs. Please update now."
                else
                    "A new version of RSR Jobs is available. Update now for the latest features and improvements.",
                fontSize = 14.sp,
                color = TextSub,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(20.dp))

            // Buttons row
            Row(modifier = Modifier.fillMaxWidth()) {
                if (!isMandatory) {
                    // Later button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF1E3060) else Color(0xFFF0F0F0))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Later",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSub
                        )
                    }

                    Spacer(Modifier.width(12.dp))
                }

                // Update Now button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppGradients.fabBrush(isDark))
                        .clickable {
                            val appId = "com.suresh.rsr"
                            // market:// opens Play Store app directly; fallback to https
                            val marketIntent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("market://details?id=$appId")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            val webIntent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://play.google.com/store/apps/details?id=$appId")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            try {
                                context.startActivity(marketIntent)
                            } catch (_: Exception) {
                                try {
                                    context.startActivity(webIntent)
                                } catch (_: Exception) { /* no browser available */ }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Update Now",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }
        }
    }
}
