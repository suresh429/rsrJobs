package com.suresh.rsr.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.BuildConfig
import com.suresh.rsr.R
import com.suresh.rsr.ui.navigation.NavRoutes

private val LogoNavy   = Color(0xFF1B3A6B)
private val LogoOrange = Color(0xFFFF7000)

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = viewModel()
) {
    val destination    by viewModel.destination.collectAsState()
    val isNetworkError by viewModel.isNetworkError.collectAsState()

    LaunchedEffect(destination) {
        val dest = destination ?: return@LaunchedEffect
        val route = when (dest) {
            SplashDestination.AdminShell    -> NavRoutes.AdminShell.route
            SplashDestination.EmployeeShell -> NavRoutes.EmployeeShell.route
            SplashDestination.CandidateMain -> NavRoutes.CandidateMain.route
            SplashDestination.UserMain      -> NavRoutes.UserMain.route
        }
        navController.navigate(route) {
            popUpTo(NavRoutes.Splash.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        // Subtle bottom navy wave
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LogoNavy.copy(alpha = 0.06f),
                            LogoNavy.copy(alpha = 0.13f)
                        )
                    )
                )
        )

        // Center: logo + tagline
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.rsr_logo),
                contentDescription = "RSR Jobs",
                modifier = Modifier.size(260.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Orange accent bar
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, LogoOrange, Color.Transparent)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Find Your Future",
                color = LogoNavy.copy(alpha = 0.75f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )
        }

        // Bottom: dot loader + version
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isNetworkError) {
                DotLoader(color = LogoOrange)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                color = LogoNavy.copy(alpha = 0.35f),
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }

        // Network-error overlay — shown instead of routing the user to the guest screen
        if (isNetworkError) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = LogoNavy.copy(alpha = 0.4f),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "No internet connection",
                    color = LogoNavy.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Check your connection and try again",
                    color = LogoNavy.copy(alpha = 0.4f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.retry() },
                    colors = ButtonDefaults.buttonColors(containerColor = LogoNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Retry", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun DotLoader(color: Color) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(1f, 0.5f, 0.25f).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(
                        color.copy(alpha = alpha),
                        androidx.compose.foundation.shape.CircleShape
                    )
            )
        }
    }
}
