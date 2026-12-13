package com.sahara.seniorcare.data

import android.content.Context
import com.sahara.seniorcare.model.AppLanguage
import com.sahara.seniorcare.model.AppThemeOption
import com.sahara.seniorcare.model.AvatarPreset
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.TextScaleOption
import com.sahara.seniorcare.model.UserRole
import java.util.Locale
import org.json.JSONObject

/**
 * Local cache for Sahara session state, UI preferences, and per-UID Senior profile completion.
 * Ensures zero-latency routing on cold starts and slow networks without flashing `senior_setup`.
 */
object SaharaPreferences {
    private const val PREFS_NAME = "sahara_session_prefs"
    private const val KEY_LAST_ROLE = "last_selected_role"
    private const val KEY_LAST_EMAIL = "last_user_email"
    private const val KEY_UI_THEME = "ui_theme_preference"
    private const val KEY_UI_TEXT_SCALE = "ui_text_scale"
    private const val KEY_UI_HIGH_CONTRAST = "ui_high_contrast"
    private const val KEY_UI_LANGUAGE = "ui_language"

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun setSeniorProfileCompleted(context: Context, uid: String, completed: Boolean) {
        if (uid.isBlank()) return
        getPrefs(context).edit().putBoolean("isSeniorProfileCompleted_$uid", completed).apply()
    }

    fun isSeniorProfileCompleted(context: Context, uid: String): Boolean {
        if (uid.isBlank()) return false
        return getPrefs(context).getBoolean("isSeniorProfileCompleted_$uid", false)
    }

    fun saveCachedSeniorProfile(context: Context, profile: SeniorProfileData) {
        val uid = profile.uid.trim()
        if (uid.isBlank()) return
        try {
            val json = JSONObject().apply {
                put("uid", uid)
                put("fullName", profile.fullName)
                put("email", profile.email)
                put("countryCode", profile.countryCode)
                put("phone", profile.phone)
                put("age", profile.age)
                put("gender", profile.gender)
                put("preferredLanguage", profile.preferredLanguage)
                put("address", profile.address)
                put("mobilityStatus", profile.mobilityStatus)
                put("emergencyContactName", profile.emergencyContactName)
                put("emergencyContactPhone", profile.emergencyContactPhone)
                put("doctorName", profile.doctorName)
                put("doctorPhone", profile.doctorPhone)
                put("bloodGroup", profile.bloodGroup)
                put("heightCm", profile.heightCm)
                put("weightKg", profile.weightKg)
                put("bloodPressure", profile.bloodPressure)
                put("bloodSugar", profile.bloodSugar)
                put("heartRate", profile.heartRate)
                put("allergies", profile.allergies)
                put("nextMedicineName", profile.nextMedicineName)
                put("nextMedicineTime", profile.nextMedicineTime)
                put("medicineHour24", profile.medicineHour24)
                put("medicineMinute", profile.medicineMinute)
                put("medicineAlarmActive", profile.medicineAlarmActive)
                put("medicineTakenToday", profile.medicineTakenToday)
                put("lastMedicineTakenDate", profile.lastMedicineTakenDate)
                put("avatarPreset", profile.avatarPreset.name)
                put("customPhotoUriString", profile.customPhotoUriString ?: "")
                put("medicationRemindersEnabled", profile.medicationRemindersEnabled)
                put("themePreference", profile.themePreference)
                put("textScale", profile.textScale)
                put("highContrastBorders", profile.highContrastBorders)
                put("lastVitalsUpdated", profile.lastVitalsUpdated)
                put("isSeniorProfileCompleted", profile.isSeniorProfileCompleted)
                put("isSosActive", profile.isSosActive)
                put("fcmToken", profile.fcmToken)
            }
            val editor = getPrefs(context).edit()
                .putString("senior_profile_json_$uid", json.toString())
            if (profile.isSeniorProfileCompleted) {
                editor.putBoolean("isSeniorProfileCompleted_$uid", true)
            }
            editor.apply()
        } catch (_: Exception) {
        }
    }

