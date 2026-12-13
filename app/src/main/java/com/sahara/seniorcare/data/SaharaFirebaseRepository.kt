package com.sahara.seniorcare.data

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import com.sahara.seniorcare.model.AvatarPreset
import com.sahara.seniorcare.model.HelpCategory
import com.sahara.seniorcare.model.HelpRequest
import com.sahara.seniorcare.model.PreferredTimeSlot
import com.sahara.seniorcare.model.RequestStatus
import com.sahara.seniorcare.model.RequestUrgency
import com.sahara.seniorcare.model.SeniorProfileData
import com.sahara.seniorcare.model.TaskActionType
import com.sahara.seniorcare.model.TaskActivityLog
import com.sahara.seniorcare.model.UserRole
import com.sahara.seniorcare.model.VolunteerApplication
import com.sahara.seniorcare.model.VolunteerApprovalStatus
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.tasks.await

object SaharaFirebaseRepository {

    // Hardcoded Admin Gmail address
    const val ADMIN_EMAIL = "gauthamrajykotian17@gmail.com"

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    private val usersCol = db.collection("users")
    private val requestsCol = db.collection("help_requests")
    private val volunteersCol = db.collection("volunteer_applications")
    private val logsCol = db.collection("activity_logs")

    fun currentUserId(): String? = auth.currentUser?.uid
    fun currentUserEmail(): String? = auth.currentUser?.email

    fun isCurrentUserAuthorizedAdmin(): Boolean {
        val email = currentUserEmail()?.trim()?.lowercase(Locale.US) ?: return false
        return email == ADMIN_EMAIL.trim().lowercase(Locale.US)
    }

    private fun nowFormatted(): String =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // =========================================================================
    // SAFE DOCUMENT DESERIALIZATION HELPERS
    // =========================================================================

    private fun DocumentSnapshot.safeString(field: String): String? {
        return runCatching { getString(field) }.getOrNull()
            ?: runCatching { get(field)?.toString() }.getOrNull()
    }

    private fun DocumentSnapshot.safeBool(field: String): Boolean? {
        runCatching { getBoolean(field) }.getOrNull()?.let { return it }
        val raw = runCatching { get(field) }.getOrNull() ?: return null
        return when (raw) {
            is Boolean -> raw
            is Number -> raw.toInt() != 0
            is String -> when (raw.trim().lowercase(Locale.US)) {
                "true", "1", "yes" -> true
                "false", "0", "no" -> false
                else -> null
            }
            else -> null
        }
    }

