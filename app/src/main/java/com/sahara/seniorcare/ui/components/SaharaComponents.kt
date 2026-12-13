package com.sahara.seniorcare.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.material.icons.filled.AccessAlarm
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sahara.seniorcare.R
import com.sahara.seniorcare.data.MediaBase64Helper
import com.sahara.seniorcare.device.SaharaVoiceAudioEngine
import com.sahara.seniorcare.model.AvatarPreset
import com.sahara.seniorcare.model.formatAlarmTime12h
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import java.io.File
import java.util.Locale
import kotlin.math.sin
import kotlinx.coroutines.delay

fun Modifier.bounceClick(
    scaleDown: Float = 0.95f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "bounceScale"
    )
    this
        .scale(scale)
        .pointerInput(enabled, onClick) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    isPressed = true
                    val released = tryAwaitRelease()
                    isPressed = false
                    if (released && enabled) {
                        onClick()
                    }
                }
            )
        }
}

@Composable
fun SaharaScreenBackground(
    modifier: Modifier = Modifier,
    useDarkSubpageStyle: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val brush = if (useDarkSubpageStyle && !palette.isLight) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A0514),
                Color(0xFF120824),
                Color(0xFF080410)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                palette.bgTop,
                palette.bgMid,
                palette.bgBottom
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush)
    ) {
        content()
    }
}

@Composable
fun WavyCategoryHeader(
    title: String,
    waveStartColor: Color,
    waveEndColor: Color,
    onBackClick: () -> Unit,
    subtitle: String? = null,
    height: Dp = 158.dp
) {
    val palette = LocalSaharaPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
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
                        waveStartColor.copy(alpha = 0.45f),
                        waveEndColor.copy(alpha = 0.85f)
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
                    colors = listOf(waveStartColor, waveEndColor),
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
                    text = title,
                    color = Color.White,
                    fontSize = (28 * palette.textScale).sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = (13 * palette.textScale).sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            GlossyBackButton(onClick = onBackClick)
        }
    }
}

@Composable
fun GlossyBackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD2C7F8),
                        Color(0xFF6B59BD),
                        Color(0xFF42318C)
                    )
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = Color.White,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun SaharaEmblemBadge(
    size: Dp = 128.dp,
    glowColor: Color = Color(0xFFF3C677)
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(20.dp, CircleShape, ambientColor = glowColor, spotColor = glowColor)
            .clip(CircleShape)
            .background(Color(0xFFFCF8EE))
            .border(
                width = 3.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF6D592),
                        Color(0xFFD29B52),
                        Color(0xFFF9E4B7)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sahara_logo_emblem),
            contentDescription = "Sahara Senior Care Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(CircleShape)
        )
    }
}

/**
 * Renders the user's Profile Avatar:
 * - Supports a custom photo picked from the phone's gallery (`customPhotoUriString`)
 * - Or any of the 5 customizable 3D Senior / Caregiver character presets (`AvatarPreset`)
 * - Optional `showCameraBadge = true` renders an interactive camera icon pill on the bottom-right!
 */
