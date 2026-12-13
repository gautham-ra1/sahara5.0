package com.sahara.seniorcare.model

import androidx.compose.ui.graphics.Color
import com.google.firebase.firestore.PropertyName
import java.util.Locale

enum class AppThemeOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isLight: Boolean = false
) {
    ROYAL_TWILIGHT(
        id = "royal_twilight",
        title = "Royal Twilight",
        subtitle = "Original Sahara cosmic purple gradient with luminous violet cards",
        badge = "Default • Figma Theme",
        bgTop = Color(0xFF14052B),
        bgMid = Color(0xFF532882),
        bgBottom = Color(0xFF9E72BA),
        cardSurface = Color(0xFF391B5C),
        cardBorder = Color(0xFF8854C0),
        primaryAccent = Color(0xFF9D34FF),
        secondaryAccent = Color(0xFFD68BFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFE2CDF5),
        isLight = false
    ),
    SAHARA_WARM_GOLD(
        id = "sahara_gold",
        title = "Sahara Heritage Gold",
        subtitle = "Warm golden amber & olive tones inspired by the Sahara emblem",
        badge = "Logo Inspired",
        bgTop = Color(0xFF191510),
        bgMid = Color(0xFF3D3222),
        bgBottom = Color(0xFF7B613E),
        cardSurface = Color(0xFF2E2519),
        cardBorder = Color(0xFFD9A662),
        primaryAccent = Color(0xFFE09F48),
        secondaryAccent = Color(0xFFF6CBA0),
        textPrimary = Color(0xFFFCF8EE),
        textSecondary = Color(0xFFE5D4B7),
        isLight = false
    ),
    CALM_DAYLIGHT(
        id = "calm_daylight",
        title = "Calm Daylight",
        subtitle = "Warm cream background with high-contrast text for bright outdoor reading",
        badge = "Senior Daylight",
        bgTop = Color(0xFFFCF8EE),
        bgMid = Color(0xFFF4EAD5),
        bgBottom = Color(0xFFE6D5B8),
        cardSurface = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFC7B28B),
        primaryAccent = Color(0xFF4B573B),
        secondaryAccent = Color(0xFFD99B4E),
        textPrimary = Color(0xFF231F18),
        textSecondary = Color(0xFF5A5243),
        isLight = true
    ),
    MIDNIGHT_CONTRAST(
        id = "midnight_contrast",
        title = "Midnight High-Contrast",
        subtitle = "Deep OLED black with bold high-visibility borders for low-vision comfort",
        badge = "High Accessibility",
        bgTop = Color(0xFF06040A),
        bgMid = Color(0xFF140C24),
        bgBottom = Color(0xFF24153D),
        cardSurface = Color(0xFF1B102E),
        cardBorder = Color(0xFFC78BFF),
        primaryAccent = Color(0xFFB35CFF),
        secondaryAccent = Color(0xFFFFD166),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFE8D8FF),
        isLight = false
    );

    companion object {
        fun fromSafeString(name: String?): AppThemeOption {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return ROYAL_TWILIGHT
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.id.equals(clean, ignoreCase = true) ||
                    it.title.equals(clean, ignoreCase = true)
            } ?: ROYAL_TWILIGHT
        }
    }
}

enum class TextScaleOption(val label: String, val multiplier: Float, val description: String) {
    NORMAL("Standard (100%)", 1.0f, "Balanced layout as designed"),
    LARGE("Large (112%)", 1.12f, "Easier reading for seniors"),
    EXTRA_LARGE("Extra Large (125%)", 1.25f, "Maximum clarity & bold labels");

    companion object {
        fun fromSafeString(name: String?): TextScaleOption {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return NORMAL
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: NORMAL
        }
    }
}

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val greetingPrefix: String,
    val welcomeBack: String
) {
    ENGLISH("en", "English", "English", "Namaste", "Welcome back"),
    HINDI("hi", "हिन्दी", "Hindi", "नमस्ते", "वापसी पर स्वागत है"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "ನಮಸ್ಕಾರ", "ಮತ್ತೆ ಸ್ವಾಗತ"),
    TAMIL("ta", "தமிழ்", "Tamil", "வணக்கம்", "மீண்டும் வருக"),
    TELUGU("te", "తెలుగు", "Telugu", "నమస్కారం", "తిరిగి స్వాగతం"),
    MARATHI("mr", "मराठी", "Marathi", "नमस्कार", "पुन्हा स्वागत आहे");

    companion object {
        fun fromSafeString(name: String?): AppLanguage {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return ENGLISH
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.code.equals(clean, ignoreCase = true) ||
                    it.englishName.equals(clean, ignoreCase = true) ||
                    it.nativeName == clean
            } ?: ENGLISH
        }
    }
}

