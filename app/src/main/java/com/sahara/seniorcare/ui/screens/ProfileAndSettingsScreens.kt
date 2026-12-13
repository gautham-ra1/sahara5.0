package com.sahara.seniorcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahara.seniorcare.R
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.AppThemeOption
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.TextScaleOption
import com.sahara.seniorcare.model.UserRole
import com.sahara.seniorcare.model.filterEnglishOnlyInput
import com.sahara.seniorcare.ui.components.GlossyBackButton
import com.sahara.seniorcare.ui.components.ProfilePicturePickerDialog
import com.sahara.seniorcare.ui.components.ProfilePillButton
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.components.SeniorAvatarBadge
import com.sahara.seniorcare.ui.components.WavyCategoryHeader
import com.sahara.seniorcare.ui.components.bounceClick
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import com.sahara.seniorcare.ui.theme.LocalSaharaStrings
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    profile: SeniorProfileData,
    currentTheme: AppThemeOption,
    currentLanguage: AppLanguage,
    currentRole: UserRole,
    onUpdateProfile: (SeniorProfileData) -> Unit,
    onBackClick: () -> Unit,
    onPersonalInfoClick: () -> Unit,
    onBodyMeasurementsClick: () -> Unit,
    onAccountInfoClick: () -> Unit,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onInfoClick: () -> Unit,
    onSwitchOrLogoutClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val scrollState = rememberScrollState()
    var showAvatarPicker by remember { mutableStateOf(false) }

    if (showAvatarPicker) {
        ProfilePicturePickerDialog(
            currentPreset = profile.avatarPreset,
            currentCustomUri = profile.customPhotoUriString,
            onSelectPreset = { newPreset ->
                onUpdateProfile(profile.copy(avatarPreset = newPreset, customPhotoUriString = null))
            },
            onSelectCustomPhotoUri = { newUri ->
                onUpdateProfile(profile.copy(customPhotoUriString = newUri))
            },
            onDismiss = { showAvatarPicker = false }
        )
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
        ) {
            // Custom Wavy Purple Header matching Figma 'profile page' with embedded links + large changeable avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(288.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val wavePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.80f)
                        cubicTo(
                            w * 0.72f, h * 1.05f,
                            w * 0.42f, h * 0.62f,
                            0f, h * 0.76f
                        )
                        close()
                    }
                    drawPath(
                        path = wavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF7B3FE4),
                                Color(0xFF5D28A8),
                                Color(0xFF3E1975)
                            )
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = s.myProfileTitle,
                                color = Color.White,
                                fontSize = (26 * palette.textScale).sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${profile.fullName} • ${profile.age}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        GlossyBackButton(onClick = onBackClick)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left column: "Personal info >", "Body Measurements >", "Account Info >"
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            HeaderSubLink(
                                text = s.personalInfoLink,
                                onClick = onPersonalInfoClick
                            )
                            HeaderSubLink(
                                text = s.bodyMeasurementsLink,
                                onClick = onBodyMeasurementsClick
                            )
                            HeaderSubLink(
                                text = s.accountInfoLink,
                                onClick = onAccountInfoClick
                            )
                        }

                        // Right side: Large circular avatar with Camera Badge to change profile picture!
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 8.dp, end = 4.dp)
                        ) {
                            SeniorAvatarBadge(
                                size = 106,
                                avatarPreset = profile.avatarPreset,
                                customPhotoUriString = profile.customPhotoUriString,
                                showCameraBadge = true,
                                onClick = { showAvatarPicker = true }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = s.tapToChangePhoto,
                                color = Color(0xFFF6D38B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { showAvatarPicker = true }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Four Pill Buttons below the wave matching Figma 'profile page'
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ProfilePillButton(
                    label = s.themePillTitle,
                    subtitle = "${currentTheme.title} • Tap to customize colors & text size",
                    badgeText = "Active",
                    onClick = onThemeClick
                )

                ProfilePillButton(
                    label = s.languagePillTitle,
                    subtitle = "${currentLanguage.nativeName} (${currentLanguage.englishName})",
                    badgeText = currentLanguage.code.uppercase(),
                    onClick = onLanguageClick
                )

                ProfilePillButton(
                    label = s.infoPillTitle,
                    subtitle = "About SAHARA, Senior Safety & Voice Assistant Guide",
                    onClick = onInfoClick
                )

                ProfilePillButton(
                    label = s.logoutPillTitle,
                    subtitle = "Role Locked: ${currentRole.title} • Sign out to change account",
                    onClick = onSwitchOrLogoutClick
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Quick Senior Comfort Toggle (Daily Medicine Alarm Reminders)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (palette.isLight) palette.cardSurface
                            else Color(0xFF341857)
                        )
                        .border(1.dp, palette.cardBorder.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.quickSettingsTitle,
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color(0xFFF6D38B),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.dailyMedicineRemindersTitle,
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = s.dailyMedicineRemindersSub,
                                    color = palette.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Switch(
                            checked = profile.medicationRemindersEnabled,
                            onCheckedChange = {
                                onUpdateProfile(profile.copy(medicationRemindersEnabled = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = palette.primaryAccent
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun HeaderSubLink(
    text: String,
    onClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = (14 * palette.textScale).sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ThemeSelectionScreen(
    selectedTheme: AppThemeOption,
    selectedTextScale: TextScaleOption,
    highContrastBorders: Boolean,
    onSelectTheme: (AppThemeOption) -> Unit,
    onSelectTextScale: (TextScaleOption) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val scrollState = rememberScrollState()

    SaharaScreenBackground(useDarkSubpageStyle = !palette.isLight) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            WavyCategoryHeader(
                title = "Select Theme",
                waveStartColor = palette.primaryAccent,
                waveEndColor = palette.bgMid,
                onBackClick = onBackClick,
                subtitle = "Customize colors, contrast & text size for senior comfort"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                            )
                        )
                        .border(2.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live Preview • ${selectedTheme.title}",
                                color = palette.textPrimary,
                                fontSize = (15 * palette.textScale).sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SAHARA — Senior Care, Simplified",
                                color = palette.textSecondary,
                                fontSize = (13 * palette.textScale).sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.primaryAccent)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Active",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Color Themes",
                    color = palette.textPrimary,
                    fontSize = (17 * palette.textScale).sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                AppThemeOption.entries.forEach { option ->
                    val isSelected = option == selectedTheme
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (palette.isLight) palette.cardSurface
                                else Color(0xFF341857)
                            )
                            .border(
                                width = if (isSelected) 2.2.dp else 1.dp,
                                color = if (isSelected) option.secondaryAccent else palette.cardBorder.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .bounceClick { onSelectTheme(option) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(option.bgTop, option.bgMid, option.primaryAccent)
                                    )
                                )
                                .border(2.dp, option.secondaryAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = option.title,
                                    color = palette.textPrimary,
                                    fontSize = (15 * palette.textScale).sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(option.primaryAccent.copy(alpha = 0.25f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = option.badge,
                                        color = palette.textPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.subtitle,
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Senior Readability & Accessibility",
                    color = palette.textPrimary,
                    fontSize = (17 * palette.textScale).sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextScaleOption.entries.forEach { scaleOption ->
                        val isSelected = scaleOption == selectedTextScale
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) palette.primaryAccent
                                    else Color.White.copy(alpha = 0.12f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else palette.cardBorder.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectTextScale(scaleOption) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.FormatSize,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = scaleOption.label,
                                    color = if (isSelected) Color.White else palette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (palette.isLight) palette.cardSurface
                            else Color(0xFF341857)
                        )
                        .border(1.dp, palette.cardBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Contrast,
                            contentDescription = null,
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "High-Contrast Golden Borders",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Adds crisp luminous outlines to all buttons & cards",
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = highContrastBorders,
                        onCheckedChange = onToggleHighContrast,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.primaryAccent
                        )
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            WavyCategoryHeader(
                title = s.languagePillTitle,
                waveStartColor = Color(0xFF19D3B8),
                waveEndColor = Color(0xFF341A60),
                onBackClick = onBackClick,
                subtitle = s.setupLangLabel
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val isSelected = lang == selectedLanguage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isSelected) Color(0xFF532882)
                                else Color(0xFF341857)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFF19D3B8) else palette.cardBorder.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .bounceClick { onSelectLanguage(lang) }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${lang.nativeName} (${lang.englishName})",
                                color = Color.White,
                                fontSize = (16 * palette.textScale).sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${lang.greetingPrefix}, John! — ${lang.welcomeBack}\"",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF19D3B8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFF0A2E2A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Enhanced Personal Info Screen:
 * Includes Profile Picture editor at the top (via Camera badge on avatar), Gender selector pills,
 * Family Emergency Contact, and Family Doctor details.
 */
@Composable
fun PersonalInfoScreen(
    profile: SeniorProfileData,
    onUpdateProfile: (SeniorProfileData) -> Unit,
    onBackClick: () -> Unit,
    onSaveProfileAsync: (suspend (SeniorProfileData) -> Result<SeniorProfileData>)? = null
) {
    val s = LocalSaharaStrings.current
    val scope = rememberCoroutineScope()
    var fullName by remember(profile.uid) { mutableStateOf(profile.fullName) }
    var phone by remember(profile.uid) { mutableStateOf(profile.phone) }
    var age by remember(profile.uid) { mutableStateOf(profile.age) }
    var gender by remember(profile.uid) { mutableStateOf(profile.gender) }
    var address by remember(profile.uid) { mutableStateOf(profile.address) }
    var emergencyName by remember(profile.uid) { mutableStateOf(profile.emergencyContactName) }
    var emergencyPhone by remember(profile.uid) { mutableStateOf(profile.emergencyContactPhone) }
    var doctorName by remember(profile.uid) { mutableStateOf(profile.doctorName) }
    var doctorPhone by remember(profile.uid) { mutableStateOf(profile.doctorPhone) }
    var isSaving by remember { mutableStateOf(false) }
    var savedToast by remember { mutableStateOf(false) }
    var showPhotoPicker by remember { mutableStateOf(false) }
    var englishPopupTrigger by remember { mutableIntStateOf(0) }
    var showEnglishPopup by remember { mutableStateOf(false) }

    LaunchedEffect(englishPopupTrigger) {
        if (englishPopupTrigger > 0) {
            showEnglishPopup = true
            delay(3000)
            showEnglishPopup = false
        }
    }

    if (showPhotoPicker) {
        ProfilePicturePickerDialog(
            currentPreset = profile.avatarPreset,
            currentCustomUri = profile.customPhotoUriString,
            onSelectPreset = { newPreset ->
                onUpdateProfile(profile.copy(avatarPreset = newPreset, customPhotoUriString = null))
            },
            onSelectCustomPhotoUri = { newUri ->
                onUpdateProfile(profile.copy(customPhotoUriString = newUri))
            },
            onDismiss = { showPhotoPicker = false }
        )
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                WavyCategoryHeader(
                    title = s.personalInfoLink,
                    waveStartColor = Color(0xFF7B3FE4),
                    waveEndColor = Color(0xFF281847),
                    onBackClick = onBackClick,
                    subtitle = s.setupSubtitle
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Profile Picture Row inside Personal Info (No redundant Edit button; camera badge on avatar is used)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF341857))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                            .clickable { showPhotoPicker = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeniorAvatarBadge(
                            size = 64,
                            avatarPreset = profile.avatarPreset,
                            customPhotoUriString = profile.customPhotoUriString,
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

                    EditableProfileField(
                        label = s.setupFullNameLabel,
                        value = fullName,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) { fullName = it; savedToast = false }

                    EditableProfileField(
                        label = s.setupPhoneLabel,
                        value = phone,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) { phone = it; savedToast = false }

                    // Age & Gender Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            EditableProfileField(
                                label = s.setupAgeLabel,
                                value = age,
                                onNonEnglishDetected = { englishPopupTrigger++ }
                            ) { age = it; savedToast = false }
                        }
                        Row(
                            modifier = Modifier.weight(1.2f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Male" to s.genderMale,
                                "Female" to s.genderFemale,
                                "Other" to s.genderOther
                            ).forEach { (gKey, gLabel) ->
                                val isSelected = gender.equals(gKey, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) Color(0xFF7B2CBF) else Color(0xFF2B1349))
                                        .border(
                                            1.dp,
                                            if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { gender = gKey; savedToast = false }
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gLabel,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    EditableProfileField(
                        label = s.setupAddressLabel,
                        value = address,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        address = it; savedToast = false
                    }
                    EditableProfileField(
                        label = s.setupFamilyNameLabel,
                        value = emergencyName,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        emergencyName = it; savedToast = false
                    }
                    EditableProfileField(
                        label = s.setupFamilyPhoneLabel,
                        value = emergencyPhone,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        emergencyPhone = it; savedToast = false
                    }
                    EditableProfileField(
                        label = s.setupDoctorNameLabel,
                        value = doctorName,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        doctorName = it; savedToast = false
                    }
                    EditableProfileField(
                        label = s.setupDoctorPhoneLabel,
                        value = doctorPhone,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        doctorPhone = it; savedToast = false
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    SaharaPrimaryButton(
                        text = when {
                            isSaving -> "Saving..."
                            savedToast -> "✓ ${s.personalInfoLink}"
                            else -> s.setupSaveBtn
                        },
                        enabled = !isSaving,
                        onClick = {
                            if (isSaving) return@SaharaPrimaryButton
                            val updated = profile.copy(
                                fullName = fullName.trim(),
                                phone = phone.trim(),
                                age = age.trim(),
                                gender = gender,
                                address = address.trim(),
                                emergencyContactName = emergencyName.trim(),
                                emergencyContactPhone = emergencyPhone.trim(),
                                doctorName = doctorName.trim(),
                                doctorPhone = doctorPhone.trim()
                            )
                            if (onSaveProfileAsync != null) {
                                isSaving = true
                                scope.launch {
                                    try {
                                        val res = onSaveProfileAsync(updated)
                                        onUpdateProfile(res.getOrDefault(updated))
                                        savedToast = true
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            } else {
                                onUpdateProfile(updated)
                                savedToast = true
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Conditional Floating Popup Message ONLY when non-English character is entered
            AnimatedVisibility(
                visible = showEnglishPopup,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 14.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFE63946))
                        .border(1.5.dp, Color(0xFFF6D38B), RoundedCornerShape(18.dp))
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

/**
 * Enhanced Body Measurements & Vitals Screen:
 * Automatically computes BMI from Height (cm) & Weight (kg), lets the senior select Blood Group via 1-tap pills,
 * and shows health status badges.
 */
@Composable
fun BodyMeasurementsScreen(
    profile: SeniorProfileData,
    onUpdateProfile: (SeniorProfileData) -> Unit,
    onBackClick: () -> Unit,
    onSaveProfileAsync: (suspend (SeniorProfileData) -> Result<SeniorProfileData>)? = null
) {
    val s = LocalSaharaStrings.current
    val scope = rememberCoroutineScope()
    var bloodGroup by remember(profile.uid) { mutableStateOf(profile.bloodGroup) }
    var heightCm by remember(profile.uid) { mutableStateOf(profile.heightCm) }
    var weightKg by remember(profile.uid) { mutableStateOf(profile.weightKg) }
    var bp by remember(profile.uid) { mutableStateOf(profile.bloodPressure) }
    var sugar by remember(profile.uid) { mutableStateOf(profile.bloodSugar) }
    var heartRate by remember(profile.uid) { mutableStateOf(profile.heartRate) }
    var allergies by remember(profile.uid) { mutableStateOf(profile.allergies) }
    var nextMedicine by remember(profile.uid) { mutableStateOf(profile.nextMedicineName) }
    var isSaving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var englishPopupTrigger by remember { mutableIntStateOf(0) }
    var showEnglishPopup by remember { mutableStateOf(false) }

    LaunchedEffect(englishPopupTrigger) {
        if (englishPopupTrigger > 0) {
            showEnglishPopup = true
            delay(3000)
            showEnglishPopup = false
        }
    }

    // Live BMI Calculation
    val bmiPair: Pair<String, String> = remember(heightCm, weightKg) {
        val hMeters = (heightCm.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 172.0) / 100.0
        val wKg = weightKg.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 68.5
        if (hMeters > 0.5) {
            val bmi = wKg / (hMeters * hMeters)
            val status = when {
                bmi < 18.5 -> "Underweight"
                bmi < 25.0 -> "Healthy BMI"
                bmi < 30.0 -> "Moderately High"
                else -> "High BMI"
            }
            String.format(Locale.US, "%.1f", bmi) to status
        } else {
            "23.2" to "Healthy BMI"
        }
    }

    val bloodGroups = listOf("O+ Positive", "O- Negative", "A+ Positive", "B+ Positive", "AB+ Positive")

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                WavyCategoryHeader(
                    title = s.bodyMeasurementsLink,
                    waveStartColor = Color(0xFF2B8DFF),
                    waveEndColor = Color(0xFF281952),
                    onBackClick = onBackClick,
                    subtitle = "Last recorded: ${profile.lastVitalsUpdated}"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live BMI + Heart Rate + Blood Group Summary Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricCard(
                            label = s.setupLiveBmi,
                            value = bmiPair.first,
                            subBadge = bmiPair.second,
                            accent = Color(0xFF2A9D8F),
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricCard(
                            label = s.setupBloodGroupLabel,
                            value = bloodGroup.substringBefore(" "),
                            subBadge = "Verified ID",
                            accent = Color(0xFFE63946),
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricCard(
                            label = "Heart Rate",
                            value = heartRate,
                            subBadge = "Resting",
                            accent = Color(0xFFF4A261),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Quick Blood Group Selector Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bloodGroups.forEach { bg ->
                            val isSelected = bloodGroup == bg
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) Color(0xFFE63946) else Color(0xFF341857))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                    .clickable { bloodGroup = bg; saved = false }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = bg,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            EditableProfileField(
                                label = s.setupHeightLabel,
                                value = heightCm,
                                onNonEnglishDetected = { englishPopupTrigger++ }
                            ) { heightCm = it; saved = false }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            EditableProfileField(
                                label = s.setupWeightLabel,
                                value = weightKg,
                                onNonEnglishDetected = { englishPopupTrigger++ }
                            ) { weightKg = it; saved = false }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            EditableProfileField(
                                label = s.setupBpLabel,
                                value = bp,
                                onNonEnglishDetected = { englishPopupTrigger++ }
                            ) { bp = it; saved = false }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            EditableProfileField(
                                label = s.setupSugarLabel,
                                value = sugar,
                                onNonEnglishDetected = { englishPopupTrigger++ }
                            ) { sugar = it; saved = false }
                        }
                    }

                    EditableProfileField(
                        label = "Heart Rate (bpm)",
                        value = heartRate,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        heartRate = it; saved = false
                    }
                    EditableProfileField(
                        label = s.setupMedNameLabel,
                        value = nextMedicine,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        nextMedicine = it; saved = false
                    }
                    EditableProfileField(
                        label = s.setupAllergiesLabel,
                        value = allergies,
                        onNonEnglishDetected = { englishPopupTrigger++ }
                    ) {
                        allergies = it; saved = false
                    }

                    SaharaPrimaryButton(
                        text = when {
                            isSaving -> "Saving..."
                            saved -> "✓ ${s.bodyMeasurementsLink}"
                            else -> s.setupSaveBtn
                        },
                        enabled = !isSaving,
                        onClick = {
                            if (isSaving) return@SaharaPrimaryButton
                            val updated = profile.copy(
                                bloodGroup = bloodGroup,
                                heightCm = heightCm.trim(),
                                weightKg = weightKg.trim(),
                                bloodPressure = bp.trim(),
                                bloodSugar = sugar.trim(),
                                heartRate = heartRate.trim(),
                                allergies = allergies.trim(),
                                nextMedicineName = nextMedicine.trim(),
                                lastVitalsUpdated = "Just now"
                            )
                            if (onSaveProfileAsync != null) {
                                isSaving = true
                                scope.launch {
                                    try {
                                        val res = onSaveProfileAsync(updated)
                                        onUpdateProfile(res.getOrDefault(updated))
                                        saved = true
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            } else {
                                onUpdateProfile(updated)
                                saved = true
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Conditional Floating Popup Message ONLY when non-English character is entered
            AnimatedVisibility(
                visible = showEnglishPopup,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 14.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFE63946))
                        .border(1.5.dp, Color(0xFFF6D38B), RoundedCornerShape(18.dp))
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
private fun VitalMetricCard(
    label: String,
    value: String,
    subBadge: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF3A1B5E))
            .border(1.2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subBadge,
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Account Info & Locked Session Role Screen with Logout Confirmation Dialog.
 * Senior Citizen and Volunteer roles are strictly locked once entered after authentication.
 */
@Composable
fun AccountAndSwitchScreen(
    profile: SeniorProfileData,
    currentRole: UserRole,
    onLogoutToSplash: () -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = Color(0xFF281246),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.85f),
            title = {
                Text(
                    text = "Log Out of SAHARA?",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "Logging out will end your current ${currentRole.title} session. You will need to sign in again to access Sahara."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onLogoutToSplash()
                    }
                ) {
                    Text(
                        text = "Yes, Log Out",
                        color = Color(0xFFFF758F),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text(
                        text = "Stay Signed In",
                        color = Color(0xFF80ED99),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            WavyCategoryHeader(
                title = s.accountInfoLink,
                waveStartColor = Color(0xFFE0871B),
                waveEndColor = Color(0xFF2C1B4E),
                onBackClick = onBackClick,
                subtitle = "Verified Sahara Account & Locked Session Role"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF3A1B5E))
                        .border(1.dp, palette.cardBorder.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeniorAvatarBadge(
                        size = 64,
                        avatarPreset = profile.avatarPreset,
                        customPhotoUriString = profile.customPhotoUriString
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifBlank { currentRole.title },
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val contactLine = buildString {
                            if (profile.phone.isNotBlank()) {
                                append("${profile.countryCode} ${profile.phone}".trim())
                            }
                            if (profile.email.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append(profile.email)
                            }
                        }.ifBlank { "Verified Sahara Member" }
                        Text(
                            text = contactLine,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF2B9348))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "✓ OTP Verified • ${currentRole.title}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "Active Session Role (Locked)",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Active Role Card — Strictly Read-Only & Locked for this session
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF532882))
                        .border(
                            width = 2.dp,
                            color = Color(0xFFF6C667),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentRole.title,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF6C667).copy(alpha = 0.2f))
                                    .border(1.dp, Color(0xFFF6C667), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LOCKED ROLE",
                                    color = Color(0xFFF6C667),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentRole.subtitle,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF80ED99),
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Role Immutability Security Notice
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF2D144B))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "🔒 Role Switching Disabled After Login",
                        color = Color(0xFFF6D38B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "For senior safety and account integrity, a Senior Citizen and a Volunteer cannot switch roles after entering a portal. To enter under a different account or role, you must log out and complete OTP verification.",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Logout Button triggers confirmation dialog first
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFFB91C1C))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                        .bounceClick { showLogoutConfirmDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.logoutPillTitle,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppInfoScreen(
    onBackClick: () -> Unit
) {
    val s = LocalSaharaStrings.current
    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            WavyCategoryHeader(
                title = s.infoPillTitle,
                waveStartColor = Color(0xFFD9A05B),
                waveEndColor = Color(0xFF3A284E),
                onBackClick = onBackClick,
                subtitle = "Senior Care, Simplified • Version 1.0.0"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFFFCF8EE))
                        .border(2.dp, Color(0xFFD9A05B), RoundedCornerShape(28.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sahara_logo_full),
                        contentDescription = "SAHARA - Senior Care, Simplified Full Logo",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }

                InfoFeatureCard(
                    title = "One-Tap Voice, Text & Prescription Photo Requests",
                    description = "Seniors can request Medical, Essential, Travel, Grocery, or companionship help using preset chips, a voice recording, or by attaching a photo of their prescription/grocery list."
                )

                InfoFeatureCard(
                    title = "Verified Community Volunteers",
                    description = "Nearby volunteers see urgency levels, distance, blood group/allergies for medical requests, can play the senior's voice note, call directly, and mark tasks done."
                )

                InfoFeatureCard(
                    title = "24/7 Emergency SOS & Daily Pill Tracker",
                    description = "Dedicated emergency beacon shares live location and medical ID with family caregivers, doctors, and ambulance dispatch."
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun InfoFeatureCard(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF3A1B5E))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFFF6D38B),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun EditableProfileField(
    label: String,
    value: String,
    onNonEnglishDetected: () -> Unit = {},
    onValueChange: (String) -> Unit
) {
    val palette = LocalSaharaPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = filterEnglishOnlyInput(raw, onNonEnglishDetected)
            onValueChange(filtered)
        },
        label = {
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 12.sp
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = palette.secondaryAccent,
            unfocusedBorderColor = palette.cardBorder.copy(alpha = 0.65f),
            focusedContainerColor = Color(0xFF341857),
            unfocusedContainerColor = Color(0xFF2B1349)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
