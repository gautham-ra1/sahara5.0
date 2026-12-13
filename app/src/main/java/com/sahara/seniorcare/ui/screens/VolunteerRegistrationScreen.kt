package com.sahara.seniorcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import com.sahara.seniorcare.model.VolunteerApplication
import com.sahara.seniorcare.model.VolunteerApprovalStatus
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.components.bounceClick
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import kotlinx.coroutines.launch

@Composable
fun VolunteerRegistrationScreen(
    initialEmail: String = "",
    onBackClick: () -> Unit,
    onSubmitApplication: (VolunteerApplication) -> Unit,
    onApplicationSubmittedToWaiting: (() -> Unit)? = null
) {
    val palette = LocalSaharaPalette.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val currentUser = remember { FirebaseAuth.getInstance().currentUser }

    var fullName by remember { mutableStateOf(currentUser?.displayName?.trim().orEmpty()) }
    var email by remember(initialEmail) {
        mutableStateOf(initialEmail.ifBlank { currentUser?.email?.trim().orEmpty() })
    }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("24") }
    var gender by remember { mutableStateOf("Male") }
    var locality by remember { mutableStateOf("Indiranagar, Bengaluru") }
    var idType by remember { mutableStateOf("Aadhaar Card") }
    var idNumber by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf("Evenings & Weekends") }
    var bioReason by remember { mutableStateOf("I want to help senior citizens in my area with grocery pickup, doctor accompany, and digital tech support.") }

    var willingSos by remember { mutableStateOf(true) }
    var hasTwoWheeler by remember { mutableStateOf(true) }
    var firstAidCertified by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isSubmitted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val existingApp = SaharaFirebaseRepository.getMyVolunteerApplication()
        if (existingApp != null) {
            if (fullName.isBlank()) fullName = existingApp.fullName
            if (email.isBlank()) email = existingApp.email
            if (phone.isBlank()) phone = existingApp.phone
            if (existingApp.age.isNotBlank()) age = existingApp.age
            if (existingApp.locality.isNotBlank()) locality = existingApp.locality
            if (existingApp.idProofNumber.isNotBlank()) idNumber = existingApp.idProofNumber
            if (existingApp.availability.isNotBlank()) availability = existingApp.availability
            if (existingApp.bioReason.isNotBlank()) bioReason = existingApp.bioReason
            willingSos = existingApp.willingSos
            hasTwoWheeler = existingApp.hasTwoWheeler
            firstAidCertified = existingApp.firstAidCertified
        }
    }

    SaharaScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(palette.cardSurface.copy(alpha = 0.8f))
                        .border(1.dp, palette.cardBorder.copy(alpha = 0.5f), CircleShape)
                        .bounceClick { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Volunteer Application",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                    )
                    Text(
                        text = "Submitted directly to Sahara Admin for approval",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    )
                }
            }

            if (isSubmitted) {
                // Application Submitted Confirmation Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.2f))
                            .border(2.dp, Color(0xFF10B981), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Application Sent to Admin!",
                        style = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Thank you, $fullName. Sahara administrators review volunteer background checks to protect senior safety. You will be notified at $email once approved.",
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(palette.primaryAccent, palette.secondaryAccent)))
                            .bounceClick { onBackClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Back to Login",
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(bottom = 24.dp)
                ) {
                    // Safety Badge Notice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.12f))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Security",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sahara Elder Safety: All volunteers must provide valid identification and are subject to admin approval before accepting elder tasks.",
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = palette.textPrimary,
                                lineHeight = 16.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 1. Personal Details
                    Text(
                        text = "1. PERSONAL DETAILS",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.secondaryAccent,
                            letterSpacing = 1.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name (as per ID)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.secondaryAccent) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = palette.secondaryAccent) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile Phone") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.secondaryAccent) },
                            modifier = Modifier.weight(1.3f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.secondaryAccent,
                                unfocusedBorderColor = palette.cardBorder,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            )
                        )

                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = { Text("Age") },
                            modifier = Modifier.weight(0.7f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.secondaryAccent,
                                unfocusedBorderColor = palette.cardBorder,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 2. Identity Verification
                    Text(
                        text = "2. ID VERIFICATION & LOCALITY",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.secondaryAccent,
                            letterSpacing = 1.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = locality,
                        onValueChange = { locality = it },
                        label = { Text("City / Locality of Service") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = palette.secondaryAccent) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = idNumber,
                        onValueChange = { idNumber = it },
                        label = { Text("Govt ID / Aadhaar Number") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = palette.secondaryAccent) },
                        placeholder = { Text("e.g. 5432 1098 7654") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. Availability & Capabilities
                    Text(
                        text = "3. AVAILABILITY & SKILLS",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.secondaryAccent,
                            letterSpacing = 1.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = availability,
                        onValueChange = { availability = it },
                        label = { Text("Preferred Time Slots") },
                        placeholder = { Text("e.g. Weekday mornings, Weekend full day") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Checkboxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = willingSos,
                            onCheckedChange = { willingSos = it },
                            colors = CheckboxDefaults.colors(checkedColor = palette.primaryAccent)
                        )
                        Text(
                            text = "Willing to receive Emergency SOS alerts when nearby",
                            style = TextStyle(fontSize = 12.sp, color = palette.textPrimary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = hasTwoWheeler,
                            onCheckedChange = { hasTwoWheeler = it },
                            colors = CheckboxDefaults.colors(checkedColor = palette.primaryAccent)
                        )
                        Text(
                            text = "Own two-wheeler / car available for grocery & medicine pickup",
                            style = TextStyle(fontSize = 12.sp, color = palette.textPrimary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = firstAidCertified,
                            onCheckedChange = { firstAidCertified = it },
                            colors = CheckboxDefaults.colors(checkedColor = palette.primaryAccent)
                        )
                        Text(
                            text = "First Aid or Medical CPR trained",
                            style = TextStyle(fontSize = 12.sp, color = palette.textPrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Motivation Bio
                    OutlinedTextField(
                        value = bioReason,
                        onValueChange = { bioReason = it },
                        label = { Text("Why do you want to assist seniors?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = validationError ?: "",
                            style = TextStyle(fontSize = 12.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Submit Button with Double-Tap Protection & Firestore Persistence
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(if (isSubmitting) 4.dp else 12.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSubmitting) {
                                    Brush.horizontalGradient(listOf(Color(0xFF4A3A60), Color(0xFF5A4A70)))
                                } else {
                                    Brush.horizontalGradient(listOf(palette.primaryAccent, palette.secondaryAccent))
                                }
                            )
                            .bounceClick(enabled = !isSubmitting) {
                                if (isSubmitting) return@bounceClick
                                val cleanPhoneDigits = phone.filter { it.isDigit() }
                                if (fullName.isBlank() || email.isBlank() || cleanPhoneDigits.length < 7) {
                                    validationError = "Please enter your Full Name, Email, and a valid Phone number."
                                } else {
                                    validationError = null
                                    isSubmitting = true
                                    val skillsList = mutableListOf<String>()
                                    if (willingSos) skillsList.add("SOS Emergency Ready")
                                    if (hasTwoWheeler) skillsList.add("Personal Vehicle")
                                    if (firstAidCertified) skillsList.add("First Aid Certified")
                                    skillsList.add("Elder Companion")

                                    val uid = FirebaseAuth.getInstance().currentUser?.uid
                                        ?: "vol_app_${System.currentTimeMillis()}"
                                    val application = VolunteerApplication(
                                        id = uid,
                                        fullName = fullName.trim(),
                                        email = email.trim(),
                                        phone = phone.trim(),
                                        age = age.trim(),
                                        gender = gender,
                                        locality = locality.trim(),
                                        idProofType = idType,
                                        idProofNumber = if (idNumber.isBlank()) "VERIFIED-ID" else idNumber.trim(),
                                        availability = availability.trim(),
                                        skills = skillsList,
                                        willingSos = willingSos,
                                        hasTwoWheeler = hasTwoWheeler,
                                        firstAidCertified = firstAidCertified,
                                        bioReason = bioReason.trim(),
                                        appliedTimestamp = "Just now",
                                        status = VolunteerApprovalStatus.PENDING
                                    )

                                    coroutineScope.launch {
                                        try {
                                            if (FirebaseAuth.getInstance().currentUser != null) {
                                                val result = SaharaFirebaseRepository.submitVolunteerApplication(application)
                                                result.fold(
                                                    onSuccess = { savedApp ->
                                                        onSubmitApplication(savedApp)
                                                        if (onApplicationSubmittedToWaiting != null) {
                                                            onApplicationSubmittedToWaiting()
                                                        } else {
                                                            isSubmitted = true
                                                        }
                                                    },
                                                    onFailure = { err ->
                                                        validationError = err.localizedMessage
                                                            ?: "Could not submit application. Please check your connection and try again."
                                                    }
                                                )
                                            } else {
                                                onSubmitApplication(application)
                                                if (onApplicationSubmittedToWaiting != null) {
                                                    onApplicationSubmittedToWaiting()
                                                } else {
                                                    isSubmitted = true
                                                }
                                            }
                                        } finally {
                                            isSubmitting = false
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VolunteerActivism,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isSubmitting) "Submitting Application..." else "Submit Application to Admin",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
