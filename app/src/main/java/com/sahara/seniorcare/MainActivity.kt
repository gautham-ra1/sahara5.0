package com.sahara.seniorcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import com.sahara.seniorcare.data.SaharaPreferences
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.AppThemeOption
import com.sahara.seniorcare.model.HelpCategory
import com.sahara.seniorcare.model.HelpRequest
import com.sahara.seniorcare.model.PreferredTimeSlot
import com.sahara.seniorcare.model.RequestStatus
import com.sahara.seniorcare.model.RequestUrgency
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.TaskActivityLog
import com.sahara.seniorcare.model.TextScaleOption
import com.sahara.seniorcare.model.UserRole
import com.sahara.seniorcare.model.VolunteerApplication
import com.sahara.seniorcare.model.VolunteerApprovalStatus
import com.sahara.seniorcare.model.formatAlarmTime12h
import com.sahara.seniorcare.ui.components.MedicineAlarmRingingDialog
import com.sahara.seniorcare.ui.components.MedicineAlarmTimePickerDialog
import com.sahara.seniorcare.ui.screens.AccountAndSwitchScreen
import com.sahara.seniorcare.ui.screens.AdminDashboardScreen
import com.sahara.seniorcare.ui.screens.AppInfoScreen
import com.sahara.seniorcare.ui.screens.BodyMeasurementsScreen
import com.sahara.seniorcare.ui.screens.CategoryRequestScreen
import com.sahara.seniorcare.ui.screens.EmergencySosScreen
import com.sahara.seniorcare.ui.screens.HomeScreen
import com.sahara.seniorcare.ui.screens.LanguageSelectionScreen
import com.sahara.seniorcare.ui.screens.LoginScreen
import com.sahara.seniorcare.ui.screens.PersonalInfoScreen
import com.sahara.seniorcare.ui.screens.ProfileScreen
import com.sahara.seniorcare.ui.screens.SeniorCitizenSetupScreen
import com.sahara.seniorcare.ui.screens.SplashScreen
import com.sahara.seniorcare.ui.screens.ThemeSelectionScreen
import com.sahara.seniorcare.ui.screens.VolunteerDashboardScreen
import com.sahara.seniorcare.ui.screens.VolunteerRegistrationScreen
import com.sahara.seniorcare.ui.screens.VolunteerWaitingApprovalScreen
import com.sahara.seniorcare.ui.theme.SaharaTheme
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { SaharaApp() }
    }
}

