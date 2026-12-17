package com.suresh.rsr.ui.admin.upload

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.suresh.rsr.data.model.EMPLOYMENT_TYPES
import com.suresh.rsr.data.model.JOB_CATEGORIES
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UploadSheetContent(
    onDismiss: () -> Unit,
    editUpload: com.suresh.rsr.data.model.Job? = null,
    viewModel: UploadViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val isUploading    by viewModel.isUploading.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()
    val uploadSuccess  by viewModel.uploadSuccess.collectAsState()
    val uploadError    by viewModel.uploadError.collectAsState()
    val context        = LocalContext.current

    val isEditMode  = editUpload != null
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val accent      = if (isDark) ElectricBlue else RichNavy
    val fieldColors = appFieldColors(isDark)
    val sdf         = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // ── Core fields ──────────────────────────────────────────────────────────
    var jobType     by rememberSaveable { mutableStateOf(editUpload?.jobType ?: "") }
    var location    by rememberSaveable { mutableStateOf(editUpload?.location ?: "") }
    var description by rememberSaveable { mutableStateOf(editUpload?.description ?: "") }

    // ── Enhanced fields ──────────────────────────────────────────────────────
    var jobCategory    by rememberSaveable { mutableStateOf("") }
    var companyName    by rememberSaveable { mutableStateOf("") }
    var employmentType by rememberSaveable { mutableStateOf("") }
    var salaryMin      by rememberSaveable { mutableStateOf("") }
    var salaryMax      by rememberSaveable { mutableStateOf("") }
    var qualification  by rememberSaveable { mutableStateOf("") }
    var experience     by rememberSaveable { mutableStateOf("") }
    var skillInput     by rememberSaveable { mutableStateOf("") }
    var skills         by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vacancies      by rememberSaveable { mutableStateOf("1") }
    var interviewDateMillis    by rememberSaveable { mutableLongStateOf(0L) }
    var interviewTime          by rememberSaveable { mutableStateOf("") }
    var interviewAddress       by rememberSaveable { mutableStateOf("") }
    var deadlineMillis         by rememberSaveable { mutableLongStateOf(0L) }

    // Dropdown expanded states
    var categoryExpanded by rememberSaveable { mutableStateOf(false) }
    var empTypeExpanded  by rememberSaveable { mutableStateOf(false) }

    // Validation errors
    var jobTypeError     by rememberSaveable { mutableStateOf<String?>(null) }
    var descriptionError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(uploadSuccess) {
        if (uploadSuccess) {
            viewModel.resetSuccess()
            onDismiss()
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
        Spacer(Modifier.height(20.dp))

        // ── Section: Basic Info ───────────────────────────────────────────────
        SectionLabel("Basic Info", textPrimary)

        // Job Title / Type
        OutlinedTextField(
            value = jobType,
            onValueChange = { jobType = it; jobTypeError = null; viewModel.clearError() },
            label = { Text("Job Title *") },
            leadingIcon = { Icon(Icons.Default.Work, null, tint = if (jobType.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = jobTypeError != null,
            supportingText = jobTypeError?.let { { Text(it, color = AccentRed, fontSize = 12.sp) } },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Job Category dropdown
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = it }
        ) {
            OutlinedTextField(
                value = jobCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Job Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                JOB_CATEGORIES.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = { jobCategory = cat; categoryExpanded = false }
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        // Company Name
        OutlinedTextField(
            value = companyName,
            onValueChange = { companyName = it },
            label = { Text("Company / Client Name") },
            leadingIcon = { Icon(Icons.Default.Business, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Location
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Job Location") },
            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = if (location.isNotEmpty()) accent else TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(16.dp))

        // ── Section: Employment Details ───────────────────────────────────────
        SectionLabel("Employment Details", textPrimary)

        // Employment Type dropdown
        ExposedDropdownMenuBox(
            expanded = empTypeExpanded,
            onExpandedChange = { empTypeExpanded = it }
        ) {
            OutlinedTextField(
                value = employmentType,
                onValueChange = {},
                readOnly = true,
                label = { Text("Employment Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empTypeExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            ExposedDropdownMenu(
                expanded = empTypeExpanded,
                onDismissRequest = { empTypeExpanded = false }
            ) {
                EMPLOYMENT_TYPES.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = { employmentType = type; empTypeExpanded = false }
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        // Salary range
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = salaryMin,
                onValueChange = { salaryMin = it.filter { c -> c.isDigit() } },
                label = { Text("Min Salary (₹)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            OutlinedTextField(
                value = salaryMax,
                onValueChange = { salaryMax = it.filter { c -> c.isDigit() } },
                label = { Text("Max Salary (₹)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
        }
        Spacer(Modifier.height(10.dp))

        // Qualification + Experience
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = qualification,
                onValueChange = { qualification = it },
                label = { Text("Qualification") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            OutlinedTextField(
                value = experience,
                onValueChange = { experience = it },
                label = { Text("Experience") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
        }
        Spacer(Modifier.height(10.dp))

        // Vacancies
        OutlinedTextField(
            value = vacancies,
            onValueChange = { vacancies = it.filter { c -> c.isDigit() } },
            label = { Text("Number of Vacancies") },
            leadingIcon = { Icon(Icons.Default.People, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Skills input
        Text("Skills / Keywords", fontSize = 12.sp, color = TextSub, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = skillInput,
                onValueChange = { skillInput = it },
                label = { Text("Add skill") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val s = skillInput.trim()
                    if (s.isNotEmpty() && !skills.contains(s)) {
                        skills = skills + s
                        skillInput = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, null, tint = accent, modifier = Modifier.size(24.dp))
            }
        }
        if (skills.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                skills.forEach { skill ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (isDark) Color(0xFF1E3060) else Color(0xFFE3EDFF))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(skill, fontSize = 11.sp, color = if (isDark) Color(0xFF90CAF9) else RichNavy)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Close, null,
                                tint = if (isDark) Color(0xFF90CAF9) else RichNavy,
                                modifier = Modifier.size(12.dp).clickable { skills = skills - skill }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // ── Section: Interview Info ───────────────────────────────────────────
        SectionLabel("Interview Info (optional)", textPrimary)

        // Interview Date
        Text("Interview Date", fontSize = 12.sp, color = TextSub, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        DateSelectorRow(
            label = if (interviewDateMillis > 0L) sdf.format(Date(interviewDateMillis)) else "Select date",
            isDark = isDark,
            accent = accent,
            icon = Icons.Default.CalendarToday,
            onClick = {
                val cal = Calendar.getInstance().also { if (interviewDateMillis > 0L) it.timeInMillis = interviewDateMillis }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val c = Calendar.getInstance(); c.set(year, month, day, 0, 0, 0)
                        interviewDateMillis = c.timeInMillis
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = interviewTime,
            onValueChange = { interviewTime = it },
            label = { Text("Interview Time (e.g. 10:30 AM)") },
            leadingIcon = { Icon(Icons.Default.Schedule, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = interviewAddress,
            onValueChange = { interviewAddress = it },
            label = { Text("Interview Venue / Address") },
            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = TextSub, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2, maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Spacer(Modifier.height(10.dp))

        // Application Deadline
        Text("Application Deadline", fontSize = 12.sp, color = TextSub, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        DateSelectorRow(
            label = if (deadlineMillis > 0L) sdf.format(Date(deadlineMillis)) else "Select deadline",
            isDark = isDark,
            accent = accent,
            icon = Icons.Default.CalendarToday,
            onClick = {
                val cal = Calendar.getInstance().also { if (deadlineMillis > 0L) it.timeInMillis = deadlineMillis }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val c = Calendar.getInstance(); c.set(year, month, day, 23, 59, 59)
                        deadlineMillis = c.timeInMillis
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        )
        Spacer(Modifier.height(16.dp))

        // ── Section: Job Description ──────────────────────────────────────────
        SectionLabel("Job Description", textPrimary)

        OutlinedTextField(
            value = description,
            onValueChange = { description = it; descriptionError = null; viewModel.clearError() },
            label = { Text("Description *") },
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
                        if (jobType.isBlank()) { jobTypeError = "Job title is required"; valid = false }
                        if (description.isBlank()) { descriptionError = "Description is required"; valid = false }
                        if (valid) {
                            val salaryMinVal = salaryMin.toLongOrNull()
                            val salaryMaxVal = salaryMax.toLongOrNull()
                            val vacanciesVal = vacancies.toIntOrNull() ?: 1
                            if (isEditMode) {
                                viewModel.updateJob(
                                    upload = editUpload!!, jobType = jobType, location = location,
                                    description = description, jobCategory = jobCategory,
                                    companyName = companyName, employmentType = employmentType,
                                    salaryMin = salaryMinVal, salaryMax = salaryMaxVal,
                                    qualification = qualification, experience = experience,
                                    skills = skills, vacancies = vacanciesVal,
                                    interviewDate = if (interviewDateMillis > 0L) interviewDateMillis else null,
                                    interviewTime = interviewTime, interviewAddress = interviewAddress,
                                    applicationDeadline = if (deadlineMillis > 0L) deadlineMillis else null
                                )
                            } else {
                                viewModel.uploadJob(
                                    jobType = jobType, location = location, description = description,
                                    jobCategory = jobCategory, companyName = companyName,
                                    employmentType = employmentType, salaryMin = salaryMinVal,
                                    salaryMax = salaryMaxVal, qualification = qualification,
                                    experience = experience, skills = skills, vacancies = vacanciesVal,
                                    interviewDate = if (interviewDateMillis > 0L) interviewDateMillis else null,
                                    interviewTime = interviewTime, interviewAddress = interviewAddress,
                                    applicationDeadline = if (deadlineMillis > 0L) deadlineMillis else null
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

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = color)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun DateSelectorRow(
    label: String,
    isDark: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color(0xFF1E3060) else Color(0xFFF0F4FF))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 14.sp, color = if (isDark) TextOnDark else TextOnLight)
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
        }
    }
}
