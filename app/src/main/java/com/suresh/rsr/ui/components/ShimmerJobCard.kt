package com.suresh.rsr.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark2
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
private fun shimmerBrush(isDark: Boolean): Brush {
    val base    = if (isDark) Color(0xFF1A2A4A) else Color(0xFFE8ECF4)
    val shimmer = if (isDark) Color(0xFF2A3F6A) else Color(0xFFF5F7FC)

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateX by transition.animateFloat(
        initialValue = -600f,
        targetValue  =  600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    return Brush.linearGradient(
        colors = listOf(base, shimmer, base),
        start  = Offset(translateX, 0f),
        end    = Offset(translateX + 600f, 0f)
    )
}

@Composable
fun ShimmerJobCard(isDark: Boolean) {
    val brush    = shimmerBrush(isDark)
    val cardBg   = if (isDark) Color(0xFF0F1E3D) else Color.White
    val accentBg = if (isDark) Color(0xFF1A2A4A) else Color(0xFFE8ECF4)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
    ) {
        // Top accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(brush)
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp)) {

            // Header row: avatar + title lines + date
            Row(verticalAlignment = Alignment.Top) {
                // Avatar placeholder
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(brush)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    // Title line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                    Spacer(Modifier.height(8.dp))
                    // Date line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(accentBg))
            Spacer(Modifier.height(10.dp))

            // Description lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(13.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(13.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )

            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(accentBg))
            Spacer(Modifier.height(10.dp))

            // Footer: views + button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(13.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(brush)
                )
            }
        }
    }
}

@Composable
fun ShimmerJobList(isDark: Boolean) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
        userScrollEnabled = false
    ) {
        items(5) {
            ShimmerJobCard(isDark = isDark)
        }
    }
}

// ── Pagination footer ─────────────────────────────────────────────────────────

/**
 * Drop-in footer for LazyColumn pagination.
 *
 * Loading  → 2 compact shimmer skeletons (consistent with initial shimmer style)
 * Error    → Styled error card with Retry button
 * End      → Subtle "you've seen everything" divider
 * Idle     → Nothing (zero height, invisible)
 */
@Composable
fun PaginationFooter(
    appendState: LoadState,
    onRetry: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    when {
        appendState is LoadState.Loading -> {
            PaginationLoadingShimmer(isDark = isDark, modifier = modifier)
        }
        appendState is LoadState.Error -> {
            PaginationErrorRow(onRetry = onRetry, isDark = isDark, modifier = modifier)
        }
        appendState is LoadState.NotLoading && appendState.endOfPaginationReached -> {
            EndOfListFooter(isDark = isDark, modifier = modifier)
        }
        // Idle — render nothing so layout doesn't jump
    }
}

/** Two compact shimmer skeletons shown while the next page is fetching. */
@Composable
private fun PaginationLoadingShimmer(isDark: Boolean, modifier: Modifier = Modifier) {
    val brush = shimmerBrush(isDark)
    val cardBg = if (isDark) Color(0xFF0F1E3D) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(cardBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(brush)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        // Title line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(brush)
                        )
                        Spacer(Modifier.height(7.dp))
                        // Date pill placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.38f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(brush)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                // Description lines (below the row — rendered via Column inside Box)
            }
        }
    }
}

/** Error card with a gradient Retry button. */
@Composable
private fun PaginationErrorRow(onRetry: () -> Unit, isDark: Boolean, modifier: Modifier = Modifier) {
    val containerBg = if (isDark) CardDark2 else Color(0xFFFFF3F3)
    val textColor   = if (isDark) TextOnDark else TextOnLight

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(3.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(containerBg)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = AccentRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Couldn't load more",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                    Text(
                        text = "Check your connection",
                        fontSize = 11.sp,
                        color = TextSub
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Gradient retry button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppGradients.ctaButtonBrush(isDark))
                    .clickable { onRetry() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry",
                        tint = White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Retry",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }
        }
    }
}

/** Subtle end-of-list indicator shown after the last page is loaded. */
@Composable
private fun EndOfListFooter(isDark: Boolean, modifier: Modifier = Modifier) {
    val lineColor = if (isDark) DividerDark else DividerLight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, lineColor)
                    )
                )
        )
        Text(
            text = "  You're all caught up  ",
            fontSize = 11.sp,
            color = TextSub,
            fontWeight = FontWeight.Medium
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(lineColor, Color.Transparent)
                    )
                )
        )
    }
}
