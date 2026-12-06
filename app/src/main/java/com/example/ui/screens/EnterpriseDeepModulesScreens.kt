package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BadgeStatus
import com.example.data.parser.HrxDateParser
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxStatusPill
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDangerBg
import com.example.ui.theme.HrxDangerDot
import com.example.ui.theme.HrxDangerText
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.viewmodel.HrxUiState

/**
 * 05 Expense Claims Screen (`GET /expense/getExpenseRequests`, `GET /expense/getExpenseTypes`, `POST /expense/createExpenseRequest`)
 */
@Composable
fun ExpensesAndPayrollScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onSubmitExpense: (String, String, String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var expCategory by remember(state.expenseTypes) {
        mutableStateOf(state.expenseTypes.firstOrNull() ?: "Conveyance")
    }
    var expPurpose by remember { mutableStateOf("") }
    var expDate by remember { mutableStateOf(state.leaveFromDate) }
    var expAmount by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Expense Claims", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "My Claims (GET /expense/getExpenseRequests)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    if (state.expenses.isEmpty()) {
                        Text(
                            text = "No expense claims found on server.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                    } else {
                        state.expenses.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.title} (${item.code})",
                                        color = HrxTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${item.date} · ${item.category} · ${item.amount}",
                                        color = HrxTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                HrxStatusPill(status = item.status)
                            }
                            HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            // Create New Expense Claim Card (`POST /expense/createExpenseRequest`)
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
                        text = "＋ Create Expense Claim (POST /expense/createExpenseRequest)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxPrimaryTeal
                    )
                    if (state.expenseTypes.isNotEmpty()) {
                        Text(
                            text = "Server Expense Types (GET /expense/getExpenseTypes):",
                            fontSize = 12.sp,
                            color = HrxTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.expenseTypes.take(4).forEach { typeLabel ->
                                val isSel = expCategory.equals(typeLabel, ignoreCase = true)
                                Surface(
                                    color = if (isSel) HrxPrimaryTeal else HrxPageSurface,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (isSel) HrxPrimaryTeal else HrxBorderLight),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { expCategory = typeLabel }
                                ) {
                                    Text(
                                        text = typeLabel,
                                        color = if (isSel) Color.White else HrxTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = expCategory,
                        onValueChange = { expCategory = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expPurpose,
                        onValueChange = { expPurpose = it },
                        label = { Text("Merchant / Purpose") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = expDate,
                            onValueChange = { expDate = it },
                            label = { Text("Expense Date") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = expAmount,
                            onValueChange = { expAmount = it },
                            label = { Text("Amount (₹)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HrxPrimaryPillButton(
                        text = "Submit Expense Claim to Server",
                        onClick = { onSubmitExpense(expCategory, expPurpose, expDate, expAmount) },
                        testTag = "submit_expense_claim_button"
                    )
                }
            }
        }
    }
}

/**
 * 05 Travel Claims Screen (`GET /travel-claims`)
 */
@Composable
fun TravelClaimsScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Travel & TA Claims", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "My Travel Claims (GET /travel-claims)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    if (state.travelClaims.isEmpty()) {
                        Text(
                            text = "No travel claims returned from server.",
                            fontSize = 13.sp,
                            color = HrxTextSecondary
                        )
                    } else {
                        state.travelClaims.forEach { tc ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(tc.routeTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HrxTextPrimary)
                                    Text(tc.totalAmount, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HrxPrimaryTeal)
                                }
                                Text("${tc.dateRange} · ${tc.status}", fontSize = 12.sp, color = HrxTextSecondary)
                            }
                            HorizontalDivider(color = HrxBorderLight)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 08 Assets, Maintenance & Uniforms Screen (`GET /my-assets`, `POST /my-assets/{id}/request-maintenance`)
 */
@Composable
fun AssetsAndUniformsScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onSubmitRepair: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedAssetId by remember(state.assets) {
        mutableStateOf(state.assets.firstOrNull()?.id ?: "")
    }
    var issueText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "My Assets & Maintenance", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.assets.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No issued assets returned from GET /my-assets.",
                        color = HrxTextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                state.assets.forEach { asset ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(
                            width = if (selectedAssetId == asset.id) 1.5.dp else 1.dp,
                            color = if (selectedAssetId == asset.id) HrxPrimaryTeal else HrxBorderLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAssetId = asset.id }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${asset.name} (${asset.tag})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HrxTextPrimary
                                )
                                HrxStatusPill(status = BadgeStatus.APPROVED)
                            }
                            if (asset.specs.isNotBlank()) {
                                Text(text = asset.specs, fontSize = 13.sp, color = HrxTextSecondary)
                            }
                            Text(
                                text = "Serial: ${asset.serialNo.ifBlank { "--" }} · Assigned ${asset.assignedDate.ifBlank { "--" }}",
                                fontSize = 12.sp,
                                color = HrxTextMuted
                            )
                        }
                    }
                }
            }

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
                        text = "Report Maintenance (POST /my-assets/{id}/request-maintenance)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    OutlinedTextField(
                        value = selectedAssetId,
                        onValueChange = { selectedAssetId = it },
                        label = { Text("Asset ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = issueText,
                        onValueChange = { issueText = it },
                        label = { Text("Issue Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    HrxPrimaryPillButton(
                        text = "Submit Repair Request to Server",
                        onClick = { onSubmitRepair(selectedAssetId, issueText) },
                        testTag = "submit_asset_repair_button"
                    )
                }
            }
        }
    }
}