@Composable
fun SaharaApp() {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Hydrate initial session & UI preferences from SharedPreferences immediately on cold start
    val initialFirebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    var isAuthenticated by remember { mutableStateOf(initialFirebaseUser != null) }
    var selectedTheme by remember { mutableStateOf(SaharaPreferences.getSavedTheme(context)) }
    var selectedTextScale by remember { mutableStateOf(SaharaPreferences.getSavedTextScale(context)) }
    var highContrastBorders by remember { mutableStateOf(SaharaPreferences.getSavedHighContrast(context)) }
    var selectedLanguage by remember { mutableStateOf(SaharaPreferences.getSavedLanguage(context)) }
    var selectedRole by remember {
        mutableStateOf(SaharaPreferences.getLastSelectedRole(context) ?: UserRole.SENIOR)
    }
    var profile by remember {
        val cached = initialFirebaseUser?.uid?.let { uid ->
            SaharaPreferences.getCachedSeniorProfile(context, uid)
                ?: SeniorProfileData(
                    uid = uid,
                    email = initialFirebaseUser.email.orEmpty(),
                    fullName = initialFirebaseUser.displayName.orEmpty(),
                    isSeniorProfileCompleted = SaharaPreferences.isSeniorProfileCompleted(context, uid)
                )
        }
        mutableStateOf(cached ?: SeniorProfileData())
    }
    var currentVolunteerApp by remember { mutableStateOf<VolunteerApplication?>(null) }
    var userEmail by remember {
        mutableStateOf(
            initialFirebaseUser?.email
                ?: SaharaPreferences.getLastUserEmail(context).orEmpty()
        )
    }

    // Live Firestore-backed lists for Senior, Volunteer, and Admin portals
    val seniorRequests = remember { mutableStateListOf<HelpRequest>() }
    val volunteerRequests = remember { mutableStateListOf<HelpRequest>() }
    val volunteerApplications = remember { mutableStateListOf<VolunteerApplication>() }
    val platformActivityLogs = remember { mutableStateListOf<TaskActivityLog>() }

    /**
     * Navigates to a root destination (`login`, `home`, `volunteer`, `volunteer_waiting`,
     * `volunteer_register`, `senior_setup`, `admin_dashboard`) while popping all prior screens
     * (`splash`, `login`, `senior_setup`) so System Back NEVER leaks back into them.
     */
    fun navigateToRoot(targetRoute: String) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        navController.navigate(targetRoute) {
            if (currentRoute == "splash") {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            } else {
                popUpTo(navController.graph.id) { inclusive = false }
            }
            launchSingleTop = true
        }
    }

    /**
     * Applies a hydrated SeniorProfileData to MainActivity state and local SharedPreferences cache.
     */
    fun applyHydratedSeniorProfile(hydrated: SeniorProfileData) {
        profile = hydrated
        val resolvedTheme = AppThemeOption.fromSafeString(hydrated.themePreference)
        val resolvedScale = TextScaleOption.fromSafeString(hydrated.textScale)
        val resolvedContrast = hydrated.highContrastBorders
        val resolvedLang = AppLanguage.fromSafeString(hydrated.preferredLanguage)

        selectedTheme = resolvedTheme
        selectedTextScale = resolvedScale
        highContrastBorders = resolvedContrast
        selectedLanguage = resolvedLang

        SaharaPreferences.saveUiPreferences(
            context = context,
            theme = resolvedTheme,
            textScale = resolvedScale,
            highContrast = resolvedContrast,
            language = resolvedLang
        )
        if (hydrated.uid.isNotBlank()) {
            SaharaPreferences.saveCachedSeniorProfile(context, hydrated)
            if (hydrated.isSeniorProfileCompleted) {
                SaharaPreferences.setSeniorProfileCompleted(context, hydrated.uid, true)
            }
        }
    }

    // Complete Sign Out helper clearing CredentialManager + Firebase Auth + active session markers
    val handleSignOut: () -> Unit = {
        scope.launch {
            signOut(context)
            isAuthenticated = false
            userEmail = ""
            currentVolunteerApp = null
            seniorRequests.clear()
            volunteerRequests.clear()
            volunteerApplications.clear()
            platformActivityLogs.clear()
            profile = SeniorProfileData()
            navigateToRoot("login")
        }
    }

    // Medicine Alarm Clock live state
    var showHomeTimePicker by remember { mutableStateOf(false) }
    var isMedicineAlarmRinging by remember { mutableStateOf(false) }
    var lastTriggeredMinuteKey by remember { mutableStateOf("") }

    // Live background clock check: triggers alarm when current time matches scheduled medicineHour24:medicineMinute
    LaunchedEffect(
        isAuthenticated,
        selectedRole,
        profile.medicationRemindersEnabled,
        profile.medicineAlarmActive,
        profile.medicineHour24,
        profile.medicineMinute,
        profile.medicineTakenToday
    ) {
        while (true) {
            if (isAuthenticated &&
                selectedRole == UserRole.SENIOR &&
                profile.medicationRemindersEnabled &&
                profile.medicineAlarmActive &&
                !profile.medicineTakenToday
            ) {
                val cal = Calendar.getInstance()
                val curH = cal.get(Calendar.HOUR_OF_DAY)
                val curM = cal.get(Calendar.MINUTE)
                val key = "$curH:$curM"
                if (curH == profile.medicineHour24 &&
                    curM == profile.medicineMinute &&
                    lastTriggeredMinuteKey != key
                ) {
                    lastTriggeredMinuteKey = key
                    isMedicineAlarmRinging = true
                }
            }
            delay(10_000L)
        }
    }

    SaharaTheme(
        themeOption = selectedTheme,
        textScaleOption = selectedTextScale,
        highContrastBorders = highContrastBorders,
        language = selectedLanguage
    ) {
        if (showHomeTimePicker) {
            MedicineAlarmTimePickerDialog(
                initialHour24 = profile.medicineHour24,
                initialMinute = profile.medicineMinute,
                medicineName = profile.nextMedicineName,
                onConfirm = { h24, min, formatted12h ->
                    val updated = profile.copy(
                        medicineHour24 = h24,
                        medicineMinute = min,
                        nextMedicineTime = formatted12h,
                        medicineAlarmActive = true,
                        medicineTakenToday = false
                    )
                    profile = updated
                    if (updated.uid.isNotBlank()) {
                        SaharaPreferences.saveCachedSeniorProfile(context, updated)
                    }
                    showHomeTimePicker = false
                    scope.launch {
                        SaharaFirebaseRepository.updateSeniorFields(
                            mapOf(
                                "medicineHour24" to h24,
                                "medicineMinute" to min,
                                "nextMedicineTime" to formatted12h,
                                "medicineAlarmActive" to true,
                                "medicineTakenToday" to false
                            )
                        )
                    }
                },
                onTestAlarmNow = { h24, min, formatted12h ->
                    val updated = profile.copy(
                        medicineHour24 = h24,
                        medicineMinute = min,
                        nextMedicineTime = formatted12h,
                        medicineAlarmActive = true,
                        medicineTakenToday = false
                    )
                    profile = updated
                    if (updated.uid.isNotBlank()) {
                        SaharaPreferences.saveCachedSeniorProfile(context, updated)
                    }
                    showHomeTimePicker = false
                    isMedicineAlarmRinging = true
                    scope.launch {
                        SaharaFirebaseRepository.updateSeniorFields(
                            mapOf(
                                "medicineHour24" to h24,
                                "medicineMinute" to min,
                                "nextMedicineTime" to formatted12h,
                                "medicineAlarmActive" to true,
                                "medicineTakenToday" to false
                            )
                        )
                    }
                },
                onDismiss = { showHomeTimePicker = false }
            )
        }

        if (isMedicineAlarmRinging) {
            MedicineAlarmRingingDialog(
                medicineName = profile.nextMedicineName,
                scheduledTimeText = profile.nextMedicineTime,
                seniorName = profile.fullName.substringBefore(" ").ifBlank { "Friend" },
                onTakeMedicineAndDismiss = {
                    val updated = profile.copy(medicineTakenToday = true)
                    profile = updated
                    if (updated.uid.isNotBlank()) {
                        SaharaPreferences.saveCachedSeniorProfile(context, updated)
                    }
                    isMedicineAlarmRinging = false
                    scope.launch {
                        SaharaFirebaseRepository.toggleMedicineTaken(true)
                    }
                },
                onSnooze10Min = {
                    val totalMins = (profile.medicineHour24 * 60 + profile.medicineMinute + 10) % (24 * 60)
                    val newH = totalMins / 60
                    val newM = totalMins % 60
                    val formatted = formatAlarmTime12h(newH, newM)
                    val updated = profile.copy(
                        medicineHour24 = newH,
                        medicineMinute = newM,
                        nextMedicineTime = formatted
                    )
                    profile = updated
                    if (updated.uid.isNotBlank()) {
                        SaharaPreferences.saveCachedSeniorProfile(context, updated)
                    }
                    isMedicineAlarmRinging = false
                    scope.launch {
                        SaharaFirebaseRepository.updateSeniorFields(
                            mapOf(
                                "medicineHour24" to newH,
                                "medicineMinute" to newM,
                                "nextMedicineTime" to formatted
                            )
                        )
                    }
                }
            )
        }

        NavHost(
            navController = navController,
            startDestination = "splash",
            enterTransition = {
                if (initialState.destination.route == "splash") {
                    // Smooth zoom-dissolve transition out of 3D SplashScreen
                    fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
                        scaleIn(
                            initialScale = 0.92f,
                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                        )
                } else {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(320)) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                    )
                }
            },
            exitTransition = {
                if (initialState.destination.route == "splash") {
                    fadeOut(animationSpec = tween(380, easing = FastOutSlowInEasing)) +
                        scaleOut(
                            targetScale = 1.08f,
                            animationSpec = tween(380, easing = FastOutSlowInEasing)
                        )
                } else {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        targetOffset = { it / 4 },
                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(250)) + scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                    )
                }
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    initialOffset = { it / 4 },
                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(320)) + scaleIn(
                    initialScale = 0.96f,
                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(250)) + scaleOut(
                    targetScale = 0.94f,
                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                )
            }
        ) {
            composable("splash") {
                SplashScreen(
                    onSessionResolved = { targetRoute, resolvedRole, resolvedEmail, hydratedProfile ->
                        if (targetRoute == "login") {
                            isAuthenticated = false
                            navigateToRoot("login")
                        } else {
                            selectedRole = resolvedRole
                            if (resolvedEmail.isNotBlank()) {
                                userEmail = resolvedEmail
                            }
                            isAuthenticated = true
                            if (hydratedProfile != null) {
                                applyHydratedSeniorProfile(hydratedProfile)
                            } else if (resolvedRole == UserRole.SENIOR && targetRoute == "home") {
                                profile = profile.copy(isSeniorProfileCompleted = true)
                            } else if (resolvedRole == UserRole.VOLUNTEER) {
                                scope.launch {
                                    val volApp = SaharaFirebaseRepository.getMyVolunteerApplication()
                                    if (volApp != null) {
                                        currentVolunteerApp = volApp
                                        profile = profile.copy(
                                            uid = volApp.id,
                                            fullName = volApp.fullName,
                                            email = volApp.email,
                                            phone = volApp.phone
                                        )
                                    }
                                }
                            }
                            navigateToRoot(targetRoute)
                        }
                    }
                )
            }

            composable("login") {
                LoginScreen(
                    selectedRole = selectedRole,
                    onRoleChange = { selectedRole = it },
                    onGoogleSignInComplete = { role, emailAddress ->
                        // 1. Strict Admin verification before anything else
                        if (role == UserRole.ADMIN && !SaharaFirebaseRepository.isCurrentUserAuthorizedAdmin()) {
                            signOut(context)
                            isAuthenticated = false
                            return@LoginScreen "Access Denied: Only the authorized Sahara Admin account can enter the Admin Dashboard."
                        }

                        // 2. Persist role & email immediately
                        SaharaPreferences.setLastSelectedRole(context, role)
                        SaharaPreferences.setLastUserEmail(context, emailAddress)

                        // 3. Resolve exact target route from Firestore + SharedPreferences fallback
                        val routeResult = SaharaFirebaseRepository.resolvePostLoginRoute(role, context)
                        val targetRoute = routeResult.getOrElse { err ->
                            if (err is SecurityException) {
                                signOut(context)
                                isAuthenticated = false
                            }
                            return@LoginScreen (err.localizedMessage ?: "Unable to verify account status. Please try again.")
                        }

                        if (targetRoute == "login") {
                            isAuthenticated = false
                            return@LoginScreen "Authentication session was not established. Please try signing in again."
                        }

                        // 4. Hydrate full profile / volunteer state BEFORE navigating so destination never flashes stale defaults
                        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                        when (role) {
                            UserRole.SENIOR -> {
                                val fetched = SaharaFirebaseRepository.getSeniorProfile(uid, context)
                                if (fetched != null) {
                                    val effective = if (targetRoute == "home") {
                                        fetched.copy(isSeniorProfileCompleted = true)
                                    } else {
                                        fetched
                                    }
                                    applyHydratedSeniorProfile(effective)
                                } else {
                                    val initialSenior = SeniorProfileData(
                                        uid = uid,
                                        email = emailAddress,
                                        fullName = FirebaseAuth.getInstance().currentUser?.displayName.orEmpty(),
                                        isSeniorProfileCompleted = (targetRoute == "home")
                                    )
                                    profile = initialSenior
                                    if (targetRoute == "home" && uid.isNotBlank()) {
                                        SaharaPreferences.setSeniorProfileCompleted(context, uid, true)
                                    }
                                }
                            }

                            UserRole.VOLUNTEER -> {
                                val volApp = SaharaFirebaseRepository.getMyVolunteerApplication()
                                currentVolunteerApp = volApp
                                if (volApp != null) {
                                    profile = profile.copy(
                                        uid = volApp.id,
                                        fullName = volApp.fullName,
                                        email = volApp.email,
                                        phone = volApp.phone
                                    )
                                } else {
                                    profile = profile.copy(
                                        uid = uid,
                                        email = emailAddress,
                                        fullName = FirebaseAuth.getInstance().currentUser?.displayName.orEmpty()
                                    )
                                }
                            }

                            UserRole.ADMIN -> {
                                profile = profile.copy(
                                    uid = uid,
                                    email = emailAddress,
                                    fullName = "Sahara Supervisor"
                                )
                            }
                        }

                        userEmail = emailAddress
                        selectedRole = role
                        isAuthenticated = true
                        navigateToRoot(targetRoute)
                        null
                    }
                )
            }

            // Dedicated Waiting Screen for Volunteers awaiting real-time Admin Approval
            composable("volunteer_waiting") {
                VolunteerWaitingApprovalScreen(
                    volunteerEmail = userEmail,
                    onCheckStatusClick = {
                        scope.launch {
                            val latestApp = SaharaFirebaseRepository.getMyVolunteerApplication()
                            currentVolunteerApp = latestApp
                            when (latestApp?.status) {
                                VolunteerApprovalStatus.APPROVED -> navigateToRoot("volunteer")
                                VolunteerApprovalStatus.REJECTED -> navigateToRoot("volunteer_register")
                                VolunteerApprovalStatus.PENDING, null -> Unit
                            }
                        }
                    },
                    onLogoutClick = handleSignOut,
                    onApprovedLive = {
                        scope.launch {
                            val volApp = SaharaFirebaseRepository.getMyVolunteerApplication()
                            if (volApp != null) {
                                currentVolunteerApp = volApp
                                profile = profile.copy(
                                    uid = volApp.id,
                                    fullName = volApp.fullName,
                                    email = volApp.email,
                                    phone = volApp.phone
                                )
                            }
                            navigateToRoot("volunteer")
                        }
                    },
                    onRejectedLive = {
                        navigateToRoot("volunteer_register")
                    }
                )
            }

            // Dedicated Volunteer Registration / Details Page (Sent to Admin for Approval)
            composable("volunteer_register") {
                BackHandler { handleSignOut() }
                VolunteerRegistrationScreen(
                    initialEmail = userEmail,
                    onBackClick = handleSignOut,
                    onSubmitApplication = { newApp ->
                        currentVolunteerApp = newApp
                        profile = profile.copy(
                            uid = newApp.id,
                            fullName = newApp.fullName,
                            email = newApp.email,
                            phone = newApp.phone
                        )
                    },
                    onApplicationSubmittedToWaiting = {
                        navigateToRoot("volunteer_waiting")
                    }
                )
            }

            // STRICT ADMIN MISSION CONTROL (Isolated & verified against hardcoded Admin Gmail)
            composable("admin_dashboard") {
                val authorizedAdmin = isAuthenticated &&
                    selectedRole == UserRole.ADMIN &&
                    SaharaFirebaseRepository.isCurrentUserAuthorizedAdmin()

                LaunchedEffect(authorizedAdmin) {
                    if (!authorizedAdmin) {
                        signOut(context)
                        isAuthenticated = false
                        navigateToRoot("login")
                    }
                }

                if (authorizedAdmin) {
                    DisposableEffect(Unit) {
                        val appsListener = SaharaFirebaseRepository.listenToVolunteerApplications { liveApps ->
                            volunteerApplications.clear()
                            volunteerApplications.addAll(liveApps)
                        }
                        val logsListener = SaharaFirebaseRepository.listenToActivityLogs { liveLogs ->
                            platformActivityLogs.clear()
                            platformActivityLogs.addAll(liveLogs)
                        }
                        onDispose {
                            appsListener.remove()
                            logsListener.remove()
                        }
                    }

                    AdminDashboardScreen(
                        volunteerApplications = volunteerApplications,
                        activityLogs = platformActivityLogs,
                        onAcceptVolunteer = { appId ->
                            val idx = volunteerApplications.indexOfFirst { it.id == appId }
                            if (idx >= 0) {
                                volunteerApplications[idx] = volunteerApplications[idx].copy(
                                    status = VolunteerApprovalStatus.APPROVED
                                )
                            }
                        },
                        onRejectVolunteer = { appId ->
                            val idx = volunteerApplications.indexOfFirst { it.id == appId }
                            if (idx >= 0) {
                                volunteerApplications[idx] = volunteerApplications[idx].copy(
                                    status = VolunteerApprovalStatus.REJECTED
                                )
                            }
                        },
                        onLogoutClick = handleSignOut,
                        onReviewVolunteerAsync = { app, approve ->
                            SaharaFirebaseRepository.reviewVolunteerApplication(app, approve)
                        }
                    )
                }
            }

            // Dedicated Senior Citizen First-Time Onboarding Page
            composable("senior_setup") {
                BackHandler { handleSignOut() }
                SeniorCitizenSetupScreen(
                    initialProfile = profile,
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = { lang ->
                        selectedLanguage = lang
                        SaharaPreferences.saveUiPreferences(
                            context = context,
                            theme = selectedTheme,
                            textScale = selectedTextScale,
                            highContrast = highContrastBorders,
                            language = lang
                        )
                    },
                    onBackClick = handleSignOut,
                    onCompleteSetup = { updatedProfile ->
                        val completedProfile = updatedProfile.copy(isSeniorProfileCompleted = true)
                        applyHydratedSeniorProfile(completedProfile)
                        selectedRole = UserRole.SENIOR
                        isAuthenticated = true
                        SaharaPreferences.setLastSelectedRole(context, UserRole.SENIOR)
                        SaharaPreferences.setLastUserEmail(
                            context,
                            completedProfile.email.ifBlank { userEmail }
                        )
                        navigateToRoot("home")
                    }
                )
            }

            // Senior Citizen Portal Root
            composable("home") {
                val activeUid = FirebaseAuth.getInstance().currentUser?.uid
                LaunchedEffect(isAuthenticated, selectedRole) {
                    if (!isAuthenticated || selectedRole != UserRole.SENIOR) {
                        val fallback = when {
                            !isAuthenticated -> "login"
                            selectedRole == UserRole.ADMIN -> "admin_dashboard"
                            else -> "volunteer"
                        }
                        navigateToRoot(fallback)
                    }
                }

                if (isAuthenticated && selectedRole == UserRole.SENIOR) {
                    DisposableEffect(activeUid) {
                        val profileListener = SaharaFirebaseRepository.listenToSeniorProfile { liveProfile ->
                            if (liveProfile != null) {
                                applyHydratedSeniorProfile(liveProfile)
                            }
                        }
                        val requestsListener = SaharaFirebaseRepository.listenToSeniorRequests { liveRequests ->
                            seniorRequests.clear()
                            seniorRequests.addAll(liveRequests)
                        }
                        onDispose {
                            profileListener?.remove()
                            requestsListener?.remove()
                        }
                    }

                    HomeScreen(
                        profile = profile,
                        language = selectedLanguage,
                        requests = seniorRequests,
                        onToggleMedicineTaken = {
                            val updatedTaken = !profile.medicineTakenToday
                            val updatedProfile = profile.copy(medicineTakenToday = updatedTaken)
                            profile = updatedProfile
                            if (updatedProfile.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updatedProfile)
                            }
                            scope.launch {
                                SaharaFirebaseRepository.toggleMedicineTaken(updatedTaken)
                            }
                        },
                        onEditAlarmTimeClick = { showHomeTimePicker = true },
                        onRingAlarmClick = { isMedicineAlarmRinging = true },
                        onCancelRequest = { reqId ->
                            seniorRequests.removeAll { it.id == reqId }
                            scope.launch {
                                SaharaFirebaseRepository.cancelHelpRequest(reqId)
                            }
                        },
                        onCategoryClick = { category ->
                            navController.navigate("category/${category.routeId}") {
                                launchSingleTop = true
                            }
                        },
                        onEmergencyClick = {
                            navController.navigate("emergency") {
                                launchSingleTop = true
                            }
                        },
                        onProfileClick = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        },
                        onThemePageClick = {
                            navController.navigate("theme") {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            composable(
                route = "category/{categoryId}",
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { backStackEntry ->
                val catId = backStackEntry.arguments?.getString("categoryId") ?: "medical"
                val category = HelpCategory.entries.find { it.routeId == catId } ?: HelpCategory.MEDICAL

                CategoryRequestScreen(
                    category = category,
                    seniorAddress = profile.address.ifBlank { "Registered Residence" },
                    onBackClick = { navController.popBackStack() },
                    onSubmitRequestAsync = { message, voiceFile, voiceDuration, urgency, timeSlot, attachmentUri, attachmentLabel ->
                        val result = SaharaFirebaseRepository.createHelpRequest(
                            context = context,
                            senior = profile,
                            category = category,
                            urgency = urgency,
                            timeSlot = timeSlot,
                            message = message,
                            voiceFile = voiceFile,
                            voiceDuration = voiceDuration,
                            attachmentUri = attachmentUri,
                            attachmentLabel = attachmentLabel
                        )
                        result.onSuccess { created ->
                            if (seniorRequests.none { it.id == created.id }) {
                                seniorRequests.add(0, created)
                            }
                        }
                        result
                    }
                )
            }

            // Volunteer Portal Root (Accessible ONLY when authenticated & approved as UserRole.VOLUNTEER)
            composable("volunteer") {
                val activeUid = FirebaseAuth.getInstance().currentUser?.uid
                LaunchedEffect(isAuthenticated, selectedRole) {
                    if (!isAuthenticated || selectedRole != UserRole.VOLUNTEER) {
                        val fallback = when {
                            !isAuthenticated -> "login"
                            selectedRole == UserRole.ADMIN -> "admin_dashboard"
                            else -> "home"
                        }
                        navigateToRoot(fallback)
                    }
                }

                if (isAuthenticated && selectedRole == UserRole.VOLUNTEER) {
                    DisposableEffect(activeUid) {
                        val myAppListener = SaharaFirebaseRepository.listenToMyVolunteerApplication { liveApp ->
                            currentVolunteerApp = liveApp
                            if (liveApp != null) {
                                profile = profile.copy(
                                    uid = liveApp.id,
                                    fullName = liveApp.fullName,
                                    email = liveApp.email,
                                    phone = liveApp.phone
                                )
                                when (liveApp.status) {
                                    VolunteerApprovalStatus.PENDING -> navigateToRoot("volunteer_waiting")
                                    VolunteerApprovalStatus.REJECTED -> navigateToRoot("volunteer_register")
                                    VolunteerApprovalStatus.APPROVED -> Unit
                                }
                            }
                        }
                        val requestsListener = SaharaFirebaseRepository.listenToAllHelpRequests { liveRequests ->
                            volunteerRequests.clear()
                            volunteerRequests.addAll(liveRequests)
                        }
                        onDispose {
                            myAppListener?.remove()
                            requestsListener.remove()
                        }
                    }

                    val volunteerName = currentVolunteerApp?.fullName
                        ?.ifBlank { null }
                        ?: profile.fullName.ifBlank { "Sahara Volunteer" }
                    val volunteerPhone = currentVolunteerApp?.phone
                        ?.ifBlank { null }
                        ?: "${profile.countryCode} ${profile.phone}".trim()

                    VolunteerDashboardScreen(
                        profile = profile,
                        requests = volunteerRequests,
                        onProfileClick = {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        },
                        onAcceptRequest = { reqId ->
                            val idx = volunteerRequests.indexOfFirst { it.id == reqId }
                            if (idx >= 0) {
                                volunteerRequests[idx] = volunteerRequests[idx].copy(
                                    status = RequestStatus.ACCEPTED,
                                    assignedVolunteerId = activeUid,
                                    assignedVolunteerName = volunteerName,
                                    assignedVolunteerPhone = volunteerPhone
                                )
                            }
                        },
                        onCompleteRequest = { reqId ->
                            val idx = volunteerRequests.indexOfFirst { it.id == reqId }
                            if (idx >= 0) {
                                volunteerRequests[idx] = volunteerRequests[idx].copy(
                                    status = RequestStatus.COMPLETED
                                )
                            }
                        },
                        onReopenRequest = { reqId ->
                            val idx = volunteerRequests.indexOfFirst { it.id == reqId }
                            if (idx >= 0) {
                                volunteerRequests[idx] = volunteerRequests[idx].copy(
                                    status = RequestStatus.ACCEPTED
                                )
                            }
                        },
                        onAcceptRequestAsync = { req ->
                            SaharaFirebaseRepository.acceptHelpRequest(
                                request = req,
                                volunteerName = volunteerName,
                                volunteerPhone = volunteerPhone
                            )
                        },
                        onCompleteRequestAsync = { req ->
                            SaharaFirebaseRepository.updateTaskCompletionStatus(
                                request = req,
                                markCompleted = true,
                                volunteerName = volunteerName,
                                volunteerPhone = volunteerPhone
                            )
                        },
                        onReopenRequestAsync = { req ->
                            SaharaFirebaseRepository.updateTaskCompletionStatus(
                                request = req,
                                markCompleted = false,
                                volunteerName = volunteerName,
                                volunteerPhone = volunteerPhone
                            )
                        },
                        onSimulateOpenRequest = {
                            val simReq = HelpRequest(
                                id = "req_sim_${System.currentTimeMillis()}",
                                category = HelpCategory.ESSENTIAL,
                                seniorName = "Ramesh Iyer (72 yrs)",
                                seniorPhone = "+91 98450 11223",
                                seniorAddress = "22 Rosewood Apartments",
                                distanceKm = "0.5 km",
                                message = "Need assistance with pension life certificate submission.",
                                timeLabel = "Just now",
                                voiceDuration = "",
                                hasVoiceNote = false,
                                urgency = RequestUrgency.TODAY,
                                timeSlot = PreferredTimeSlot.MORNING,
                                status = RequestStatus.OPEN
                            )
                            volunteerRequests.add(0, simReq)
                        }
                    )
                }
            }

            // Urgent vertical slide-up + scale expansion transition for Emergency SOS screen
            composable(
                route = "emergency",
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(240)) + scaleIn(
                        initialScale = 0.88f,
                        animationSpec = tween(360, easing = FastOutSlowInEasing)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(220)) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(220)) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
                }
            ) {
                EmergencySosScreen(
                    seniorName = profile.fullName.ifBlank { "Senior Citizen" },
                    emergencyContactName = profile.emergencyContactName,
                    emergencyContactPhone = profile.emergencyContactPhone,
                    doctorName = profile.doctorName,
                    doctorPhone = profile.doctorPhone,
                    bloodGroup = profile.bloodGroup,
                    allergies = profile.allergies,
                    address = profile.address,
                    onDispatchSos = {
                        profile = profile.copy(isSosActive = true)
                        scope.launch {
                            SaharaFirebaseRepository.triggerEmergencySos(profile)
                        }
                    },
                    onCancelSos = {
                        profile = profile.copy(isSosActive = false)
                        scope.launch {
                            SaharaFirebaseRepository.clearEmergencySos()
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("profile") {
                ProfileScreen(
                    profile = profile,
                    currentTheme = selectedTheme,
                    currentLanguage = selectedLanguage,
                    currentRole = selectedRole,
                    onUpdateProfile = { updated ->
                        profile = updated
                        if (selectedRole == UserRole.SENIOR) {
                            if (updated.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updated)
                            }
                            scope.launch {
                                val res = SaharaFirebaseRepository.saveSeniorProfile(updated, context)
                                res.onSuccess { saved ->
                                    profile = saved
                                }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                    onPersonalInfoClick = {
                        navController.navigate("personal_info") { launchSingleTop = true }
                    },
                    onBodyMeasurementsClick = {
                        navController.navigate("body_measurements") { launchSingleTop = true }
                    },
                    onAccountInfoClick = {
                        navController.navigate("account_info") { launchSingleTop = true }
                    },
                    onThemeClick = {
                        navController.navigate("theme") { launchSingleTop = true }
                    },
                    onLanguageClick = {
                        navController.navigate("language") { launchSingleTop = true }
                    },
                    onInfoClick = {
                        navController.navigate("info") { launchSingleTop = true }
                    },
                    onSwitchOrLogoutClick = {
                        navController.navigate("account_info") { launchSingleTop = true }
                    }
                )
            }

            composable("theme") {
                ThemeSelectionScreen(
                    selectedTheme = selectedTheme,
                    selectedTextScale = selectedTextScale,
                    highContrastBorders = highContrastBorders,
                    onSelectTheme = { newTheme ->
                        selectedTheme = newTheme
                        val updated = profile.copy(themePreference = newTheme.name)
                        profile = updated
                        SaharaPreferences.saveUiPreferences(
                            context = context,
                            theme = newTheme,
                            textScale = selectedTextScale,
                            highContrast = highContrastBorders,
                            language = selectedLanguage
                        )
                        if (isAuthenticated && selectedRole == UserRole.SENIOR) {
                            if (updated.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updated)
                            }
                            scope.launch {
                                SaharaFirebaseRepository.updateSeniorFields(
                                    mapOf("themePreference" to newTheme.name)
                                )
                            }
                        }
                    },
                    onSelectTextScale = { newScale ->
                        selectedTextScale = newScale
                        val updated = profile.copy(textScale = newScale.name)
                        profile = updated
                        SaharaPreferences.saveUiPreferences(
                            context = context,
                            theme = selectedTheme,
                            textScale = newScale,
                            highContrast = highContrastBorders,
                            language = selectedLanguage
                        )
                        if (isAuthenticated && selectedRole == UserRole.SENIOR) {
                            if (updated.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updated)
                            }
                            scope.launch {
                                SaharaFirebaseRepository.updateSeniorFields(
                                    mapOf("textScale" to newScale.name)
                                )
                            }
                        }
                    },
                    onToggleHighContrast = { enabled ->
                        highContrastBorders = enabled
                        val updated = profile.copy(highContrastBorders = enabled)
                        profile = updated
                        SaharaPreferences.saveUiPreferences(
                            context = context,
                            theme = selectedTheme,
                            textScale = selectedTextScale,
                            highContrast = enabled,
                            language = selectedLanguage
                        )
                        if (isAuthenticated && selectedRole == UserRole.SENIOR) {
                            if (updated.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updated)
                            }
                            scope.launch {
                                SaharaFirebaseRepository.updateSeniorFields(
                                    mapOf("highContrastBorders" to enabled)
                                )
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("language") {
                LanguageSelectionScreen(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = { newLang ->
                        selectedLanguage = newLang
                        val updated = profile.copy(preferredLanguage = newLang.code)
                        profile = updated
                        SaharaPreferences.saveUiPreferences(
                            context = context,
                            theme = selectedTheme,
                            textScale = selectedTextScale,
                            highContrast = highContrastBorders,
                            language = newLang
                        )
                        if (isAuthenticated && selectedRole == UserRole.SENIOR) {
                            if (updated.uid.isNotBlank()) {
                                SaharaPreferences.saveCachedSeniorProfile(context, updated)
                            }
                            scope.launch {
                                SaharaFirebaseRepository.updateSeniorFields(
                                    mapOf("preferredLanguage" to newLang.code)
                                )
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("personal_info") {
                PersonalInfoScreen(
                    profile = profile,
                    onUpdateProfile = { updated ->
                        profile = updated
                        if (selectedRole == UserRole.SENIOR && updated.uid.isNotBlank()) {
                            SaharaPreferences.saveCachedSeniorProfile(context, updated)
                        }
                    },
                    onSaveProfileAsync = if (selectedRole == UserRole.SENIOR) {
                        { updated -> SaharaFirebaseRepository.saveSeniorProfile(updated, context) }
                    } else {
                        null
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("body_measurements") {
                BodyMeasurementsScreen(
                    profile = profile,
                    onUpdateProfile = { updated ->
                        profile = updated
                        if (selectedRole == UserRole.SENIOR && updated.uid.isNotBlank()) {
                            SaharaPreferences.saveCachedSeniorProfile(context, updated)
                        }
                    },
                    onSaveProfileAsync = if (selectedRole == UserRole.SENIOR) {
                        { updated -> SaharaFirebaseRepository.saveSeniorProfile(updated, context) }
                    } else {
                        null
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("account_info") {
                AccountAndSwitchScreen(
                    profile = profile,
                    currentRole = selectedRole,
                    onLogoutToSplash = handleSignOut,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("info") {
                AppInfoScreen(onBackClick = { navController.popBackStack() })
            }
        }
    }
}