    private fun DocumentSnapshot.safeLong(field: String): Long? {
        runCatching { getLong(field) }.getOrNull()?.let { return it }
        val raw = runCatching { get(field) }.getOrNull() ?: return null
        return when (raw) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> null
        }
    }

    private fun DocumentSnapshot.safeStringList(field: String): List<String>? {
        val raw = runCatching { get(field) }.getOrNull() as? List<*> ?: return null
        return raw.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
    }

    fun DocumentSnapshot.isSeniorDocCompleted(): Boolean {
        if (!exists()) return false
        return runCatching { getBoolean("isSeniorProfileCompleted") }.getOrNull()
            ?: runCatching { getBoolean("seniorProfileCompleted") }.getOrNull()
            ?: safeBool("isSeniorProfileCompleted")
            ?: safeBool("seniorProfileCompleted")
            ?: (!safeString("fullName").isNullOrBlank() &&
                (!safeString("phone").isNullOrBlank() || !safeString("address").isNullOrBlank()))
    }

    fun DocumentSnapshot.toSafeSeniorProfile(): SeniorProfileData? {
        if (!exists()) return null
        val base = try {
            toObject(SeniorProfileData::class.java)
        } catch (_: Exception) {
            null
        } ?: SeniorProfileData()

        val isCompleted = runCatching { getBoolean("isSeniorProfileCompleted") }.getOrNull()
            ?: runCatching { getBoolean("seniorProfileCompleted") }.getOrNull()
            ?: (!safeString("fullName").isNullOrBlank() && !safeString("phone").isNullOrBlank())
            || (!safeString("fullName").isNullOrBlank() && !safeString("address").isNullOrBlank())

        val isSos = runCatching { getBoolean("isSosActive") }.getOrNull()
            ?: runCatching { getBoolean("sosActive") }.getOrNull()
            ?: safeBool("isSosActive")
            ?: safeBool("sosActive")
            ?: false

        val rawPreset = safeString("avatarPreset")
        val preset = if (!rawPreset.isNullOrBlank()) {
            AvatarPreset.fromSafeString(rawPreset)
        } else {
            base.avatarPreset
        }

        val today = todayDateKey()
        val rawTaken = safeBool("medicineTakenToday") ?: base.medicineTakenToday
        val lastTakenDate = safeString("lastMedicineTakenDate") ?: base.lastMedicineTakenDate
        val effectiveTakenToday = rawTaken && (lastTakenDate.isBlank() || lastTakenDate == today)

        return base.copy(
            uid = id,
            fullName = safeString("fullName") ?: base.fullName,
            email = safeString("email") ?: base.email,
            countryCode = safeString("countryCode") ?: base.countryCode,
            phone = safeString("phone") ?: base.phone,
            age = safeString("age") ?: base.age,
            gender = safeString("gender") ?: base.gender,
            preferredLanguage = safeString("preferredLanguage") ?: base.preferredLanguage,
            address = safeString("address") ?: base.address,
            mobilityStatus = safeString("mobilityStatus") ?: base.mobilityStatus,
            emergencyContactName = safeString("emergencyContactName") ?: base.emergencyContactName,
            emergencyContactPhone = safeString("emergencyContactPhone") ?: base.emergencyContactPhone,
            doctorName = safeString("doctorName") ?: base.doctorName,
            doctorPhone = safeString("doctorPhone") ?: base.doctorPhone,
            bloodGroup = safeString("bloodGroup") ?: base.bloodGroup,
            heightCm = safeString("heightCm") ?: base.heightCm,
            weightKg = safeString("weightKg") ?: base.weightKg,
            bloodPressure = safeString("bloodPressure") ?: base.bloodPressure,
            bloodSugar = safeString("bloodSugar") ?: base.bloodSugar,
            heartRate = safeString("heartRate") ?: base.heartRate,
            allergies = safeString("allergies") ?: base.allergies,
            nextMedicineName = safeString("nextMedicineName") ?: base.nextMedicineName,
            nextMedicineTime = safeString("nextMedicineTime") ?: base.nextMedicineTime,
            medicineHour24 = (safeLong("medicineHour24")?.toInt() ?: base.medicineHour24).coerceIn(0, 23),
            medicineMinute = (safeLong("medicineMinute")?.toInt() ?: base.medicineMinute).coerceIn(0, 59),
            medicineAlarmActive = safeBool("medicineAlarmActive") ?: base.medicineAlarmActive,
            medicineTakenToday = effectiveTakenToday,
            lastMedicineTakenDate = lastTakenDate,
            avatarPreset = preset,
            customPhotoUriString = safeString("customPhotoUriString")?.takeIf { it.isNotBlank() } ?: base.customPhotoUriString,
            medicationRemindersEnabled = safeBool("medicationRemindersEnabled") ?: base.medicationRemindersEnabled,
            themePreference = safeString("themePreference") ?: base.themePreference,
            textScale = safeString("textScale") ?: base.textScale,
            highContrastBorders = safeBool("highContrastBorders") ?: base.highContrastBorders,
            lastVitalsUpdated = safeString("lastVitalsUpdated") ?: base.lastVitalsUpdated,
            isSeniorProfileCompleted = isCompleted,
            isSosActive = isSos,
            fcmToken = safeString("fcmToken") ?: base.fcmToken
        )
    }

    fun DocumentSnapshot.toSafeHelpRequest(): HelpRequest? {
        if (!exists()) return null
        val base = try {
            toObject(HelpRequest::class.java)
        } catch (_: Exception) {
            null
        }

        val rawCategory = safeString("category")
        val rawUrgency = safeString("urgency")
        val rawSlot = safeString("timeSlot")
        val rawStatus = safeString("status")
        val voiceUrl = safeString("voiceAudioUrl")?.takeIf { it.isNotBlank() } ?: base?.voiceAudioUrl
        val hasVoice = safeBool("hasVoiceNote")
            ?: safeBool("voiceNote")
            ?: base?.hasVoiceNote
            ?: !voiceUrl.isNullOrBlank()

        return HelpRequest(
            id = id,
            seniorId = safeString("seniorId") ?: base?.seniorId ?: "",
            category = HelpCategory.fromSafeString(rawCategory ?: base?.category?.name),
            seniorName = safeString("seniorName") ?: base?.seniorName ?: "",
            seniorPhone = safeString("seniorPhone") ?: base?.seniorPhone ?: "",
            seniorAddress = safeString("seniorAddress") ?: base?.seniorAddress ?: "",
            seniorBloodGroup = safeString("seniorBloodGroup") ?: base?.seniorBloodGroup ?: "",
            seniorAllergies = safeString("seniorAllergies") ?: base?.seniorAllergies ?: "",
            distanceKm = safeString("distanceKm") ?: base?.distanceKm ?: "1.0 km",
            message = safeString("message") ?: base?.message ?: "",
            timeLabel = safeString("timeLabel") ?: base?.timeLabel ?: "",
            createdAt = safeLong("createdAt") ?: base?.createdAt ?: System.currentTimeMillis(),
            voiceDuration = safeString("voiceDuration") ?: base?.voiceDuration ?: "",
            hasVoiceNote = hasVoice,
            voiceAudioUrl = voiceUrl,
            urgency = RequestUrgency.fromSafeString(rawUrgency ?: base?.urgency?.name),
            timeSlot = PreferredTimeSlot.fromSafeString(rawSlot ?: base?.timeSlot?.name),
            attachmentLabel = safeString("attachmentLabel")?.takeIf { it.isNotBlank() } ?: base?.attachmentLabel,
            attachmentUrl = safeString("attachmentUrl")?.takeIf { it.isNotBlank() } ?: base?.attachmentUrl,
            assignedVolunteerName = safeString("assignedVolunteerName")?.takeIf { it.isNotBlank() } ?: base?.assignedVolunteerName,
            assignedVolunteerId = safeString("assignedVolunteerId")?.takeIf { it.isNotBlank() } ?: base?.assignedVolunteerId,
            assignedVolunteerPhone = safeString("assignedVolunteerPhone")?.takeIf { it.isNotBlank() } ?: base?.assignedVolunteerPhone,
            status = RequestStatus.fromSafeString(rawStatus ?: base?.status?.name)
        )
    }

    fun DocumentSnapshot.toSafeVolunteerApplication(): VolunteerApplication? {
        if (!exists()) return null
        val base = try {
            toObject(VolunteerApplication::class.java)
        } catch (_: Exception) {
            null
        }

        val rawStatus = safeString("status")
        val status = VolunteerApprovalStatus.fromSafeString(rawStatus ?: base?.status?.name)
        val skillsList = safeStringList("skills") ?: base?.skills ?: emptyList()

        return VolunteerApplication(
            id = id,
            fullName = safeString("fullName") ?: base?.fullName ?: "",
            email = safeString("email") ?: base?.email ?: "",
            phone = safeString("phone") ?: base?.phone ?: "",
            age = safeString("age") ?: base?.age ?: "",
            gender = safeString("gender") ?: base?.gender ?: "",
            locality = safeString("locality") ?: base?.locality ?: "",
            idProofType = safeString("idProofType") ?: base?.idProofType ?: "Government ID",
            idProofNumber = safeString("idProofNumber") ?: base?.idProofNumber ?: "",
            availability = safeString("availability") ?: base?.availability ?: "",
            skills = skillsList,
            willingSos = safeBool("willingSos") ?: base?.willingSos ?: false,
            hasTwoWheeler = safeBool("hasTwoWheeler") ?: base?.hasTwoWheeler ?: false,
            firstAidCertified = safeBool("firstAidCertified") ?: base?.firstAidCertified ?: false,
            bioReason = safeString("bioReason") ?: base?.bioReason ?: "",
            appliedTimestamp = safeString("appliedTimestamp") ?: base?.appliedTimestamp ?: "",
            status = status,
            reviewedBy = safeString("reviewedBy")?.takeIf { it.isNotBlank() } ?: base?.reviewedBy,
            reviewedTimestamp = safeString("reviewedTimestamp")?.takeIf { it.isNotBlank() } ?: base?.reviewedTimestamp,
            fcmToken = safeString("fcmToken") ?: base?.fcmToken ?: "",
            rejectionNote = safeString("rejectionNote")?.takeIf { it.isNotBlank() } ?: base?.rejectionNote
        )
    }

    fun DocumentSnapshot.toSafeTaskActivityLog(): TaskActivityLog? {
        if (!exists()) return null
        val base = try {
            toObject(TaskActivityLog::class.java)
        } catch (_: Exception) {
            null
        }

        val rawAction = safeString("actionType")
        val rawCat = safeString("category")
        val rawUrg = safeString("urgency")

        return TaskActivityLog(
            id = id,
            timestamp = safeString("timestamp") ?: base?.timestamp ?: "",
            createdAt = safeLong("createdAt") ?: base?.createdAt ?: System.currentTimeMillis(),
            actionType = TaskActionType.fromSafeString(rawAction ?: base?.actionType?.name),
            seniorName = safeString("seniorName") ?: base?.seniorName ?: "",
            seniorAddress = safeString("seniorAddress") ?: base?.seniorAddress ?: "",
            category = HelpCategory.fromSafeString(rawCat ?: base?.category?.name),
            taskSummary = safeString("taskSummary") ?: base?.taskSummary ?: "",
            volunteerName = safeString("volunteerName")?.takeIf { it.isNotBlank() } ?: base?.volunteerName,
            volunteerPhone = safeString("volunteerPhone")?.takeIf { it.isNotBlank() } ?: base?.volunteerPhone,
            urgency = RequestUrgency.fromSafeString(rawUrg ?: base?.urgency?.name),
            notes = safeString("notes") ?: base?.notes ?: ""
        )
    }

    // =========================================================================
    // 0. AUTHENTICATION & ROLE ROUTING
    // =========================================================================

    /**
     * Resolves the target screen route post-login with bulletproof triple-fallback completion
     * inspection and local SharedPreferences cache awareness.
     */
    suspend fun resolvePostLoginRoute(
        selectedRole: UserRole,
        context: Context? = null
    ): Result<String> {
        return try {
            val user = auth.currentUser ?: return Result.success("login")
            val uid = user.uid
            val email = user.email?.trim()?.lowercase(Locale.US) ?: ""
            val fcmToken = runCatching { FirebaseMessaging.getInstance().token.await() }.getOrDefault("")

            when (selectedRole) {
                UserRole.ADMIN -> {
                    if (email != ADMIN_EMAIL.trim().lowercase(Locale.US)) {
                        auth.signOut()
                        context?.let { SaharaPreferences.clearSession(it) }
                        Result.failure(SecurityException("Access Denied: Unauthorized Admin Email."))
                    } else {
                        Result.success("admin_dashboard")
                    }
                }

                UserRole.SENIOR -> {
                    val doc = runCatching { usersCol.document(uid).get().await() }.getOrNull()
                        ?: runCatching { usersCol.document(uid).get(Source.CACHE).await() }.getOrNull()

                    val docCompleted = if (doc != null && doc.exists()) {
                        val isCompleted = runCatching { doc.getBoolean("isSeniorProfileCompleted") }.getOrNull()
                            ?: runCatching { doc.getBoolean("seniorProfileCompleted") }.getOrNull()
                            ?: (!doc.safeString("fullName").isNullOrBlank() &&
                                (!doc.safeString("phone").isNullOrBlank() || !doc.safeString("address").isNullOrBlank()))
                        isCompleted == true
                    } else {
                        false
                    }

                    val cachedCompleted = context?.let {
                        SaharaPreferences.isSeniorProfileCompleted(it, uid)
                    } ?: false

                    if (docCompleted || cachedCompleted) {
                        context?.let { SaharaPreferences.setSeniorProfileCompleted(it, uid, true) }
                        runCatching {
                            usersCol.document(uid).set(
                                mapOf(
                                    "fcmToken" to fcmToken,
                                    "isSeniorProfileCompleted" to true,
                                    "seniorProfileCompleted" to true
                                ),
                                SetOptions.merge()
                            ).await()
                        }
                        Result.success("home")
                    } else {
                        Result.success("senior_setup")
                    }
                }

                UserRole.VOLUNTEER -> {
                    val doc = runCatching { volunteersCol.document(uid).get().await() }.getOrNull()
                        ?: runCatching { volunteersCol.document(uid).get(Source.CACHE).await() }.getOrNull()
                    val app = doc?.toSafeVolunteerApplication()
                    if (app == null) {
                        Result.success("volunteer_register")
                    } else {
                        runCatching {
                            volunteersCol.document(uid).set(
                                mapOf("fcmToken" to fcmToken),
                                SetOptions.merge()
                            ).await()
                        }
                        when (app.status) {
                            VolunteerApprovalStatus.APPROVED -> Result.success("volunteer")
                            VolunteerApprovalStatus.PENDING -> Result.success("volunteer_waiting")
                            VolunteerApprovalStatus.REJECTED -> Result.success("volunteer_register")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            val uid = auth.currentUser?.uid.orEmpty()
            if (selectedRole == UserRole.SENIOR &&
                context != null &&
                uid.isNotBlank() &&
                SaharaPreferences.isSeniorProfileCompleted(context, uid)
            ) {
                Result.success("home")
            } else {
                Result.failure(e)
            }
        }
    }

    // =========================================================================
    // 1. SENIOR CITIZEN FLOW
    // =========================================================================

    /**
     * Fetches the full SeniorProfileData from Firestore with offline/SharedPreferences fallback.
     */
    suspend fun getSeniorProfile(
        uid: String = currentUserId() ?: "",
        context: Context? = null
    ): SeniorProfileData? {
        if (uid.isBlank()) return null
        val remote = try {
            val doc = usersCol.document(uid).get().await()
            doc.toSafeSeniorProfile()
        } catch (_: Exception) {
            runCatching {
                usersCol.document(uid).get(Source.CACHE).await().toSafeSeniorProfile()
            }.getOrNull()
        }

        if (remote != null) {
            if (context != null) {
                SaharaPreferences.saveCachedSeniorProfile(context, remote)
                if (remote.isSeniorProfileCompleted) {
                    SaharaPreferences.setSeniorProfileCompleted(context, uid, true)
                }
            }
            return remote
        }

        return context?.let { SaharaPreferences.getCachedSeniorProfile(it, uid) }
    }

    /**
     * Uploads an image (Uri) to Firebase Storage.
     */
    suspend fun uploadImageUri(uri: Uri, folderName: String, fileName: String): String {
        val ref = storage.reference.child("$folderName/$fileName.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    /**
     * Uploads a local .m4a voice recording to Firebase Storage.
     */
    suspend fun uploadVoiceNoteFile(audioFile: File, requestId: String): String {
        val ref = storage.reference.child("voice_notes/$requestId.m4a")
        ref.putFile(Uri.fromFile(audioFile)).await()
        return ref.downloadUrl.await().toString()
    }

    /**
     * Saves or updates the Senior's profile in Firestore using SetOptions.merge().
     * Explicitly writes BOTH "isSeniorProfileCompleted" and "seniorProfileCompleted",
     * plus "isSosActive" and "sosActive" so new and legacy documents always match.
     */
    suspend fun saveSeniorProfile(
        profile: SeniorProfileData,
        context: Context? = null
    ): Result<SeniorProfileData> {
        return try {
            val uid = currentUserId() ?: throw IllegalStateException("Not logged in")

            var resolvedPhotoUri = profile.customPhotoUriString
            if (context != null && !resolvedPhotoUri.isNullOrBlank() && resolvedPhotoUri.startsWith("content://")) {
                val parsedUri = runCatching { Uri.parse(resolvedPhotoUri) }.getOrNull()
                if (parsedUri != null) {
                    resolvedPhotoUri = try {
                        uploadImageUri(parsedUri, "avatars", uid)
                    } catch (_: Exception) {
                        MediaBase64Helper.imageUriToBase64(context, parsedUri)
                            ?.let { "data:image/jpeg;base64,$it" }
                            ?: resolvedPhotoUri
                    }
                }
            }

            val finalProfile = profile.copy(
                uid = uid,
                email = currentUserEmail() ?: profile.email,
                customPhotoUriString = resolvedPhotoUri,
                lastVitalsUpdated = nowFormatted(),
                isSeniorProfileCompleted = true
            )

            usersCol.document(uid).set(finalProfile, SetOptions.merge()).await()
            usersCol.document(uid).set(
                mapOf(
                    "isSeniorProfileCompleted" to true,
                    "seniorProfileCompleted" to true,
                    "isSosActive" to finalProfile.isSosActive,
                    "sosActive" to finalProfile.isSosActive
                ),
                SetOptions.merge()
            ).await()

            if (context != null) {
                SaharaPreferences.setSeniorProfileCompleted(context, uid, true)
                SaharaPreferences.saveCachedSeniorProfile(context, finalProfile)
            }

            Result.success(finalProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Syncs individual Senior profile fields (Theme, TextScale, HighContrast, Language, Alarm)
     * immediately to Firestore with SetOptions.merge().
     */
    suspend fun updateSeniorFields(fields: Map<String, Any?>): Result<Unit> {
        return try {
            val uid = currentUserId() ?: return Result.success(Unit)
            usersCol.document(uid).set(fields, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Listens to the Senior's profile in real time and handles daily medication status auto-reset.
     */
    fun listenToSeniorProfile(onUpdate: (SeniorProfileData?) -> Unit): ListenerRegistration? {
        val uid = currentUserId() ?: return null
        return usersCol.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                return@addSnapshotListener
            }
            val profile = snapshot.toSafeSeniorProfile()
            if (profile != null) {
                val today = todayDateKey()
                val takenToday = profile.medicineTakenToday &&
                    (profile.lastMedicineTakenDate.isBlank() || profile.lastMedicineTakenDate == today)
                onUpdate(profile.copy(medicineTakenToday = takenToday))
            }
        }
    }

    /**
     * Toggles "Mark Taken" for daily medication.
     */
    suspend fun toggleMedicineTaken(taken: Boolean) {
        val uid = currentUserId() ?: return
        runCatching {
            usersCol.document(uid).set(
                mapOf(
                    "medicineTakenToday" to taken,
                    "lastMedicineTakenDate" to if (taken) todayDateKey() else ""
                ),
                SetOptions.merge()
            ).await()
        }
    }

    /**
     * Creates a Help Request with resilient audio and attachment fallbacks
     * (Firebase Storage -> Base64 -> local URI/path without crashing).
     */
    suspend fun createHelpRequest(
        context: Context? = null,
        senior: SeniorProfileData,
        category: HelpCategory,
        urgency: RequestUrgency,
        timeSlot: PreferredTimeSlot,
        message: String,
        voiceFile: File?,
        voiceDuration: String,
        attachmentUri: Uri?,
        attachmentLabel: String?
    ): Result<HelpRequest> {
        return try {
            val uid = currentUserId() ?: throw IllegalStateException("Not logged in")
            val docRef = requestsCol.document()
            val requestId = docRef.id

            // 1. Process Voice Note safely (optional; Storage -> Base64 -> local path fallback)
            var uploadedVoiceUrl: String? = null
            if (voiceFile != null && voiceFile.exists() && voiceFile.length() > 0L) {
                uploadedVoiceUrl = try {
                    uploadVoiceNoteFile(voiceFile, requestId)
                } catch (_: Exception) {
                    if (voiceFile.length() <= 650_000L) {
                        MediaBase64Helper.audioFileToBase64(voiceFile) ?: voiceFile.absolutePath
                    } else {
                        voiceFile.absolutePath
                    }
                }
            }

            // 2. Process Image Attachment safely (optional; Storage -> Base64 -> local URI fallback)
            var uploadedAttachmentUrl: String? = null
            if (attachmentUri != null) {
                uploadedAttachmentUrl = try {
                    uploadImageUri(attachmentUri, "attachments", requestId)
                } catch (_: Exception) {
                    context?.let { MediaBase64Helper.imageUriToBase64(it, attachmentUri) }
                        ?: attachmentUri.toString()
                }
            }

            val finalAttachmentLabel = if (attachmentUri != null || !attachmentLabel.isNullOrBlank()) {
                attachmentLabel
            } else {
                null
            }

            val hasVoice = !uploadedVoiceUrl.isNullOrBlank()
            val finalVoiceDuration = if (hasVoice) voiceDuration.ifBlank { "0:12" } else ""

            // 3. Assemble HelpRequest
            val request = HelpRequest(
                id = requestId,
                seniorId = uid,
                category = category,
                seniorName = senior.fullName.ifBlank { "Senior Citizen" },
                seniorPhone = "${senior.countryCode} ${senior.phone}".trim(),
                seniorAddress = senior.address.ifBlank { "Registered Senior Residence" },
                seniorBloodGroup = senior.bloodGroup.ifBlank { "O+" },
                seniorAllergies = senior.allergies.ifBlank { "None reported" },
                distanceKm = "0.8 km",
                message = message.ifBlank { category.defaultTestMessage },
                timeLabel = nowFormatted(),
                createdAt = System.currentTimeMillis(),
                voiceDuration = finalVoiceDuration,
                hasVoiceNote = hasVoice,
                voiceAudioUrl = uploadedVoiceUrl,
                urgency = urgency,
                timeSlot = timeSlot,
                attachmentLabel = finalAttachmentLabel,
                attachmentUrl = uploadedAttachmentUrl,
                status = RequestStatus.OPEN
            )

            docRef.set(request).await()

            // 4. Log to Audit Trail safely
            runCatching {
                logActivity(
                    actionType = TaskActionType.REQUEST_POSTED,
                    seniorName = request.seniorName,
                    seniorAddress = request.seniorAddress,
                    category = category,
                    taskSummary = request.message,
                    volunteerName = null,
                    volunteerPhone = null,
                    urgency = urgency,
                    notes = "Request posted with time slot: ${timeSlot.name}"
                )
            }

            Result.success(request)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Real-time listener for all of the current Senior's help requests (sorted newest first).
     * Uses single-field equality filter to avoid composite-index failures.
     */
    fun listenToSeniorRequests(onUpdate: (List<HelpRequest>) -> Unit): ListenerRegistration? {
        val uid = currentUserId() ?: return null
        return requestsCol
            .whereEqualTo("seniorId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val requests = snapshot.documents
                    .mapNotNull { it.toSafeHelpRequest() }
                    .sortedByDescending { it.createdAt }
                onUpdate(requests)
            }
    }

    /**
     * Real-time listener for the Senior's most recent active help request.
     */
    fun listenToSeniorActiveRequest(onUpdate: (HelpRequest?) -> Unit): ListenerRegistration? {
        return listenToSeniorRequests { requests ->
            val active = requests.firstOrNull {
                it.status == RequestStatus.OPEN || it.status == RequestStatus.ACCEPTED
            }
            onUpdate(active)
        }
    }

    /**
     * Cancels an active help request.
     */
    suspend fun cancelHelpRequest(requestId: String): Result<Unit> {
        return try {
            if (requestId.isBlank()) return Result.success(Unit)
            requestsCol.document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Triggers Emergency SOS Alert: updates Firestore user doc and writes to audit logs.
     */
    suspend fun triggerEmergencySos(senior: SeniorProfileData): Result<Unit> {
        return try {
            val uid = currentUserId() ?: throw IllegalStateException("Not logged in")
            usersCol.document(uid).set(
                mapOf(
                    "isSosActive" to true,
                    "sosActive" to true
                ),
                SetOptions.merge()
            ).await()

            runCatching {
                logActivity(
                    actionType = TaskActionType.SOS_TRIGGERED,
                    seniorName = senior.fullName.ifBlank { "Senior Citizen" },
                    seniorAddress = senior.address,
                    category = HelpCategory.MEDICAL,
                    taskSummary = "EMERGENCY SOS BEACON TRIGGERED! Blood: ${senior.bloodGroup}, Allergies: ${senior.allergies}",
                    volunteerName = null,
                    volunteerPhone = null,
                    urgency = RequestUrgency.URGENT,
                    notes = "Emergency Contact: ${senior.emergencyContactName} (${senior.emergencyContactPhone})"
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Clears Emergency SOS Alert status when the Senior cancels/deactivates the beacon.
     */
    suspend fun clearEmergencySos(): Result<Unit> {
        return try {
            val uid = currentUserId() ?: return Result.success(Unit)
            usersCol.document(uid).set(
                mapOf(
                    "isSosActive" to false,
                    "sosActive" to false
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // 2. VOLUNTEER FLOW
    // =========================================================================

    /**
     * Submits a Volunteer application.
     */
    suspend fun submitVolunteerApplication(application: VolunteerApplication): Result<VolunteerApplication> {
        return try {
            val uid = currentUserId() ?: throw IllegalStateException("Not logged in")
            val fcmToken = runCatching { FirebaseMessaging.getInstance().token.await() }.getOrDefault("")
            val finalApp = application.copy(
                id = uid,
                email = currentUserEmail() ?: application.email,
                appliedTimestamp = nowFormatted(),
                status = VolunteerApprovalStatus.PENDING,
                fcmToken = fcmToken
            )
            // Use set() without merge when creating a fresh PENDING application so firestore.rules `create` succeeds cleanly
            volunteersCol.document(uid).set(finalApp).await()

            runCatching {
                logActivity(
                    actionType = TaskActionType.REQUEST_POSTED,
                    seniorName = "Admin Verification Desk",
                    seniorAddress = application.locality,
                    category = HelpCategory.OTHER,
                    taskSummary = "Volunteer application submitted: ${application.fullName}",
                    volunteerName = application.fullName,
                    volunteerPhone = application.phone,
                    urgency = RequestUrgency.TODAY,
                    notes = "Awaiting Admin Review • ID: ${application.idProofNumber}"
                )
            }

            Result.success(finalApp)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches the current volunteer's application profile if one exists.
     */
    suspend fun getMyVolunteerApplication(): VolunteerApplication? {
        val uid = currentUserId() ?: return null
        return runCatching {
            volunteersCol.document(uid).get().await().toSafeVolunteerApplication()
        }.getOrNull()
    }

    /**
     * Listens to the current user's full volunteer application in real time.
     */
    fun listenToMyVolunteerApplication(onUpdate: (VolunteerApplication?) -> Unit): ListenerRegistration? {
        val uid = currentUserId() ?: return null
        return volunteersCol.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                onUpdate(null)
                return@addSnapshotListener
            }
            onUpdate(snapshot.toSafeVolunteerApplication())
        }
    }

    /**
     * Listens to the current user's volunteer application status in real time.
     */
    fun listenToVolunteerStatus(onUpdate: (VolunteerApprovalStatus?) -> Unit): ListenerRegistration? {
        return listenToMyVolunteerApplication { app ->
            onUpdate(app?.status)
        }
    }

    /**
     * Real-time listener for all Help Requests for the Volunteer & Admin Dashboards.
     */
    fun listenToAllHelpRequests(onUpdate: (List<HelpRequest>) -> Unit): ListenerRegistration {
        return requestsCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { it.toSafeHelpRequest() }
                onUpdate(list)
            }
    }

    /**
     * Volunteer accepts a Help Request atomically using a Firestore Transaction.
     */
    suspend fun acceptHelpRequest(
        request: HelpRequest,
        volunteerName: String,
        volunteerPhone: String
    ): Result<Unit> {
        return try {
            val volunteerId = currentUserId() ?: throw IllegalStateException("Not logged in")
            val reqRef = requestsCol.document(request.id)

            db.runTransaction { transaction ->
                val snap = transaction.get(reqRef)
                if (!snap.exists()) {
                    throw IllegalStateException("This request was cancelled by the Senior.")
                }
                val currentStatus = RequestStatus.fromSafeString(snap.safeString("status"))
                if (currentStatus != RequestStatus.OPEN) {
                    throw IllegalStateException("This task was already accepted by another volunteer.")
                }
                transaction.update(
                    reqRef,
                    mapOf(
                        "status" to RequestStatus.ACCEPTED.name,
                        "assignedVolunteerId" to volunteerId,
                        "assignedVolunteerName" to volunteerName.ifBlank { "Sahara Volunteer" },
                        "assignedVolunteerPhone" to volunteerPhone
                    )
                )
            }.await()

            runCatching {
                logActivity(
                    actionType = TaskActionType.TASK_ACCEPTED,
                    seniorName = request.seniorName,
                    seniorAddress = request.seniorAddress,
                    category = request.category,
                    taskSummary = request.message,
                    volunteerName = volunteerName,
                    volunteerPhone = volunteerPhone,
                    urgency = request.urgency,
                    notes = "Task claimed by volunteer $volunteerName"
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Volunteer marks task completed or reopens it.
     */
    suspend fun updateTaskCompletionStatus(
        request: HelpRequest,
        markCompleted: Boolean,
        volunteerName: String,
        volunteerPhone: String
    ): Result<Unit> {
        return try {
            val newStatus = if (markCompleted) RequestStatus.COMPLETED else RequestStatus.ACCEPTED
            requestsCol.document(request.id).update("status", newStatus.name).await()

            if (markCompleted) {
                runCatching {
                    logActivity(
                        actionType = TaskActionType.TASK_COMPLETED,
                        seniorName = request.seniorName,
                        seniorAddress = request.seniorAddress,
                        category = request.category,
                        taskSummary = request.message,
                        volunteerName = volunteerName,
                        volunteerPhone = volunteerPhone,
                        urgency = request.urgency,
                        notes = "Task marked completed by $volunteerName"
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // 3. ADMIN MISSION CONTROL FLOW
    // =========================================================================

    /**
     * Real-time listener for all Volunteer Applications for the Admin Dashboard.
     */
    fun listenToVolunteerApplications(onUpdate: (List<VolunteerApplication>) -> Unit): ListenerRegistration {
        return volunteersCol.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val apps = snapshot.documents.mapNotNull { it.toSafeVolunteerApplication() }
            onUpdate(apps)
        }
    }

    /**
     * Admin approves or rejects a Volunteer Application.
     */
    suspend fun reviewVolunteerApplication(
        app: VolunteerApplication,
        approve: Boolean
    ): Result<Unit> {
        return try {
            val adminEmail = currentUserEmail()?.trim()?.lowercase(Locale.US) ?: ""
            if (adminEmail != ADMIN_EMAIL.trim().lowercase(Locale.US)) {
                auth.signOut()
                throw SecurityException("Only the authorized Admin can approve or reject volunteers.")
            }

            val newStatus = if (approve) VolunteerApprovalStatus.APPROVED else VolunteerApprovalStatus.REJECTED
            volunteersCol.document(app.id).set(
                mapOf(
                    "status" to newStatus.name,
                    "reviewedBy" to adminEmail,
                    "reviewedTimestamp" to nowFormatted()
                ),
                SetOptions.merge()
            ).await()

            runCatching {
                logActivity(
                    actionType = if (approve) TaskActionType.TASK_ACCEPTED else TaskActionType.TASK_DECLINED,
                    seniorName = "Admin Verification Desk",
                    seniorAddress = app.locality,
                    category = HelpCategory.OTHER,
                    taskSummary = "Volunteer Application: ${app.fullName}",
                    volunteerName = app.fullName,
                    volunteerPhone = app.phone,
                    urgency = RequestUrgency.TODAY,
                    notes = if (approve) "Volunteer APPROVED by Admin" else "Volunteer REJECTED by Admin"
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Real-time listener for Platform Activity & SOS Audit Logs.
     */
    fun listenToActivityLogs(onUpdate: (List<TaskActivityLog>) -> Unit): ListenerRegistration {
        return logsCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val logs = snapshot.documents.mapNotNull { it.toSafeTaskActivityLog() }
                onUpdate(logs)
            }
    }

    private suspend fun logActivity(
        actionType: TaskActionType,
        seniorName: String,
        seniorAddress: String,
        category: HelpCategory,
        taskSummary: String,
        volunteerName: String?,
        volunteerPhone: String?,
        urgency: RequestUrgency,
        notes: String
    ) {
        val docRef = logsCol.document()
        val entry = TaskActivityLog(
            id = docRef.id,
            timestamp = nowFormatted(),
            createdAt = System.currentTimeMillis(),
            actionType = actionType,
            seniorName = seniorName,
            seniorAddress = seniorAddress,
            category = category,
            taskSummary = taskSummary,
            volunteerName = volunteerName,
            volunteerPhone = volunteerPhone,
            urgency = urgency,
            notes = notes
        )
        docRef.set(entry).await()
    }
}