@Composable
fun SeniorAvatarBadge(
    size: Int = 52,
    avatarPreset: AvatarPreset = AvatarPreset.DEFAULT,
    customPhotoUriString: String? = null,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val customBitmap: ImageBitmap? = remember(customPhotoUriString) {
        if (customPhotoUriString.isNullOrBlank()) null
        else {
            try {
                when {
                    customPhotoUriString.startsWith("data:image", ignoreCase = true) -> {
                        val b64 = customPhotoUriString.substringAfter("base64,", "")
                        if (b64.isNotBlank()) {
                            val bytes = Base64.decode(b64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                        } else null
                    }
                    customPhotoUriString.startsWith("content://") || customPhotoUriString.startsWith("file://") -> {
                        val uri = Uri.parse(customPhotoUriString)
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    }
                    !customPhotoUriString.startsWith("http", ignoreCase = true) && customPhotoUriString.length > 120 -> {
                        val bytes = Base64.decode(customPhotoUriString, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    }
                    else -> null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .then(
                if (onClick != null) Modifier.bounceClick(onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            avatarPreset.bgStart,
                            avatarPreset.bgEnd
                        )
                    )
                )
                .border(2.2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (customBitmap != null) {
                Image(
                    bitmap = customBitmap,
                    contentDescription = "Custom Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height

                    // Optional silver hair bun for Grandma preset
                    if (avatarPreset.hasSilverBun) {
                        drawCircle(
                            color = avatarPreset.hairColor,
                            radius = w * 0.14f,
                            center = Offset(w * 0.5f, h * 0.17f)
                        )
                    }

                    // Shoulders / Tunic
                    drawCircle(
                        color = avatarPreset.tunicColor,
                        radius = w * 0.36f,
                        center = Offset(w * 0.5f, h * 0.92f)
                    )
                    // Neck & Face
                    drawCircle(
                        color = avatarPreset.skinColor,
                        radius = w * 0.23f,
                        center = Offset(w * 0.5f, h * 0.48f)
                    )
                    // Hair crown
                    drawArc(
                        color = avatarPreset.hairColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.25f, h * 0.18f),
                        size = Size(w * 0.50f, h * 0.42f)
                    )
                    // Optional red headband from Figma avatar
                    if (avatarPreset.hasHeadband) {
                        drawLine(
                            color = Color(0xFFE63946),
                            start = Offset(w * 0.28f, h * 0.36f),
                            end = Offset(w * 0.72f, h * 0.36f),
                            strokeWidth = h * 0.065f
                        )
                    }
                    // Eyes
                    drawCircle(
                        color = Color(0xFF2B1E1A),
                        radius = w * 0.025f,
                        center = Offset(w * 0.43f, h * 0.47f)
                    )
                    drawCircle(
                        color = Color(0xFF2B1E1A),
                        radius = w * 0.025f,
                        center = Offset(w * 0.57f, h * 0.47f)
                    )
                    // Optional Senior Glasses
                    if (avatarPreset.hasGlasses) {
                        drawCircle(
                            color = Color(0xFF3A2E2B),
                            radius = w * 0.065f,
                            center = Offset(w * 0.42f, h * 0.47f),
                            style = Stroke(width = w * 0.02f)
                        )
                        drawCircle(
                            color = Color(0xFF3A2E2B),
                            radius = w * 0.065f,
                            center = Offset(w * 0.58f, h * 0.47f),
                            style = Stroke(width = w * 0.02f)
                        )
                        drawLine(
                            color = Color(0xFF3A2E2B),
                            start = Offset(w * 0.485f, h * 0.47f),
                            end = Offset(w * 0.515f, h * 0.47f),
                            strokeWidth = w * 0.02f
                        )
                    }
                }
            }
        }

        // Camera Badge on bottom-right corner so users know they can change their profile picture!
        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.32f).coerceAtLeast(24f).dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF7B2CBF))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change Profile Picture",
                    tint = Color.White,
                    modifier = Modifier.size((size * 0.17f).coerceAtLeast(13f).dp)
                )
            }
        }
    }
}

/**
 * Interactive Profile Picture & 3D Senior Avatar Picker Modal!
 * Lets the user upload a real photo from their phone's gallery OR pick a 3D Senior/Caregiver avatar.
 */
