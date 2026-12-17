package com.suresh.rsr.ui.services

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Shield
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

private val servicesList = listOf(
    "Security Guard Services For College",
    "Security Guard Services For Office",
    "Corporate Security Guard Services",
    "Industrial Security Guard Services",
    "Security Guard Services For Office Buildings",
    "Security Guard Services For Residence",
    "Security Guard Services For Housing Complex",
    "Commercial Security Guard Services",
    "Security Guard Services For Jewellery",
    "Security Guard Services For Company",
    "Security Guard Services For Retail-Stores",
    "Security Guard Services For Malls",
    "Security Guard Services For Hospitals",
    "Security Guard Services For Residential Complexes",
    "Security Guard Services For Banks",
    "Security Guard Services For Food Processing Plants",
    "Security Guard Services For Factory",
    "Women Security Guard Services",
    "Security Guard Services For Shopping Centers"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    navController: NavController? = null,
    viewModel: ServicesViewModel = viewModel(),
    scrollToTopTrigger: Int = 0
) {
    val isDark = isSystemInDarkTheme()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.scrollToItem(0)
    }

    var selectedService by rememberSaveable { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.submitSuccess.collect {
            selectedService = null
            snackbarHostState.showSnackbar("Enquiry sent successfully!")
        }
    }
    LaunchedEffect(Unit) {
        viewModel.submitError.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val isLoggedIn = remember { FirebaseAuth.getInstance().currentUser != null }
            GradientTopBar(
                title = "Our Services", isDark = isDark, showLogo = true,
                actions = {
                    if (navController != null) {
                        IconButton(onClick = {
                            navController.navigate(NavRoutes.UnifiedAuth.route())
                        }) {
                            Icon(
                                if (isLoggedIn) Icons.Default.AccountCircle else Icons.AutoMirrored.Filled.Login,
                                contentDescription = if (isLoggedIn) "Account" else "Login",
                                tint = White
                            )
                        }
                    }
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(servicesList) { service ->
                    ServiceCard(
                        service = service,
                        isDark = isDark,
                        onClick = { selectedService = service }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    if (selectedService != null) {
        ModalBottomSheet(
            onDismissRequest = { if (!isSubmitting) selectedService = null },
            sheetState = sheetState,
            containerColor = if (isDark) CardDark1 else White
        ) {
            EnquiryForm(
                subject = selectedService!!,
                isDark = isDark,
                isSubmitting = isSubmitting,
                onSubmit = { name, email, phone, message ->
                    viewModel.submitEnquiry(name, email, phone, selectedService!!, message)
                }
            )
        }
    }
}

@Composable
private fun ServiceCard(service: String, isDark: Boolean, onClick: () -> Unit) {
    val cardBg    = if (isDark) CardDark1 else White
    val textColor = if (isDark) Color(0xFF90CAFF) else RichNavy
    val iconBg    = if (isDark) Color(0xFF1E3060) else Color(0xFFE8EDFF)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .background(cardBg, RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        // Left accent line
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(60.dp)
                .align(Alignment.CenterStart)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B))),
                    RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shield icon badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color(0xFF1A73E8),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Text(
                text = service,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                lineHeight = 19.sp,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFF1A73E8).copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun EnquiryForm(
    subject: String,
    isDark: Boolean,
    isSubmitting: Boolean,
    onSubmit: (name: String, email: String, phone: String, message: String) -> Unit
) {
    var name    by rememberSaveable { mutableStateOf("") }
    var email   by rememberSaveable { mutableStateOf("") }
    var phone   by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }

    val textColor   = if (isDark) TextOnDark else TextOnLight
    val fieldColors = appFieldColors(isDark)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Send Enquiry",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Spacer(Modifier.height(2.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) phone = it.filter { c -> c.isDigit() } },
            label = { Text("Mobile *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        // Subject — pre-filled, read-only
        OutlinedTextField(
            value = subject,
            onValueChange = {},
            label = { Text("Subject *") },
            readOnly = true,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = appFieldColors(isDark),
            enabled = false
        )
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message *") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            colors = fieldColors,
            maxLines = 4
        )

        Spacer(Modifier.height(4.dp))

        // Send Enquiry button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF1A73E8), Color(0xFF1B3A6B)))
                )
                .clickable(enabled = !isSubmitting) {
                    if (name.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && message.isNotBlank()) {
                        onSubmit(name, email, phone, message)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Send, null, tint = White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Enquiry", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