enum class UserRole(val title: String, val subtitle: String) {
    SENIOR("Senior Citizen", "Request medical, grocery, travel & daily help easily"),
    VOLUNTEER("Volunteer / Caregiver", "View open requests, listen to voice notes & assist seniors"),
    ADMIN("Sahara Admin", "Platform oversight, volunteer approvals & live operations dispatch");

    companion object {
        fun fromSafeString(name: String?): UserRole {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return SENIOR
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.title.equals(clean, ignoreCase = true)
            } ?: SENIOR
        }
    }
}

enum class AvatarPreset(
    val id: String,
    val label: String,
    val bgStart: Color,
    val bgEnd: Color,
    val hairColor: Color,
    val skinColor: Color,
    val tunicColor: Color,
    val hasGlasses: Boolean,
    val hasHeadband: Boolean,
    val hasSilverBun: Boolean
) {
    DEFAULT(
        id = "classic_figma",
        label = "Classic Sahara (Figma)",
        bgStart = Color(0xFFFFB5D8),
        bgEnd = Color(0xFFC94A8E),
        hairColor = Color(0xFF2B1E1A),
        skinColor = Color(0xFFF3C19D),
        tunicColor = Color(0xFF432371),
        hasGlasses = false,
        hasHeadband = true,
        hasSilverBun = false
    ),
    GRANDPA_GLASSES(
        id = "grandpa_glasses",
        label = "Senior Gentleman",
        bgStart = Color(0xFF90E0EF),
        bgEnd = Color(0xFF0077B6),
        hairColor = Color(0xFFD8DEE9),
        skinColor = Color(0xFFEEC1A0),
        tunicColor = Color(0xFF6B4E3D),
        hasGlasses = true,
        hasHeadband = false,
        hasSilverBun = false
    ),
    GRANDMA_SILVER(
        id = "grandma_silver",
        label = "Senior Lady",
        bgStart = Color(0xFFFFE5B4),
        bgEnd = Color(0xFFD98A3C),
        hairColor = Color(0xFFE2E8F0),
        skinColor = Color(0xFFF4C7A5),
        tunicColor = Color(0xFF9B4D6A),
        hasGlasses = true,
        hasHeadband = false,
        hasSilverBun = true
    ),
    CAREGIVER_GREEN(
        id = "caregiver_green",
        label = "Care Companion",
        bgStart = Color(0xFFB7E4C7),
        bgEnd = Color(0xFF2D6A4F),
        hairColor = Color(0xFF3D281D),
        skinColor = Color(0xFFEBB892),
        tunicColor = Color(0xFF2F5241),
        hasGlasses = false,
        hasHeadband = false,
        hasSilverBun = false
    ),
    ROYAL_ELDER(
        id = "royal_elder",
        label = "Warm Heritage",
        bgStart = Color(0xFFE0C3FC),
        bgEnd = Color(0xFF6A359C),
        hairColor = Color(0xFFCBD5E1),
        skinColor = Color(0xFFE6B58F),
        tunicColor = Color(0xFF1E3A8A),
        hasGlasses = true,
        hasHeadband = true,
        hasSilverBun = false
    );

    companion object {
        val CLASSIC_FIGMA: AvatarPreset get() = DEFAULT

        fun fromSafeString(name: String?): AvatarPreset {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return DEFAULT
            if (clean.equals("CLASSIC_FIGMA", ignoreCase = true)) return DEFAULT
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.id.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: DEFAULT
        }
    }
}

enum class RequestUrgency(val label: String, val badgeColor: Color) {
    URGENT("Urgent (30m)", Color(0xFFE63946)),
    TODAY("Today", Color(0xFFE09F3E)),
    SCHEDULED("Scheduled", Color(0xFF2A9D8F));

    companion object {
        fun fromSafeString(name: String?): RequestUrgency {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return TODAY
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: TODAY
        }
    }
}

enum class PreferredTimeSlot(val label: String) {
    ASAP("Right Now (ASAP)"),
    MORNING("Morning (9 AM – 12 PM)"),
    EVENING("Evening (4 PM – 7 PM)");

    companion object {
        fun fromSafeString(name: String?): PreferredTimeSlot {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return ASAP
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: ASAP
        }
    }
}