/**
 * 09 Training Modules & Digital Library Screen (`GET /training`, `GET /digital-library`)
 */
@Composable
fun TrainingAndLibraryScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onCompleteCourse: (String, String) -> Unit = { _, _ -> },
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Training & Digital Library", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Training & Digital Library (GET /training · /digital-library)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    if (state.courses.isEmpty()) {
                        Text(
                            text = "No training modules or digital library documents returned from server.",
                            fontSize = 13.sp,
                            color = HrxTextSecondary
                        )
                    } else {
                        state.courses.forEach { course ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onCompleteCourse(course.id, course.itemKind) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircleFilled,
                                        contentDescription = null,
                                        tint = HrxPrimaryTeal,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(course.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HrxTextPrimary)
                                        if (course.durationAndChapters.isNotBlank()) {
                                            Text(course.durationAndChapters, fontSize = 12.sp, color = HrxTextSecondary)
                                        }
                                    }
                                }
                                Text(
                                    text = course.status,
                                    color = HrxPrimaryTeal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 10 Announcements, Notifications, Birthdays & Org Hierarchy (`GET /announcements`, `GET /notification/getAll`, `GET /birthday/check`, `GET /org-hierarchy`)
 */
@Composable
fun AnnouncementsAndConnectScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Announcements & Connect", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.orgMembersList.isNotEmpty() || state.departmentsList.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Organization Hierarchy (/org-hierarchy · /departments/list)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = HrxPrimaryTeal
                        )
                        if (state.orgMembersList.isNotEmpty()) {
                            TravelRow("Org Members", state.orgMembersList.take(5).joinToString(", "))
                        }
                        if (state.departmentsList.isNotEmpty()) {
                            TravelRow("Departments", state.departmentsList.take(4).joinToString(", "))
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Announcements, Notifications & Birthdays (/announcements · /notification/getAll · /birthday/check)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    if (state.announcements.isEmpty()) {
                        Text(
                            text = "No announcements or notifications returned from server.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                    } else {
                        state.announcements.forEach { item ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HrxTextPrimary)
                                    Text(item.date.ifBlank { item.tag }, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HrxPrimaryTeal)
                                }
                                if (item.body.isNotBlank()) {
                                    Text(item.body, fontSize = 12.sp, color = HrxTextSecondary)
                                }
                            }
                            HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 04 HR Policies, Holidays & Lifecycle Screen (`GET /hr-policies`, `GET /holidays-mine`, `GET /employee-lifecycle/my-notices`)
 */
@Composable
fun PoliciesAndCareerScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onAcknowledgePolicy: (String) -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val setupTasksCount = state.approvals.count { it.approvalKind == "setup_task" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "HR Policies & Holidays", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("HR Policies & Lifecycle Notices (/hr-policies · /employee-lifecycle/my-notices)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HrxTextPrimary)
                    TravelRow("Pending Onboarding Setup Tasks (/employee-setup-tasks/pending)", "$setupTasksCount")
                    if (state.policies.isEmpty()) {
                        Text("No policies or lifecycle notices returned from server.", fontSize = 13.sp, color = HrxTextSecondary)
                    } else {
                        state.policies.forEach { pol ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onAcknowledgePolicy(pol.id) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pol.title, color = HrxTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(pol.statusOrType, color = HrxPrimaryTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Applicable Holidays (GET /holidays-mine)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HrxTextPrimary)
                    if (state.holidays.isEmpty()) {
                        Text("No holidays returned from server.", fontSize = 13.sp, color = HrxTextSecondary)
                    } else {
                        state.holidays.forEach { hol ->
                            TravelRow(hol.title, hol.subtitle)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 07 Logistics & Work Orders Screen (`GET /work-orders`)
 */
@Composable
fun WorkOrdersAndErpScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Work Orders (GET /work-orders)", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.workOrders.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No work orders returned from GET /work-orders (requires Admin/HR/Accounts role).",
                        color = HrxTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                state.workOrders.forEach { wo ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${wo.orderNo} · ${wo.customer}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HrxTextPrimary)
                                Text(wo.statusLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HrxPrimaryTeal)
                            }
                            Text(wo.productSpec, fontSize = 13.sp, color = HrxTextSecondary)
                            Text("Dispatched: ${wo.dispatchedKg} / ${wo.totalKg} kg · ${wo.transporter}", fontSize = 12.sp, color = HrxTextMuted)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 10 Emergency SOS & Section 6 Admin Master Data Screen (`POST /sos/sendSOS`, `GET /departments/list`, `GET /teams/list`)
 */
@Composable
fun EmergencySosAndAdminScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onTriggerSos: (Boolean) -> Unit,
    onToggleApiEnv: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val dtParams = remember { HrxDateParser.buildDataTablesQueryParams() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        HrxTopBar(title = "Safety SOS & Admin Master Data", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.5.dp, if (state.isSosActive) HrxDangerDot else HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (state.isSosActive) HrxDangerDot else HrxDangerBg,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .clickable { onTriggerSos(!state.isSosActive) }
                            .testTag("sos_trigger_circle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "SOS",
                                color = if (state.isSosActive) Color.White else HrxDangerText,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = if (state.isSosActive) "SOS Alert Sent to Server" else "Tap to Send SOS (POST /sos/sendSOS)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    Button(
                        onClick = { onTriggerSos(!state.isSosActive) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isSosActive) HrxPrimaryTeal else HrxDangerText
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (state.isSosActive) "Clear SOS State" else "Transmit SOS to Server",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Admin Master Data & Server Config",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxTextPrimary
                    )
                    TravelRow("Active Server", state.apiBaseUrl)
                    TravelRow("DataTables Params", "draw=${dtParams["draw"]}, length=${dtParams["length"]}")
                    TravelRow(
                        "Departments (/departments/list)",
                        if (state.departmentsList.isEmpty()) "0 loaded" else state.departmentsList.joinToString(", ")
                    )
                    TravelRow(
                        "Teams (/teams/list)",
                        if (state.teamsList.isEmpty()) "0 loaded" else state.teamsList.joinToString(", ")
                    )
                    HrxPrimaryPillButton(
                        text = if (state.isUsingLocalDevApi) "Switch to Production Server" else "Switch to Local Dev Server (8001)",
                        onClick = onToggleApiEnv,
                        testTag = "admin_switch_api_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun TravelRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = HrxTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = HrxTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
