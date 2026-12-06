package com.suresh.rsr.ui.admin.upload

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suresh.rsr.ui.theme.AccentAmber
import com.suresh.rsr.ui.theme.AccentOrange
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.BrightBlue
import com.suresh.rsr.ui.theme.CardDark2
import com.suresh.rsr.ui.theme.CardDark3
import com.suresh.rsr.ui.theme.DeepNavy
import com.suresh.rsr.ui.theme.ElectricBlue
import com.suresh.rsr.ui.theme.RichNavy
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White

@Composable
fun UploadSheetContent(
    onDismiss: () -> Unit,
    editUpload: com.suresh.rsr.data.model.Upload? = null,
    viewModel: UploadViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()
    val isUploading by viewModel.isUploading.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()
    val uploadSuccess by viewModel.uploadSuccess.collectAsState()
    val uploadError by viewModel.uploadError.collectAsState()

    val isEditMode = editUpload != null

    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val fieldContainerColor = if (isDark) CardDark2 else Color(0xFFF5F8FF)
    val borderFocused = if (isDark) ElectricBlue else RichNavy
    val borderUnfocused = if (isDark) ElectricBlue.copy(alpha = 0.35f) else RichNavy.copy(alpha = 0.3f)
    val labelFocused = if (isDark) ElectricBlue else RichNavy
    val labelUnfocused = if (isDark) TextSub else TextSub

    var jobType by rememberSaveable { mutableStateOf(editUpload?.jobType ?: "") }
    var description by rememberSaveable { mutableStateOf(editUpload?.description ?: "") }
    var jobTypeError by rememberSaveable { mutableStateOf<String?>(null) }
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
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Text(
            text = if (isEditMode) "Update the details below" else "Fill in the details below to publish",
            fontSize = 13.sp,
            color = TextSub
        )

        Spacer(Modifier.height(24.dp))

        // Job Type field
        OutlinedTextField(
            value = jobType,
            onValueChange = {
                jobType = it
                jobTypeError = null
                viewModel.clearError()
            },
            label = { Text("Job Title / Type") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Work,
                    contentDescription = null,
                    tint = if (jobType.isNotEmpty()) borderFocused else labelUnfocused,
                    modifier = Modifier.size(20.dp)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = jobTypeError != null,
            supportingText = jobTypeError?.let {
                { Text(it, color = com.suresh.rsr.ui.theme.AccentRed, fontSize = 12.sp) }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = fieldContainerColor,
                unfocusedContainerColor = fieldContainerColor,
                focusedBorderColor = borderFocused,
                unfocusedBorderColor = borderUnfocused,
                focusedLabelColor = labelFocused,
                unfocusedLabelColor = labelUnfocused,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary,
                cursorColor = borderFocused
            )
        )

        Spacer(Modifier.height(12.dp))

        // Description field
        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                descriptionError = null
                viewModel.clearError()
            },
            label = { Text("Description") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = if (description.isNotEmpty()) borderFocused else labelUnfocused,
                    modifier = Modifier.size(20.dp)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 7,
            isError = descriptionError != null,
            supportingText = descriptionError?.let {
                { Text(it, color = com.suresh.rsr.ui.theme.AccentRed, fontSize = 12.sp) }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = fieldContainerColor,
                unfocusedContainerColor = fieldContainerColor,
                focusedBorderColor = borderFocused,
                unfocusedBorderColor = borderUnfocused,
                focusedLabelColor = labelFocused,
                unfocusedLabelColor = labelUnfocused,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary,
                cursorColor = borderFocused
            )
        )

        if (uploadError != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = uploadError ?: "",
                color = com.suresh.rsr.ui.theme.AccentRed,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        if (isUploading) {
            Text(
                text = "Publishing... $uploadProgress%",
                color = TextSub,
                fontSize = 13.sp,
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
            // Gradient publish button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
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
                            if (isEditMode) viewModel.updateJob(editUpload!!, jobType, description)
                            else viewModel.uploadJob(jobType, description)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    elevation = null
                ) {
                    Text(
                        text = if (isEditMode) "Update Job Post" else "Publish Job Post",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
