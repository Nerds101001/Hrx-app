package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceDayStatus
import com.example.data.model.HrxScreen
import com.example.data.parser.HrxDateParser
import com.example.ui.components.HrxEmployeeAvatar
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxAccentMint
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxBrightCyanMint
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDangerDot
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxDeepTeal
import com.example.ui.theme.HrxHeaderTeal
import com.example.ui.theme.HrxInfoDot
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintCard
import com.example.ui.theme.HrxSuccessDot
import com.example.ui.theme.HrxSuccessText
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.theme.HrxWarningDot
import com.example.ui.viewmodel.HrxUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Screen 4 in Figma: Home Dashboard (100% synced with live HRX server `/dashboard`, `/account/me`, `/attendance/getHistory`)
 */
@Composable
fun HomeDashboardScreen(
    state: HrxUiState,
    onNavigate: (HrxScreen) -> Unit,
    onQuickPunch: () -> Unit,
    onRefreshServer: () -> Unit,
    onLockWorkspace: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .verticalScroll(rememberScrollState())
            .testTag("home_dashboard_screen")
    ) {
        // Deep Emerald Top Header with Greeting & Avatar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(HrxDarkTeal, HrxDeepTeal, HrxHeaderTeal)
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top right security setup + lock + refresh + notification bell row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onNavigate(HrxScreen.BIOMETRIC_MPIN_SETUP) }
                            .testTag("home_biometric_setup_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric & MPIN Setup",
                                tint = HrxBrightCyanMint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (state.biometricEnrolled && state.savedMpin.length in 4..6) {
                                    "Biometric & MPIN Active"
                                } else {
                                    "Enable Biometric / MPIN"
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onNavigate(HrxScreen.QR_WEB_LOGIN) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("home_qr_web_login_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan to Sign In on Web (QR + MPIN)",
                                tint = HrxBrightCyanMint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onLockWorkspace,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("home_lock_workspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Session Now",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onRefreshServer,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("home_refresh_server_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Sync from HRX Server",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = { onNavigate(HrxScreen.ANNOUNCEMENTS_CONNECT) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("home_notifications_button")
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Default.NotificationsNone,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(23.dp)
                                )
                                if (state.announcements.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(HrxDangerDot)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Good Morning,",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${state.userName.ifBlank { state.employeeCodeOrEmail.ifBlank { "Employee" } }} 👋",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val subLine = listOfNotNull(
                            state.employeeCode.takeIf { it.isNotBlank() },
                            state.department.ifBlank { state.designation }.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                        Text(
                            text = subLine.ifBlank { state.email },
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HrxEmployeeAvatar(
                        size = 58.dp,
                        profilePictureUrl = state.profilePictureUrl,
                        userName = state.userName,
                        onClick = { onNavigate(HrxScreen.MY_ID_CARD) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (state.isLoading) {
            LinearProgressIndicator(
                color = HrxBrightCyanMint,
                trackColor = HrxDarkTeal,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Real server attendance numbers (no hardcoded fallback values)
        val displayPresent = state.presentDays
        val displayLeave = state.leaveDays
        val displayAbsent = state.absentDays
        val displayTotalDays = displayPresent + displayLeave + displayAbsent + state.lateDays

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Primary 4 Quick Action Cards Row (Attendance, Leave, Expense, Visit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeQuickModuleCard(
                    icon = Icons.Default.CalendarMonth,
                    label = "Attendance",
                    onClick = { onNavigate(HrxScreen.ATTENDANCE_CALENDAR) },
                    testTag = "quick_action_attendance",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.EventAvailable,
                    label = "Leave",
                    onClick = { onNavigate(HrxScreen.APPLY_LEAVE) },
                    testTag = "quick_action_leave",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.Description,
                    label = "Expense",
                    onClick = { onNavigate(HrxScreen.EXPENSES_PAYROLL) },
                    testTag = "quick_action_expense",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.LocationOn,
                    label = "Visit",
                    onClick = { onNavigate(HrxScreen.FIELD_VISIT) },
                    testTag = "quick_action_field_visit",
                    modifier = Modifier.weight(1f)
                )
            }

            // Attendance Summary Card (Live from `/dashboard`, `/attendance/getHistory`, `/attendance/checkStatus`)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigate(HrxScreen.ATTENDANCE_CALENDAR) }
                    .testTag("home_attendance_summary_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(HrxDarkTeal, HrxHeaderTeal)
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Attendance Summary (${HrxDateParser.formatYearMonthDisplay(state.selectedYearMonth)})",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View Calendar  ›",
                            color = HrxBrightCyanMint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeAttendanceSummaryPill(
                            dotColor = HrxSuccessDot,
                            bgColor = Color(0xFFE9F9F1),
                            countText = "$displayPresent",
                            label = "Present",
                            modifier = Modifier.weight(1f)
                        )
                        HomeAttendanceSummaryPill(
                            dotColor = Color(0xFFF59E0B),
                            bgColor = Color(0xFFFEF6E7),
                            countText = "$displayLeave",
                            label = "Leave",
                            modifier = Modifier.weight(1f)
                        )
                        HomeAttendanceSummaryPill(
                            dotColor = HrxDangerDot,
                            bgColor = Color(0xFFFDECEC),
                            countText = "$displayAbsent",
                            label = "Absent",
                            modifier = Modifier.weight(1f)
                        )
                        HomeAttendanceSummaryPill(
                            dotColor = HrxInfoDot,
                            bgColor = Color(0xFFEAF3FE),
                            countText = "$displayTotalDays",
                            label = "Logged Days",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // My Team / Organization Overview Card (Live from `/dashboard`, `/org-hierarchy`, `/teams/list`, `/departments/list`)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigate(HrxScreen.APPROVALS) }
                    .testTag("home_my_team_overview_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = HrxPrimaryTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val teamHeaderTitle = if (state.teamTotalCount > 0) {
                                "My Team (${state.teamTotalCount})"
                            } else {
                                "Organization & Approvals"
                            }
                            Text(
                                text = teamHeaderTitle,
                                color = HrxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Approvals (${state.approvals.size})  ›",
                            color = HrxPrimaryTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TeamOverviewAvatarColumn(
                            name = if (state.teamPresentCount > 0) "Team Present" else "Departments",
                            count = if (state.teamPresentCount > 0) "${state.teamPresentCount}" else "${state.departmentsList.size}",
                            dotColor = HrxSuccessDot
                        )
                        TeamOverviewAvatarColumn(
                            name = if (state.teamOnLeaveCount > 0) "On Leave" else "Teams",
                            count = if (state.teamOnLeaveCount > 0) "${state.teamOnLeaveCount}" else "${state.teamsList.size}",
                            dotColor = Color(0xFF7C3AED)
                        )
                        TeamOverviewAvatarColumn(
                            name = "Approvals",
                            count = "${state.approvals.count { !it.isProcessed }}",
                            dotColor = HrxDangerDot
                        )
                    }
                }
            }

            // Upcoming Holiday / Shift Timings Card (Live from `/account/me`, `/attendance/checkStatus`, `/holidays-mine`)
            val nextHoliday = state.holidays.firstOrNull()
            val todayParts = rememberTodayParts()
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onNavigate(HrxScreen.POLICIES_CAREER) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = HrxPrimaryTeal,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Shift & Upcoming Schedule",
                                color = HrxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Holidays (${state.holidays.size})  ›",
                            color = HrxPrimaryTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = HrxSoftMintCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = HrxCardWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, HrxBorderLight),
                                modifier = Modifier.size(width = 48.dp, height = 52.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = todayParts.first,
                                        color = HrxTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = todayParts.second,
                                        color = HrxDarkTeal,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = todayParts.third,
                                        color = HrxPrimaryTeal,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val shiftLabel = state.shiftName.ifBlank {
                                    if (state.isPunchedIn) "Checked In at ${state.punchInTime}" else "Assigned Shift"
                                }
                                Text(
                                    text = shiftLabel,
                                    color = HrxTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                val detailLine = listOfNotNull(
                                    state.shiftTiming.takeIf { it.isNotBlank() },
                                    state.locationName.takeIf { it.isNotBlank() },
                                    nextHoliday?.let { "Next Holiday: ${it.title} (${it.subtitle})" }
                                ).joinToString(" · ").ifBlank {
                                    if (state.lastSyncedAt.isNotBlank()) "Synced at ${state.lastSyncedAt}" else "Tap Refresh to sync schedule"
                                }
                                Text(
                                    text = detailLine,
                                    color = HrxTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Quick Row for ID Card, Approvals, Performance, and More Hub
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeQuickModuleCard(
                    icon = Icons.Default.Badge,
                    label = "My ID Card",
                    onClick = { onNavigate(HrxScreen.MY_ID_CARD) },
                    testTag = "quick_action_id_card",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.TaskAlt,
                    label = "Approvals",
                    onClick = { onNavigate(HrxScreen.APPROVALS) },
                    testTag = "quick_action_approvals",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.Speed,
                    label = "Performance",
                    onClick = { onNavigate(HrxScreen.MY_PERFORMANCE) },
                    testTag = "quick_action_performance",
                    modifier = Modifier.weight(1f)
                )
                HomeQuickModuleCard(
                    icon = Icons.Default.GridView,
                    label = "More",
                    onClick = { onNavigate(HrxScreen.MORE) },
                    testTag = "quick_action_more",
                    modifier = Modifier.weight(1f)
                )
            }

            // Prominent WhatsApp Web-Style "Scan QR to Login on Web" Banner Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.5.dp, HrxPrimaryTeal.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onNavigate(HrxScreen.QR_WEB_LOGIN) }
                    .testTag("home_scan_web_qr_banner_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HrxSoftMintCard,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan QR to Login Web",
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Scan QR to Login on Web",
                                color = HrxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Link HRX Web browser with Camera Scanner + MPIN",
                                color = HrxTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Surface(
                        color = HrxPrimaryTeal,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Open Scanner →",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberTodayParts(): Triple<String, String, String> {
    val now = Date()
    val dow = SimpleDateFormat("EEE", Locale.US).format(now)
    val day = SimpleDateFormat("dd", Locale.US).format(now)
    val mon = SimpleDateFormat("MMM", Locale.US).format(now)
    return Triple(dow, day, mon)
}

@Composable
private fun HomeAttendanceSummaryPill(
    dotColor: Color,
    bgColor: Color,
    countText: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = countText,
                    color = HrxTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = HrxTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TeamOverviewAvatarColumn(
    name: String,
    count: String,
    dotColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HrxEmployeeAvatar(
            size = 48.dp,
            profilePictureUrl = null,
            userName = name
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = name,
                color = HrxTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = count,
            color = HrxTextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun HomeQuickModuleCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
        border = BorderStroke(1.dp, HrxBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = HrxPrimaryTeal,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = HrxTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

/**
 * Screen 5 in Figma: Attendance Calendar & Work Overview (100% Real Server Data from `GET /attendance/getHistory` & `GET /getLeaveRequests`)
 */
@Composable
fun AttendanceCalendarScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onSelectDay: (Int) -> Unit,
    onCycleMonth: (Int) -> Unit,
    onOpenPunchGeo: () -> Unit
) {
    val monthDisplay = HrxDateParser.formatYearMonthDisplay(state.selectedYearMonth)
    val presentCount = state.presentDays
    val leaveCount = state.leaveDays
    val lateCount = state.lateDays
    val absentCount = state.absentDays
    val attendanceRate = state.attendancePercent

    // Compute real day-of-week offset and days in month for `state.selectedYearMonth`
    val normalizedYm = HrxDateParser.normalizeYearMonth(state.selectedYearMonth)
    val ymParts = normalizedYm.split("-")
    val calYear = ymParts.getOrNull(0)?.toIntOrNull() ?: 2026
    val calMonth = ymParts.getOrNull(1)?.toIntOrNull() ?: 11
    val calInstance = Calendar.getInstance().apply {
        set(Calendar.YEAR, calYear)
        set(Calendar.MONTH, (calMonth - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOffset = (calInstance.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    val daysInMonth = calInstance.getActualMaximum(Calendar.DAY_OF_MONTH)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("attendance_calendar_screen")
    ) {
        HrxTopBar(title = "Attendance & Work Overview", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Work Overview Donut Ring Card (Real server percentages & counts)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val totalTracked = (presentCount + absentCount + leaveCount + lateCount).coerceAtLeast(1)
                    val presentSweep = (presentCount.toFloat() / totalTracked.toFloat()) * 360f
                    val leaveSweep = (leaveCount.toFloat() / totalTracked.toFloat()) * 360f
                    val absentSweep = (absentCount.toFloat() / totalTracked.toFloat()) * 360f

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(116.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 12.dp.toPx()
                            drawArc(
                                color = Color(0xFFE6F0EE),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW)
                            )
                            if (presentCount > 0) {
                                drawArc(
                                    color = HrxSuccessDot,
                                    startAngle = -90f,
                                    sweepAngle = presentSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            if (leaveCount > 0) {
                                drawArc(
                                    color = Color(0xFFF59E0B),
                                    startAngle = -90f + presentSweep,
                                    sweepAngle = leaveSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            if (absentCount > 0) {
                                drawArc(
                                    color = HrxDangerDot,
                                    startAngle = -90f + presentSweep + leaveSweep,
                                    sweepAngle = absentSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$attendanceRate%",
                                color = HrxTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Attendance",
                                color = HrxSuccessText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AttendanceDonutStatRow(dotColor = HrxSuccessDot, label = "Present", count = "$presentCount")
                        AttendanceDonutStatRow(dotColor = HrxDangerDot, label = "Absent", count = "$absentCount")
                        AttendanceDonutStatRow(dotColor = Color(0xFFF59E0B), label = "Leave / Holiday", count = "$leaveCount")
                        AttendanceDonutStatRow(dotColor = Color(0xFF7C3AED), label = "Late", count = "$lateCount")
                    }
                }
            }

            // Month Selector Pill with Previous / Next Month Navigation
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("attendance_month_selector")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onCycleMonth(-1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Month",
                            tint = HrxPrimaryTeal
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = HrxPrimaryTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = monthDisplay,
                            color = HrxTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { onCycleMonth(1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Month",
                            tint = HrxPrimaryTeal
                        )
                    }
                }
            }

            // Main Calendar Grid Card (100% Real Server Entries)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    val daysHeader = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        daysHeader.forEach { dayName ->
                            Text(
                                text = dayName,
                                color = HrxTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val leadingNulls = List<Int?>(firstDayOffset) { null }
                    val dayCells = (1..daysInMonth).map { it as Int? }
                    val totalRaw = leadingNulls.size + dayCells.size
                    val trailingCount = (7 - (totalRaw % 7)) % 7
                    val paddedCells = leadingNulls + dayCells + List<Int?>(trailingCount) { null }

                    paddedCells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            week.forEach { dayNum ->
                                if (dayNum == null) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val entry = state.calendarDays.find { it.dayOfMonth == dayNum }
                                    val resolvedStatus = entry?.status ?: AttendanceDayStatus.UPCOMING
                                    val isSelected = state.selectedCalendarDay == dayNum
                                    val dotColor = when (resolvedStatus) {
                                        AttendanceDayStatus.PRESENT -> HrxSuccessDot
                                        AttendanceDayStatus.LATE -> HrxWarningDot
                                        AttendanceDayStatus.ABSENT -> HrxDangerDot
                                        AttendanceDayStatus.LEAVE -> HrxInfoDot
                                        else -> Color.Transparent
                                    }
                                    val dayCircleBg = when {
                                        isSelected -> HrxPrimaryTeal
                                        resolvedStatus == AttendanceDayStatus.PRESENT -> Color(0xFFEAFBF1)
                                        resolvedStatus == AttendanceDayStatus.LEAVE -> Color(0xFFEBF4FF)
                                        resolvedStatus == AttendanceDayStatus.ABSENT -> Color(0xFFFDECEC)
                                        resolvedStatus == AttendanceDayStatus.LATE -> Color(0xFFFEF6E7)
                                        else -> Color.Transparent
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectDay(dayNum) }
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(dayCircleBg)
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                color = if (isSelected) Color.White else HrxTextPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = if (isSelected || resolvedStatus != AttendanceDayStatus.UPCOMING) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Medium
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Legend Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalendarLegendItem(
                            dotColor = HrxSuccessDot,
                            label = "Present ($presentCount)",
                            modifier = Modifier.weight(1f)
                        )
                        CalendarLegendItem(
                            dotColor = HrxWarningDot,
                            label = "Late ($lateCount)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CalendarLegendItem(
                            dotColor = HrxDangerDot,
                            label = "Absent ($absentCount)",
                            modifier = Modifier.weight(1f)
                        )
                        CalendarLegendItem(
                            dotColor = HrxInfoDot,
                            label = "Leave / Holiday ($leaveCount)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom 3-Column Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttendanceMetricColumn("${state.totalWorkHours} Hrs", "Total Work")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(HrxBorderLight)
                    )
                    AttendanceMetricColumn("$presentCount", "Present")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(HrxBorderLight)
                    )
                    AttendanceMetricColumn("$attendanceRate%", "Attendance")
                }
            }

            // Selected Day Server Log Card
            val selectedDayEntry = state.calendarDays.find { it.dayOfMonth == state.selectedCalendarDay }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Day ${state.selectedCalendarDay} $monthDisplay${if (state.shiftName.isNotBlank()) " · ${state.shiftName}" else ""}",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "In: ${selectedDayEntry?.checkIn ?: "--:--"}  ·  Out: ${selectedDayEntry?.checkOut ?: "--:--"}  ·  Hours: ${selectedDayEntry?.hoursWorked ?: "--"}",
                            color = HrxTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        color = Color(0xFFE9F9F1),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = when (selectedDayEntry?.status) {
                                AttendanceDayStatus.PRESENT -> "Present"
                                AttendanceDayStatus.LEAVE -> "Leave / Holiday"
                                AttendanceDayStatus.ABSENT -> "Absent"
                                AttendanceDayStatus.LATE -> "Late"
                                else -> "No Log"
                            },
                            color = HrxSuccessText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceDonutStatRow(
    dotColor: Color,
    label: String,
    count: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = HrxTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = count,
            color = HrxTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CalendarLegendItem(
    dotColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = HrxTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AttendanceMetricColumn(value: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = HrxTextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = HrxTextSecondary,
            fontSize = 12.sp
        )
    }
}

/**
 * Screen 6 in Figma: Punch In / Out (Geo) (`POST /attendance/checkInOut`)
 */
@Composable
fun PunchGeoScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onPunchNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("punch_geo_screen")
    ) {
        HrxTopBar(title = "Punch In / Out (Geo)", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECF5F3)),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val center = Offset(w * 0.5f, h * 0.58f)

                        val gridColor = Color(0xFFD6E6E2)
                        drawLine(gridColor, Offset(0f, h * 0.3f), Offset(w, h * 0.45f), strokeWidth = 4f)
                        drawLine(gridColor, Offset(0f, h * 0.75f), Offset(w, h * 0.6f), strokeWidth = 4f)
                        drawLine(gridColor, Offset(w * 0.25f, 0f), Offset(w * 0.35f, h), strokeWidth = 4f)
                        drawLine(gridColor, Offset(w * 0.75f, 0f), Offset(w * 0.65f, h), strokeWidth = 4f)

                        drawOval(
                            color = HrxAccentMint.copy(alpha = 0.16f),
                            topLeft = Offset(center.x - 150f, center.y - 50f),
                            size = androidx.compose.ui.geometry.Size(300f, 100f)
                        )
                        drawOval(
                            color = HrxAccentMint.copy(alpha = 0.28f),
                            topLeft = Offset(center.x - 95f, center.y - 32f),
                            size = androidx.compose.ui.geometry.Size(190f, 64f)
                        )
                        drawOval(
                            color = HrxPrimaryTeal.copy(alpha = 0.45f),
                            topLeft = Offset(center.x - 45f, center.y - 16f),
                            size = androidx.compose.ui.geometry.Size(90f, 32f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Geofence Pin",
                        tint = HrxDarkTeal,
                        modifier = Modifier
                            .size(64.dp)
                            .padding(bottom = 16.dp)
                    )
                }
            }

            Surface(
                color = HrxSoftMintCard,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HrxSuccessDot,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified Within Geofence",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "You are at",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = state.locationName.ifBlank { "Assigned Branch" },
                            color = HrxTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.geofenceDistanceMeters > 0) {
                                "Within Geofence (${state.geofenceDistanceMeters} m)"
                            } else {
                                "Within Geofence"
                            },
                            color = HrxSuccessText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HrxPrimaryPillButton(
                text = if (state.isPunchedIn) "Punch Out Now   →" else "Punch In Now   →",
                onClick = onPunchNow,
                testTag = "punch_in_now_button"
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    GeoTelemetryRow(
                        icon = Icons.Default.LocationOn,
                        label = "Location",
                        value = state.locationName.ifBlank { "Assigned Office" }
                    )
                    HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.6f))
                    GeoTelemetryRow(
                        icon = Icons.Default.WifiTethering,
                        label = "GPS Accuracy",
                        value = "± ${state.gpsAccuracyMeters} m"
                    )
                    HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.6f))
                    GeoTelemetryRow(
                        icon = Icons.Default.MyLocation,
                        label = "Geofence Radius",
                        value = "${state.geofenceRadiusMeters} m"
                    )
                    HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.6f))
                    GeoTelemetryRow(
                        icon = Icons.Default.AccessTime,
                        label = "Time",
                        value = state.currentTimeDisplay
                    )
                }
            }
        }
    }
}

@Composable
private fun GeoTelemetryRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = HrxPrimaryTeal,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = HrxTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = value,
            color = HrxTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
