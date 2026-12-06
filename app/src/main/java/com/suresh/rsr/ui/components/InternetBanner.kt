package com.suresh.rsr.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Internal state machine — never exposed outside this file.
private enum class BannerState { Hidden, Offline, BackOnline }

private val offlineBrush = Brush.horizontalGradient(
    listOf(Color(0xFF7F0000), Color(0xFFC62828))
)
private val onlineBrush = Brush.horizontalGradient(
    listOf(Color(0xFF1B5E20), Color(0xFF388E3C))
)

/**
 * Production-grade connectivity banner.
 *
 * Rules:
 * - App starts online         → banner stays completely hidden (no flash).
 * - App starts offline        → red banner slides in immediately.
 * - Connection drops mid-use  → red banner slides in from top.
 * - Connection restores       → switches to green "Back Online" for 2.5 s, then slides out.
 *
 * Place this once at the app level (in AppNavigation) so it covers every screen.
 */
@Composable
fun InternetBanner(isOnline: Boolean, modifier: Modifier = Modifier) {
    var bannerState by remember { mutableStateOf(BannerState.Hidden) }
    var initialized  by remember { mutableStateOf(false) }

    LaunchedEffect(isOnline) {
        if (!initialized) {
            initialized = true
            // First emission — only show banner if already offline at launch.
            if (!isOnline) bannerState = BannerState.Offline
            return@LaunchedEffect
        }
        if (!isOnline) {
            bannerState = BannerState.Offline
        } else if (bannerState == BannerState.Offline) {
            // Came back online after being offline → show confirmation, then hide.
            bannerState = BannerState.BackOnline
            delay(2500)
            bannerState = BannerState.Hidden
        }
        // If bannerState was already Hidden and we get isOnline = true → do nothing.
    }

    AnimatedVisibility(
        visible = bannerState != BannerState.Hidden,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(durationMillis = 300)
        ) + fadeIn(animationSpec = tween(200)),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(durationMillis = 250)
        ) + fadeOut(animationSpec = tween(150)),
        modifier = modifier
    ) {
        AnimatedContent(
            targetState = bannerState,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 4 }) togetherWith
                        (fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 4 })
            },
            label = "bannerContent"
        ) { state ->
            BannerContent(state)
        }
    }
}

@Composable
private fun BannerContent(state: BannerState) {
    val brush = if (state == BannerState.Offline) offlineBrush else onlineBrush
    val icon  = if (state == BannerState.Offline) Icons.Default.WifiOff else Icons.Default.CheckCircle
    val title = if (state == BannerState.Offline) "No Internet Connection" else "Back Online"
    val sub   = if (state == BannerState.Offline) "Check your Wi-Fi or mobile data" else "You are connected to the internet"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp)
            .background(brush)
            .statusBarsPadding()          // sit neatly below the status bar
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            androidx.compose.foundation.layout.Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp
                )
                Text(
                    text = sub,
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
