package com.suresh.rsr.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.suresh.rsr.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
fun UnifiedAuthScreen(
    navController: NavController,
    jobId: String = "none",
    viewModel: UnifiedAuthViewModel = viewModel()
) {
    val isDark  = isSystemInDarkTheme()
    val uiState by viewModel.uiState.collectAsState()

    // Always navigate back to UserMain when back is pressed
    BackHandler {
        navController.navigate(NavRoutes.UserMain.route) {
            popUpTo(NavRoutes.UserMain.route) { inclusive = false }
        }
    }

    // Handle navigation events
    LaunchedEffect(Unit) {
        viewModel.navEvent.collect { event ->
            when (event) {
                is AuthNavEvent.ResumeForm -> {
                    // Clear entire guest back stack, land on CandidateMain,
                    // then push ResumeForm — back from form goes to CandidateMain
                    navController.navigate(NavRoutes.CandidateMain.route()) {
                        popUpTo(0) { inclusive = true }
                    }
                    navController.navigate(NavRoutes.ResumeForm.route(event.jobId))
                }
                else -> {
                    val destination = when (event) {
                        AuthNavEvent.AdminShell    -> NavRoutes.AdminShell.route
                        AuthNavEvent.EmployerShell -> NavRoutes.EmployerShell.route
                        AuthNavEvent.JobSeekerMain -> NavRoutes.CandidateMain.route()
                        else -> return@collect
                    }
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
        ) {
            // ── Header ────────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RichNavy, BrightBlue)))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            ) {
                IconButton(
                    onClick = {
                        navController.navigate(NavRoutes.UserMain.route) {
                            popUpTo(NavRoutes.UserMain.route) { inclusive = false }
                        }
                    },
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = White)
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "RSR Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("RSR Jobs", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (jobId != "none") "Sign in to complete your application"
                        else                 "Welcome back",
                        fontSize = 13.sp,
                        color = White.copy(alpha = 0.8f)
                    )
                }
            }

            // ── Tab selector ──────────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {

                val tabs = listOf(AuthMode.LOGIN, AuthMode.REGISTER)
                val selectedIndex = tabs.indexOf(uiState.mode)
                val accent = if (isDark) BrightBlue else RichNavy

                TabRow(
                    selectedTabIndex = selectedIndex,
                    containerColor = Color.Transparent,
                    contentColor = accent,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                            color = accent
                        )
                    }
                ) {
                    Tab(
                        selected = uiState.mode == AuthMode.LOGIN,
                        onClick  = { viewModel.setMode(AuthMode.LOGIN) },
                        text = {
                            Text(
                                "Login",
                                fontWeight = if (uiState.mode == AuthMode.LOGIN)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                    Tab(
                        selected = uiState.mode == AuthMode.REGISTER,
                        onClick  = { viewModel.setMode(AuthMode.REGISTER) },
                        text = {
                            Text(
                                "Sign Up",
                                fontWeight = if (uiState.mode == AuthMode.REGISTER)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Error banner ──────────────────────────────────────────────
                uiState.error?.let { err ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentRed.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Text(err, color = AccentRed, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                }

                AuthForm(
                    isDark  = isDark,
                    uiState = uiState,
                    jobId   = jobId,
                    onSetMode         = { viewModel.setMode(it) },
                    onLogin           = { email, password -> viewModel.login(email, password, jobId) },
                    onRegister        = { name, email, phone, pass, confirm ->
                        viewModel.register(name, email, phone, pass, confirm, jobId)
                    },
                    onForgotPassword  = { navController.navigate(NavRoutes.ForgotPassword.route) },
                    onClearError      = { viewModel.clearError() }
                )

                // ── Employer login outlined button ────────────────────────────
                Spacer(Modifier.height(8.dp))
                val borderColor = if (isDark) BrightBlue else RichNavy
                androidx.compose.material3.OutlinedButton(
                    onClick = { navController.navigate(NavRoutes.EmployerLogin.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, borderColor),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = borderColor
                    )
                ) {
                    Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Employer? Login here", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AuthForm(
    isDark: Boolean,
    uiState: UnifiedAuthUiState,
    jobId: String,
    onSetMode: (AuthMode) -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String) -> Unit,
    onForgotPassword: () -> Unit,
    onClearError: () -> Unit
) {
    val fieldColors = appFieldColors(isDark)

    var email           by rememberSaveable { mutableStateOf("") }
    var password        by rememberSaveable { mutableStateOf("") }
    var name            by rememberSaveable { mutableStateOf("") }
    var phone           by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPassword    by rememberSaveable { mutableStateOf(false) }
    var showConfirm     by rememberSaveable { mutableStateOf(false) }

    // ── Register-only fields ──────────────────────────────────────────────
    if (uiState.mode == AuthMode.REGISTER) {
        OutlinedTextField(
            value = name, onValueChange = { name = it; onClearError() },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            shape = RoundedCornerShape(14.dp), colors = fieldColors
        )
        Spacer(Modifier.height(12.dp))
    }

    // ── Email ─────────────────────────────────────────────────────────────
    OutlinedTextField(
        value = email, onValueChange = { email = it; onClearError() },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = RoundedCornerShape(14.dp), colors = fieldColors
    )
    Spacer(Modifier.height(12.dp))

    // ── Phone (register only) ─────────────────────────────────────────────
    if (uiState.mode == AuthMode.REGISTER) {
        OutlinedTextField(
            value = phone, onValueChange = { phone = it; onClearError() },
            label = { Text("Mobile Number") },
            leadingIcon = { Icon(Icons.Default.Phone, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp), colors = fieldColors
        )
        Spacer(Modifier.height(12.dp))
    }

    // ── Password ──────────────────────────────────────────────────────────
    OutlinedTextField(
        value = password, onValueChange = { password = it; onClearError() },
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
        trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    null, tint = TextSub, modifier = Modifier.size(20.dp)
                )
            }
        },
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(14.dp), colors = fieldColors
    )

    // ── Confirm Password (register only) ──────────────────────────────────
    if (uiState.mode == AuthMode.REGISTER) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = confirmPassword, onValueChange = { confirmPassword = it; onClearError() },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            trailingIcon = {
                IconButton(onClick = { showConfirm = !showConfirm }) {
                    Icon(
                        if (showConfirm) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        null, tint = TextSub, modifier = Modifier.size(20.dp)
                    )
                }
            },
            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(14.dp), colors = fieldColors
        )
    }

    // ── Forgot Password link (login only) ─────────────────────────────────
    if (uiState.mode == AuthMode.LOGIN) {
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onForgotPassword) {
                Text(
                    "Forgot Password?",
                    fontSize = 12.sp,
                    color = if (isDark) BrightBlue else RichNavy
                )
            }
        }
    } else {
        Spacer(Modifier.height(16.dp))
    }

    Spacer(Modifier.height(8.dp))

    // ── Primary action button ─────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
                if (uiState.mode == AuthMode.LOGIN) {
                    onLogin(email, password)
                } else {
                    onRegister(name, email, phone, password, confirmPassword)
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxSize(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = null
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            } else {
                Text(
                    if (uiState.mode == AuthMode.LOGIN) "Login" else "Create Account",
                    color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // ── Register info note ────────────────────────────────────────────────
    if (uiState.mode == AuthMode.REGISTER) {
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) Color(0xFF1A2744) else Color(0xFFF0F4FF))
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Default.Business, null, tint = TextSub, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Job Seeker accounts only. Employer accounts are managed by RSR Consultancy — contact your administrator for access.",
                fontSize = 12.sp, color = TextSub, lineHeight = 18.sp
            )
        }
    }

    Spacer(Modifier.height(24.dp))
}
