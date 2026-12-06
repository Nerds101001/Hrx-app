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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RequestCategory
import com.example.data.parser.HrxDateParser
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxStatusPill
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxButtonTeal
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDangerDot
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxInputBorder
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintBg
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.viewmodel.HrxUiState

/**
 * Screen 7 in Figma: Field Visit & Sales (`GET /sales-visit`, `GET /visit/getHistory`, `GET /sales-pipeline/my-book`)
 */
@Composable
fun FieldVisitScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onStartVisit: (String) -> Unit,
    onCompleteVisit: (String, String, String) -> Unit,
    onPlanNewVisit: (String, String, String) -> Unit
) {
    var activeSubTab by remember { mutableStateOf("open") }
    var newClientName by remember { mutableStateOf("") }
    var newPurpose by remember { mutableStateOf("") }
    var newTimeSlot by remember { mutableStateOf("") }
    var odometerInput by remember { mutableStateOf("") }
    var visitOutcomeInput by remember { mutableStateOf("") }

    val primaryVisit = state.fieldVisits.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("field_visit_screen")
    ) {
        HrxTopBar(title = "Field Visit & Sales", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Route Illustration Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECF5F3)),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val streetColor = Color(0xFFD6E6E2)
                        drawLine(streetColor, Offset(0f, h * 0.28f), Offset(w, h * 0.55f), strokeWidth = 5f)
                        drawLine(streetColor, Offset(0f, h * 0.78f), Offset(w, h * 0.35f), strokeWidth = 5f)

                        val startPt = Offset(w * 0.18f, h * 0.45f)
                        val endPt = Offset(w * 0.82f, h * 0.65f)
                        val routePath = Path().apply {
                            moveTo(startPt.x, startPt.y)
                            cubicTo(
                                w * 0.42f, h * 0.72f,
                                w * 0.58f, h * 0.32f,
                                endPt.x, endPt.y
                            )
                        }
                        drawPath(
                            path = routePath,
                            color = HrxPrimaryTeal,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )

                        drawCircle(HrxPrimaryTeal, radius = 6.dp.toPx(), center = Offset(w * 0.46f, h * 0.54f))
                        drawCircle(HrxCardWhite, radius = 3.dp.toPx(), center = Offset(w * 0.46f, h * 0.54f))
                    }

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Origin Pin",
                        tint = HrxPrimaryTeal,
                        modifier = Modifier
                            .padding(start = 36.dp, top = 22.dp)
                            .size(44.dp)
                            .align(Alignment.TopStart)
                    )

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Destination Pin",
                        tint = HrxDangerDot,
                        modifier = Modifier
                            .padding(end = 36.dp, bottom = 22.dp)
                            .size(46.dp)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            // Primary Client Visit Card + Start Visit Button
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    if (primaryVisit != null) {
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = HrxSoftMintBg,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = HrxPrimaryTeal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Client Visit (${primaryVisit.status})",
                                    color = HrxTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = primaryVisit.clientName,
                                    color = HrxTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (primaryVisit.purpose.isNotBlank()) {
                                    Text(
                                        text = primaryVisit.purpose,
                                        color = HrxTextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = HrxTextMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = primaryVisit.timeSlot,
                                        color = HrxTextSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        HrxPrimaryPillButton(
                            text = if (primaryVisit.status == "In Progress") "Complete Visit & Sync" else "Start Visit",
                            onClick = {
                                if (primaryVisit.status == "In Progress") {
                                    onCompleteVisit(primaryVisit.id, visitOutcomeInput, odometerInput)
                                } else {
                                    onStartVisit(primaryVisit.id)
                                    activeSubTab = "report"
                                }
                            },
                            testTag = "start_visit_button"
                        )
                    } else {
                        Text(
                            text = "No Scheduled Visits on Server",
                            color = HrxTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Use 'Plan Visit' below to create a new field visit via POST /visit/create.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HrxPrimaryPillButton(
                            text = "Plan New Visit",
                            onClick = { activeSubTab = "plan" },
                            testTag = "start_visit_button"
                        )
                    }
                }
            }

            // 2x2 Grid: Plan Visit | Open Visits | Visit History | Add Report
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FieldVisitGridCard(
                        icon = Icons.Default.EventNote,
                        label = "Plan Visit",
                        isSelected = activeSubTab == "plan",
                        onClick = { activeSubTab = "plan" },
                        testTag = "field_visit_plan_button",
                        modifier = Modifier.weight(1f)
                    )
                    FieldVisitGridCard(
                        icon = Icons.Default.LocationOn,
                        label = "Open Visits (${state.fieldVisits.size})",
                        isSelected = activeSubTab == "open",
                        onClick = { activeSubTab = "open" },
                        testTag = "field_visit_open_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FieldVisitGridCard(
                        icon = Icons.Default.History,
                        label = "Sales Pipeline (${state.salesPipeline.size})",
                        isSelected = activeSubTab == "history",
                        onClick = { activeSubTab = "history" },
                        testTag = "field_visit_history_button",
                        modifier = Modifier.weight(1f)
                    )
                    FieldVisitGridCard(
                        icon = Icons.Default.NoteAdd,
                        label = "Add Report",
                        isSelected = activeSubTab == "report",
                        onClick = { activeSubTab = "report" },
                        testTag = "field_visit_add_report_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when (activeSubTab) {
                "plan" -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Create Field Visit (POST /visit/create)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            OutlinedTextField(
                                value = newClientName,
                                onValueChange = { newClientName = it },
                                label = { Text("Client / Account Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPurpose,
                                onValueChange = { newPurpose = it },
                                label = { Text("Visit Purpose") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newTimeSlot,
                                onValueChange = { newTimeSlot = it },
                                label = { Text("Time Window (e.g. 10:30 AM - 12:00 PM)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HrxPrimaryPillButton(
                                text = "Submit Visit to Server",
                                onClick = {
                                    onPlanNewVisit(newClientName, newPurpose, newTimeSlot)
                                    newClientName = ""
                                    newPurpose = ""
                                    newTimeSlot = ""
                                    activeSubTab = "open"
                                },
                                testTag = "save_planned_visit_button"
                            )
                        }
                    }
                }

                "report" -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Complete Sales Visit (POST /sales-visit/{id}/complete)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            OutlinedTextField(
                                value = odometerInput,
                                onValueChange = { odometerInput = it },
                                label = { Text("Odometer Reading (km)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = visitOutcomeInput,
                                onValueChange = { visitOutcomeInput = it },
                                label = { Text("Meeting Outcome") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HrxPrimaryPillButton(
                                text = "Complete Visit & Sync to Server",
                                onClick = {
                                    primaryVisit?.let {
                                        onCompleteVisit(it.id, visitOutcomeInput, odometerInput)
                                    }
                                    activeSubTab = "open"
                                },
                                testTag = "submit_visit_report_button"
                            )
                        }
                    }
                }

                "open" -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Server Visits (GET /sales-visit & GET /visit/getHistory)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            if (state.fieldVisits.isEmpty()) {
                                Text(
                                    text = "No field visits returned from server for this account.",
                                    color = HrxTextSecondary,
                                    fontSize = 13.sp
                                )
                            } else {
                                state.fieldVisits.forEach { v ->
                                    Surface(
                                        color = HrxSoftMintBg.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = v.clientName,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = HrxTextPrimary
                                                )
                                                if (v.purpose.isNotBlank()) {
                                                    Text(
                                                        text = v.purpose,
                                                        fontSize = 12.sp,
                                                        color = HrxTextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = "${v.timeSlot}${if (v.location.isNotBlank()) " · ${v.location}" else ""}",
                                                    fontSize = 11.sp,
                                                    color = HrxTextMuted
                                                )
                                            }
                                            Text(
                                                text = v.status,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HrxPrimaryTeal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Sales Pipeline & CRM (GET /sales-pipeline/my-book)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            if (state.salesPipeline.isEmpty()) {
                                Text(
                                    text = "No sales pipeline rows returned from server for this account.",
                                    color = HrxTextSecondary,
                                    fontSize = 13.sp
                                )
                            } else {
                                state.salesPipeline.forEach { row ->
                                    Surface(
                                        color = HrxSoftMintBg.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${row.customerName} · ${row.stage}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = HrxTextPrimary
                                                )
                                                Text(
                                                    text = row.product,
                                                    fontSize = 12.sp,
                                                    color = HrxTextSecondary
                                                )
                                                Text(
                                                    text = "Month: ${HrxDateParser.formatYearMonthDisplay(row.month)}",
                                                    fontSize = 11.sp,
                                                    color = HrxTextMuted
                                                )
                                            }
                                            Text(
                                                text = row.amountDisplay,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HrxDarkTeal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldVisitGridCard(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) HrxSoftMintBg else HrxCardWhite
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) HrxPrimaryTeal else HrxBorderLight
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = HrxPrimaryTeal,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = HrxTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Screen 8 in Figma: Leave Balance & Apply Leave
 * 100% Real Server Data from `GET /getLeaveTypes`, `GET /dashboard`, `GET /getLeaveRequests`, and `POST /createLeaveRequest`
 */
@Composable
fun ApplyLeaveScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onUpdateForm: (String?, String?, String?, String?) -> Unit,
    onSubmitLeave: () -> Unit
) {
    var leaveDropdownExpanded by remember { mutableStateOf(false) }
    val durationDays = HrxDateParser.calculateInclusiveDays(state.leaveFromDate, state.leaveToDate)
    val dotPalette = listOf(
        Color(0xFF16A34A),
        Color(0xFFF59E0B),
        HrxDangerDot,
        Color(0xFF7C3AED),
        HrxPrimaryTeal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("apply_leave_screen")
    ) {
        HrxTopBar(title = "Leave Balance & Apply", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real Leave Balance Circular Gauge Card (`GET /getLeaveTypes` & `GET /dashboard`)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val totalQuotaSum = state.leaveBalances.sumOf { it.totalQuota }.coerceAtLeast(1)
                    val availRatio = (state.totalAvailableLeaves.toFloat() / totalQuotaSum.toFloat()).coerceIn(0f, 1f)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(136.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 13.dp.toPx()
                            drawArc(
                                color = Color(0xFFE7F1EF),
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            if (state.totalAvailableLeaves > 0) {
                                drawArc(
                                    color = Color(0xFF16A34A),
                                    startAngle = 140f,
                                    sweepAngle = 260f * availRatio,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.totalAvailableLeaves}",
                                color = HrxTextPrimary,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Leaves Available",
                                color = HrxTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (state.leaveBalances.isEmpty()) {
                        Text(
                            text = "No leave type balances returned from GET /getLeaveTypes.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        state.leaveBalances.forEachIndexed { idx, bal ->
                            val valueStr = if (bal.totalQuota > 0) {
                                "${bal.available} / ${bal.totalQuota} (Used: ${bal.used})"
                            } else {
                                "Used: ${bal.used}"
                            }
                            LeaveBalanceDotRow(
                                dotColor = dotPalette[idx % dotPalette.size],
                                label = bal.name,
                                valueText = valueStr
                            )
                        }
                    }
                }
            }

            // Apply New Leave Form (`POST /createLeaveRequest`)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Apply New Leave Request (POST /createLeaveRequest)",
                        color = HrxTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Leave Type",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFAFDFC),
                                border = BorderStroke(1.dp, HrxInputBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { leaveDropdownExpanded = true }
                                    .testTag("leave_type_selector")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = state.leaveType.ifBlank {
                                            state.availableLeaveTypes.firstOrNull() ?: "Select Leave Type"
                                        },
                                        color = HrxTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Select Leave Type",
                                        tint = HrxTextSecondary
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = leaveDropdownExpanded,
                                onDismissRequest = { leaveDropdownExpanded = false }
                            ) {
                                state.availableLeaveTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            onUpdateForm(type, null, null, null)
                                            leaveDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "From Date",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = state.leaveFromDate,
                            onValueChange = { onUpdateForm(null, it, null, null) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "From Date",
                                    tint = HrxPrimaryTeal
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HrxPrimaryTeal,
                                unfocusedBorderColor = HrxInputBorder,
                                focusedContainerColor = Color(0xFFFAFDFC),
                                unfocusedContainerColor = Color(0xFFFAFDFC)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("leave_from_date_input")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "To Date",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = state.leaveToDate,
                            onValueChange = { onUpdateForm(null, null, it, null) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "To Date",
                                    tint = HrxPrimaryTeal
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HrxPrimaryTeal,
                                unfocusedBorderColor = HrxInputBorder,
                                focusedContainerColor = Color(0xFFFAFDFC),
                                unfocusedContainerColor = Color(0xFFFAFDFC)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("leave_to_date_input")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Duration",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (durationDays == 1) "1 Day" else "$durationDays Days",
                            color = HrxTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Reason",
                            color = HrxTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = state.leaveReason,
                            onValueChange = { onUpdateForm(null, null, null, it) },
                            placeholder = { Text("Enter reason for leave...") },
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HrxPrimaryTeal,
                                unfocusedBorderColor = HrxInputBorder,
                                focusedContainerColor = Color(0xFFFAFDFC),
                                unfocusedContainerColor = Color(0xFFFAFDFC)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("leave_reason_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    HrxPrimaryPillButton(
                        text = if (state.isLoading) "Submitting to Server..." else "Submit Leave Request",
                        onClick = onSubmitLeave,
                        testTag = "submit_leave_request_button"
                    )
                }
            }

            // Real Recent Leaves Card (`GET /getLeaveRequests`)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "My Leave History (GET /getLeaveRequests)",
                        color = HrxTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val leaveHistory = state.requests.filter { it.category == RequestCategory.LEAVE }
                    if (leaveHistory.isNotEmpty()) {
                        leaveHistory.forEach { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = req.subtitle,
                                        color = HrxTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = req.title,
                                        color = HrxTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                HrxStatusPill(status = req.status)
                            }
                        }
                    } else {
                        Text(
                            text = "No leave requests returned from GET /getLeaveRequests yet.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaveBalanceDotRow(
    dotColor: Color,
    label: String,
    valueText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = HrxTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = valueText,
            color = HrxTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Screen 9 in Figma: My Requests (`GET /getLeaveRequests`, `GET /expense/getExpenseRequests`, `GET /loan-requests`, `GET /document-requests`)
 */
@Composable
fun MyRequestsScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onSelectFilter: (RequestCategory) -> Unit,
    onCreateNewLeave: () -> Unit
) {
    val filteredList = remember(state.requests, state.selectedRequestFilter) {
        if (state.selectedRequestFilter == RequestCategory.ALL) {
            state.requests
        } else {
            state.requests.filter { it.category == state.selectedRequestFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("my_requests_screen")
    ) {
        HrxTopBar(
            title = "My Requests (${state.requests.size})",
            onBackClick = onBack,
            trailingContent = {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = "New Request",
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onCreateNewLeave() }
                        .padding(4.dp)
                        .testTag("new_request_top_button")
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = HrxCardWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RequestCategory.entries.forEach { cat ->
                        val selected = state.selectedRequestFilter == cat
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) HrxButtonTeal else Color.Transparent)
                                .clickable { onSelectFilter(cat) }
                                .testTag("request_filter_${cat.name.lowercase()}")
                        ) {
                            Text(
                                text = cat.label,
                                color = if (selected) Color.White else HrxTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No requests returned from HRX server for this category.",
                        color = HrxTextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                    )
                }
            }

            filteredList.forEach { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = HrxSoftMintBg,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    color = HrxTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                HrxStatusPill(status = item.status)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.subtitle,
                                    color = HrxTextSecondary,
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Details",
                                    tint = HrxTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
