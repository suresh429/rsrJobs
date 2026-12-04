package com.suresh.rsr.ui.admin.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.Blue500
import com.suresh.rsr.ui.theme.DarkText
import com.suresh.rsr.ui.theme.Navy900
import com.suresh.rsr.ui.theme.Slate700
import com.suresh.rsr.ui.theme.White

enum class ProfileSection { NONE, CHANGE_EMAIL, CHANGE_PASSWORD, RESET_EMAIL }

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()
    val isSignedOut by viewModel.isSignedOut.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var activeSection by rememberSaveable { mutableStateOf(ProfileSection.NONE) }

    var emailInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var resetEmailInput by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(isSignedOut) {
        if (isSignedOut) {
            navController.navigate(NavRoutes.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "Profile",
            isDark = isDark,
            onBackClick = { navController.popBackStack() }
        )

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Change Email Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppGradients.cardBrush(isDark))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        GradientButton(
                            text = "Change Email",
                            brush = AppGradients.appBarBrush(isDark),
                            onClick = {
                                activeSection = if (activeSection == ProfileSection.CHANGE_EMAIL)
                                    ProfileSection.NONE else ProfileSection.CHANGE_EMAIL
                            }
                        )

                        if (activeSection == ProfileSection.CHANGE_EMAIL) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("New Email") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Email,
                                        contentDescription = null,
                                        tint = if (isDark) Blue500 else Navy900
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isDark) Slate700 else White,
                                    unfocusedContainerColor = if (isDark) Slate700 else White,
                                    focusedBorderColor = if (isDark) Blue500 else Navy900,
                                    unfocusedBorderColor = if (isDark) Blue500.copy(alpha = 0.5f) else Navy900.copy(alpha = 0.4f),
                                    focusedLabelColor = if (isDark) Blue500 else Navy900,
                                    unfocusedLabelColor = if (isDark) Blue500.copy(alpha = 0.7f) else Navy900.copy(alpha = 0.6f)
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (isLoading) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = if (isDark) Blue500 else Navy900,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            } else {
                                GradientButton(
                                    text = "Update Email",
                                    brush = AppGradients.ctaButtonBrush(isDark),
                                    onClick = { viewModel.updateEmail(emailInput) }
                                )
                            }
                        }
                    }
                }

                // Change Password Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppGradients.cardBrush(isDark))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        GradientButton(
                            text = "Change Password",
                            brush = AppGradients.appBarBrush(isDark),
                            onClick = {
                                activeSection = if (activeSection == ProfileSection.CHANGE_PASSWORD)
                                    ProfileSection.NONE else ProfileSection.CHANGE_PASSWORD
                            }
                        )

                        if (activeSection == ProfileSection.CHANGE_PASSWORD) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                label = { Text("New Password") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isDark) Blue500 else Navy900
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isDark) Slate700 else White,
                                    unfocusedContainerColor = if (isDark) Slate700 else White,
                                    focusedBorderColor = if (isDark) Blue500 else Navy900,
                                    unfocusedBorderColor = if (isDark) Blue500.copy(alpha = 0.5f) else Navy900.copy(alpha = 0.4f),
                                    focusedLabelColor = if (isDark) Blue500 else Navy900,
                                    unfocusedLabelColor = if (isDark) Blue500.copy(alpha = 0.7f) else Navy900.copy(alpha = 0.6f)
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (isLoading) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = if (isDark) Blue500 else Navy900,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            } else {
                                GradientButton(
                                    text = "Update Password",
                                    brush = AppGradients.ctaButtonBrush(isDark),
                                    onClick = { viewModel.updatePassword(passwordInput) }
                                )
                            }
                        }
                    }
                }

                // Send Password Reset Email Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppGradients.cardBrush(isDark))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        GradientButton(
                            text = "Send Password Reset Email",
                            brush = AppGradients.appBarBrush(isDark),
                            onClick = {
                                activeSection = if (activeSection == ProfileSection.RESET_EMAIL)
                                    ProfileSection.NONE else ProfileSection.RESET_EMAIL
                            }
                        )

                        if (activeSection == ProfileSection.RESET_EMAIL) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = resetEmailInput,
                                onValueChange = { resetEmailInput = it },
                                label = { Text("Email Address") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Email,
                                        contentDescription = null,
                                        tint = if (isDark) Blue500 else Navy900
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isDark) Slate700 else White,
                                    unfocusedContainerColor = if (isDark) Slate700 else White,
                                    focusedBorderColor = if (isDark) Blue500 else Navy900,
                                    unfocusedBorderColor = if (isDark) Blue500.copy(alpha = 0.5f) else Navy900.copy(alpha = 0.4f),
                                    focusedLabelColor = if (isDark) Blue500 else Navy900,
                                    unfocusedLabelColor = if (isDark) Blue500.copy(alpha = 0.7f) else Navy900.copy(alpha = 0.6f)
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (isLoading) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = if (isDark) Blue500 else Navy900,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            } else {
                                GradientButton(
                                    text = "Send Reset Email",
                                    brush = AppGradients.ctaButtonBrush(isDark),
                                    onClick = { viewModel.sendPasswordReset(resetEmailInput) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sign Out Button — danger gradient
                GradientButton(
                    text = "SIGN OUT",
                    brush = AppGradients.dangerBrush(isDark),
                    onClick = { viewModel.signOut() }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
