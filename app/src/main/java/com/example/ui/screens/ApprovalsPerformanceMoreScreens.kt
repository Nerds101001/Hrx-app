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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HrxScreen
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxButtonTeal
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDangerBg
import com.example.ui.theme.HrxDangerText
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxInfoBg
import com.example.ui.theme.HrxInfoText
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintBg
import com.example.ui.theme.HrxSuccessBg
import com.example.ui.theme.HrxSuccessText
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.theme.HrxWarningBg
import com.example.ui.theme.HrxWarningText
import com.example.ui.viewmodel.HrxUiState

/**
 * Screen 12 in Figma: Approvals (Manager / HR)
 */
@Composable
fun ApprovalsScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onToggleTab: (Boolean) -> Unit,
    onDecideApproval: (String, Boolean) -> Unit
) {
    var expandedId by remember { mutableStateOf<String?>(null) }
    val pendingCount = state.approvals.count { !it.isProcessed }
    val visibleItems = state.approvals.filter { it.isProcessed == state.showProcessedApprovals }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("approvals_screen")
    ) {
        HrxTopBar(title = "Approvals", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented Pill: Pending (5) | Processed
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
                        .padding(4.dp)
                ) {
                    val isPendingTab = !state.showProcessedApprovals
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (isPendingTab) HrxButtonTeal else Color.Transparent)
                            .clickable { onToggleTab(false) }
                            .testTag("approvals_tab_pending")
                    ) {
                        Text(
                            text = "Pending ($pendingCount)",
                            color = if (isPendingTab) Color.White else HrxTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (!isPendingTab) HrxButtonTeal else Color.Transparent)
                            .clickable { onToggleTab(true) }
                            .testTag("approvals_tab_processed")
                    ) {
                        Text(
                            text = "Processed",
                            color = if (!isPendingTab) Color.White else HrxTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (visibleItems.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (state.showProcessedApprovals) {
                            "Tap any pending item to approve or reject it."
                        } else {
                            "All pending approvals have been processed!"
                        },
                        color = HrxTextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                    )
                }
            }

            visibleItems.forEach { item ->
                val (circleBg, iconTint, iconVec) = when (item.iconCategory) {
                    "leave" -> Triple(Color(0xFFFEE2E2), Color(0xFFEF4444), Icons.Default.PersonOutline)
                    "attendance" -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), Icons.Default.CalendarMonth)
                    "travel" -> Triple(Color(0xFFE0F2FE), Color(0xFF2563EB), Icons.Default.Description)
                    "expense" -> Triple(Color(0xFFFEF9C3), Color(0xFFCA8A04), Icons.Default.ReceiptLong)
                    else -> Triple(Color(0xFFDCFCE7), Color(0xFF16A34A), Icons.Default.CalendarMonth)
                }

                val isExpanded = expandedId == item.id

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                    border = BorderStroke(1.dp, HrxBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { expandedId = if (isExpanded) null else item.id }
                        .testTag("approval_card_${item.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = circleBg,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = iconVec,
                                        contentDescription = item.typeTitle,
                                        tint = iconTint,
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
                                        text = item.typeTitle,
                                        color = HrxTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.decision ?: item.timeAgo,
                                        color = if (item.decision == "Approved") HrxSuccessText else HrxTextMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.employeeAndSummary,
                                    color = HrxTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (!item.isProcessed && isExpanded) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onDecideApproval(item.id, false) },
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, HrxDangerText),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("reject_${item.id}")
                                ) {
                                    Text("Reject", color = HrxDangerText, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onDecideApproval(item.id, true) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = HrxButtonTeal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("approve_${item.id}")
                                ) {
                                    Text("Approve", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 13 in Figma: My Performance (KPI / KRA)
 */
@Composable
fun MyPerformanceScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onUpdateKra: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("my_performance_screen")
    ) {
        HrxTopBar(title = "My Performance", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quarter Selector Pill ("This Quarter (Oct – Dec 2026) v")
            Card(
                shape = RoundedCornerShape(50),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.selectedQuarter,
                        color = HrxTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select Quarter",
                        tint = HrxTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Gauge + Stat Cards Container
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Semi-Circular Gauge Arch (86% KPI Achievement)
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .width(220.dp)
                            .height(125.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 14.dp.toPx()
                            val arcSize = Size(size.width - strokeW, (size.height - strokeW / 2f) * 1.85f)
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)

                            // Background Track Arc
                            drawArc(
                                color = Color(0xFFE2ECEA),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )

                            // Active Teal Progress Arc
                            val sweep = 180f * (state.kpiAchievementPercent / 100f)
                            drawArc(
                                color = HrxPrimaryTeal,
                                startAngle = 180f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Text(
                                text = "${state.kpiAchievementPercent}%",
                                color = HrxTextPrimary,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "KPI Achievement",
                                color = HrxTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Two Inner Stat Cards: 8 / 10 Goals Completed | 92% Productivity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF7FAF9),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HrxBorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "${state.goalsCompleted} / ${state.totalGoals}",
                                    color = HrxTextPrimary,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Goals Completed",
                                    color = HrxTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFFF7FAF9),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HrxBorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "${state.productivityPercent}%",
                                    color = HrxTextPrimary,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Productivity",
                                    color = HrxTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // KRA Progress Card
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
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "KRA & Task Progress (GET /kpi/my · /task · /task-management)",
                        color = HrxTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (state.kraItems.isEmpty()) {
                        Text(
                            text = "No KPI entries or assigned tasks returned from server.",
                            color = HrxTextSecondary,
                            fontSize = 13.sp
                        )
                    } else {
                        state.kraItems.forEach { kra ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val next = if (kra.progressPercent >= 100) 100 else (kra.progressPercent + 10).coerceAtMost(100)
                                        onUpdateKra(kra.id, next)
                                    }
                                    .testTag("kra_row_${kra.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = kra.title,
                                        color = HrxTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${kra.progressPercent}%",
                                        color = HrxTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Rounded Progress Track
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFFE3ECEA))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((kra.progressPercent / 100f).coerceIn(0f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(HrxPrimaryTeal)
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

/**
 * Screen 14 in Figma: More (Enterprise Modules Hub)
 */
@Composable
fun MoreModulesScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onNavigateModule: (HrxScreen) -> Unit,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("more_modules_screen")
    ) {
        HrxTopBar(title = "More", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Exact 2x4 Grid from Figma Screenshot:
            // Row 1: Expenses | Travel & TA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoreModuleGridTile(
                    icon = Icons.Default.ReceiptLong,
                    title = "Expenses",
                    onClick = { onNavigateModule(HrxScreen.EXPENSES_PAYROLL) },
                    testTag = "more_tile_expenses",
                    modifier = Modifier.weight(1f)
                )
                MoreModuleGridTile(
                    icon = Icons.Default.FlightTakeoff,
                    title = "Travel & TA",
                    onClick = { onNavigateModule(HrxScreen.TRAVEL_CLAIMS) },
                    testTag = "more_tile_travel",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Assets | Training
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoreModuleGridTile(
                    icon = Icons.Default.LaptopMac,
                    title = "Assets",
                    onClick = { onNavigateModule(HrxScreen.MY_ASSETS_UNIFORMS) },
                    testTag = "more_tile_assets",
                    modifier = Modifier.weight(1f)
                )
                MoreModuleGridTile(
                    icon = Icons.Default.School,
                    title = "Training",
                    onClick = { onNavigateModule(HrxScreen.TRAINING_LIBRARY) },
                    testTag = "more_tile_training",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: Announcements | Policies
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoreModuleGridTile(
                    icon = Icons.Default.Campaign,
                    title = "Announcements",
                    onClick = { onNavigateModule(HrxScreen.ANNOUNCEMENTS_CONNECT) },
                    testTag = "more_tile_announcements",
                    modifier = Modifier.weight(1f)
                )
                MoreModuleGridTile(
                    icon = Icons.Default.MenuBook,
                    title = "Policies",
                    onClick = { onNavigateModule(HrxScreen.POLICIES_CAREER) },
                    testTag = "more_tile_policies",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 4: Help & Support | Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoreModuleGridTile(
                    icon = Icons.Default.HeadsetMic,
                    title = "Help & Support",
                    onClick = { onNavigateModule(HrxScreen.EMERGENCY_SOS) },
                    testTag = "more_tile_help_support",
                    modifier = Modifier.weight(1f)
                )
                MoreModuleGridTile(
                    icon = Icons.Default.Settings,
                    title = "Settings",
                    onClick = { onNavigateModule(HrxScreen.ADMIN_MASTER_DATA) },
                    testTag = "more_tile_settings",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 5: Logistics & Work Orders | QR Web Sign-In
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoreModuleGridTile(
                    icon = Icons.Default.Inventory2,
                    title = "Logistics & ERP",
                    onClick = { onNavigateModule(HrxScreen.WORK_ORDERS_ERP) },
                    testTag = "more_tile_logistics",
                    modifier = Modifier.weight(1f)
                )
                MoreModuleGridTile(
                    icon = Icons.Default.QrCodeScanner,
                    title = "QR Web Login",
                    onClick = { onNavigateModule(HrxScreen.QR_WEB_LOGIN) },
                    testTag = "more_tile_qr_login",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "HRX v1.0.0",
                color = HrxTextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MoreModuleGridTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
        border = BorderStroke(1.dp, HrxBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = HrxPrimaryTeal,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = HrxTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
