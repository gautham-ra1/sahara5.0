package com.sahara.seniorcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.sahara.seniorcare.R
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import com.sahara.seniorcare.data.SaharaPreferences
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.UserRole
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    SplashScreen(
        onSessionResolved = { _, _, _, _ -> onFinished() }
    )
}

@Composable
fun SplashScreen(
    onNavigateToRoute: (String) -> Unit,
    onProfileHydrated: ((SeniorProfileData) -> Unit)? = null
) {
    SplashScreen(
        onSessionResolved = { route, _, _, profile ->
            if (profile != null) {
                onProfileHydrated?.invoke(profile)
            }
            onNavigateToRoute(route)
        }
    )
}

@Composable
fun SplashScreen(
    onSessionResolved: (
        targetRoute: String,
        resolvedRole: UserRole,
        resolvedEmail: String,
        hydratedProfile: SeniorProfileData?
    ) -> Unit
) {
    val palette = LocalSaharaPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current.density

    // 3D Multi-Axis Entrance Physics Animatables
    val entranceRotY = remember { Animatable(-90f) }
    val entranceRotX = remember { Animatable(25f) }
    val entranceScale = remember { Animatable(0.35f) }
    val entranceAlpha = remember { Animatable(0f) }

    // Clean Exit Transition Animatables
    val exitScale = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    val ringProgress = remember { Animatable(0f) }
    var showBrandTitle by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showTagline by remember { mutableStateOf(false) }
    var showBottomBadge by remember { mutableStateOf(false) }

    // Continuous 3D Gyroscope Floating Tilt & Physics Oscillations
    val infiniteTransition = rememberInfiniteTransition(label = "splash3DPhysics")

    val gyroTiltX by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gyroTiltX"
    )

    val gyroTiltY by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gyroTiltY"
    )

    val gyroRollZ by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gyroRollZ"
    )

    val levitateOffset by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "levitateOffset"
    )

    // 3 Concentric Perspective Depth Rings Pulsing Outward with Staggered Phase Offsets
    val ringWave1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(0)
        ),
        label = "ringWave1"
    )

    val ringWave2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(800)
        ),
        label = "ringWave2"
    )

    val ringWave3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(1600)
        ),
        label = "ringWave3"
    )

    // Diagonal Specular Light Sweep (Shimmer Brush) across 3D Badge & Title
    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = -320f,
        targetValue = 820f,
        animationSpec = infiniteRepeatable(
            animation = tween(2300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )

    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "haloRotation"
    )

    LaunchedEffect(Unit) {
        val startTimeMs = System.currentTimeMillis()

        // Multi-axis 3D entrance flip with spring damping
        launch {
            entranceAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            entranceRotY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            entranceRotX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ringProgress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        }

        // Staggered typography reveal
        launch {
            delay(260)
            showBrandTitle = true
            delay(170)
            showSubtitle = true
            delay(170)
            showTagline = true
            delay(160)
            showBottomBadge = true
        }

        // Session hydration & target route resolution BEFORE navigating
        val currentUser = FirebaseAuth.getInstance().currentUser
        var resolvedRoute = "login"
        var resolvedRole = SaharaPreferences.getLastSelectedRole(context) ?: UserRole.SENIOR
        var resolvedEmail = SaharaPreferences.getLastUserEmail(context).orEmpty()
        var hydratedProfile: SeniorProfileData? = null

        if (currentUser != null) {
            val uid = currentUser.uid
            val email = currentUser.email?.trim().orEmpty()
            val normalizedEmail = email.lowercase(Locale.US)
            resolvedEmail = email
            if (email.isNotBlank()) {
                SaharaPreferences.setLastUserEmail(context, email)
            }

            val savedRole = SaharaPreferences.getLastSelectedRole(context)
            val isAuthorizedAdmin =
                normalizedEmail == SaharaFirebaseRepository.ADMIN_EMAIL.trim().lowercase(Locale.US)

            if (isAuthorizedAdmin && (savedRole == null || savedRole == UserRole.ADMIN)) {
                resolvedRole = UserRole.ADMIN
                SaharaPreferences.setLastSelectedRole(context, UserRole.ADMIN)
                resolvedRoute = "admin_dashboard"
            } else if (savedRole == UserRole.VOLUNTEER) {
                val volRoute = SaharaFirebaseRepository
                    .resolvePostLoginRoute(UserRole.VOLUNTEER, context)
                    .getOrNull()
                if (volRoute == "volunteer" || volRoute == "volunteer_waiting" || volRoute == "volunteer_register") {
                    resolvedRole = UserRole.VOLUNTEER
                    SaharaPreferences.setLastSelectedRole(context, UserRole.VOLUNTEER)
                    resolvedRoute = volRoute
                } else {
                    resolvedRoute = "login"
                }
            } else {
                // Check Senior completion (local SharedPreferences + raw Firestore triple fallback)
                val isCachedCompleted = SaharaPreferences.isSeniorProfileCompleted(context, uid)
                val cachedProfile = SaharaPreferences.getCachedSeniorProfile(context, uid)
                val seniorRoute = SaharaFirebaseRepository
                    .resolvePostLoginRoute(UserRole.SENIOR, context)
                    .getOrNull()

                if (seniorRoute == "home" || isCachedCompleted) {
                    val fetchedProfile = SaharaFirebaseRepository.getSeniorProfile(uid, context)
                        ?: cachedProfile
                    hydratedProfile = (fetchedProfile ?: SeniorProfileData(
                        uid = uid,
                        email = email,
                        isSeniorProfileCompleted = true
                    )).copy(
                        uid = uid,
                        email = email.ifBlank { fetchedProfile?.email.orEmpty() },
                        isSeniorProfileCompleted = true
                    )
                    SaharaPreferences.setSeniorProfileCompleted(context, uid, true)
                    SaharaPreferences.saveCachedSeniorProfile(context, hydratedProfile)
                    SaharaPreferences.setLastSelectedRole(context, UserRole.SENIOR)
                    resolvedRole = UserRole.SENIOR
                    resolvedRoute = "home"
                } else {
                    // Check if user is an existing Volunteer before falling back
                    val volRoute = SaharaFirebaseRepository
                        .resolvePostLoginRoute(UserRole.VOLUNTEER, context)
                        .getOrNull()
                    if (volRoute == "volunteer" || volRoute == "volunteer_waiting") {
                        resolvedRole = UserRole.VOLUNTEER
                        SaharaPreferences.setLastSelectedRole(context, UserRole.VOLUNTEER)
                        resolvedRoute = volRoute
                    } else if (savedRole == UserRole.SENIOR && seniorRoute == "senior_setup") {
                        resolvedRole = UserRole.SENIOR
                        hydratedProfile = SaharaFirebaseRepository.getSeniorProfile(uid, context)
                            ?: cachedProfile
                            ?: SeniorProfileData(uid = uid, email = email)
                        resolvedRoute = "senior_setup"
                    } else {
                        resolvedRoute = "login"
                    }
                }
            }
        }

        // Ensure the 3D entrance, depth rings, and shimmer showcase smoothly (min ~1450ms)
        val elapsed = System.currentTimeMillis() - startTimeMs
        val remainingHold = (1450L - elapsed).coerceAtLeast(180L)
        delay(remainingHold)

        // Clean choreographed exit scale + fade before navigating
        launch {
            exitScale.animateTo(1.06f, tween(250, easing = FastOutSlowInEasing))
        }
        launch {
            exitAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        }
        delay(240)

        onSessionResolved(resolvedRoute, resolvedRole, resolvedEmail, hydratedProfile)
    }

    SaharaScreenBackground(
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
        )
    ) {
        // Depth-Parallax Ambient Nebula & Starlight Particles reactive to 3D Gyroscope Tilt
        Canvas(modifier = Modifier.fillMaxSize()) {
            val parallaxX = gyroTiltY * 2.4f
            val parallaxY = -gyroTiltX * 2.4f
            val cx = (size.width / 2f) + parallaxX
            val cy = (size.height * 0.39f) + parallaxY

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF6D38B).copy(alpha = 0.30f * exitAlpha.value),
                        Color(0xFFB36BFF).copy(alpha = 0.16f * exitAlpha.value),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.68f
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.68f
            )

            val particleCount = 14
            for (i in 0 until particleCount) {
                val depthFactor = 0.6f + (i % 3) * 0.45f
                val angleRad = Math.toRadians((haloRotation * 0.5f + i * (360f / particleCount)).toDouble())
                val orbitRadius = (size.minDimension * 0.30f) + (i % 4) * 26f
                val px = (size.width / 2f) + parallaxX * depthFactor + (cos(angleRad) * orbitRadius).toFloat()
                val py = (size.height * 0.39f) + parallaxY * depthFactor + (sin(angleRad) * orbitRadius).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) {
                        Color(0xFFF9D98C).copy(alpha = 0.48f * exitAlpha.value)
                    } else {
                        Color(0xFFE5B8FF).copy(alpha = 0.36f * exitAlpha.value)
                    },
                    radius = if (i % 3 == 0) 5.5f else 3.2f,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(38.dp))

            // Centerpiece: 3D Multi-Axis Emblem Tilt, Perspective Depth Rings & Specular Shimmer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = exitAlpha.value
                    scaleX = exitScale.value
                    scaleY = exitScale.value
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(276.dp)
                ) {
                    // 3D Floor Shadow beneath Levitating Medallion
                    val shadowScale = (1f - (levitateOffset / 45f)).coerceIn(0.82f, 1.15f)
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = (-8).dp)
                            .size(width = 140.dp, height = 28.dp)
                            .graphicsLayer {
                                scaleX = shadowScale * entranceScale.value
                                scaleY = shadowScale * entranceScale.value
                                alpha = entranceAlpha.value * 0.55f
                            }
                    ) {
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF090214).copy(alpha = 0.72f),
                                    Color(0xFF9D4EDD).copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            ),
                            size = Size(size.width, size.height)
                        )
                    }

                    // 3 Concentric 3D Depth Rings Tilted in Perspective (rotationX = 60f)
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .offset(y = 14.dp)
                            .graphicsLayer {
                                rotationX = 60f
                                rotationY = gyroTiltY * 0.35f
                                cameraDistance = 14f * density
                                alpha = entranceAlpha.value
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val ringWaves = listOf(ringWave1, ringWave2, ringWave3)
                        val ringColors = listOf(
                            listOf(Color(0xFFF6C667), Color(0xFFD68BFF)),
                            listOf(Color(0xFFE09F48), Color(0xFFA855F7)),
                            listOf(Color(0xFFF9D98C), Color(0xFF7B3FE4))
                        )
                        ringWaves.forEachIndexed { idx, wave ->
                            val dynamicScale = 0.72f + (wave * 0.78f)
                            val dynamicAlpha = ((1f - wave) * (0.58f - idx * 0.08f)).coerceIn(0f, 0.6f)
                            Box(
                                modifier = Modifier
                                    .size((168 + idx * 24).dp)
                                    .graphicsLayer {
                                        scaleX = dynamicScale
                                        scaleY = dynamicScale
                                        alpha = dynamicAlpha
                                    }
                                    .border(
                                        width = (2.2f - idx * 0.35f).dp,
                                        brush = Brush.linearGradient(colors = ringColors[idx]),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    // Rotating Golden Orbital Halo tilted in subtle 3D counter-perspective
                    Canvas(
                        modifier = Modifier
                            .size(204.dp)
                            .offset(y = (levitateOffset * 0.45f).dp)
                            .graphicsLayer {
                                rotationX = (entranceRotX.value * 0.5f) - (gyroTiltX * 0.6f)
                                rotationY = (entranceRotY.value * 0.5f) - (gyroTiltY * 0.6f)
                                rotationZ = haloRotation
                                cameraDistance = 14f * density
                                alpha = entranceAlpha.value
                            }
                    ) {
                        val strokeWidth = 3.5.dp.toPx()
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFFF7D58B),
                                    Color(0xFFE09F48),
                                    Color.Transparent,
                                    Color(0xFFD8B4FE),
                                    Color.Transparent
                                )
                            ),
                            startAngle = 0f,
                            sweepAngle = 360f * ringProgress.value,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Central 3D Sahara Shield Medallion with Spring Flip + Continuous Gyroscope Tilt
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .offset(y = levitateOffset.dp)
                            .graphicsLayer {
                                rotationY = entranceRotY.value + gyroTiltY
                                rotationX = entranceRotX.value + gyroTiltX
                                rotationZ = gyroRollZ
                                cameraDistance = 14f * density
                                scaleX = entranceScale.value
                                scaleY = entranceScale.value
                                alpha = entranceAlpha.value
                            }
                            .shadow(
                                elevation = 32.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFFF6C667),
                                spotColor = Color(0xFFF6C667)
                            )
                            .clip(CircleShape)
                            .background(Color(0xFFFCF8EE))
                            .border(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFBE2A6),
                                        Color(0xFFD4974B),
                                        Color(0xFFFDF1D2),
                                        Color(0xFFC98A3B)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.sahara_logo_emblem),
                            contentDescription = "SAHARA - Senior Care, Simplified Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(CircleShape)
                        )

                        // Diagonal Specular Light Sweep (Shimmer Brush) across 3D Badge
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.10f),
                                        Color.White.copy(alpha = 0.52f),
                                        Color(0xFFFFF3C4).copy(alpha = 0.28f),
                                        Color.Transparent
                                    ),
                                    start = Offset(shimmerProgress - 140f, shimmerProgress - 140f),
                                    end = Offset(shimmerProgress + 40f, shimmerProgress + 40f)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Staggered Title Typography with Diagonal Specular Shimmer Brush
                val titleShimmerBrush = Brush.linearGradient(
                    colors = listOf(
                        palette.textPrimary,
                        Color(0xFFFBE2A6),
                        Color(0xFFFFFFFF),
                        Color(0xFFF6C667),
                        palette.textPrimary
                    ),
                    start = Offset(shimmerProgress - 180f, 0f),
                    end = Offset(shimmerProgress + 120f, 90f)
                )

                AnimatedVisibility(
                    visible = showBrandTitle,
                    enter = fadeIn(tween(480, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(480, easing = FastOutSlowInEasing)) { it / 2 }
                ) {
                    Text(
                        text = "SAHARA",
                        style = TextStyle(
                            brush = titleShimmerBrush,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 7.sp,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedVisibility(
                    visible = showSubtitle,
                    enter = fadeIn(tween(480, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(480, easing = FastOutSlowInEasing)) { it / 2 }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(1.5.dp)
                                .background(Color(0xFFE7B970).copy(alpha = 0.8f))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE8A84E),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Senior Care, Simplified",
                            color = Color(0xFFF8DFB0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(1.5.dp)
                                .background(Color(0xFFE7B970).copy(alpha = 0.8f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(
                    visible = showTagline,
                    enter = fadeIn(tween(480, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(480, easing = FastOutSlowInEasing)) { it / 2 }
                ) {
                    Text(
                        text = "Your Trusted Companion",
                        color = palette.textSecondary.copy(alpha = 0.9f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Trust Badge & Animated Shimmer Loading Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(bottom = 26.dp)
                    .graphicsLayer {
                        alpha = exitAlpha.value
                        scaleX = exitScale.value
                        scaleY = exitScale.value
                    }
            ) {
                AnimatedVisibility(
                    visible = showBottomBadge,
                    enter = fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(520, easing = FastOutSlowInEasing)) { it }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(148.dp)
                                .height(4.5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ringProgress.value.coerceIn(0.18f, 1f))
                                    .height(4.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFF6C667),
                                                Color(0xFFFFF3C4),
                                                Color(0xFFD88BFF)
                                            )
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFFF6D38B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Safe • Reliable • Easy to Use",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
