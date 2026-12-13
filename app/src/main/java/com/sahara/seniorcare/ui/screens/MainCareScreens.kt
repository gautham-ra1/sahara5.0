package com.sahara.seniorcare.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import java.io.File
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahara.seniorcare.device.SaharaVoiceAudioEngine
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.HelpCategory
import com.sahara.seniorcare.model.HelpRequest
import com.sahara.seniorcare.model.PreferredTimeSlot
import com.sahara.seniorcare.model.RequestStatus
import com.sahara.seniorcare.model.RequestUrgency
import com.sahara.seniorcare.model.SaharaStrings
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.filterEnglishOnlyInput
import com.sahara.seniorcare.ui.components.GlossyBackButton
import com.sahara.seniorcare.ui.components.GlowingMicButton
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.components.SeniorAvatarBadge
import com.sahara.seniorcare.ui.components.VoiceNotePlayerBar
import com.sahara.seniorcare.ui.components.WavyCategoryHeader
import com.sahara.seniorcare.ui.components.bounceClick
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import com.sahara.seniorcare.ui.theme.LocalSaharaStrings
import kotlinx.coroutines.delay

fun HelpCategory.localizedName(s: SaharaStrings): String = when (this) {
    HelpCategory.MEDICAL -> s.catMedical
    HelpCategory.ESSENTIAL -> s.catEssential
    HelpCategory.TRAVEL -> s.catTravel
    HelpCategory.GROCERY -> s.catGrocery
    HelpCategory.OTHER -> s.catOther
}

/**
 * Senior Citizen Real-Time Firebase Backend Bridge.
 * Automatically listens to the Senior's Firestore profile and active help requests,
 * and exposes actions like daily medicine toggle.
 */
@Composable
fun SeniorHomeBackendBridge() {
    val scope = rememberCoroutineScope()
    var seniorProfile by remember { mutableStateOf<SeniorProfileData?>(null) }
    var activeRequest by remember { mutableStateOf<HelpRequest?>(null) }

    // 1. Start Real-Time Listeners when screen opens
    DisposableEffect(Unit) {
        val profileListener = SaharaFirebaseRepository.listenToSeniorProfile { profile ->
            seniorProfile = profile
        }
        val requestListener = SaharaFirebaseRepository.listenToSeniorActiveRequest { req ->
            activeRequest = req
        }
        onDispose {
            profileListener?.remove()
            requestListener?.remove()
        }
    }

    // 2. Example: Calling backend when Senior taps "Mark Taken" on Medicine Bar
    val onMedicineToggleClicked: (Boolean) -> Unit = { isTaken ->
        scope.launch {
            SaharaFirebaseRepository.toggleMedicineTaken(isTaken)
        }
    }
}

/**
 * Senior Citizen Portal Home Screen (Accessible ONLY when authenticated as UserRole.SENIOR)
 */
