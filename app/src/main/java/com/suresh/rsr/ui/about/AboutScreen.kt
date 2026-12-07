package com.suresh.rsr.ui.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suresh.rsr.R
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.theme.AccentAmber
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import androidx.navigation.NavController
import com.suresh.rsr.ui.navigation.NavRoutes

// ── Hardcoded company data ────────────────────────────────────────────────────
private const val PHONE          = "7702959468"
private const val PHONE_DISPLAY  = "077029 59468"
private const val WEBSITE        = "https://www.securityservicesvizag.com/"
private const val ADDRESS        = "CMR Rd, Jagadamba Centre, Jagadamba Junction, Visakhapatnam, Andhra Pradesh 530020"
private const val WHATSAPP_NUM   = "917702959468"
private const val MAPS_QUERY     = "RSR+Consultancy+Jagadamba+Junction+Visakhapatnam"

private val hoursData = listOf(
    "Monday"    to "10:30 AM – 7:00 PM",
    "Tuesday"   to "10:30 AM – 7:00 PM",
    "Wednesday" to "10:30 AM – 7:00 PM",
    "Thursday"  to "10:30 AM – 7:00 PM",
    "Friday"    to "10:30 AM – 7:00 PM",
    "Saturday"  to "10:30 AM – 7:00 PM",
    "Sunday"    to "Closed"
)

@Composable
fun AboutScreen(navController: NavController? = null, scrollToTopTrigger: Int = 0) {
    val isDark   = isSystemInDarkTheme()
    val context  = LocalContext.current
    val cardBg   = if (isDark) CardDark1 else White
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val divider  = if (isDark) DividerDark else DividerLight
    val scrollState = rememberScrollState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) scrollState.animateScrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "About Us", isDark = isDark, showLogo = true,
            actions = {
                if (navController != null) {
                    IconButton(onClick = { navController.navigate(NavRoutes.Login.route) }) {
                        Icon(Icons.Default.ManageAccounts, contentDescription = "Admin", tint = White)
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── Hero card ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(5.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "RSR Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "RSR Consultancy",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            // Star rating row
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(4) {
                                    Icon(Icons.Default.Star, null,
                                        tint = AccentAmber, modifier = Modifier.size(14.dp))
                                }
                                Icon(Icons.Default.Star, null,
                                    tint = AccentAmber.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("4.8", fontSize = 12.sp,
                                    color = AccentAmber, fontWeight = FontWeight.Bold)
                                Text(" · 11 Google reviews", fontSize = 11.sp, color = TextSub)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Security & Cleaning Services · Visakhapatnam",
                                fontSize = 11.sp,
                                color = TextSub
                            )
                        }
                    }
                }
            }

            // ── Action buttons ───────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(5.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ActionButton(
                        icon = Icons.Default.Phone,
                        label = "Call",
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))
                        ),
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE"))
                            )
                        }
                    )
                    ActionButton(
                        icon = Icons.Default.Navigation,
                        label = "Directions",
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF34A853), Color(0xFF1B6B3A))
                        ),
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://maps.google.com/maps?q=$MAPS_QUERY"))
                            )
                        }
                    )
                    ActionButton(
                        icon = Icons.Default.Language,
                        label = "Website",
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFF6B2B), Color(0xFFE65100))
                        ),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(WEBSITE))
                            intent.setPackage("com.android.chrome")
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                intent.setPackage(null)
                                context.startActivity(intent)
                            }
                        }
                    )
                    ActionButton(
                        icon = Icons.Default.Chat,
                        label = "WhatsApp",
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF25D366), Color(0xFF128C7E))
                        ),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://api.whatsapp.com/send?phone=$WHATSAPP_NUM"))
                            try {
                                intent.setPackage("com.whatsapp")
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                intent.setPackage(null)
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }

            // ── Address card ─────────────────────────────────────────
            InfoCard(
                icon = Icons.Default.LocationOn,
                iconBrush = Brush.verticalGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))),
                title = "Address",
                isDark = isDark,
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://maps.google.com/maps?q=$MAPS_QUERY"))
                    )
                }
            ) {
                Text(text = ADDRESS, fontSize = 13.sp, color = TextSub, lineHeight = 20.sp)
            }

            // ── Phone card ───────────────────────────────────────────
            InfoCard(
                icon = Icons.Default.Phone,
                iconBrush = Brush.verticalGradient(listOf(Color(0xFF34A853), Color(0xFF1B6B3A))),
                title = "Phone",
                isDark = isDark,
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE"))
                    )
                }
            ) {
                Text(text = PHONE_DISPLAY, fontSize = 14.sp,
                    color = TextSub, fontWeight = FontWeight.Medium)
                Text(text = "Tap to call", fontSize = 11.sp, color = TextSub.copy(alpha = 0.6f))
            }

            // ── Hours card ───────────────────────────────────────────
            InfoCard(
                icon = Icons.Default.AccessTime,
                iconBrush = Brush.verticalGradient(listOf(Color(0xFFFF6B2B), Color(0xFFE65100))),
                title = "Business Hours",
                isDark = isDark
            ) {
                hoursData.forEachIndexed { index, (day: String, hours: String) ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(divider)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = day, fontSize = 12.sp,
                            color = if (isDark) TextOnDark else TextOnLight)
                        Text(
                            text = hours,
                            fontSize = 12.sp,
                            color = if (hours == "Closed") Color(0xFFE53935) else TextSub,
                            fontWeight = if (hours == "Closed") FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // ── Website card ─────────────────────────────────────────
            InfoCard(
                icon = Icons.Default.Language,
                iconBrush = Brush.verticalGradient(listOf(Color(0xFF6B1B6B), Color(0xFFAB47BC))),
                title = "Website",
                isDark = isDark,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(WEBSITE))
                    intent.setPackage("com.android.chrome")
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        intent.setPackage(null)
                        context.startActivity(intent)
                    }
                }
            ) {
                Text(
                    text = "www.securityservicesvizag.com",
                    fontSize = 13.sp,
                    color = Color(0xFF1A73E8),
                    fontWeight = FontWeight.Medium
                )
                Text(text = "Opens in Chrome", fontSize = 11.sp,
                    color = TextSub.copy(alpha = 0.6f))
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    brush: Brush,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(brush),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label,
                tint = White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(text = label, fontSize = 11.sp, color = TextSub, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    iconBrush: Brush,
    title: String,
    isDark: Boolean,
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val cardBg = if (isDark) CardDark1 else White
    val textPrimary = if (isDark) TextOnDark else TextOnLight

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null,
                        tint = White, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(text = title, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, color = textPrimary)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
