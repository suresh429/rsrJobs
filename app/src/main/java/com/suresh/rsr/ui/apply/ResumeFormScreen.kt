package com.suresh.rsr.ui.apply

import android.view.WindowManager
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.R
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeFormScreen(
    navController: NavController,
    jobId: String,
    viewModel: ResumeFormViewModel = viewModel()
) {
    val isDark       = isSystemInDarkTheme()
    val uiState      by viewModel.uiState.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val fieldColors  = appFieldColors(isDark)
    val textPrimary  = if (isDark) TextOnDark else TextOnLight
    val context      = LocalContext.current

    DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    LaunchedEffect(jobId) { viewModel.loadJob(jobId) }

    var showSuccessSheet by remember { mutableStateOf(false) }
    val successSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.submitSuccess.collect {
            showSuccessSheet = true
        }
    }

    // Form state
    var name          by rememberSaveable { mutableStateOf("") }
    var age           by rememberSaveable { mutableStateOf("") }
    var gender        by rememberSaveable { mutableStateOf("Male") }
    var qualification by rememberSaveable { mutableStateOf("") }
    var experience    by rememberSaveable { mutableStateOf("") }
    var address       by rememberSaveable { mutableStateOf("") }
    var phone         by rememberSaveable { mutableStateOf("") }
    var email         by rememberSaveable { mutableStateOf("") }
    var otherDetails  by rememberSaveable { mutableStateOf("") }

    // Pre-populate once when profile data loads (only if field is still blank)
    var prefillApplied by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.prefillName, uiState.prefillPhone, uiState.prefillEmail) {
        if (!prefillApplied && !uiState.isLoading) {
            if (name.isBlank()          && uiState.prefillName.isNotBlank())          name          = uiState.prefillName
            if (phone.isBlank()         && uiState.prefillPhone.isNotBlank())         phone         = uiState.prefillPhone
            if (email.isBlank()         && uiState.prefillEmail.isNotBlank())         email         = uiState.prefillEmail
            if (address.isBlank()       && uiState.prefillAddress.isNotBlank())       address       = uiState.prefillAddress
            if (qualification.isBlank() && uiState.prefillQualification.isNotBlank()) qualification = uiState.prefillQualification
            if (experience.isBlank()    && uiState.prefillExperience.isNotBlank())    experience    = uiState.prefillExperience
            prefillApplied = true
        }
    }

    // Validation errors
    var nameError    by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError   by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError   by rememberSaveable { mutableStateOf<String?>(null) }
    var addressError by rememberSaveable { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Apply for Job",
                isDark = isDark,
                onBackClick = { navController.popBackStack() }
            )

            when {
                uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = if (isDark) BrightBlue else RichNavy)
                }

                uiState.alreadyApplied -> Box(
                    Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(72.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Already Applied", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("You have already applied for this job.", fontSize = 14.sp, color = TextSub)
                    }
                }

                else -> Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // ── Job header card ──────────────────────────────────────────
                    if (uiState.jobTitle.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(RichNavy, Color(0xFF1A73E8)))
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.rsr_logo),
                                    contentDescription = "RSR Logo",
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(uiState.jobTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = White)
                                    if (uiState.companyName.isNotBlank())
                                        Text(uiState.companyName, fontSize = 12.sp, color = White.copy(alpha = 0.75f))
                                }
                            }
                        }
                    }

                    uiState.error?.let {
                        Text(it, color = AccentRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp))
                    }

                    // ── Personal Information ─────────────────────────────────────
                    SectionCard(
                        title = "Personal Information",
                        icon = Icons.Default.Person,
                        isDark = isDark
                    ) {
                        FormField("Full Name *", name, nameError, fieldColors) { name = it; nameError = null }
                        FormField("Age", age, null, fieldColors, KeyboardType.Number) { age = it }

                        var genderExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = genderExpanded,
                            onExpandedChange = { genderExpanded = !genderExpanded }
                        ) {
                            OutlinedTextField(
                                value = gender,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Gender *") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = TextSub)
                                },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors
                            )
                            ExposedDropdownMenu(
                                expanded = genderExpanded,
                                onDismissRequest = { genderExpanded = false }
                            ) {
                                listOf("Male", "Female", "Other").forEach { g ->
                                    DropdownMenuItem(
                                        text = { Text(g) },
                                        onClick = { gender = g; genderExpanded = false }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    // ── Professional Details ─────────────────────────────────────
                    SectionCard(
                        title = "Professional Details",
                        icon = Icons.Default.School,
                        isDark = isDark
                    ) {
                        FormField("Qualification *", qualification, null, fieldColors) { qualification = it }
                        FormField("Experience (e.g. 2 years)", experience, null, fieldColors) { experience = it }
                    }

                    // ── Contact Information ──────────────────────────────────────
                    SectionCard(
                        title = "Contact Information",
                        icon = Icons.Default.ContactMail,
                        isDark = isDark
                    ) {
                        FormField("Mobile Number *", phone, phoneError, fieldColors, KeyboardType.Phone) { phone = it; phoneError = null }
                        FormField("Email Address *", email, emailError, fieldColors, KeyboardType.Email) { email = it; emailError = null }
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; addressError = null },
                            label = { Text("Full Address *") },
                            modifier = Modifier.fillMaxWidth().height(96.dp),
                            maxLines = 3,
                            isError = addressError != null,
                            supportingText = addressError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                    }

                    // ── Additional Notes ─────────────────────────────────────────
                    SectionCard(
                        title = "Additional Notes",
                        icon = Icons.Default.Work,
                        isDark = isDark
                    ) {
                        OutlinedTextField(
                            value = otherDetails,
                            onValueChange = { otherDetails = it },
                            label = { Text("Other Details (optional)") },
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                    }

                    // ── Submit button ────────────────────────────────────────────
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(6.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Button(
                            onClick = {
                                var valid = true
                                if (name.isBlank())  { nameError = "Required"; valid = false }
                                if (phone.isBlank()) { phoneError = "Required"; valid = false }
                                if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                    emailError = "Enter valid email"; valid = false
                                }
                                if (address.isBlank()) { addressError = "Required"; valid = false }
                                if (valid) {
                                    viewModel.submit(jobId, name, age, gender, qualification, experience, address, phone, email, otherDetails)
                                }
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxSize(),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = null
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            } else {
                                Text("Submit Application", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showSuccessSheet) {
        ModalBottomSheet(
            onDismissRequest = { /* prevent dismiss without OK */ },
            sheetState = successSheetState,
            containerColor = if (isDark) CardDark1 else White,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    "Application Submitted!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextOnDark else TextOnLight
                )
                if (uiState.jobTitle.isNotBlank()) {
                    Text(
                        uiState.jobTitle,
                        fontSize = 14.sp,
                        color = TextSub
                    )
                }
                Text(
                    "Your application has been received. We'll notify you about the next steps.",
                    fontSize = 13.sp,
                    color = TextSub,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(4.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            showSuccessSheet = false
                            navController.navigate(NavRoutes.CandidateMain.route(startTab = 2)) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        elevation = null
                    ) {
                        Text("View My Applications", color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val cardBg = if (isDark) CardDark1 else White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = RichNavy, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = RichNavy)
        }
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    error: String?,
    colors: androidx.compose.material3.TextFieldColors,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = colors
    )
    Spacer(Modifier.height(10.dp))
}
