package com.suresh.rsr.ui.admin.upload

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suresh.rsr.ui.components.appFieldColors
import com.suresh.rsr.ui.theme.AccentRed
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark3
import com.suresh.rsr.ui.theme.ElectricBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

private val DATE_DISPLAY_FORMAT = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadSheetContent(
    onDismiss: () -> Unit,
    editUpload: com.suresh.rsr.data.model.Job? = null,
    viewModel: UploadViewModel = viewModel()
) {
    val isDark         = isSystemInDarkTheme()
    val isUploading    by viewModel.isUploading.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()
    val uploadSuccess  by viewModel.uploadSuccess.collectAsState()
    val uploadError    by viewModel.uploadError.collectAsState()

    val isEditMode  = editUpload != null
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val accent      = if (isDark) ElectricBlue else RichNavy
    val fieldColors = appFieldColors(isDark)

    // ── Date picker state (M3 — matches app theme automatically) ────────────
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = editUpload?.interviewDate
    )
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val interviewDateDisplay = datePickerState.selectedDateMillis?.let {
        DATE_DISPLAY_FORMAT.format(java.util.Date(it))
    } ?: ""

    // ── Other fields ─────────────────────────────────────────────────────────
    var jobTitle     by rememberSaveable { mutableStateOf(editUpload?.displayTitle() ?: "") }
    var location     by rememberSaveable { mutableStateOf(editUpload?.location ?: "") }
    var vacancies    by rememberSaveable { mutableStateOf(editUpload?.vacancies?.toString() ?: "1") }
    var salary       by rememberSaveable { mutableStateOf(editUpload?.salary ?: "") }
    var description  by rememberSaveable { mutableStateOf(editUpload?.description ?: "") }
    var viewCount    by rememberSaveable { mutableStateOf((editUpload?.count ?: 0L).toString()) }

    val jobTitleFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(300)
        try { jobTitleFocusRequester.requestFocus() } catch (_: Exception) {}
    }

    // ── Validation errors ────────────────────────────────────────────────────
    var jobTitleError      by rememberSaveable { mutableStateOf<String?>(null) }
    var interviewDateError by rememberSaveable { mutableStateOf<String?>(null) }
    var locationError      by rememberSaveable { mutableStateOf<String?>(null) }
    var vacanciesError     by rememberSaveable { mutableStateOf<String?>(null) }
    var salaryError        by rememberSaveable { mutableStateOf<String?>(null) }
    var descriptionError   by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(uploadSuccess) {
        if (uploadSuccess) { viewModel.resetSuccess(); onDismiss() }
    }

    // ── Material3 Date Picker Dialog ─────────────────────────────────────────
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    interviewDateError = null
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isEditMode) "Edit Job Post" else "New Job Post",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary
        )
        Text(
            text = if (isEditMode) "Update the details below" else "Fill in the details below to publish",
            fontSize = 13.sp, color = TextSub
        )

        // ── Views count field (edit mode, admin only) ─────────────────────────
        if (isEditMode) {
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = viewCount,
                onValueChange = { viewCount = it.filter { c -> c.isDigit() } },
                label = { Text("Job Views (Admin)") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Visibility, null,
                        tint = if (viewCount.isNotEmpty()) accent else TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
        }

        Spacer(Modifier.height(20.dp))

        // Job Title
        OutlinedTextField(
            value = jobTitle,
            onValueChange = { jobTitle = it; jobTitleError = null; viewModel.clearError() },
            label = { Text("Job Title *") },
            leadingIcon = { Icon(Icons.Default.Work, null, tint = if (jobTitle.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth().focusRequester(jobTitleFocusRequester),
            singleLine = true,
            isError = jobTitleError != null,
            supportingText = jobTitleError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Interview Date — tappable OutlinedTextField opens M3 DatePickerDialog
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = interviewDateDisplay,
                onValueChange = {},
                readOnly = true,
                label = { Text("Interview Date *") },
                placeholder = { Text("Select date", color = TextSub) },
                leadingIcon = {
                    Icon(
                        Icons.Default.CalendarToday, null,
                        tint = if (interviewDateDisplay.isNotEmpty()) accent else TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = interviewDateError != null,
                supportingText = interviewDateError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            // Transparent overlay captures tap — readOnly fields don't get click events
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showDatePicker = true; interviewDateError = null }
            )
        }
        Spacer(Modifier.height(10.dp))

        // Location
        OutlinedTextField(
            value = location,
            onValueChange = { location = it; locationError = null },
            label = { Text("Job Location *") },
            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = if (location.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = locationError != null,
            supportingText = locationError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Vacancies
        OutlinedTextField(
            value = vacancies,
            onValueChange = { vacancies = it.filter { c -> c.isDigit() }; vacanciesError = null },
            label = { Text("Number of Vacancies *") },
            leadingIcon = { Icon(Icons.Default.People, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = vacanciesError != null,
            supportingText = vacanciesError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Salary
        OutlinedTextField(
            value = salary,
            onValueChange = { salary = it; salaryError = null },
            label = { Text("Salary (LPA) *") },
            placeholder = { Text("e.g. 3 LPA, 10–15 LPA, Negotiable", color = TextSub) },
            leadingIcon = { Icon(Icons.Default.CurrencyRupee, null, tint = if (salary.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = salaryError != null,
            supportingText = salaryError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; descriptionError = null; viewModel.clearError() },
            label = { Text("Job Description *") },
            leadingIcon = { Icon(Icons.Default.Description, null, tint = if (description.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4, maxLines = 8,
            isError = descriptionError != null,
            supportingText = descriptionError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )

        uploadError?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, color = AccentRed, fontSize = 12.sp)
        }

        Spacer(Modifier.height(20.dp))

        if (isUploading) {
            Text(
                text = "Publishing... $uploadProgress%",
                color = TextSub, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { uploadProgress / 100f },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                color = if (isDark) ElectricBlue else BrightBlue,
                trackColor = if (isDark) CardDark3 else Color(0xFFDDE5F5)
            )
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(
                color = if (isDark) ElectricBlue else BrightBlue,
                modifier = Modifier.size(36.dp).align(Alignment.CenterHorizontally),
                strokeWidth = 3.dp
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth().height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (isDark) listOf(BrightBlue, ElectricBlue)
                            else listOf(RichNavy, BrightBlue)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        var valid = true
                        if (jobTitle.isBlank()) { jobTitleError = "Job title is required"; valid = false }
                        val selectedMs = datePickerState.selectedDateMillis
                        if (selectedMs == null) { interviewDateError = "Select an interview date"; valid = false }
                        if (location.isBlank()) { locationError = "Location is required"; valid = false }
                        val vacanciesVal = vacancies.toIntOrNull() ?: 0
                        if (vacanciesVal <= 0) { vacanciesError = "Vacancies must be at least 1"; valid = false }
                        if (salary.isBlank()) { salaryError = "Enter salary (e.g. 3 LPA, Negotiable)"; valid = false }
                        if (description.isBlank()) { descriptionError = "Description is required"; valid = false }

                        if (valid && selectedMs != null) {
                            if (isEditMode) {
                                viewModel.updateJob(
                                    upload        = editUpload!!,
                                    jobTitle      = jobTitle,
                                    location      = location,
                                    description   = description,
                                    salary        = salary,
                                    vacancies     = vacanciesVal,
                                    interviewDate = selectedMs,
                                    count         = viewCount.toLongOrNull() ?: 0L
                                )
                            } else {
                                viewModel.uploadJob(
                                    jobTitle      = jobTitle,
                                    location      = location,
                                    description   = description,
                                    salary        = salary,
                                    vacancies     = vacanciesVal,
                                    interviewDate = selectedMs
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    elevation = null
                ) {
                    Text(
                        text = if (isEditMode) "Update Job Post" else "Publish Job Post",
                        fontSize = 15.sp, fontWeight = FontWeight.Bold, color = White
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