enum class HelpCategory(
    val routeId: String,
    val displayName: String,
    val waveStartColor: Color,
    val waveEndColor: Color,
    val cardTopColor: Color,
    val cardBottomColor: Color,
    val defaultTestMessage: String,
    val attachmentHint: String,
    val quickPrompts: List<String>
) {
    MEDICAL(
        routeId = "medical",
        displayName = "Medical",
        waveStartColor = Color(0xFF2B8DFF),
        waveEndColor = Color(0xFF281952),
        cardTopColor = Color(0xFF2A93E8),
        cardBottomColor = Color(0xFF0A3261),
        defaultTestMessage = "This is a test to send a message from the medical page.",
        attachmentHint = "Attach Doctor Prescription / Medicine Strip Photo",
        quickPrompts = listOf(
            "Need prescription pickup from local pharmacy",
            "Accompany me for a doctor checkup today",
            "Assistance with BP / blood sugar reading"
        )
    ),
    ESSENTIAL(
        routeId = "essential",
        displayName = "Essential",
        waveStartColor = Color(0xFF19D3B8),
        waveEndColor = Color(0xFF251A50),
        cardTopColor = Color(0xFF138B82),
        cardBottomColor = Color(0xFF07D6B0),
        defaultTestMessage = "This is a test to send a message from the essential page.",
        attachmentHint = "Attach Utility Bill / Bank Form Photo",
        quickPrompts = listOf(
            "Help with pension / bank form submission",
            "Electricity or water bill payment help",
            "Minor light bulb / plumbing check at home"
        )
    ),
    TRAVEL(
        routeId = "travel",
        displayName = "Travel",
        waveStartColor = Color(0xFFE0871B),
        waveEndColor = Color(0xFF2C1B4E),
        cardTopColor = Color(0xFFD17A0F),
        cardBottomColor = Color(0xFF4F2A04),
        defaultTestMessage = "This is a test to send a message from the travel page.",
        attachmentHint = "Attach Ticket / Destination Address Note",
        quickPrompts = listOf(
            "Companion for evening walk in the park",
            "Ride to temple / community center at 5 PM",
            "Station drop-off and luggage assistance"
        )
    ),
    GROCERY(
        routeId = "grocery",
        displayName = "Grocery",
        waveStartColor = Color(0xFF4AC936),
        waveEndColor = Color(0xFF251A4F),
        cardTopColor = Color(0xFF2B911E),
        cardBottomColor = Color(0xFF5CE843),
        defaultTestMessage = "This is a test to send a message from the grocery page.",
        attachmentHint = "Attach Handwritten Grocery List Photo",
        quickPrompts = listOf(
            "Fresh milk, curd, and green vegetables",
            "Weekly fruits (apples, bananas, papaya)",
            "Monthly kitchen staples & oats pickup"
        )
    ),
    OTHER(
        routeId = "other",
        displayName = "Other",
        waveStartColor = Color(0xFF7596AE),
        waveEndColor = Color(0xFF261A4D),
        cardTopColor = Color(0xFF425D70),
        cardBottomColor = Color(0xFF8AA8BD),
        defaultTestMessage = "This is a test to send a message from the other page.",
        attachmentHint = "Attach Photo or Supporting Note",
        quickPrompts = listOf(
            "Friendly chat over evening tea",
            "Help setting up video call with grandchildren",
            "Reading newspaper or letters together"
        )
    );

    companion object {
        fun fromSafeString(name: String?): HelpCategory {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return MEDICAL
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.routeId.equals(clean, ignoreCase = true) ||
                    it.displayName.equals(clean, ignoreCase = true)
            } ?: OTHER
        }
    }
}

enum class RequestStatus {
    OPEN,
    ACCEPTED,
    COMPLETED;

    companion object {
        fun fromSafeString(name: String?): RequestStatus {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return OPEN
            return entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: OPEN
        }
    }
}

data class HelpRequest(
    var id: String = "",
    var seniorId: String = "",
    var category: HelpCategory = HelpCategory.MEDICAL,
    var seniorName: String = "",
    var seniorPhone: String = "",
    var seniorAddress: String = "",
    var seniorBloodGroup: String = "",
    var seniorAllergies: String = "",
    var distanceKm: String = "1.2 km",
    var message: String = "",
    var timeLabel: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var voiceDuration: String = "",

    @get:PropertyName("hasVoiceNote")
    @set:PropertyName("hasVoiceNote")
    var hasVoiceNote: Boolean = false,

    var voiceAudioUrl: String? = null,
    var urgency: RequestUrgency = RequestUrgency.TODAY,
    var timeSlot: PreferredTimeSlot = PreferredTimeSlot.ASAP,
    var attachmentLabel: String? = null,
    var attachmentUrl: String? = null,
    var assignedVolunteerName: String? = null,
    var assignedVolunteerId: String? = null,
    var assignedVolunteerPhone: String? = null,
    var status: RequestStatus = RequestStatus.OPEN
)

