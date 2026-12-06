package com.suresh.rsr.ui.admin.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.R
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentOrange
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.DeepNavy
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

// Logo brand colors
private val LogoNavy   = Color(0xFF1B3A6B)
private val LogoOrange = Color(0xFFFF7000)

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {
    val isLoading  by viewModel.isLoading.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    var email    by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate(NavRoutes.AdminShell.route) {
                popUpTo(NavRoutes.Login.route) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // ── TOP: white logo section ───────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .background(Color.White)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.rsr_logo),
                    contentDescription = "RSR Jobs",
                    modifier = Modifier.size(200.dp)
                )
                Spacer(Modifier.height(10.dp))
                // "Admin Portal" badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(LogoOrange.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "ADMIN PORTAL",
                        color = LogoOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        // ── BOTTOM: navy form section ─────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
                .shadow(24.dp, RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(
                    Brush.verticalGradient(listOf(LogoNavy, DeepNavy))
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Section header
                Text(
                    text = "Welcome Back",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sign in to manage your job listings",
                    fontSize = 13.sp,
                    color = White.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                // Email field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; viewModel.clearError() },
                    label = { Text("Email Address") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = if (email.isNotEmpty()) LogoOrange else White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White.copy(alpha = 0.08f),
                        unfocusedContainerColor = White.copy(alpha = 0.05f),
                        focusedBorderColor = LogoOrange,
                        unfocusedBorderColor = White.copy(alpha = 0.25f),
                        focusedLabelColor = LogoOrange,
                        unfocusedLabelColor = White.copy(alpha = 0.5f),
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        cursorColor = LogoOrange
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Password field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; viewModel.clearError() },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (password.isNotEmpty()) LogoOrange else White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White.copy(alpha = 0.08f),
                        unfocusedContainerColor = White.copy(alpha = 0.05f),
                        focusedBorderColor = LogoOrange,
                        unfocusedBorderColor = White.copy(alpha = 0.25f),
                        focusedLabelColor = LogoOrange,
                        unfocusedLabelColor = White.copy(alpha = 0.5f),
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        cursorColor = LogoOrange
                    )
                )

                if (loginError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = loginError ?: "",
                        color = AccentRed,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )
                }

                Spacer(Modifier.height(28.dp))

                // Sign In button
                if (isLoading) {
                    CircularProgressIndicator(
                        color = LogoOrange,
                        modifier = Modifier.size(38.dp),
                        strokeWidth = 3.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(LogoOrange, Color(0xFFFF9A30))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = { viewModel.login(email, password) },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(14.dp),
                            elevation = null
                        ) {
                            Text(
                                text = "Sign In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = White,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Footer note
                Text(
                    text = "RSR Consultancy · Admin Access Only",
                    fontSize = 11.sp,
                    color = White.copy(alpha = 0.3f),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