@Composable
fun HomeScreen(
    profile: SeniorProfileData,
    language: AppLanguage,
    requests: List<HelpRequest>,
    onToggleMedicineTaken: () -> Unit,
    onEditAlarmTimeClick: () -> Unit = {},
    onRingAlarmClick: () -> Unit = {},
    onCancelRequest: (String) -> Unit,
    onCategoryClick: (HelpCategory) -> Unit,
    onEmergencyClick: () -> Unit,
    onProfileClick: () -> Unit,
    onThemePageClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val scrollState = rememberScrollState()
    val seniorFirstName = profile.fullName.substringBefore(" ").ifBlank { "Friend" }
    val activeRequests = remember(requests) {
        requests
            .filter { it.status != RequestStatus.COMPLETED }
            .sortedByDescending { it.createdAt }
    }
    var activeVolunteerCallBanner by remember { mutableStateOf<String?>(null) }
    var cancellingRequestId by remember { mutableStateOf<String?>(null) }

    SaharaScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Top Greeting Header matching Figma ("Namaste, John! / Welcome back" + Avatar on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${s.greetingPrefix}, $seniorFirstName!",
                            color = palette.textSecondary,
                            fontSize = (13 * palette.textScale).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = s.seniorPortalBadge,
                                color = Color(0xFFF6D38B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = s.welcomeBack,
                        color = palette.textPrimary,
                        fontSize = (24 * palette.textScale).sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, palette.cardBorder.copy(alpha = 0.6f), CircleShape)
                            .bounceClick(onClick = onThemePageClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Select Theme",
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    SeniorAvatarBadge(
                        size = 50,
                        avatarPreset = profile.avatarPreset,
                        customPhotoUriString = profile.customPhotoUriString,
                        showCameraBadge = false,
                        onClick = onProfileClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Daily Senior Medication Alarm Clock Bar
            if (profile.medicationRemindersEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (profile.medicineTakenToday) Color(0xFF1F6E43).copy(alpha = 0.45f)
                            else Color.Black.copy(alpha = 0.24f)
                        )
                        .border(
                            1.dp,
                            if (profile.medicineTakenToday) Color(0xFF80ED99)
                            else palette.cardBorder.copy(alpha = 0.55f),
                            RoundedCornerShape(18.dp)
                        )
                        .bounceClick(onClick = onToggleMedicineTaken)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (profile.medicineTakenToday) Icons.Default.CheckCircle else Icons.Default.Medication,
                            contentDescription = null,
                            tint = if (profile.medicineTakenToday) Color(0xFF80ED99) else Color(0xFFF6D38B),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (profile.medicineTakenToday) {
                                    s.medicineTakenTitle
                                } else {
                                    "${s.medicineReminderPrefix}: ${profile.nextMedicineName}"
                                },
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (profile.medicineTakenToday) {
                                    s.medicineTakenSub
                                } else {
                                    "⏰ ${s.medicineScheduledPrefix}: ${profile.nextMedicineTime}"
                                },
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!profile.medicineTakenToday) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE09F3E).copy(alpha = 0.28f))
                                    .border(1.dp, Color(0xFFF6D38B), RoundedCornerShape(10.dp))
                                    .bounceClick(onClick = onEditAlarmTimeClick)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "⏰",
                                    color = Color(0xFFF6D38B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE63946))
                                    .bounceClick(onClick = onRingAlarmClick)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "🔔",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (profile.medicineTakenToday) Color(0xFF2B9348)
                                    else Color(0xFF7B2CBF)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (profile.medicineTakenToday) s.doneBtn else s.markTakenBtn,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Row 1 of 2x2 Grid: Medical & Essential
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HomeCategoryCard(
                    category = HelpCategory.MEDICAL,
                    icon = Icons.Default.LocalHospital,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(HelpCategory.MEDICAL) }
                )
                HomeCategoryCard(
                    category = HelpCategory.ESSENTIAL,
                    icon = Icons.Default.Lightbulb,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(HelpCategory.ESSENTIAL) }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Row 2 of 2x2 Grid: Travel & Grocery
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HomeCategoryCard(
                    category = HelpCategory.TRAVEL,
                    icon = Icons.Default.DirectionsCar,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(HelpCategory.TRAVEL) }
                )
                HomeCategoryCard(
                    category = HelpCategory.GROCERY,
                    icon = Icons.Default.ShoppingCart,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(HelpCategory.GROCERY) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Full-width "Other" button matching Figma
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(14.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                HelpCategory.OTHER.cardTopColor,
                                HelpCategory.OTHER.cardBottomColor
                            )
                        )
                    )
                    .border(
                        width = if (palette.highContrastBorders) 2.dp else 1.dp,
                        color = Color.White.copy(alpha = 0.38f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .bounceClick { onCategoryClick(HelpCategory.OTHER) },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.catOther,
                        color = Color.White,
                        fontSize = (17 * palette.textScale).sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Full-width "Emergency" button matching Figma crimson gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFFFF2E2E))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF981B1B),
                                Color(0xFFE62E25),
                                Color(0xFFC41E18)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = Color(0xFFFFB4A9).copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .bounceClick(onClick = onEmergencyClick),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Emergency,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.catEmergency,
                        color = Color.White,
                        fontSize = (17 * palette.textScale).sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Senior Citizen's Own Request Status Tracker
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.26f))
                    .border(1.dp, palette.cardBorder.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF9D4EDD).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = null,
                                tint = Color(0xFFF6D38B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${s.mySentHelpRequests} (${activeRequests.size})",
                                color = palette.textPrimary,
                                fontSize = (14 * palette.textScale).sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.liveVolunteerUpdates,
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                if (activeVolunteerCallBanner != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2B6CB0))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeVolunteerCallBanner ?: "",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.endCallBtn,
                            color = Color(0xFFFFB4A2),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { activeVolunteerCallBanner = null }
                        )
                    }
                }

                if (activeRequests.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val latest = activeRequests.first()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${latest.category.localizedName(s)} • ${
                                    if (latest.status == RequestStatus.ACCEPTED) "${s.acceptedByPrefix} ${latest.assignedVolunteerName} (ETA 8m)"
                                    else s.broadcastingToVolunteers
                                }",
                                color = if (latest.status == RequestStatus.ACCEPTED) Color(0xFF80ED99) else Color(0xFFF6D38B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = latest.message,
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (latest.status == RequestStatus.ACCEPTED) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2B9348))
                                    .clickable {
                                        val volName = latest.assignedVolunteerName ?: "Volunteer"
                                        activeVolunteerCallBanner = "📞 ${s.callBtn} $volName..."
                                        val dialPhone = latest.assignedVolunteerPhone
                                        if (!dialPhone.isNullOrBlank()) {
                                            SaharaVoiceAudioEngine.openPhoneDialer(context, dialPhone)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = s.callBtn,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (cancellingRequestId == latest.id) "..." else s.cancelBtn,
                            color = Color(0xFFFF85A1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(enabled = cancellingRequestId != latest.id) {
                                cancellingRequestId = latest.id
                                onCancelRequest(latest.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryCard(
    category: HelpCategory,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val localizedCategoryTitle = category.localizedName(s)

    Box(
        modifier = modifier
            .height(168.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = category.cardTopColor,
                spotColor = category.cardBottomColor
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        category.cardTopColor,
                        category.cardBottomColor
                    )
                )
            )
            .border(
                width = if (palette.highContrastBorders) 2.2.dp else 1.2.dp,
                color = Color.White.copy(alpha = if (palette.highContrastBorders) 0.85f else 0.32f),
                shape = RoundedCornerShape(24.dp)
            )
            .bounceClick(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.18f, size.height * 0.18f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = localizedCategoryTitle,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = localizedCategoryTitle,
                color = Color.White,
                fontSize = (18 * palette.textScale).sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Senior Citizen Category Request Screen (Medical, Essential, Travel, Grocery, Other).
 * Submitting a request notifies nearby volunteers and returns the Senior Citizen to their Home Screen tracker.
 */
@Composable
fun CategoryRequestScreen(
    category: HelpCategory,
    seniorAddress: String,
    onBackClick: () -> Unit,
    onSendRequest: (
        message: String,
        voiceDuration: String,
        hasVoice: Boolean,
        urgency: RequestUrgency,
        timeSlot: PreferredTimeSlot,
        attachmentLabel: String?
    ) -> Unit = { _, _, _, _, _, _ -> },
    onSubmitRequestAsync: (suspend (
        message: String,
        voiceFile: File?,
        voiceDuration: String,
        urgency: RequestUrgency,
        timeSlot: PreferredTimeSlot,
        attachmentUri: Uri?,
        attachmentLabel: String?
    ) -> Result<HelpRequest>)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val localizedCategoryName = category.localizedName(s)
    var messageText by remember(category) { mutableStateOf(category.defaultTestMessage) }
    var selectedUrgency by remember { mutableStateOf(RequestUrgency.TODAY) }
    var selectedTimeSlot by remember { mutableStateOf(PreferredTimeSlot.ASAP) }
    var attachedImageUri by remember(category) { mutableStateOf<Uri?>(null) }
    var attachedDocumentLabel by remember(category) { mutableStateOf<String?>(null) }
    var recordedAudioFile by remember(category) { mutableStateOf<File?>(null) }

    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var hasRecordedClip by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var showSentBanner by remember { mutableStateOf(false) }
    var englishPopupTrigger by remember { mutableIntStateOf(0) }
    var showEnglishPopup by remember { mutableStateOf(false) }

    DisposableEffect(category) {
        SaharaVoiceAudioEngine.clearLastRecordedFile()
        onDispose {
            if (isRecording) {
                SaharaVoiceAudioEngine.stopRecordingVoiceNote()
            }
        }
    }

    LaunchedEffect(englishPopupTrigger) {
        if (englishPopupTrigger > 0) {
            showEnglishPopup = true
            delay(3000)
            showEnglishPopup = false
        }
    }

    val attachmentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedImageUri = uri
            val cleanSegment = uri.lastPathSegment?.substringAfterLast('/')?.take(24) ?: "Attached"
            attachedDocumentLabel = "${category.displayName}_Photo_$cleanSegment.jpg"
        }
    }

    // Audio-to-Text (Speech-to-Text) Converter Launcher for the Medical / Category Mic Button
    val speechToTextLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val savedAudioPath = SaharaVoiceAudioEngine.stopRecordingVoiceNote()
        val savedAudio = savedAudioPath?.let { File(it) }
        isRecording = false
        if (savedAudio != null && savedAudio.exists() && savedAudio.length() > 0L) {
            recordedAudioFile = savedAudio
            hasRecordedClip = true
        }
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenMatches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val transcribedText = spokenMatches?.firstOrNull()?.trim()
            if (!transcribedText.isNullOrEmpty()) {
                val englishClean = filterEnglishOnlyInput(transcribedText) {
                    englishPopupTrigger++
                }
                if (englishClean.isNotBlank()) {
                    messageText = englishClean
                }
                if (recordSeconds < 2) recordSeconds = 6
            }
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordSeconds = 0
            while (isRecording) {
                delay(1000)
                recordSeconds++
            }
        }
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WavyCategoryHeader(
                    title = localizedCategoryName,
                    waveStartColor = category.waveStartColor,
                    waveEndColor = category.waveEndColor,
                    onBackClick = onBackClick,
                    subtitle = "📍 ${s.deliveringHelpTo}: ${seniorAddress.substringBefore(",")}"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RequestUrgency.entries.forEach { urgency ->
                            val isSelected = selectedUrgency == urgency
                            val urgencyLabel = when (urgency) {
                                RequestUrgency.URGENT -> s.urgencyImmediate
                                RequestUrgency.TODAY -> s.urgencyToday
                                RequestUrgency.SCHEDULED -> s.urgencyScheduled
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) urgency.badgeColor
                                        else Color.White.copy(alpha = 0.10f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedUrgency = urgency }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = urgencyLabel,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        PreferredTimeSlot.entries.forEach { slot ->
                            val isSelected = selectedTimeSlot == slot
                            val slotLabel = when (slot) {
                                PreferredTimeSlot.ASAP -> s.slotAsap
                                PreferredTimeSlot.MORNING -> s.slotMorning
                                PreferredTimeSlot.EVENING -> s.slotEvening
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) Color(0xFF6A29B5)
                                        else Color.White.copy(alpha = 0.08f)
                                    )
                                    .clickable { selectedTimeSlot = slot }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = slotLabel,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        category.quickPrompts.forEach { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(category.waveStartColor.copy(alpha = 0.18f))
                                    .border(
                                        1.dp,
                                        category.waveStartColor.copy(alpha = 0.55f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { messageText = prompt }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .shadow(16.dp, RoundedCornerShape(34.dp))
                            .clip(RoundedCornerShape(34.dp))
                            .background(
                                if (palette.isLight) palette.cardSurface
                                else Color(0xFF3A1B5E)
                            )
                            .border(
                                width = 1.4.dp,
                                color = Color(0xFF7B46B8).copy(alpha = 0.7f),
                                shape = RoundedCornerShape(34.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${s.yourRequestMessage}:",
                                    color = palette.textSecondary.copy(alpha = 0.75f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (messageText.isNotEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .clickable { messageText = "" }
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = s.clearText,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = s.clearText,
                                            color = Color.White,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            BasicTextField(
                                value = messageText,
                                onValueChange = { raw ->
                                    messageText = filterEnglishOnlyInput(raw) {
                                        englishPopupTrigger++
                                    }
                                },
                                textStyle = TextStyle(
                                    color = palette.textPrimary,
                                    fontSize = (15 * palette.textScale).sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(palette.secondaryAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.24f))
                                    .clickable(enabled = !isSending) {
                                        if (attachedDocumentLabel == null) {
                                            runCatching { attachmentLauncher.launch("image/*") }
                                        } else {
                                            attachedImageUri = null
                                            attachedDocumentLabel = null
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = null,
                                        tint = Color(0xFFF6D38B),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = attachedDocumentLabel ?: category.attachmentHint,
                                        color = if (attachedDocumentLabel != null) Color(0xFF80ED99) else Color.White.copy(alpha = 0.85f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = if (attachedDocumentLabel != null) s.removePhoto else s.attachPhoto,
                                    color = Color(0xFFF6D38B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isRecording) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF800020))
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "● ${s.recordingTapToStop} 0:${recordSeconds.toString().padStart(2, '0')}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (hasRecordedClip && recordedAudioFile != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                VoiceNotePlayerBar(
                                    durationText = "0:${recordSeconds.coerceAtLeast(1).toString().padStart(2, '0')}",
                                    timeStampText = "Recorded • Tap ▶ to preview",
                                    audioSource = recordedAudioFile?.absolutePath,
                                    requestId = "draft_${category.routeId}"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlowingMicButton(
                        isRecording = isRecording,
                        onToggleRecording = {
                            if (isSending) return@GlowingMicButton
                            if (isRecording) {
                                val savedPath = SaharaVoiceAudioEngine.stopRecordingVoiceNote()
                                val savedFile = savedPath?.let { File(it) }
                                isRecording = false
                                if (savedFile != null && savedFile.exists() && savedFile.length() > 0L) {
                                    recordedAudioFile = savedFile
                                    hasRecordedClip = true
                                }
                            } else {
                                isRecording = true
                                val startedPath = SaharaVoiceAudioEngine.startRecordingVoiceNote(context)
                                if (startedPath == null) {
                                    Toast.makeText(
                                        context,
                                        "Microphone permission required for voice recording; opening speech input.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                try {
                                    val sttIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
                                        putExtra(
                                            RecognizerIntent.EXTRA_PROMPT,
                                            "Speak your ${category.displayName} request in English..."
                                        )
                                    }
                                    speechToTextLauncher.launch(sttIntent)
                                } catch (_: Exception) {
                                    // Fallback to built-in voice recorder when running on a device without Speech Services
                                    if (startedPath == null) {
                                        isRecording = false
                                    }
                                }
                            }
                        }
                    )

                    Text(
                        text = if (isRecording) s.recordingTapToStop else s.tapMicToRecord,
                        color = palette.textSecondary.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )

                    if (submitError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ $submitError",
                            color = Color(0xFFFF85A1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(if (isSending) 4.dp else 14.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSending) Color(0xFF4A3A60) else Color(0xFF3A1B5E))
                            .border(1.4.dp, Color(0xFF8A56C7).copy(alpha = if (isSending) 0.45f else 1f), RoundedCornerShape(24.dp))
                            .bounceClick(enabled = !isSending) {
                                if (isSending) return@bounceClick
                                if (isRecording) {
                                    val stoppedPath = SaharaVoiceAudioEngine.stopRecordingVoiceNote()
                                    val stoppedFile = stoppedPath?.let { File(it) }
                                    isRecording = false
                                    if (stoppedFile != null && stoppedFile.exists() && stoppedFile.length() > 0L) {
                                        recordedAudioFile = stoppedFile
                                        hasRecordedClip = true
                                    }
                                }
                                val validAudioFile = recordedAudioFile?.takeIf { hasRecordedClip && it.exists() && it.length() > 0L }
                                val hasVoice = validAudioFile != null
                                val formattedDuration = if (hasVoice) {
                                    "0:${recordSeconds.coerceAtLeast(1).toString().padStart(2, '0')}"
                                } else {
                                    ""
                                }
                                val cleanMessage = messageText.trim().ifBlank { category.defaultTestMessage }

                                if (onSubmitRequestAsync != null) {
                                    isSending = true
                                    submitError = null
                                    scope.launch {
                                        try {
                                            val result = onSubmitRequestAsync(
                                                cleanMessage,
                                                validAudioFile,
                                                formattedDuration,
                                                selectedUrgency,
                                                selectedTimeSlot,
                                                attachedImageUri,
                                                attachedDocumentLabel
                                            )
                                            result.fold(
                                                onSuccess = {
                                                    onSendRequest(
                                                        cleanMessage,
                                                        formattedDuration,
                                                        hasVoice,
                                                        selectedUrgency,
                                                        selectedTimeSlot,
                                                        attachedDocumentLabel
                                                    )
                                                    showSentBanner = true
                                                    delay(750)
                                                    onBackClick()
                                                },
                                                onFailure = { err ->
                                                    submitError = err.localizedMessage
                                                        ?: "Failed to send request. Please try again."
                                                }
                                            )
                                        } finally {
                                            isSending = false
                                        }
                                    }
                                } else {
                                    onSendRequest(
                                        cleanMessage,
                                        formattedDuration,
                                        hasVoice,
                                        selectedUrgency,
                                        selectedTimeSlot,
                                        attachedDocumentLabel
                                    )
                                    showSentBanner = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSending) "Sending Request..." else s.sendBtn,
                            color = Color.White,
                            fontSize = (16 * palette.textScale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedVisibility(
                        visible = showSentBanner,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1F6E43))
                                .border(1.dp, Color(0xFF74C69D), RoundedCornerShape(16.dp))
                                .clickable(onClick = onBackClick)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "✓ $localizedCategoryName ${s.requestSentBanner}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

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
 * Volunteer Portal Dashboard Screen (Accessible ONLY when authenticated as UserRole.VOLUNTEER).
 * Features its own Volunteer Header with Profile Avatar access so Volunteers can manage their profile,
 * theme, language, or switch account/logout without accessing Senior Citizen screens.
 */
@Composable
fun VolunteerDashboardScreen(
    profile: SeniorProfileData,
    requests: List<HelpRequest>,
    onProfileClick: () -> Unit,
    onAcceptRequest: (String) -> Unit,
    onCompleteRequest: (String) -> Unit,
    onReopenRequest: (String) -> Unit,
    onSimulateOpenRequest: () -> Unit,
    onAcceptRequestAsync: (suspend (HelpRequest) -> Result<Unit>)? = null,
    onCompleteRequestAsync: (suspend (HelpRequest) -> Result<Unit>)? = null,
    onReopenRequestAsync: (suspend (HelpRequest) -> Result<Unit>)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    val currentUid = remember { FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategoryFilter by remember { mutableStateOf<HelpCategory?>(null) }
    var activeCallBanner by remember { mutableStateOf<String?>(null) }
    val processingIds = remember { mutableStateMapOf<String, Boolean>() }

    val filteredRequests = requests.filter {
        selectedCategoryFilter == null || it.category == selectedCategoryFilter
    }
    val openRequests = filteredRequests.filter { it.status == RequestStatus.OPEN }
    val myTasks = filteredRequests.filter {
        it.status == RequestStatus.ACCEPTED &&
            (it.assignedVolunteerId.isNullOrBlank() || currentUid.isBlank() || it.assignedVolunteerId == currentUid)
    }
    val completedTasks = filteredRequests.filter {
        it.status == RequestStatus.COMPLETED &&
            (it.assignedVolunteerId.isNullOrBlank() || currentUid.isBlank() || it.assignedVolunteerId == currentUid)
    }

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Gold/Yellow Wavy Volunteer Header matching Figma with Volunteer Profile Avatar & Back/Profile Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val backWave = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.78f)
                        cubicTo(
                            w * 0.72f, h * 1.05f,
                            w * 0.35f, h * 0.52f,
                            0f, h * 0.85f
                        )
                        close()
                    }
                    drawPath(
                        path = backWave,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE3C138).copy(alpha = 0.45f),
                                Color(0xFF282054).copy(alpha = 0.85f)
                            )
                        )
                    )

                    val mainWave = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.65f)
                        cubicTo(
                            w * 0.74f, h * 0.38f,
                            w * 0.36f, h * 0.98f,
                            0f, h * 0.70f
                        )
                        close()
                    }
                    drawPath(
                        path = mainWave,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFE3C138), Color(0xFF282054)),
                            start = Offset(0f, 0f),
                            end = Offset(w * 0.85f, h)
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.volunteerTitle,
                            color = Color.White,
                            fontSize = (26 * palette.textScale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = s.volunteerSubtitle,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SeniorAvatarBadge(
                            size = 46,
                            avatarPreset = profile.avatarPreset,
                            customPhotoUriString = profile.customPhotoUriString,
                            showCameraBadge = false,
                            onClick = onProfileClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlossyBackButton(onClick = onProfileClick)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .shadow(18.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            if (palette.isLight) palette.cardSurface
                            else Color(0xFF3A1B5E)
                        )
                        .border(1.4.dp, Color(0xFF7B46B8).copy(alpha = 0.65f), RoundedCornerShape(30.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = s.requestsForHelp,
                        color = palette.textPrimary,
                        fontSize = (18 * palette.textScale).sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Segmented Toggle Pills matching Figma: "Open (0)" | "My task (2)" | "Done"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF6B439B).copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            "${s.tabOpen} (${openRequests.size})",
                            "${s.tabMyTask} (${myTasks.size})",
                            "${s.tabDone} (${completedTasks.size})"
                        )
                        tabs.forEachIndexed { index, title ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) Color(0xFF9C6ADE)
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Transparent,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allSelected = selectedCategoryFilter == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (allSelected) Color(0xFFE3C138) else Color.White.copy(alpha = 0.10f))
                                .clickable { selectedCategoryFilter = null }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = s.allCategories,
                                color = if (allSelected) Color(0xFF1F1804) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HelpCategory.entries.forEach { cat ->
                            val isSelected = selectedCategoryFilter == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) cat.waveStartColor else Color.White.copy(alpha = 0.10f))
                                    .clickable { selectedCategoryFilter = if (isSelected) null else cat }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cat.localizedName(s),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeCallBanner != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF2B6CB0))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeCallBanner ?: "",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = s.endCallBtn,
                                color = Color(0xFFFFB4A2),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.clickable { activeCallBanner = null }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                if (openRequests.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF532882).copy(alpha = 0.65f))
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.35f),
                                                RoundedCornerShape(20.dp)
                                            )
                                            .padding(18.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = s.noOpenRequests,
                                                color = Color.White,
                                                fontSize = (13 * palette.textScale).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 19.sp
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color(0xFFE3C138))
                                                    .clickable(onClick = onSimulateOpenRequest)
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = s.simulateIncomingBtn,
                                                    color = Color(0xFF1F1804),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    openRequests.forEach { req ->
                                        val isProc = processingIds[req.id] == true
                                        VolunteerRequestCard(
                                            request = req,
                                            isProcessing = isProc,
                                            onCallClick = {
                                                activeCallBanner = "${s.callBtn} ${req.seniorName} (${req.seniorPhone})..."
                                                if (req.seniorPhone.isNotBlank()) {
                                                    SaharaVoiceAudioEngine.openPhoneDialer(context, req.seniorPhone)
                                                }
                                            },
                                            onPrimaryActionClick = {
                                                if (isProc) return@VolunteerRequestCard
                                                if (onAcceptRequestAsync != null) {
                                                    processingIds[req.id] = true
                                                    scope.launch {
                                                        try {
                                                            val res = onAcceptRequestAsync(req)
                                                            res.fold(
                                                                onSuccess = {
                                                                    onAcceptRequest(req.id)
                                                                    selectedTab = 1
                                                                },
                                                                onFailure = { err ->
                                                                    Toast.makeText(
                                                                        context,
                                                                        err.localizedMessage ?: "Unable to accept task.",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                }
                                                            )
                                                        } finally {
                                                            processingIds.remove(req.id)
                                                        }
                                                    }
                                                } else {
                                                    onAcceptRequest(req.id)
                                                    selectedTab = 1
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            1 -> {
                                if (myTasks.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF532882).copy(alpha = 0.65f))
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.35f),
                                                RoundedCornerShape(20.dp)
                                            )
                                            .padding(18.dp)
                                    ) {
                                        Text(
                                            text = "No active tasks in your queue.",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    myTasks.forEach { req ->
                                        val isProc = processingIds[req.id] == true
                                        VolunteerRequestCard(
                                            request = req,
                                            isProcessing = isProc,
                                            onCallClick = {
                                                activeCallBanner = "${s.callBtn} ${req.seniorName} (${req.seniorPhone})..."
                                                if (req.seniorPhone.isNotBlank()) {
                                                    SaharaVoiceAudioEngine.openPhoneDialer(context, req.seniorPhone)
                                                }
                                            },
                                            onPrimaryActionClick = {
                                                if (isProc) return@VolunteerRequestCard
                                                if (onCompleteRequestAsync != null) {
                                                    processingIds[req.id] = true
                                                    scope.launch {
                                                        try {
                                                            val res = onCompleteRequestAsync(req)
                                                            res.fold(
                                                                onSuccess = { onCompleteRequest(req.id) },
                                                                onFailure = { err ->
                                                                    Toast.makeText(
                                                                        context,
                                                                        err.localizedMessage ?: "Unable to mark task completed.",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                }
                                                            )
                                                        } finally {
                                                            processingIds.remove(req.id)
                                                        }
                                                    }
                                                } else {
                                                    onCompleteRequest(req.id)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            else -> {
                                if (completedTasks.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF532882).copy(alpha = 0.65f))
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.35f),
                                                RoundedCornerShape(20.dp)
                                            )
                                            .padding(18.dp)
                                    ) {
                                        Text(
                                            text = "Tasks you mark as done will appear here.",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    completedTasks.forEach { req ->
                                        val isProc = processingIds[req.id] == true
                                        VolunteerRequestCard(
                                            request = req,
                                            isProcessing = isProc,
                                            onCallClick = {
                                                activeCallBanner = "${s.callBtn} ${req.seniorName} (${req.seniorPhone})..."
                                                if (req.seniorPhone.isNotBlank()) {
                                                    SaharaVoiceAudioEngine.openPhoneDialer(context, req.seniorPhone)
                                                }
                                            },
                                            onPrimaryActionClick = {
                                                if (isProc) return@VolunteerRequestCard
                                                if (onReopenRequestAsync != null) {
                                                    processingIds[req.id] = true
                                                    scope.launch {
                                                        try {
                                                            val res = onReopenRequestAsync(req)
                                                            res.fold(
                                                                onSuccess = { onReopenRequest(req.id) },
                                                                onFailure = { err ->
                                                                    Toast.makeText(
                                                                        context,
                                                                        err.localizedMessage ?: "Unable to reopen task.",
                                                                        Toast.LENGTH_SHORT
                                                                    ).show()
                                                                }
                                                            )
                                                        } finally {
                                                            processingIds.remove(req.id)
                                                        }
                                                    }
                                                } else {
                                                    onReopenRequest(req.id)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun VolunteerRequestCard(
    request: HelpRequest,
    isProcessing: Boolean = false,
    onCallClick: () -> Unit,
    onPrimaryActionClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF512882).copy(alpha = 0.85f))
            .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = request.category.localizedName(s),
                    color = Color.White,
                    fontSize = (18 * palette.textScale).sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(request.urgency.badgeColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = request.urgency.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF6B439B))
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = when (request.status) {
                        RequestStatus.ACCEPTED -> s.acceptedStatus
                        RequestStatus.OPEN -> "${s.tabOpen} • ${request.distanceKm}"
                        RequestStatus.COMPLETED -> "✓ ${s.tabDone}"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${request.seniorName} • ${request.message}",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = (13 * palette.textScale).sp,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "📍 ${request.seniorAddress} (${request.distanceKm}) • 🕒 ${request.timeSlot.label}",
            color = Color(0xFFF6D38B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )

        if (request.category == HelpCategory.MEDICAL) {
            Text(
                text = "⚕️ Blood: ${request.seniorBloodGroup} • Allergies: ${request.seniorAllergies}",
                color = Color(0xFFFFB3C1),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (request.attachmentLabel != null) {
            Text(
                text = "📎 Attached: ${request.attachmentLabel}",
                color = Color(0xFF80ED99),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (request.hasVoiceNote || !request.voiceAudioUrl.isNullOrBlank()) {
            VoiceNotePlayerBar(
                durationText = request.voiceDuration.ifBlank { "0:12" },
                timeStampText = request.timeLabel,
                audioSource = request.voiceAudioUrl,
                requestId = request.id
            )
        } else if (request.timeLabel.isNotBlank()) {
            Text(
                text = "🕒 Posted ${request.timeLabel}",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF683B9E))
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .bounceClick(onClick = onCallClick)
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = s.callBtn,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isProcessing) {
                            Color(0xFF4A5568)
                        } else {
                            when (request.status) {
                                RequestStatus.ACCEPTED -> Color(0xFF299438)
                                RequestStatus.OPEN -> Color(0xFFE09F3E)
                                RequestStatus.COMPLETED -> Color(0xFF4A5568)
                            }
                        }
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .bounceClick(enabled = !isProcessing, onClick = onPrimaryActionClick)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isProcessing) {
                        if (request.status == RequestStatus.OPEN) "Accepting..." else "Updating..."
                    } else {
                        when (request.status) {
                            RequestStatus.ACCEPTED -> s.markDoneBtn
                            RequestStatus.OPEN -> s.acceptTaskBtn
                            RequestStatus.COMPLETED -> s.reopenTaskBtn
                        }
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun EmergencySosScreen(
    seniorName: String,
    emergencyContactName: String,
    emergencyContactPhone: String,
    doctorName: String,
    doctorPhone: String,
    bloodGroup: String,
    allergies: String,
    address: String,
    onDispatchSos: () -> Unit = {},
    onCancelSos: () -> Unit = {},
    onBackClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val s = LocalSaharaStrings.current
    var sosActive by remember { mutableStateOf(true) }
    var countdown by remember { mutableIntStateOf(5) }
    var alertDispatched by remember { mutableStateOf(false) }

    LaunchedEffect(sosActive) {
        if (sosActive) {
            countdown = 5
            alertDispatched = false
            while (countdown > 0 && sosActive) {
                delay(1000)
                countdown--
            }
            if (sosActive) {
                alertDispatched = true
                onDispatchSos()
            }
        } else {
            alertDispatched = false
            onCancelSos()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sosPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    SaharaScreenBackground(useDarkSubpageStyle = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WavyCategoryHeader(
                title = s.emergencySosTitle,
                waveStartColor = Color(0xFFE62E25),
                waveEndColor = Color(0xFF470B19),
                onBackClick = onBackClick,
                subtitle = s.emergencySosSubtitle
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(156.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(142.dp)
                            .scale(if (sosActive) pulse else 1f)
                            .clip(CircleShape)
                            .background(Color(0xFFFF3B30).copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .size(114.dp)
                            .shadow(20.dp, CircleShape, spotColor = Color.Red)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (sosActive) {
                                        listOf(Color(0xFFFF756B), Color(0xFFD91E18), Color(0xFF7A0909))
                                    } else {
                                        listOf(Color(0xFF4A5568), Color(0xFF2D3748))
                                    }
                                )
                            )
                            .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                            .bounceClick { sosActive = !sosActive },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddAlert,
                                contentDescription = "SOS",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (!sosActive) s.sosPaused else if (alertDispatched) s.sosSent else "SOS ($countdown)",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (!sosActive) {
                        "Emergency alert cancelled. Tap button to reactivate."
                    } else if (alertDispatched) {
                        "✓ Live GPS & Medical ID sent to $emergencyContactName and nearest Sahara Volunteer!"
                    } else {
                        "Sending emergency alert in $countdown seconds... Tap beacon to cancel."
                    },
                    color = if (alertDispatched) Color(0xFF80ED99) else Color.White,
                    fontSize = (13 * palette.textScale).sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF3A1B5E))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFFF756B),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${s.sosMedicalIdTitle} • $seniorName",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📍 $address\n🩸 Blood: $bloodGroup  |  ⚠️ Allergies: $allergies",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                EmergencyCallTile(
                    title = "${s.callFamilyPrefix}: $emergencyContactName",
                    subtitle = emergencyContactPhone,
                    badge = "Family",
                    color = Color(0xFF2B9348)
                )

                Spacer(modifier = Modifier.height(10.dp))

                EmergencyCallTile(
                    title = "${s.familyDoctorPrefix}: $doctorName",
                    subtitle = doctorPhone,
                    badge = "Doctor",
                    color = Color(0xFF1D4ED8)
                )

                Spacer(modifier = Modifier.height(10.dp))

                EmergencyCallTile(
                    title = s.ambulanceHelpline,
                    subtitle = "108 / 112 Emergency Medical Dispatch",
                    badge = "24/7 SOS",
                    color = Color(0xFFD62828)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun EmergencyCallTile(
    title: String,
    subtitle: String,
    badge: String,
    color: Color
) {
    val context = LocalContext.current
    var called by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.25f))
            .border(1.2.dp, color.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .bounceClick {
                called = !called
                val dialTarget = if (subtitle.contains("108")) "108" else subtitle
                SaharaVoiceAudioEngine.openPhoneDialer(context, dialTarget)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (called) "● Dialing now... Speakerphone enabled" else subtitle,
                color = if (called) Color(0xFF80ED99) else Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(color)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (called) "Calling" else badge,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