data class SeniorProfileData(
    var uid: String = "",
    var fullName: String = "",
    var email: String = "",
    var countryCode: String = "+91",
    var phone: String = "",
    var age: String = "",
    var gender: String = "",
    var preferredLanguage: String = "English",
    var address: String = "",
    var mobilityStatus: String = "Walks Independently",
    var emergencyContactName: String = "",
    var emergencyContactPhone: String = "",
    var doctorName: String = "",
    var doctorPhone: String = "",
    var bloodGroup: String = "O+",
    var heightCm: String = "",
    var weightKg: String = "",
    var bloodPressure: String = "",
    var bloodSugar: String = "",
    var heartRate: String = "",
    var allergies: String = "",
    var nextMedicineName: String = "",
    var nextMedicineTime: String = "08:00 AM",
    var medicineHour24: Int = 8,
    var medicineMinute: Int = 0,
    var medicineAlarmActive: Boolean = false,
    var medicineTakenToday: Boolean = false,
    var lastMedicineTakenDate: String = "",
    var avatarPreset: AvatarPreset = AvatarPreset.DEFAULT,
    var customPhotoUriString: String? = null,
    var medicationRemindersEnabled: Boolean = true,
    var themePreference: String = "ROYAL_TWILIGHT",
    var textScale: String = "NORMAL",
    var highContrastBorders: Boolean = false,
    var lastVitalsUpdated: String = "",

    @get:PropertyName("isSeniorProfileCompleted")
    @set:PropertyName("isSeniorProfileCompleted")
    var isSeniorProfileCompleted: Boolean = false,

    @get:PropertyName("isSosActive")
    @set:PropertyName("isSosActive")
    var isSosActive: Boolean = false,

    var fcmToken: String = ""
)

fun formatAlarmTime12h(hour24: Int, minute: Int): String {
    val period = if (hour24 >= 12) "PM" else "AM"
    val h12 = when {
        hour24 % 12 == 0 -> 12
        else -> hour24 % 12
    }
    return String.format(Locale.US, "%02d:%02d %s", h12, minute.coerceIn(0, 59), period)
}

enum class VolunteerApprovalStatus(val label: String, val badgeColor: Color) {
    PENDING("Pending Review", Color(0xFFF59E0B)),
    APPROVED("Approved & Verified", Color(0xFF10B981)),
    REJECTED("Application Declined", Color(0xFFEF4444));

    companion object {
        fun fromSafeString(name: String?): VolunteerApprovalStatus {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return PENDING
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: PENDING
        }
    }
}

data class VolunteerApplication(
    var id: String = "",
    var fullName: String = "",
    var email: String = "",
    var phone: String = "",
    var age: String = "",
    var gender: String = "",
    var locality: String = "",
    var idProofType: String = "Government ID",
    var idProofNumber: String = "",
    var availability: String = "",
    var skills: List<String> = emptyList(),
    var willingSos: Boolean = false,
    var hasTwoWheeler: Boolean = false,
    var firstAidCertified: Boolean = false,
    var bioReason: String = "",
    var appliedTimestamp: String = "",
    var status: VolunteerApprovalStatus = VolunteerApprovalStatus.PENDING,
    var reviewedBy: String? = null,
    var reviewedTimestamp: String? = null,
    var fcmToken: String = "",
    var rejectionNote: String? = null
)

enum class TaskActionType(val title: String, val badgeColor: Color) {
    REQUEST_POSTED("Request Created", Color(0xFF3B82F6)),
    TASK_ACCEPTED("Task Accepted", Color(0xFF10B981)),
    TASK_DECLINED("Task Declined", Color(0xFFEF4444)),
    TASK_COMPLETED("Task Completed", Color(0xFF8B5CF6)),
    SOS_TRIGGERED("SOS Alert Triggered", Color(0xFFDC2626));

    companion object {
        fun fromSafeString(name: String?): TaskActionType {
            val clean = name?.trim()
            if (clean.isNullOrEmpty()) return REQUEST_POSTED
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.title.equals(clean, ignoreCase = true)
            } ?: REQUEST_POSTED
        }
    }
}

data class TaskActivityLog(
    var id: String = "",
    var timestamp: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var actionType: TaskActionType = TaskActionType.REQUEST_POSTED,
    var seniorName: String = "",
    var seniorAddress: String = "",
    var category: HelpCategory = HelpCategory.OTHER,
    var taskSummary: String = "",
    var volunteerName: String? = null,
    var volunteerPhone: String? = null,
    var urgency: RequestUrgency = RequestUrgency.TODAY,
    var notes: String = ""
)
