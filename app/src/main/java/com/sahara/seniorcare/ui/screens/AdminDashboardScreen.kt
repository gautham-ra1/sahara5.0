package com.sahara.seniorcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import android.widget.Toast
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahara.seniorcare.data.SaharaFirebaseRepository
import com.sahara.seniorcare.device.SaharaVoiceAudioEngine
import com.sahara.seniorcare.model.HelpCategory
import com.sahara.seniorcare.model.TaskActionType
import com.sahara.seniorcare.model.TaskActivityLog
import com.sahara.seniorcare.model.VolunteerApplication
import com.sahara.seniorcare.model.VolunteerApprovalStatus
import com.sahara.seniorcare.signOut
import com.sahara.seniorcare.ui.components.SaharaScreenBackground
import com.sahara.seniorcare.ui.components.bounceClick
import com.sahara.seniorcare.ui.theme.LocalSaharaPalette
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(
    volunteerApplications: List<VolunteerApplication>,
    activityLogs: List<TaskActivityLog>,
    onAcceptVolunteer: (String) -> Unit,
    onRejectVolunteer: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onReviewVolunteerAsync: (suspend (VolunteerApplication, Boolean) -> Result<Unit>)? = null
) {
    val palette = LocalSaharaPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val processingIds = remember { mutableStateMapOf<String, Boolean>() }

    // STRICT ADMIN SECURITY ENFORCEMENT: Only hardcoded Admin email may view or act on this screen
    val isAuthorizedAdmin = SaharaFirebaseRepository.isCurrentUserAuthorizedAdmin()
    LaunchedEffect(isAuthorizedAdmin) {
        if (!isAuthorizedAdmin) {
            Toast.makeText(
                context,
                "Access Denied: Unauthorized Admin Account.",
                Toast.LENGTH_LONG
            ).show()
            signOut(context)
            onLogoutClick()
        }
    }

    if (!isAuthorizedAdmin) {
        SaharaScreenBackground {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Access Denied",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Unauthorized Admin Session Blocked",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
        return
    }

    // Active View Tab: 0 = Volunteer Approvals, 1 = Platform Activity Audit, 2 = Analytics Overview
    var selectedTab by remember { mutableIntStateOf(0) }
    var applicationFilter by remember { mutableStateOf<VolunteerApprovalStatus?>(null) }
    var actionFilter by remember { mutableStateOf<TaskActionType?>(null) }

    // Quick Stats Calculation
    val totalVolunteers = volunteerApplications.size
    val pendingCount = volunteerApplications.count { it.status == VolunteerApprovalStatus.PENDING }
    val approvedCount = volunteerApplications.count { it.status == VolunteerApprovalStatus.APPROVED }
    val rejectedCount = volunteerApplications.count { it.status == VolunteerApprovalStatus.REJECTED }
    val totalEvents = activityLogs.size
    val acceptedTasksCount = activityLogs.count { it.actionType == TaskActionType.TASK_ACCEPTED }
    val rejectedTasksCount = activityLogs.count { it.actionType == TaskActionType.TASK_DECLINED }
    val sosCount = activityLogs.count { it.actionType == TaskActionType.SOS_TRIGGERED }

    SaharaScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // ADMIN EXECUTIVE TOP BAR (Strictly isolated, no access to Senior or Volunteer citizen pages)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFE11D48), Color(0xFF9333EA))))
                            .border(1.dp, Color(0xFFFFD166), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SAHARA ADMIN",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFD166).copy(alpha = 0.2f))
                                    .border(1.dp, Color(0xFFFFD166).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SUPERVISOR",
                                    style = TextStyle(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFFD166)
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Platform Oversight & Volunteer Dispatch",
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        )
                    }
                }

                // Dedicated Logout Button (Logs admin out to Login screen)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f), CircleShape)
                        .bounceClick { onLogoutClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ANALYTICAL KPI METRIC CARDS ROW
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pending Volunteers KPI
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, if (pendingCount > 0) Color(0xFFF59E0B) else palette.cardBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF59E0B))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PENDING VOLUNTEERS",
                                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$pendingCount",
                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF59E0B))
                        )
                        Text(
                            text = "$approvedCount / $totalVolunteers Active",
                            style = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
                        )
                    }
                }

                // Accepted Tasks KPI
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TASKS TAKEN",
                                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$acceptedTasksCount",
                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF10B981))
                        )
                        Text(
                            text = "$rejectedTasksCount Declined",
                            style = TextStyle(fontSize = 9.sp, color = Color(0xFFF87171))
                        )
                    }
                }

                // SOS Trigger KPI
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, if (sosCount > 0) Color(0xFFEF4444) else palette.cardBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SOS ALERTS",
                                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$sosCount",
                            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFEF4444))
                        )
                        Text(
                            text = "Live Safe",
                            style = TextStyle(fontSize = 9.sp, color = Color(0xFF10B981))
                        )
                    }
                }
            }

            // PRIMARY NAVIGATION TABS (Approvals vs Activity Log)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSurface.copy(alpha = 0.6f))
                    .border(1.dp, palette.cardBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Tab 0: Volunteer Approvals
                val tab0Bg by animateColorAsState(
                    targetValue = if (selectedTab == 0) palette.primaryAccent else Color.Transparent,
                    label = "tab0"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tab0Bg)
                        .bounceClick { selectedTab = 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VolunteerActivism,
                            contentDescription = null,
                            tint = if (selectedTab == 0) Color.White else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Volunteers ($pendingCount)",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) Color.White else palette.textSecondary
                            )
                        )
                    }
                }

                // Tab 1: Live Activity & Task Log
                val tab1Bg by animateColorAsState(
                    targetValue = if (selectedTab == 1) palette.primaryAccent else Color.Transparent,
                    label = "tab1"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tab1Bg)
                        .bounceClick { selectedTab = 1 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = if (selectedTab == 1) Color.White else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Activity Log ($totalEvents)",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) Color.White else palette.textSecondary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TAB CONTENT
            if (selectedTab == 0) {
                // VOLUNTEER APPROVALS & DOSSIER VIEW
                Column(modifier = Modifier.fillMaxSize()) {
                    // Filter Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "All (${volunteerApplications.size})",
                            isSelected = applicationFilter == null,
                            onClick = { applicationFilter = null }
                        )
                        FilterPill(
                            label = "Pending ($pendingCount)",
                            isSelected = applicationFilter == VolunteerApprovalStatus.PENDING,
                            color = Color(0xFFF59E0B),
                            onClick = { applicationFilter = VolunteerApprovalStatus.PENDING }
                        )
                        FilterPill(
                            label = "Approved ($approvedCount)",
                            isSelected = applicationFilter == VolunteerApprovalStatus.APPROVED,
                            color = Color(0xFF10B981),
                            onClick = { applicationFilter = VolunteerApprovalStatus.APPROVED }
                        )
                        FilterPill(
                            label = "Declined ($rejectedCount)",
                            isSelected = applicationFilter == VolunteerApprovalStatus.REJECTED,
                            color = Color(0xFFEF4444),
                            onClick = { applicationFilter = VolunteerApprovalStatus.REJECTED }
                        )
                    }

                    val filteredApps = remember(volunteerApplications, applicationFilter) {
                        if (applicationFilter == null) volunteerApplications
                        else volunteerApplications.filter { it.status == applicationFilter }
                    }

                    if (filteredApps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No volunteer applications in this view.",
                                style = TextStyle(fontSize = 13.sp, color = palette.textSecondary)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredApps, key = { it.id }) { app ->
                                val isProcessing = processingIds[app.id] == true
                                VolunteerApplicationAdminCard(
                                    application = app,
                                    isProcessing = isProcessing,
                                    onCallVolunteer = {
                                        if (app.phone.isNotBlank()) {
                                            SaharaVoiceAudioEngine.openPhoneDialer(context, app.phone)
                                        }
                                    },
                                    onAccept = {
                                        if (isProcessing) return@VolunteerApplicationAdminCard
                                        if (onReviewVolunteerAsync != null) {
                                            processingIds[app.id] = true
                                            scope.launch {
                                                try {
                                                    val res = onReviewVolunteerAsync(app, true)
                                                    res.fold(
                                                        onSuccess = { onAcceptVolunteer(app.id) },
                                                        onFailure = { err ->
                                                            Toast.makeText(
                                                                context,
                                                                err.localizedMessage ?: "Failed to approve volunteer.",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    )
                                                } finally {
                                                    processingIds.remove(app.id)
                                                }
                                            }
                                        } else {
                                            onAcceptVolunteer(app.id)
                                        }
                                    },
                                    onReject = {
                                        if (isProcessing) return@VolunteerApplicationAdminCard
                                        if (onReviewVolunteerAsync != null) {
                                            processingIds[app.id] = true
                                            scope.launch {
                                                try {
                                                    val res = onReviewVolunteerAsync(app, false)
                                                    res.fold(
                                                        onSuccess = { onRejectVolunteer(app.id) },
                                                        onFailure = { err ->
                                                            Toast.makeText(
                                                                context,
                                                                err.localizedMessage ?: "Failed to reject volunteer.",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    )
                                                } finally {
                                                    processingIds.remove(app.id)
                                                }
                                            }
                                        } else {
                                            onRejectVolunteer(app.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                // LIVE PLATFORM ACTIVITY & TASK AUDIT LOG
                Column(modifier = Modifier.fillMaxSize()) {
                    // Filter Pills for Action Types
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterPill(
                            label = "All Events",
                            isSelected = actionFilter == null,
                            onClick = { actionFilter = null }
                        )
                        FilterPill(
                            label = "Taken ($acceptedTasksCount)",
                            isSelected = actionFilter == TaskActionType.TASK_ACCEPTED,
                            color = Color(0xFF10B981),
                            onClick = { actionFilter = TaskActionType.TASK_ACCEPTED }
                        )
                        FilterPill(
                            label = "Declined ($rejectedTasksCount)",
                            isSelected = actionFilter == TaskActionType.TASK_DECLINED,
                            color = Color(0xFFEF4444),
                            onClick = { actionFilter = TaskActionType.TASK_DECLINED }
                        )
                        FilterPill(
                            label = "SOS ($sosCount)",
                            isSelected = actionFilter == TaskActionType.SOS_TRIGGERED,
                            color = Color(0xFFDC2626),
                            onClick = { actionFilter = TaskActionType.SOS_TRIGGERED }
                        )
                    }

                    val filteredLogs = remember(activityLogs, actionFilter) {
                        if (actionFilter == null) activityLogs
                        else activityLogs.filter { it.actionType == actionFilter }
                    }

                    if (filteredLogs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No platform activity events recorded yet.",
                                style = TextStyle(fontSize = 13.sp, color = palette.textSecondary)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredLogs, key = { it.id }) { log ->
                                TaskActivityLogItemCard(log = log)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    color: Color = Color(0xFF9D34FF),
    onClick: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color.copy(alpha = 0.25f) else palette.cardSurface)
            .border(1.dp, if (isSelected) color else palette.cardBorder.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .bounceClick { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (isSelected) Color.White else palette.textSecondary
            )
        )
    }
}

@Composable
private fun VolunteerApplicationAdminCard(
    application: VolunteerApplication,
    isProcessing: Boolean = false,
    onCallVolunteer: () -> Unit = {},
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val palette = LocalSaharaPalette.current
    var isExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(
                1.dp,
                when (application.status) {
                    VolunteerApprovalStatus.PENDING -> Color(0xFFF59E0B).copy(alpha = 0.6f)
                    VolunteerApprovalStatus.APPROVED -> Color(0xFF10B981).copy(alpha = 0.6f)
                    VolunteerApprovalStatus.REJECTED -> Color(0xFFEF4444).copy(alpha = 0.6f)
                },
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column {
            // Header Row: Avatar, Name, Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = application.fullName.take(2).uppercase(),
                            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = application.fullName,
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        )
                        Text(
                            text = "${application.age} yrs • ${application.locality}",
                            style = TextStyle(fontSize = 11.sp, color = palette.textSecondary)
                        )
                    }
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(application.status.badgeColor.copy(alpha = 0.18f))
                        .border(1.dp, application.status.badgeColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = application.status.label,
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = application.status.badgeColor
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contact & ID Info Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Email",
                        style = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
                    )
                    Text(
                        text = application.email,
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    )
                }

                Column(
                    modifier = Modifier.clickable(enabled = application.phone.isNotBlank()) { onCallVolunteer() }
                ) {
                    Text(
                        text = "Mobile Phone",
                        style = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
                    )
                    Text(
                        text = application.phone.ifBlank { "Not provided" },
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF80ED99))
                    )
                }

                Column {
                    Text(
                        text = "ID Proof",
                        style = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
                    )
                    Text(
                        text = application.idProofNumber,
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFFD166))
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Skills & Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                application.skills.forEach { skill ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.cardSurface.copy(alpha = 0.8f))
                            .border(1.dp, palette.cardBorder.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = skill,
                            style = TextStyle(fontSize = 10.sp, color = palette.secondaryAccent)
                        )
                    }
                }
            }

            // Expandable Bio Statement
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Text(
                        text = "VOLUNTEER STATEMENT & AVAILABILITY:",
                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"${application.bioReason}\"",
                        style = TextStyle(fontSize = 12.sp, color = palette.textPrimary, lineHeight = 17.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Available: ${application.availability}",
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFFD166))
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Toggle Expand Text
            Text(
                text = if (isExpanded) "▲ Hide Details" else "▼ View Full Verification Dossier",
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.secondaryAccent),
                modifier = Modifier
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp)
            )

            // ACTION BUTTONS: ACCEPT OR REJECT
            if (application.status == VolunteerApprovalStatus.PENDING) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Accept Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isProcessing) Color(0xFF4A5568) else Color(0xFF10B981))
                            .bounceClick(enabled = !isProcessing) { onAccept() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isProcessing) "Updating..." else "Accept Volunteer",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                    }

                    // Reject Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFEF4444).copy(alpha = if (isProcessing) 0.1f else 0.2f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = if (isProcessing) 0.4f else 1f), RoundedCornerShape(10.dp))
                            .bounceClick(enabled = !isProcessing) { onReject() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isProcessing) "Please wait..." else "Reject",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF87171))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskActivityLogItemCard(log: TaskActivityLog) {
    val palette = LocalSaharaPalette.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardSurface)
            .border(1.dp, log.actionType.badgeColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            // Action Type Header & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(log.actionType.badgeColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = log.actionType.title,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = log.actionType.badgeColor
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.cardSurface.copy(alpha = 0.6f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = log.category.displayName,
                            style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.textSecondary)
                        )
                    }
                }

                Text(
                    text = log.timestamp,
                    style = TextStyle(fontSize = 11.sp, color = palette.textSecondary)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Senior Request Description
            Text(
                text = "Senior: ${log.seniorName} (${log.seniorAddress})",
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "\"${log.taskSummary}\"",
                style = TextStyle(fontSize = 12.sp, color = palette.textSecondary, lineHeight = 16.sp)
            )

            // Volunteer details / Taken or Rejected info
            val volName = log.volunteerName
            if (!volName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (log.actionType == TaskActionType.TASK_DECLINED) "Declined by: " else "Handled by: ",
                            style = TextStyle(fontSize = 11.sp, color = palette.textSecondary)
                        )
                        Text(
                            text = volName,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (log.actionType == TaskActionType.TASK_DECLINED) Color(0xFFF87171) else Color(0xFF10B981)
                            )
                        )
                    }

                    if (!log.notes.isBlank()) {
                        Text(
                            text = log.notes,
                            style = TextStyle(fontSize = 10.sp, color = palette.textSecondary)
                        )
                    }
                }
            }
        }
    }
}
