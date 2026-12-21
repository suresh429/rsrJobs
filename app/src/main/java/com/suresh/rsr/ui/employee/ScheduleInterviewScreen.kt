package com.suresh.rsr.ui.employee

import android.app.DatePickerDialog
import android.view.WindowManager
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ScheduleInterviewScreen(
    navController: NavController,
    applicationId: String,
    viewModel: ScheduleInterviewViewModel = viewModel()
) {
    val isDark      = isSystemInDarkTheme()
    val application by viewModel.application.collectAsState()
    val isLoading   by viewModel.isLoading.collectAsState()
    val isSaving    by viewModel.isSaving.collectAsState()
    val error       by viewModel.error.collectAsState()
    val fieldColors = appFieldColors(isDark)
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val context     = LocalContext.current

    DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    LaunchedEffect(applicationId) { viewModel.loadApplication(applicationId) }
    LaunchedEffect(Unit) { viewModel.saveSuccess.collect { navController.popBackStack() } }

    // Pre-populate if interview already scheduled
    var selectedDateMillis by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var interviewTime by rememberSaveable { mutableStateOf("") }
    var venue        by rememberSaveable { mutableStateOf("") }
    var address      by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(application) {
        val app = application ?: return@LaunchedEffect
        app.interviewDate?.let { selectedDateMillis = it }
        app.interviewTime?.let { interviewTime = it }
        app.interviewVenue?.let { venue = it }
        app.interviewAddress?.let { address = it }
    }

    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GradientTopBar(
                title = "Schedule Interview",
                isDark = isDark,
                onBackClick = { navController.popBackStack() }
            )

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = if (isDark) BrightBlue else RichNavy)
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Candidate info header
                    application?.let { app ->
                        Text(app.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text(app.jobTitle, fontSize = 13.sp, color = TextSub)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InfoChip("${app.qualification}", color = Color(0xFF1A73E8))
                            Spacer(Modifier.width(8.dp))
                            InfoChip(app.phone, color = Color(0xFF34A853))
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    error?.let {
                        Text(it, color = AccentRed, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                    }

                    // Interview Date (uses DatePickerDialog)
                    Text("Interview Date *", fontSize = 13.sp, color = TextSub, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background((if (isDark) Color(0xFF1E3060) else Color(0xFFF0F4FF)))
                            .then(
                                Modifier.then(
                                    Modifier.height(56.dp)
                                )
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                sdf.format(Date(selectedDateMillis)),
                                fontSize = 15.sp,
                                color = textPrimary
                            )
                            androidx.compose.material3.IconButton(onClick = {
                                val cal = Calendar.getInstance().also { it.timeInMillis = selectedDateMillis }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val c = Calendar.getInstance()
                                        c.set(year, month, day, 0, 0, 0)
                                        selectedDateMillis = c.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Icon(Icons.Default.CalendarToday, null, tint = if (isDark) BrightBlue else RichNavy)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    // Interview Time
                    OutlinedTextField(
                        value = interviewTime,
                        onValueChange = { interviewTime = it; viewModel.clearError() },
                        label = { Text("Interview Time *  (e.g. 10:30 AM)") },
                        leadingIcon = { Icon(Icons.Default.Schedule, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))

                    // Venue
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it; viewModel.clearError() },
                        label = { Text("Venue / Building Name *") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(12.dp))

                    // Full Address
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Complete Interview Address") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors
                    )
                    Spacer(Modifier.height(24.dp))

                    // Save button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(RichNavy, BrightBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Button(
                            onClick = {
                                viewModel.saveInterview(applicationId, selectedDateMillis, interviewTime, venue, address)
                            },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxSize(),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = null
                        ) {
                            if (isSaving) CircularProgressIndicator(color = White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            else Text("Save Interview Schedule", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
    }
}
