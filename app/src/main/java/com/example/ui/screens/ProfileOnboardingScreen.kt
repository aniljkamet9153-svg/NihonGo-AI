package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AgeVerificationHelper
import com.example.data.model.ContentModerationFilter
import com.example.data.model.JapaneseExperienceLevel
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.ToriiRed
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileOnboardingScreen(
    initialDisplayName: String,
    isSaving: Boolean,
    errorMessage: String?,
    onSubmitProfile: (
        displayName: String,
        dobIso: String,
        birthYear: Int,
        minorAccount: Boolean,
        learningLanguage: String,
        experience: JapaneseExperienceLevel,
        dailyGoalMinutes: Int
    ) -> Unit,
    onSignOutClick: () -> Unit
) {
    val googleUser = Firebase.auth.currentUser
    var displayName by remember {
        mutableStateOf(
            initialDisplayName.ifBlank {
                googleUser?.displayName?.trim()?.take(40).orEmpty()
            }
        )
    }
    var selectedDobMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var learningLanguage by remember { mutableStateOf("Hindi") }
    var experience by remember { mutableStateOf(JapaneseExperienceLevel.COMPLETE_BEGINNER) }
    var dailyGoalMinutes by remember { mutableIntStateOf(15) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val ageCheck = remember(selectedDobMillis) {
        selectedDobMillis?.let { AgeVerificationHelper.evaluateDobMillis(it) }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDobMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDobMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        validationError = null
                    },
                    modifier = Modifier.testTag("dob_confirm_button")
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_sakura_sensei_1796868050863),
                    contentDescription = "Sakura Sensei",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Complete Your Learner Profile",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "सकुरा सेंसेई आपके स्तर और आयु के अनुसार सुरक्षित सीखने का अनुभव तैयार करेंगी।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Verified Google account banner
            if (!googleUser?.email.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Signed in as ${googleUser?.email} (kept private)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // 1. Display Name
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Display Name • आपका नाम", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = {
                            displayName = it.take(40)
                            validationError = null
                        },
                        label = { Text("Learner Display Name") },
                        placeholder = { Text("e.g., Aarav Sharma") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_display_name_input")
                    )

                    // 2. Date of Birth (Private)
                    Text("2. Date of Birth • जन्मतिथि (गोपनीय)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                            .testTag("onboarding_dob_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Select Date of Birth", tint = ToriiRed)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (ageCheck != null && ageCheck.valid) {
                                        "DOB: ${ageCheck.isoDob}"
                                    } else {
                                        "Tap to select Date of Birth"
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (ageCheck?.valid == true) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                            Text("Select", style = MaterialTheme.typography.labelLarge, color = ToriiRed, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "Your Date of Birth is stored privately and never shown to other learners. It is used solely for age-appropriate safety and privacy settings.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (ageCheck != null && !ageCheck.valid) {
                        Text(
                            text = ageCheck.errorMessage ?: "Invalid Date of Birth.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (ageCheck != null && ageCheck.valid && ageCheck.minorAccount) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Youth Safe Mode will be enabled automatically: non-personalized ads only, no private stranger messaging, and minor-safe public study communities only.",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // 3. Preferred Learning Language & 4. Japanese Experience
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("3. Preferred Learning Language • सीखने की भाषा", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Hindi", "English", "Hindi + English")) { lang ->
                            FilterChip(
                                selected = learningLanguage == lang,
                                onClick = { learningLanguage = lang },
                                label = { Text(lang) },
                                modifier = Modifier.testTag("onboarding_lang_$lang")
                            )
                        }
                    }

                    Text("4. Japanese Experience • जापानी अनुभव स्तर", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        JapaneseExperienceLevel.entries.forEach { level ->
                            val selected = experience == level
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { experience = level }
                                    .testTag("onboarding_exp_${level.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(level.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(level.hindiSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = ToriiRed)
                                    }
                                }
                            }
                        }
                    }

                    Text("5. Daily Learning Goal • दैनिक लक्ष्य", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(5, 10, 15, 30, 45)) { mins ->
                            FilterChip(
                                selected = dailyGoalMinutes == mins,
                                onClick = { dailyGoalMinutes = mins },
                                label = { Text("$mins min/day") },
                                modifier = Modifier.testTag("onboarding_goal_$mins")
                            )
                        }
                    }
                }
            }

            val displayError = validationError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val cleanName = displayName.trim()
                    if (cleanName.length < 2 || cleanName.length > 40) {
                        validationError = "Please enter a display name (2–40 characters)."
                        return@Button
                    }
                    if (ContentModerationFilter.containsBlockedLanguage(cleanName)) {
                        validationError = "Please choose an appropriate display name."
                        return@Button
                    }
                    val check = ageCheck
                    if (check == null || !check.valid) {
                        validationError = check?.errorMessage ?: "Please select your Date of Birth using the date picker."
                        return@Button
                    }
                    onSubmitProfile(
                        cleanName,
                        check.isoDob,
                        check.birthYear,
                        check.minorAccount,
                        learningLanguage,
                        experience,
                        dailyGoalMinutes
                    )
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ToriiRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_onboarding_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Saving Profile...")
                } else {
                    Text("Start Learning Japanese", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onSignOutClick,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Use a Different Google Account")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
