package com.sahara.seniorcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.UserRole
import com.sahara.seniorcare.model.filterEnglishOnlyInput
import com.sahara.seniorcare.ui.components.MedicineAlarmRingingDialog
import com.sahara.seniorcare.ui.components.MedicineAlarmTimePickerDialog
import com.sahara.seniorcare.ui.components.ProfilePicturePickerDialog
import com.sahara.seniorcare.ui.components.SaharaEmblemBadge
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.components.SeniorAvatarBadge
import com.sahara.seniorcare.ui.components.WavyCategoryHeader
import com.sahara.seniorcare.ui.components.bounceClick
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import com.sahara.seniorcare.ui.theme.LocalSaharaStrings
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import com.sahara.seniorcare.data.SaharaPreferences
import com.sahara.seniorcare.model.VolunteerApprovalStatus
import com.sahara.seniorcare.signInWithGoogle
import com.sahara.seniorcare.signOut
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
        selectedRole: UserRole,
        onRoleChange: (UserRole) -> Unit,
        onGoogleSignInComplete: suspend (UserRole, String) -> String?
) {
    val palette = LocalSaharaPalette.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var signInError by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    SaharaScreenBackground {
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
        ) {
            // Sahara Emblem Logo
            Box(modifier = Modifier.size(136.dp), contentAlignment = Alignment.Center) {
                SaharaEmblemBadge(size = 124.dp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                        text = "Welcome to Sahara",
                        color = palette.textPrimary,
                        fontSize = (22 * palette.textScale).sp,
                        fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                        text = "Choose your role and sign in with Google",
                        color = palette.textSecondary,
                        fontSize = (13 * palette.textScale).sp,
                        lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Role Selector: Senior Citizen, Volunteer, Administrator
            Text(
                    text = "SELECT YOUR ACCOUNT ROLE",
                    color = palette.secondaryAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Senior Role Card
                Box(
                        modifier =
                                Modifier.weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                                if (selectedRole == UserRole.SENIOR)
                                                        palette.primaryAccent.copy(alpha = 0.35f)
                                                else palette.cardSurface
                                        )
                                        .border(
                                                2.dp,
                                                if (selectedRole == UserRole.SENIOR)
                                                        Color(0xFFFFD166)
                                                else palette.cardBorder.copy(alpha = 0.5f),
                                                RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !isGoogleLoading) {
                                            signInError = null
                                            onRoleChange(UserRole.SENIOR)
                                        }
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "👵", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = "Senior",
                                style =
                                        TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color =
                                                        if (selectedRole == UserRole.SENIOR)
                                                                Color.White
                                                        else palette.textSecondary
                                        )
                        )
                    }
                }

                // Volunteer Role Card
                Box(
                        modifier =
                                Modifier.weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                                if (selectedRole == UserRole.VOLUNTEER)
                                                        palette.primaryAccent.copy(alpha = 0.35f)
                                                else palette.cardSurface
                                        )
                                        .border(
                                                2.dp,
                                                if (selectedRole == UserRole.VOLUNTEER)
                                                        Color(0xFFFFD166)
                                                else palette.cardBorder.copy(alpha = 0.5f),
                                                RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !isGoogleLoading) {
                                            signInError = null
                                            onRoleChange(UserRole.VOLUNTEER)
                                        }
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🤝", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = "Volunteer",
                                style =
                                        TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color =
                                                        if (selectedRole == UserRole.VOLUNTEER)
                                                                Color.White
                                                        else palette.textSecondary
                                        )
                        )
                    }
                }

                // Admin Role Card
                Box(
                        modifier =
                                Modifier.weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                                if (selectedRole == UserRole.ADMIN)
                                                        Color(0xFFE11D48).copy(alpha = 0.35f)
                                                else palette.cardSurface
                                        )
                                        .border(
                                                2.dp,
                                                if (selectedRole == UserRole.ADMIN)
                                                        Color(0xFFFFD166)
                                                else palette.cardBorder.copy(alpha = 0.5f),
                                                RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !isGoogleLoading) {
                                            signInError = null
                                            onRoleChange(UserRole.ADMIN)
                                        }
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🛡️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = "Admin",
                                style =
                                        TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color =
                                                        if (selectedRole == UserRole.ADMIN)
                                                                Color.White
                                                        else palette.textSecondary
                                        )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google Sign-In Button
            Box(
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isGoogleLoading) Color.White.copy(alpha = 0.7f) else Color.White)
                            .clickable(enabled = !isGoogleLoading) {
                                if (isGoogleLoading) return@clickable
                                isGoogleLoading = true
                                signInError = null
                                coroutineScope.launch {
                                    var signedInSucceeded = false
                                    signInWithGoogle(
                                            context = context,
                                            onSuccess = { signedInSucceeded = true },
                                            onError = { err ->
                                                signInError = err
                                            }
                                    )

                                    if (!signedInSucceeded) {
                                        isGoogleLoading = false
                                        return@launch
                                    }

                                    try {
                                        val firebaseUser = FirebaseAuth.getInstance().currentUser
                                        val googleEmail = firebaseUser?.email?.trim().orEmpty()
                                        if (selectedRole == UserRole.ADMIN &&
                                            googleEmail.lowercase(Locale.US) != SaharaFirebaseRepository.ADMIN_EMAIL.trim().lowercase(Locale.US)
                                        ) {
                                            signOut(context)
                                            signInError =
                                                "Access Denied: Google account ($googleEmail) is not authorized as Sahara Admin."
                                            return@launch
                                        }
                                        val err = onGoogleSignInComplete(selectedRole, googleEmail)
                                        if (err != null) {
                                            signInError = err
                                        }
                                    } finally {
                                        isGoogleLoading = false
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
            ) {
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "🌐", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                            text = if (isGoogleLoading) "Signing in with Google..." else "Sign in with Google",
                            color = Color(0xFF1F2937),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = signInError != null) {
                Column(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF3F1322).copy(alpha = 0.7f))
                                .border(1.dp, Color(0xFFFF85A1).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⚠️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                text = signInError ?: "",
                                color = Color(0xFFFF85A1),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                    text = "Sahara Senior Care • Secured with Firebase Cloud Sync",
                    style = TextStyle(
                            fontSize = 11.sp,
                            color = palette.textSecondary.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                    )
            )
        }
    }
}