@Composable
fun ProfilePicturePickerDialog(
    currentPreset: AvatarPreset,
    currentCustomUri: String?,
    onSelectPreset: (AvatarPreset) -> Unit,
    onSelectCustomPhotoUri: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onSelectCustomPhotoUri(uri.toString())
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF281246))
                .border(1.5.dp, palette.cardBorder, RoundedCornerShape(28.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Change Profile Picture",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Current Live Preview
            SeniorAvatarBadge(
                size = 96,
                avatarPreset = currentPreset,
                customPhotoUriString = currentCustomUri,
                showCameraBadge = false
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (currentCustomUri != null) "Custom Gallery Photo Selected" else currentPreset.label,
                color = Color(0xFFF6D38B),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Option 1: Upload Photo from Phone Gallery
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF6A29B5), Color(0xFF9D4EDD))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .bounceClick { galleryLauncher.launch("image/*") }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Choose Photo from Phone Gallery",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Or Choose a Sahara 3D Character Avatar",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Row of 5 3D Character Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarPreset.entries.forEach { preset ->
                    val isSelected = currentCustomUri == null && currentPreset == preset
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) Color.White.copy(alpha = 0.16f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) Color(0xFFF6D38B) else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onSelectCustomPhotoUri(null)
                                onSelectPreset(preset)
                            }
                            .padding(8.dp)
                    ) {
                        SeniorAvatarBadge(
                            size = 56,
                            avatarPreset = preset,
                            customPhotoUriString = null
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label.substringBefore(" "),
                            color = if (isSelected) Color(0xFFF6D38B) else Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(Color(0xFF2B9348))
                    .bounceClick(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Save Profile Picture",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun GlowingMicButton(
    isRecording: Boolean,
    onToggleRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.38f else 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isRecording) 700 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isRecording) 700 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    if (isRecording) Color(0xFFFF3B6B).copy(alpha = pulseAlpha)
                    else Color(0xFFB833FF).copy(alpha = pulseAlpha)
                )
        )

        Box(
            modifier = Modifier
                .size(72.dp)
                .shadow(16.dp, CircleShape, spotColor = Color(0xFFD45BFF))
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (isRecording) {
                            listOf(Color(0xFFFF85A1), Color(0xFFE6194B), Color(0xFF800020))
                        } else {
                            listOf(Color(0xFFF3B8FF), Color(0xFFA91BFF), Color(0xFF590099))
                        }
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                .bounceClick(onClick = onToggleRecording),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (isRecording) "Stop Recording" else "Record Voice Note",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
fun VoiceNotePlayerBar(
    durationText: String,
    timeStampText: String,
    modifier: Modifier = Modifier,
    audioSource: String? = null,
    requestId: String = "preview"
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(requestId, audioSource) {
        onDispose {
            if (isPlaying) {
                SaharaVoiceAudioEngine.stopPlayingVoiceNote()
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "waveAnim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE9F7EF))
            .border(1.dp, Color(0xFFB7E4C7), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(0xFF2B4C7E).copy(alpha = 0.14f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (isPlaying) {
                        SaharaVoiceAudioEngine.stopPlayingVoiceNote()
                        isPlaying = false
                    } else {
                        isPlaying = true
                        val resolvedSource: String? = try {
                            when {
                                audioSource.isNullOrBlank() -> null
                                audioSource.startsWith("http://", ignoreCase = true) ||
                                    audioSource.startsWith("https://", ignoreCase = true) -> audioSource
                                File(audioSource).exists() -> audioSource
                                else -> {
                                    val cleanB64 = audioSource.substringAfter("base64,", audioSource)
                                    MediaBase64Helper.base64ToTempAudioFile(context, cleanB64, requestId).absolutePath
                                }
                            }
                        } catch (_: Exception) {
                            null
                        }
                        SaharaVoiceAudioEngine.playVoiceNote(resolvedSource) {
                            isPlaying = false
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play voice message",
                tint = Color(0xFF1F3A60),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            ) {
                val barCount = 24
                val spacing = size.width / barCount
                for (i in 0 until barCount) {
                    val animFactor = if (isPlaying) {
                        0.35f + 0.65f * kotlin.math.abs(sin(phase + i * 0.45f))
                    } else {
                        val staticPattern = listOf(0.3f, 0.6f, 0.9f, 0.45f, 0.75f, 0.35f, 0.8f, 0.5f)
                        staticPattern[i % staticPattern.size]
                    }
                    val barHeight = size.height * animFactor
                    val x = i * spacing + spacing / 2f
                    drawLine(
                        color = if (isPlaying && i < 12) Color(0xFF6B21A8) else Color(0xFF8FA6B8),
                        start = Offset(x, (size.height - barHeight) / 2f),
                        end = Offset(x, (size.height + barHeight) / 2f),
                        strokeWidth = 4f
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isPlaying) "Playing audio..." else durationText,
                    fontSize = 10.sp,
                    color = Color(0xFF4A5568),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = timeStampText,
                    fontSize = 10.sp,
                    color = Color(0xFF4A5568)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF6C2BD9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun ProfilePillButton(
    label: String,
    subtitle: String? = null,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (subtitle != null) 64.dp else 54.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                if (palette.isLight) palette.cardSurface
                else Color(0xFF391E5A)
            )
            .border(
                width = if (palette.highContrastBorders) 2.dp else 1.2.dp,
                color = palette.cardBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(28.dp)
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = palette.textPrimary,
                fontSize = (15 * palette.textScale).sp,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = palette.textSecondary.copy(alpha = 0.8f),
                    fontSize = (12 * palette.textScale).sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.primaryAccent.copy(alpha = 0.25f))
                        .border(1.dp, palette.primaryAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Interactive Senior-Friendly Alarm Clock Time Setter Dialog for Medicine Reminder Time
 */
@Composable
fun MedicineAlarmTimePickerDialog(
    initialHour24: Int,
    initialMinute: Int,
    medicineName: String,
    onConfirm: (hour24: Int, minute: Int, formatted12h: String) -> Unit,
    onTestAlarmNow: (hour24: Int, minute: Int, formatted12h: String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    var isPm by remember { mutableStateOf(initialHour24 >= 12) }
    var hour12 by remember {
        val h = initialHour24 % 12
        mutableIntStateOf(if (h == 0) 12 else h)
    }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }

    fun computeHour24(): Int {
        return when {
            isPm && hour12 < 12 -> hour12 + 12
            !isPm && hour12 == 12 -> 0
            else -> hour12
        }
    }

    val formattedTime = formatAlarmTime12h(computeHour24(), minute)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF2E1452), Color(0xFF1A0A33))
                    )
                )
                .border(2.dp, palette.secondaryAccent.copy(alpha = 0.8f), RoundedCornerShape(30.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessAlarm,
                        contentDescription = null,
                        tint = Color(0xFFF6D38B),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Set Medicine Alarm",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "💊 ${medicineName.ifBlank { "Daily Senior Medication" }}",
                color = Color(0xFFE2CDF5),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // iOS-style Digital Wheel / Stepper Time Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF140726))
                    .border(1.5.dp, Color(0xFF9D4EDD), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HOUR COLUMN
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("HOUR", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .bounceClick { hour12 = if (hour12 == 12) 1 else hour12 + 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Hour Up", tint = Color(0xFFF6D38B))
                    }
                    Text(
                        text = String.format(Locale.US, "%02d", hour12),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .bounceClick { hour12 = if (hour12 == 1) 12 else hour12 - 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Hour Down", tint = Color(0xFFF6D38B))
                    }
                }

                Text(
                    text = ":",
                    color = Color(0xFFF6D38B),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // MINUTE COLUMN
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MIN", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .bounceClick { minute = (minute + 5) % 60 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Min Up", tint = Color(0xFFF6D38B))
                    }
                    Text(
                        text = String.format(Locale.US, "%02d", minute),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .bounceClick { minute = if (minute - 5 < 0) 55 else minute - 5 },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Min Down", tint = Color(0xFFF6D38B))
                    }
                }

                // AM / PM SELECTOR
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (!isPm) Color(0xFF19D3B8) else Color.White.copy(alpha = 0.10f))
                            .clickable { isPm = false }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "AM",
                            color = if (!isPm) Color(0xFF071B18) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isPm) Color(0xFFF6D38B) else Color.White.copy(alpha = 0.10f))
                            .clickable { isPm = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "PM",
                            color = if (isPm) Color(0xFF1F1505) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Senior Schedule Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("🌅 08:00 AM", 8, 0),
                    Triple("☀️ 01:30 PM", 13, 30),
                    Triple("🌙 08:00 PM", 20, 0)
                ).forEach { (label, h24, m) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .clickable {
                                isPm = h24 >= 12
                                val h = h24 % 12
                                hour12 = if (h == 0) 12 else h
                                minute = m
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm & Set Alarm Clock Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF19D3B8), Color(0xFF118AB2))
                        )
                    )
                    .bounceClick {
                        val h24 = computeHour24()
                        onConfirm(h24, minute, formatAlarmTime12h(h24, minute))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓ Set Alarm for $formattedTime",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Full-Screen / Modal Ringing Medicine Alarm Clock with Audible ToneGenerator & Pulsing Bell
 */
@Composable
fun MedicineAlarmRingingDialog(
    medicineName: String,
    scheduledTimeText: String,
    seniorName: String,
    onTakeMedicineAndDismiss: () -> Unit,
    onSnooze10Min: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "alarmBell")
    val bellPulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bellPulse"
    )

    // Play audible alarm chime while modal is active
    DisposableEffect(Unit) {
        val toneGen = try {
            ToneGenerator(AudioManager.STREAM_ALARM, 90)
        } catch (_: Exception) {
            null
        }
        onDispose {
            try {
                toneGen?.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(Unit) {
        val toneGen = try {
            ToneGenerator(AudioManager.STREAM_ALARM, 90)
        } catch (_: Exception) {
            null
        }
        try {
            repeat(6) {
                toneGen?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 350)
                delay(750)
            }
        } finally {
            try {
                toneGen?.release()
            } catch (_: Exception) {
            }
        }
    }

    Dialog(onDismissRequest = onSnooze10Min) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF42125C), Color(0xFF1F0833))
                    )
                )
                .border(2.5.dp, Color(0xFFF6D38B), RoundedCornerShape(32.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .scale(bellPulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFFD166), Color(0xFFE07A5F))
                        )
                    )
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Alarm Ringing",
                    tint = Color(0xFF1F1204),
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE63946))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⏰ MEDICINE ALARM • $scheduledTimeText",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Time for Your Medicine!",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$seniorName, please take your scheduled medication:",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.32f))
                    .border(1.dp, Color(0xFF19D3B8), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💊 $medicineName",
                    color = Color(0xFF80ED99),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF2B9348), Color(0xFF55A630))
                        )
                    )
                    .bounceClick(onClick = onTakeMedicineAndDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓ Take Medicine & Dismiss Alarm",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .bounceClick(onClick = onSnooze10Min),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💤 Snooze for 10 Minutes",
                    color = Color(0xFFF6D38B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

