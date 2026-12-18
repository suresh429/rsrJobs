package com.suresh.rsr.ui.admin.profile

import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.suresh.rsr.R
import com.suresh.rsr.ui.components.GradientButton
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    isShellTab: Boolean = false,
    scrollToTopTrigger: Int = 0,
    viewModel: ProfileViewModel? = null
) {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    val isDark      = isSystemInDarkTheme()
    val vm: ProfileViewModel? = if (isPreview) null else viewModel()
    val isLoading   = if (isPreview) false else vm!!.isLoading.collectAsState().value
    val message     = if (isPreview) null else vm!!.message.collectAsState().value
    val isSignedOut = if (isPreview) false else vm!!.isSignedOut.collectAsState().value

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState       = rememberScrollState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) scrollState.animateScrollTo(0)
    }

    var showChangePasswordSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(isSignedOut) {
        if (isSignedOut) {
            navController.navigate(NavRoutes.UserMain.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(message) {
        message?.let {
            if (it.contains("updated", ignoreCase = true)) {
                // 1. Close the sheet
                showChangePasswordSheet = false
                // 2. Wait for sheet close animation (300ms) + brief pause
                delay(500)
                // 3. Show success message
                snackbarHostState.showSnackbar(it)
                if (!isPreview) vm?.clearMessage()
                // 4. Sign out → triggers navigation to Login
                if (!isPreview) vm?.signOut()
            } else {
                snackbarHostState.showSnackbar(it)
                if (!isPreview) vm?.clearMessage()
            }
        }
    }

    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val cardBg       = if (isDark) CardDark1  else White
    val dividerColor = if (isDark) DividerDark else DividerLight
    val blueAccent   = Color(0xFF1A73E8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title = "Settings",
            isDark = isDark,
            showLogo = true,
            onBackClick = if (isShellTab) null else ({ navController.popBackStack() })
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .background(AppGradients.backgroundBrush(isDark))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding()
                    .padding(bottom = if (isShellTab) 100.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                // ── Section 1: Profile header card ───────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(5.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppGradients.cardBrush(isDark))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.rsr_logo),
                            contentDescription = "RSR Logo",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "RSR Consultancy",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = FirebaseAuth.getInstance().currentUser?.email
                                    ?: "admin@rsr.com",
                                fontSize = 13.sp,
                                color = TextSub
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34A853))
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Active Admin",
                                    fontSize = 11.sp,
                                    color = Color(0xFF34A853)
                                )
                            }
                        }
                    }
                }

                // ── Section 2: Company Info card ─────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Company Information",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSub
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Phone, null, tint = blueAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Mobile", fontSize = 11.sp, color = TextSub)
                                Text("077029 59468", fontSize = 13.sp, color = textPrimary)
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Language, null, tint = blueAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Website", fontSize = 11.sp, color = TextSub)
                                Text("securityservicesvizag.com", fontSize = 13.sp, color = textPrimary)
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = blueAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Location", fontSize = 11.sp, color = TextSub)
                                Text(
                                    "Jagadamba Junction, Visakhapatnam, AP",
                                    fontSize = 13.sp,
                                    color = textPrimary
                                )
                            }
                        }
                    }
                }

                // ── Section 3: Account Settings card ─────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "Account Settings",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSub,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(dividerColor))

                        // Change Password row — opens BottomSheet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showChangePasswordSheet = true }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(blueAccent.copy(alpha = if (isDark) 0.2f else 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Change Password",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textPrimary
                                )
                                Text(
                                    "Update your account password",
                                    fontSize = 11.sp,
                                    color = TextSub
                                )
                            }
                            Icon(
                                Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = TextSub,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // ── Section 4: Sign Out button ────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .shadow(3.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFFF6D00), Color(0xFFFF9800)))
                        )
                        .clickable { if (!isPreview) vm?.signOut() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SIGN OUT",
                            color = White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // ── Change Password BottomSheet ───────────────────────────────────────
    if (showChangePasswordSheet) {
        ModalBottomSheet(
            onDismissRequest = { if (!isLoading) showChangePasswordSheet = false },
            sheetState = sheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            ChangePasswordSheetContent(
                isDark = isDark,
                isLoading = isLoading,
                onDismiss = { showChangePasswordSheet = false },
                onSubmit = { current, new -> if (!isPreview) vm?.updatePassword(current, new) }
            )
        }
    }
}

@Composable
private fun ChangePasswordSheetContent(
    isDark: Boolean,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (currentPassword: String, newPassword: String) -> Unit
) {
    var currentPassword    by rememberSaveable { mutableStateOf("") }
    var newPassword        by rememberSaveable { mutableStateOf("") }
    var currentVisible     by rememberSaveable { mutableStateOf(false) }
    var newVisible         by rememberSaveable { mutableStateOf(false) }

    val blueAccent = Color(0xFF1A73E8)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp)
    ) {
        // Handle bar
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isDark) Color(0xFF3A4A6B) else Color(0xFFDDDDDD))
                .align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(20.dp))

        // Header icon + title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = "Change Password",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextOnDark else TextOnLight
                )
                Text(
                    text = "Enter your current and new password",
                    fontSize = 12.sp,
                    color = TextSub
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Current Password
        Text(
            text = "Current Password",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSub,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            placeholder = { Text("Enter current password", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isDark) com.suresh.rsr.ui.theme.ElectricBlue
                           else com.suresh.rsr.ui.theme.RichNavy,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = { currentVisible = !currentVisible }) {
                    Icon(
                        imageVector = if (currentVisible) Icons.Default.VisibilityOff
                                      else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (currentVisible) VisualTransformation.None
                                   else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            colors = appFieldColors(isDark)
        )

        Spacer(Modifier.height(16.dp))

        // New Password
        Text(
            text = "New Password",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSub,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            placeholder = { Text("Minimum 6 characters", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isDark) com.suresh.rsr.ui.theme.ElectricBlue
                           else com.suresh.rsr.ui.theme.RichNavy,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                IconButton(onClick = { newVisible = !newVisible }) {
                    Icon(
                        imageVector = if (newVisible) Icons.Default.VisibilityOff
                                      else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (newVisible) VisualTransformation.None
                                   else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            colors = appFieldColors(isDark)
        )

        Spacer(Modifier.height(24.dp))

        // Buttons row
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = if (isDark) com.suresh.rsr.ui.theme.ElectricBlue
                            else com.suresh.rsr.ui.theme.RichNavy,
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel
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
                        text = "Cancel",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSub
                    )
                }

                // Update Password
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B)))
                        )
                        .clickable {
                            if (currentPassword.isNotBlank() && newPassword.isNotBlank()) {
                                onSubmit(currentPassword, newPassword)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Update",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