@Composable
fun SaharaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalSaharaPalette.current
    Box(
            modifier =
                    modifier.fillMaxWidth()
                            .height(54.dp)
                            .shadow(if (enabled) 12.dp else 4.dp, RoundedCornerShape(27.dp))
                            .clip(RoundedCornerShape(27.dp))
                            .background(
                                    if (enabled) Brush.horizontalGradient(
                                            colors =
                                                    listOf(
                                                            Color(0xFF6A29B5),
                                                            Color(0xFF7E3BCE),
                                                            Color(0xFF6023A8)
                                                    )
                                    ) else Brush.horizontalGradient(
                                            colors =
                                                    listOf(
                                                            Color(0xFF4A3A60),
                                                            Color(0xFF5A4A70)
                                                    )
                                    )
                            )
                            .border(
                                    1.dp,
                                    Color.White.copy(alpha = if (enabled) 0.35f else 0.15f),
                                    RoundedCornerShape(27.dp)
                            )
                            .then(if (enabled) Modifier.bounceClick(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center
    ) {
        Text(
                text = text,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.5f),
                fontSize = (15 * palette.textScale).sp,
                fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Dedicated Senior Citizen Registration & Onboarding Details Page: Shown immediately when the
 * authenticated user chooses the "Senior Citizen" role. Collects Personal Info, Preferred Language,
 * Body Measurements & Vitals (with live BMI), Daily Medication Reminder, Family Member Phone
 * Number, and Family Doctor Phone Number before entering the Senior Citizen Home Portal.
 */
@Composable
fun SeniorCitizenSetupScreen(
        initialProfile: SeniorProfileData,
        selectedLanguage: AppLanguage,
        onSelectLanguage: (AppLanguage) -> Unit,
        onBackClick: () -> Unit,
        onCompleteSetup: (SeniorProfileData) -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isSaving by remember { mutableStateOf(false) }
    var draft by remember(initialProfile.uid, initialProfile.email) {
        val fbUser = FirebaseAuth.getInstance().currentUser
        mutableStateOf(
            initialProfile.copy(
                uid = fbUser?.uid ?: initialProfile.uid,
                email = fbUser?.email?.takeIf { it.isNotBlank() } ?: initialProfile.email,
                fullName = initialProfile.fullName.ifBlank { fbUser?.displayName.orEmpty() }
            )
        )
    }
    var showPhotoPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showTestAlarmRing by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var englishPopupTrigger by remember { mutableIntStateOf(0) }
    var showEnglishPopup by remember { mutableStateOf(false) }

    LaunchedEffect(englishPopupTrigger) {
        if (englishPopupTrigger > 0) {
            showEnglishPopup = true
            delay(3000)
            showEnglishPopup = false
        }
    }

    val heightM = (draft.heightCm.toFloatOrNull() ?: 172f) / 100f
    val weightK = draft.weightKg.toFloatOrNull() ?: 68.5f
    val bmi = if (heightM > 0.4f) weightK / (heightM * heightM) else 23.1f
    val bmiFormatted = String.format(Locale.US, "%.1f", bmi)
    val bmiStatus =
            when {
                bmi < 18.5f -> "Underweight"
                bmi < 25.0f -> "Healthy BMI"
                bmi < 30.0f -> "Overweight"
                else -> "High BMI"
            }

    if (showPhotoPicker) {
        ProfilePicturePickerDialog(
                currentPreset = draft.avatarPreset,
                currentCustomUri = draft.customPhotoUriString,
                onSelectPreset = { newPreset ->
                    draft = draft.copy(avatarPreset = newPreset, customPhotoUriString = null)
                },
                onSelectCustomPhotoUri = { newUri ->
                    draft = draft.copy(customPhotoUriString = newUri)
                },
                onDismiss = { showPhotoPicker = false }
        )
    }

    if (showTimePicker) {
        MedicineAlarmTimePickerDialog(
                initialHour24 = draft.medicineHour24,
                initialMinute = draft.medicineMinute,
                medicineName = draft.nextMedicineName,
                onConfirm = { h24, min, formatted12h ->
                    draft =
                            draft.copy(
                                    medicineHour24 = h24,
                                    medicineMinute = min,
                                    nextMedicineTime = formatted12h,
                                    medicineAlarmActive = true
                            )
                    showTimePicker = false
                },
                onTestAlarmNow = { h24, min, formatted12h ->
                    draft =
                            draft.copy(
                                    medicineHour24 = h24,
                                    medicineMinute = min,
                                    nextMedicineTime = formatted12h,
                                    medicineAlarmActive = true
                            )
                    showTimePicker = false
                    showTestAlarmRing = true
                },
                onDismiss = { showTimePicker = false }
        )
    }

    if (showTestAlarmRing) {
        MedicineAlarmRingingDialog(
                medicineName = draft.nextMedicineName,
                scheduledTimeText = draft.nextMedicineTime,
                seniorName = draft.fullName.substringBefore(" ").ifBlank { "John" },
                onTakeMedicineAndDismiss = {
                    draft = draft.copy(medicineTakenToday = true)
                    showTestAlarmRing = false
                },
                onSnooze10Min = { showTestAlarmRing = false }
        )
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            Column(modifier = Modifier.fillMaxSize()) {
                WavyCategoryHeader(
                        title = s.setupTitle,
                        waveStartColor = Color(0xFF7B3FE4),
                        waveEndColor = Color(0xFF281847),
                        onBackClick = onBackClick,
                        subtitle = s.setupSubtitle
                )

                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 22.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Profile Photo & 3D Avatar Card (No separate "Photo" button - handled by
                    // Camera Badge below profile pic)
                    Row(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(Color(0xFF341857))
                                            .border(
                                                    1.dp,
                                                    palette.cardBorder.copy(alpha = 0.6f),
                                                    RoundedCornerShape(22.dp)
                                            )
                                            .clickable { showPhotoPicker = true }
                                            .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeniorAvatarBadge(
                                size = 68,
                                avatarPreset = draft.avatarPreset,
                                customPhotoUriString = draft.customPhotoUriString,
                                showCameraBadge = true,
                                onClick = { showPhotoPicker = true }
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                    text = s.setupPhotoTitle,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                    text = s.setupPhotoSub,
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 12.sp
                            )
                        }
                    }

                    // SECTION 1: PERSONAL INFO, PREFERRED LANGUAGE & ADDRESS
                    SetupSectionCard(
                            badge = "STEP 1 OF 3",
                            title = s.setupStep1Title,
                            subtitle = s.setupStep1Sub
                    ) {
                        SetupTextField(
                                label = s.setupFullNameLabel,
                                value = draft.fullName,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(fullName = it)
                                }
                        )

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupAgeLabel,
                                        value = draft.age,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = { draft = draft.copy(age = it) },
                                        keyboardType = KeyboardType.Number
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupPhoneLabel,
                                        value = draft.phone,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = {
                                            validationError = null
                                            draft = draft.copy(phone = it)
                                        },
                                        keyboardType = KeyboardType.Phone
                                )
                            }
                        }

                        Text(
                                text = s.setupGenderLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                        )
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                            "Male" to s.genderMale,
                                            "Female" to s.genderFemale,
                                            "Other" to s.genderOther
                                    )
                                    .forEach { (genderKey, genderLabel) ->
                                        val isSel =
                                                draft.gender.equals(genderKey, ignoreCase = true)
                                        Box(
                                                modifier =
                                                        Modifier.weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(
                                                                        if (isSel) Color(0xFF7B2CBF)
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.10f
                                                                                )
                                                                )
                                                                .border(
                                                                        1.dp,
                                                                        if (isSel) Color(0xFFF6D38B)
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                ),
                                                                        RoundedCornerShape(14.dp)
                                                                )
                                                                .clickable {
                                                                    draft =
                                                                            draft.copy(
                                                                                    gender =
                                                                                            genderKey
                                                                            )
                                                                }
                                                                .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                    text = genderLabel,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                        }

                        Text(
                                text = s.setupLangLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                        )
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val isSel = selectedLanguage == lang
                                Box(
                                        modifier =
                                                Modifier.clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                                if (isSel)
                                                                        Color(0xFF19D3B8)
                                                                                .copy(alpha = 0.28f)
                                                                else Color.White.copy(alpha = 0.10f)
                                                        )
                                                        .border(
                                                                1.2.dp,
                                                                if (isSel) Color(0xFF19D3B8)
                                                                else Color.White.copy(alpha = 0.2f),
                                                                RoundedCornerShape(14.dp)
                                                        )
                                                        .clickable {
                                                            draft = draft.copy(preferredLanguage = lang.englishName)
                                                            onSelectLanguage(lang)
                                                        }
                                                        .padding(
                                                                horizontal = 12.dp,
                                                                vertical = 8.dp
                                                        )
                                ) {
                                    Text(
                                            text = "${lang.nativeName} (${lang.englishName})",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight =
                                                    if (isSel) FontWeight.ExtraBold
                                                    else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        SetupTextField(
                                label = s.setupAddressLabel,
                                value = draft.address,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(address = it)
                                }
                        )

                        Text(
                                text = s.setupMobilityLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                        )
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                            "Walks Independently",
                                            "Uses Walking Stick",
                                            "Walker / Wheelchair",
                                            "Hearing Assistance"
                                    )
                                    .forEach { mob ->
                                        val isSel = draft.mobilityStatus == mob
                                        Box(
                                                modifier =
                                                        Modifier.clip(RoundedCornerShape(14.dp))
                                                                .background(
                                                                        if (isSel) Color(0xFF7B2CBF)
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.10f
                                                                                )
                                                                )
                                                                .border(
                                                                        1.dp,
                                                                        if (isSel) Color(0xFFF6D38B)
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                ),
                                                                        RoundedCornerShape(14.dp)
                                                                )
                                                                .clickable {
                                                                    draft =
                                                                            draft.copy(
                                                                                    mobilityStatus =
                                                                                            mob
                                                                            )
                                                                }
                                                                .padding(
                                                                        horizontal = 12.dp,
                                                                        vertical = 7.dp
                                                                )
                                        ) {
                                            Text(
                                                    text = mob,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                        }
                    }

                    // SECTION 2: BODY MEASUREMENTS, VITALS & DAILY MEDICATION
                    SetupSectionCard(
                            badge = "STEP 2 OF 3",
                            title = s.setupStep2Title,
                            subtitle = s.setupStep2Sub
                    ) {
                        Text(
                                text = s.setupBloodGroupLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                        )
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                            "O+ Positive",
                                            "A+ Positive",
                                            "B+ Positive",
                                            "AB+ Positive",
                                            "O- Negative",
                                            "A- Negative",
                                            "B- Negative",
                                            "AB- Negative"
                                    )
                                    .forEach { bg ->
                                        val isSel = draft.bloodGroup == bg
                                        Box(
                                                modifier =
                                                        Modifier.clip(RoundedCornerShape(14.dp))
                                                                .background(
                                                                        if (isSel) Color(0xFFE63946)
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.10f
                                                                                )
                                                                )
                                                                .border(
                                                                        1.dp,
                                                                        if (isSel) Color.White
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                ),
                                                                        RoundedCornerShape(14.dp)
                                                                )
                                                                .clickable {
                                                                    draft =
                                                                            draft.copy(
                                                                                    bloodGroup = bg
                                                                            )
                                                                }
                                                                .padding(
                                                                        horizontal = 12.dp,
                                                                        vertical = 7.dp
                                                                )
                                        ) {
                                            Text(
                                                    text = bg,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                        }

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupHeightLabel,
                                        value = draft.heightCm,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = { draft = draft.copy(heightCm = it) },
                                        keyboardType = KeyboardType.Number
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupWeightLabel,
                                        value = draft.weightKg,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = { draft = draft.copy(weightKg = it) },
                                        keyboardType = KeyboardType.Number
                                )
                            }
                        }

                        // Live Auto-Calculated BMI Banner
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0xFF19D3B8).copy(alpha = 0.16f))
                                                .border(
                                                        1.dp,
                                                        Color(0xFF19D3B8),
                                                        RoundedCornerShape(16.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                    text = "${s.setupLiveBmi}: $bmiFormatted",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                    text = bmiStatus,
                                    color = Color(0xFF80ED99),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupBpLabel,
                                        value = draft.bloodPressure,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = { draft = draft.copy(bloodPressure = it) }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SetupTextField(
                                        label = s.setupSugarLabel,
                                        value = draft.bloodSugar,
                                        onNonEnglishDetected = { englishPopupTrigger++ },
                                        onValueChange = { draft = draft.copy(bloodSugar = it) }
                                )
                            }
                        }

                        SetupTextField(
                                label = s.setupAllergiesLabel,
                                value = draft.allergies,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = { draft = draft.copy(allergies = it) }
                        )

                        SetupTextField(
                                label = s.setupMedNameLabel,
                                value = draft.nextMedicineName,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = { draft = draft.copy(nextMedicineName = it) }
                        )

                        // Interactive Medicine Alarm Clock Time Setter (replaces random text field)
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(Color(0xFF261042))
                                                .border(
                                                        1.5.dp,
                                                        Color(0xFFF6D38B),
                                                        RoundedCornerShape(18.dp)
                                                )
                                                .bounceClick { showTimePicker = true }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                        modifier =
                                                Modifier.size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                                Color(0xFFF6D38B).copy(alpha = 0.2f)
                                                        )
                                                        .border(
                                                                1.dp,
                                                                Color(0xFFF6D38B),
                                                                CircleShape
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                            imageVector = Icons.Default.AccessAlarm,
                                            contentDescription = "Set Alarm Time",
                                            tint = Color(0xFFF6D38B),
                                            modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                            text = "${s.setupMedTimeLabel} (Alarm Clock)",
                                            color = Color.White.copy(alpha = 0.78f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                            text = "⏰ ${draft.nextMedicineTime}",
                                            color = Color(0xFF80ED99),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Box(
                                    modifier =
                                            Modifier.clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFF7B2CBF))
                                                    .border(
                                                            1.dp,
                                                            Color(0xFFF6D38B),
                                                            RoundedCornerShape(12.dp)
                                                    )
                                                    .bounceClick { showTimePicker = true }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                        text = "Set Time",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // SECTION 3: FAMILY PHONE NO & FAMILY DOCTOR PHONE NO (EMERGENCY SOS)
                    SetupSectionCard(
                            badge = "STEP 3 OF 3",
                            title = s.setupStep3Title,
                            subtitle = s.setupStep3Sub
                    ) {
                        SetupTextField(
                                label = s.setupFamilyNameLabel,
                                value = draft.emergencyContactName,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(emergencyContactName = it)
                                }
                        )

                        SetupTextField(
                                label = s.setupFamilyPhoneLabel,
                                value = draft.emergencyContactPhone,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(emergencyContactPhone = it)
                                },
                                keyboardType = KeyboardType.Phone
                        )

                        SetupTextField(
                                label = s.setupDoctorNameLabel,
                                value = draft.doctorName,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(doctorName = it)
                                }
                        )

                        SetupTextField(
                                label = s.setupDoctorPhoneLabel,
                                value = draft.doctorPhone,
                                onNonEnglishDetected = { englishPopupTrigger++ },
                                onValueChange = {
                                    validationError = null
                                    draft = draft.copy(doctorPhone = it)
                                },
                                keyboardType = KeyboardType.Phone
                        )
                    }

                    AnimatedVisibility(visible = validationError != null) {
                        Text(
                                text = validationError ?: "",
                                color = Color(0xFFFF85A1),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                        )
                    }

                    SaharaPrimaryButton(
                            text = if (isSaving) "Saving & Entering Sahara Care Portal..." else s.setupSaveBtn,
                            enabled = !isSaving,
                            onClick = {
                                if (isSaving) return@SaharaPrimaryButton
                                when {
                                    draft.fullName.isBlank() ->
                                            validationError =
                                                    "Please enter the Senior Citizen's full name"
                                    draft.phone.filter { it.isDigit() }.length < 7 ->
                                            validationError =
                                                    "Please enter a valid personal phone number"
                                    draft.address.isBlank() ->
                                            validationError =
                                                    "Please enter your residential address for deliveries"
                                    draft.emergencyContactPhone.filter { it.isDigit() }.length <
                                            7 ->
                                            validationError =
                                                    "Please enter a valid Family Member phone number"
                                    draft.doctorPhone.filter { it.isDigit() }.length < 7 ->
                                            validationError =
                                                    "Please enter a valid Family Doctor phone number"
                                    else -> {
                                        validationError = null
                                        isSaving = true
                                        scope.launch {
                                            try {
                                                val currentUid = SaharaFirebaseRepository.currentUserId() ?: draft.uid
                                                val newProfile =
                                                        draft.copy(
                                                                uid = currentUid,
                                                                preferredLanguage = selectedLanguage.englishName,
                                                                lastVitalsUpdated = "Just now",
                                                                isSeniorProfileCompleted = true
                                                        )

                                                val result =
                                                        SaharaFirebaseRepository.saveSeniorProfile(
                                                                profile = newProfile,
                                                                context = context
                                                        )

                                                result.onSuccess { savedProfile ->
                                                    SaharaPreferences.setSeniorProfileCompleted(context, currentUid, true)
                                                    SaharaPreferences.saveCachedSeniorProfile(context, savedProfile)
                                                    SaharaPreferences.setLastSelectedRole(context, UserRole.SENIOR)
                                                    Toast.makeText(
                                                                    context,
                                                                    "Profile Saved to Cloud!",
                                                                    Toast.LENGTH_SHORT
                                                            )
                                                            .show()
                                                    onCompleteSetup(savedProfile)
                                                }.onFailure { error ->
                                                    validationError = error.localizedMessage ?: "Failed to save profile"
                                                    Toast.makeText(
                                                                    context,
                                                                    "Error: ${error.localizedMessage}",
                                                                    Toast.LENGTH_LONG
                                                            )
                                                            .show()
                                                }
                                            } finally {
                                                isSaving = false
                                            }
                                        }
                                    }
                                }
                            }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Conditional Floating Popup Message ONLY when non-English character is entered
            AnimatedVisibility(
                    visible = showEnglishPopup,
                    modifier =
                            Modifier.align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(top = 14.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                        modifier =
                                Modifier.shadow(16.dp, RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFFE63946))
                                        .border(
                                                1.5.dp,
                                                Color(0xFFF6D38B),
                                                RoundedCornerShape(18.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                            text = s.englishOnlyPopupMsg,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupSectionCard(
        badge: String,
        title: String,
        subtitle: String,
        content: @Composable () -> Unit
) {
    val palette = LocalSaharaPalette.current
    Column(
            modifier =
                    Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF341857))
                            .border(
                                    1.dp,
                                    palette.cardBorder.copy(alpha = 0.55f),
                                    RoundedCornerShape(24.dp)
                            )
                            .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                    text = badge,
                    color = Color(0xFFF6D38B),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
            )
            Text(text = subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
        }
        content()
    }
}

@Composable
private fun SetupTextField(
        label: String,
        value: String,
        onNonEnglishDetected: () -> Unit,
        onValueChange: (String) -> Unit,
        keyboardType: KeyboardType = KeyboardType.Text
) {
    val palette = LocalSaharaPalette.current
    OutlinedTextField(
            value = value,
            onValueChange = { raw ->
                val filtered = filterEnglishOnlyInput(raw, onNonEnglishDetected)
                onValueChange(filtered)
            },
            label = { Text(text = label, color = palette.textSecondary, fontSize = 11.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(16.dp),
            colors =
                    OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = palette.secondaryAccent,
                            unfocusedBorderColor = palette.cardBorder.copy(alpha = 0.65f),
                            focusedContainerColor = Color(0xFF2B1349),
                            unfocusedContainerColor = Color(0xFF240F3F)
                    ),
            modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Dedicated Waiting Screen for Volunteers awaiting Admin Approval:
 * Displayed when a volunteer has applied and is waiting for an admin to approve them
 * but their approval status is still pending review.
 */
@Composable
fun VolunteerWaitingApprovalScreen(
    volunteerEmail: String,
    onCheckStatusClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onApprovedLive: (() -> Unit)? = null,
    onRejectedLive: (() -> Unit)? = null
) {
    val palette = LocalSaharaPalette.current
    val context = LocalContext.current
    var isChecking by remember { mutableStateOf(false) }
    var liveStatus by remember { mutableStateOf(VolunteerApprovalStatus.PENDING) }
    val coroutineScope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val registration = SaharaFirebaseRepository.listenToVolunteerStatus { status ->
            if (status != null) {
                liveStatus = status
                when (status) {
                    VolunteerApprovalStatus.APPROVED -> {
                        Toast.makeText(
                            context,
                            "Congratulations! Your volunteer profile has been approved!",
                            Toast.LENGTH_SHORT
                        ).show()
                        onApprovedLive?.invoke() ?: onCheckStatusClick()
                    }
                    VolunteerApprovalStatus.REJECTED -> {
                        onRejectedLive?.invoke()
                    }
                    VolunteerApprovalStatus.PENDING -> Unit
                }
            }
        }
        onDispose {
            registration?.remove()
        }
    }

    SaharaScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Sahara Emblem / Hourglass Badge
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                    .border(2.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⏳", fontSize = 42.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Status Chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "AWAITING ADMIN APPROVAL",
                    color = Color(0xFFFDE68A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Application Under Review",
                color = palette.textPrimary,
                fontSize = (22 * palette.textScale).sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Thank you for volunteering with Sahara. To protect senior citizen safety, our administration team reviews all volunteer profiles before granting access.",
                color = palette.textSecondary,
                fontSize = (13 * palette.textScale).sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Details card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(1.dp, palette.cardBorder.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Account", color = palette.textSecondary, fontSize = 12.sp)
                    Text(text = volunteerEmail, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Review Status", color = palette.textSecondary, fontSize = 12.sp)
                    Text(
                        text = liveStatus.label,
                        color = liveStatus.badgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Control Hub", color = palette.textSecondary, fontSize = 12.sp)
                    Text(text = "Bengaluru Desk", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Check Status Button
            SaharaPrimaryButton(
                text = if (isChecking) "Checking Status..." else "Check Approval Status",
                enabled = !isChecking,
                onClick = {
                    if (isChecking) return@SaharaPrimaryButton
                    isChecking = true
                    coroutineScope.launch {
                        try {
                            val routeResult = SaharaFirebaseRepository.resolvePostLoginRoute(
                                UserRole.VOLUNTEER,
                                context
                            )
                            when (routeResult.getOrNull()) {
                                "volunteer" -> onApprovedLive?.invoke() ?: onCheckStatusClick()
                                "volunteer_register" -> onRejectedLive?.invoke() ?: onCheckStatusClick()
                                else -> {
                                    onCheckStatusClick()
                                    Toast.makeText(
                                        context,
                                        "Your application is still pending Admin review.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            delay(500)
                        } finally {
                            isChecking = false
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Sign out button
            Text(
                text = "Sign Out / Switch Account",
                color = palette.secondaryAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onLogoutClick() }
                    .padding(8.dp)
            )
        }
    }
}