    fun getCachedSeniorProfile(context: Context, uid: String): SeniorProfileData? {
        if (uid.isBlank()) return null
        val raw = getPrefs(context).getString("senior_profile_json_$uid", null) ?: return null
        return try {
            val json = JSONObject(raw)
            val customUri = json.optString("customPhotoUriString", "").takeIf { it.isNotBlank() }
            SeniorProfileData(
                uid = json.optString("uid", uid),
                fullName = json.optString("fullName", ""),
                email = json.optString("email", ""),
                countryCode = json.optString("countryCode", "+91"),
                phone = json.optString("phone", ""),
                age = json.optString("age", ""),
                gender = json.optString("gender", ""),
                preferredLanguage = json.optString("preferredLanguage", "English"),
                address = json.optString("address", ""),
                mobilityStatus = json.optString("mobilityStatus", "Walks Independently"),
                emergencyContactName = json.optString("emergencyContactName", ""),
                emergencyContactPhone = json.optString("emergencyContactPhone", ""),
                doctorName = json.optString("doctorName", ""),
                doctorPhone = json.optString("doctorPhone", ""),
                bloodGroup = json.optString("bloodGroup", "O+"),
                heightCm = json.optString("heightCm", ""),
                weightKg = json.optString("weightKg", ""),
                bloodPressure = json.optString("bloodPressure", ""),
                bloodSugar = json.optString("bloodSugar", ""),
                heartRate = json.optString("heartRate", ""),
                allergies = json.optString("allergies", ""),
                nextMedicineName = json.optString("nextMedicineName", ""),
                nextMedicineTime = json.optString("nextMedicineTime", "08:00 AM"),
                medicineHour24 = json.optInt("medicineHour24", 8),
                medicineMinute = json.optInt("medicineMinute", 0),
                medicineAlarmActive = json.optBoolean("medicineAlarmActive", false),
                medicineTakenToday = json.optBoolean("medicineTakenToday", false),
                lastMedicineTakenDate = json.optString("lastMedicineTakenDate", ""),
                avatarPreset = AvatarPreset.fromSafeString(json.optString("avatarPreset", "DEFAULT")),
                customPhotoUriString = customUri,
                medicationRemindersEnabled = json.optBoolean("medicationRemindersEnabled", true),
                themePreference = json.optString("themePreference", "ROYAL_TWILIGHT"),
                textScale = json.optString("textScale", "NORMAL"),
                highContrastBorders = json.optBoolean("highContrastBorders", false),
                lastVitalsUpdated = json.optString("lastVitalsUpdated", ""),
                isSeniorProfileCompleted = json.optBoolean(
                    "isSeniorProfileCompleted",
                    isSeniorProfileCompleted(context, uid)
                ),
                isSosActive = json.optBoolean("isSosActive", false),
                fcmToken = json.optString("fcmToken", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun setLastSelectedRole(context: Context, role: UserRole) {
        getPrefs(context).edit().putString(KEY_LAST_ROLE, role.name).apply()
    }

    fun getLastSelectedRole(context: Context): UserRole? {
        val name = getPrefs(context).getString(KEY_LAST_ROLE, null) ?: return null
        return UserRole.entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }

    fun setLastUserEmail(context: Context, email: String) {
        getPrefs(context).edit().putString(KEY_LAST_EMAIL, email.trim().lowercase(Locale.US)).apply()
    }

    fun getLastUserEmail(context: Context): String? {
        return getPrefs(context).getString(KEY_LAST_EMAIL, null)
    }

    fun saveUiPreferences(
        context: Context,
        theme: AppThemeOption,
        textScale: TextScaleOption,
        highContrast: Boolean,
        language: AppLanguage
    ) {
        getPrefs(context).edit()
            .putString(KEY_UI_THEME, theme.name)
            .putString(KEY_UI_TEXT_SCALE, textScale.name)
            .putBoolean(KEY_UI_HIGH_CONTRAST, highContrast)
            .putString(KEY_UI_LANGUAGE, language.name)
            .apply()
    }

    fun getSavedTheme(context: Context): AppThemeOption =
        AppThemeOption.fromSafeString(getPrefs(context).getString(KEY_UI_THEME, null))

    fun getSavedTextScale(context: Context): TextScaleOption =
        TextScaleOption.fromSafeString(getPrefs(context).getString(KEY_UI_TEXT_SCALE, null))

    fun getSavedHighContrast(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_UI_HIGH_CONTRAST, false)

    fun getSavedLanguage(context: Context): AppLanguage =
        AppLanguage.fromSafeString(getPrefs(context).getString(KEY_UI_LANGUAGE, null))

    /**
     * Clears active session role/email on logout while preserving per-UID profile completion
     * flags (`isSeniorProfileCompleted_$uid`) and cached profiles so re-login never flashes setup.
     */
    fun clearSession(context: Context) {
        getPrefs(context).edit()
            .remove(KEY_LAST_ROLE)
            .remove(KEY_LAST_EMAIL)
            .apply()
    }
}
