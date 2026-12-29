package com.suresh.rsr.ui.auth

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
fun CandidateAuthScreen(
    navController: NavController,
    jobId: String = "none",
    viewModel: CandidateAuthViewModel = viewModel()
) {
    val isDark      = isSystemInDarkTheme()
    val isLoading   by viewModel.isLoading.collectAsState()
    val error       by viewModel.error.collectAsState()
    val fieldColors = appFieldColors(isDark)
    val textPrimary = if (isDark) TextOnDark else TextOnLight

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Login fields
    var loginEmail    by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }

    // Register fields
    var regName     by rememberSaveable { mutableStateOf("") }
    var regEmail    by rememberSaveable { mutableStateOf("") }
    var regPassword by rememberSaveable { mutableStateOf("") }
    var regPhone    by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.authSuccess.collect { _ ->
            // After auth, go to ResumeForm if we have a jobId, else to CandidateMain
            if (jobId != "none") {
                navController.navigate(NavRoutes.ResumeForm.route(jobId)) {
                    popUpTo(NavRoutes.CandidateAuth.route()) { inclusive = true }
                }
            } else {
                navController.navigate(NavRoutes.CandidateMain.route()) {
                    popUpTo(NavRoutes.CandidateAuth.route()) { inclusive = true }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Candidate Login",
                isDark = isDark,
                onBackClick = { navController.popBackStack() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Welcome to RSR Jobs",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    "Login or create an account to apply for jobs",
                    fontSize = 13.sp,
                    color = TextSub
                )
                Spacer(Modifier.height(20.dp))

                // Tab switcher: Login | Register
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = if (isDark) BrightBlue else RichNavy
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0; viewModel.clearError() }) {
                        Text("Login", modifier = Modifier.padding(vertical = 12.dp))
                    }
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1; viewModel.clearError() }) {
                        Text("Register", modifier = Modifier.padding(vertical = 12.dp))
                    }
                }

                Spacer(Modifier.height(24.dp))

                error?.let {
                    Text(it, color = AccentRed, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                }

                if (selectedTab == 0) {
                    // ── Login form ───────────────────────────────────────
                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = { loginEmail = it; viewModel.clearError() },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it; viewModel.clearError() },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(24.dp))
                    AuthButton("Login", isLoading) {
                        viewModel.login(loginEmail, loginPassword)
                    }
                } else {
                    // ── Register form ────────────────────────────────────
                    OutlinedTextField(
                        value = regName,
                        onValueChange = { regName = it; viewModel.clearError() },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = { regEmail = it; viewModel.clearError() },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = regPhone,
                        onValueChange = { regPhone = it },
                        label = { Text("Mobile Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = { regPassword = it; viewModel.clearError() },
                        label = { Text("Password (min 6 chars)") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(24.dp))
                    AuthButton("Create Account", isLoading) {
                        viewModel.register(regName, regEmail, regPassword, regPhone)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (selectedTab == 0) "Don't have an account?" else "Already have an account?",
                        fontSize = 13.sp, color = TextSub
                    )
                    TextButton(onClick = { selectedTab = if (selectedTab == 0) 1 else 0; viewModel.clearError() }) {
                        Text(if (selectedTab == 0) "Register" else "Login", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthButton(text: String, isLoading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(listOf(RichNavy, BrightBlue))
            )
            .let { if (!isLoading) it.then(Modifier.then(Modifier)) else it },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Button(
            onClick = onClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxSize(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(14.dp),
            elevation = null
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            } else {
                Text(text, color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
