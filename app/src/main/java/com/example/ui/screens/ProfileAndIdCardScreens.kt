package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HrxBrandLogo
import com.example.ui.components.HrxEmployeeAvatar
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxSilkWaveBackground
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxAccentMint
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintBg
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.viewmodel.HrxUiState

/**
 * Screen 10 in Figma: My ID Card (Populated from `GET /account/me`)
 */
@Composable
fun MyIdCardScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onDownloadIdCard: () -> Unit,
    onOpenQrWebSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("my_id_card_screen")
    ) {
        HrxTopBar(
            title = "My ID Card",
            onBackClick = onBack,
            trailingContent = {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan Web QR",
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { onOpenQrWebSignIn() }
                        .padding(5.dp)
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("digital_id_card_badge")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                        ) {
                            HrxSilkWaveBackground(
                                modifier = Modifier.fillMaxSize(),
                                darkMode = false
                            )
                            HrxBrandLogo(
                                fontSize = 30.sp,
                                showSubtitle = true,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 20.dp, top = 16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .offset(y = (-52).dp)
                                .size(108.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(4.dp)
                        ) {
                            HrxEmployeeAvatar(
                                size = 100.dp,
                                profilePictureUrl = state.profilePictureUrl,
                                userName = state.userName
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset(y = (-36).dp)
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = state.userName.ifBlank { state.employeeCodeOrEmail },
                                color = HrxTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.employeeCode.ifBlank { state.userId },
                                color = HrxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (state.designation.isNotBlank()) {
                                Text(
                                    text = state.designation,
                                    color = HrxTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (state.fullDepartmentName.isNotBlank()) {
                                Text(
                                    text = state.fullDepartmentName,
                                    color = HrxTextSecondary,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(124.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.dp, HrxBorderLight, RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                HrxQrCodeCanvas(modifier = Modifier.fillMaxSize())
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val p = Path().apply {
                                moveTo(w * 0.35f, h)
                                cubicTo(w * 0.58f, 0f, w * 0.82f, h * 0.2f, w, 0f)
                                lineTo(w, h)
                                close()
                            }
                            drawPath(
                                path = p,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(HrxAccentMint.copy(alpha = 0.35f), HrxPrimaryTeal)
                                )
                            )
                        }
                    }
                }
            }

            HrxPrimaryPillButton(
                text = "↓  Download ID Card",
                onClick = onDownloadIdCard,
                testTag = "download_id_card_button"
            )
        }
    }
}

@Composable
private fun HrxQrCodeCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val grid = 21
        val cell = size.width / grid
        val black = Color(0xFF111827)

        fun drawFinderPattern(startCol: Int, startRow: Int) {
            drawRect(
                color = black,
                topLeft = Offset(startCol * cell, startRow * cell),
                size = Size(7 * cell, 7 * cell)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset((startCol + 1) * cell, (startRow + 1) * cell),
                size = Size(5 * cell, 5 * cell)
            )
            drawRect(
                color = black,
                topLeft = Offset((startCol + 2) * cell, (startRow + 2) * cell),
                size = Size(3 * cell, 3 * cell)
            )
        }

        drawFinderPattern(0, 0)
        drawFinderPattern(grid - 7, 0)
        drawFinderPattern(0, grid - 7)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inFinder = (r < 8 && c < 8) || (r < 8 && c >= grid - 8) || (r >= grid - 8 && c < 8)
                if (!inFinder) {
                    val bit = ((r * 31 + c * 17 + r * c) % 7) in listOf(0, 2, 5)
                    if (bit) {
                        drawRect(
                            color = black,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.92f, cell * 0.92f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 11 in Figma: My Profile (Populated from `GET /account/me` + `POST /account/updateProfile`)
 */
@Composable
fun MyProfileScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onOpenIdCard: () -> Unit,
    onOpenBiometricSetup: () -> Unit = {},
    onOpenQrWebSignIn: () -> Unit = {},
    onLockWorkspace: () -> Unit = {},
    onUpdateProfile: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedSection by remember { mutableStateOf("Employee Details") }
    var editPhone by remember(state.phone) { mutableStateOf(state.phone) }
    var editAddress by remember(state.currentAddress) { mutableStateOf(state.currentAddress) }
    var editEmergencyName by remember(state.emergencyContactName) { mutableStateOf(state.emergencyContactName) }
    var editEmergencyPhone by remember(state.emergencyContactPhone) { mutableStateOf(state.emergencyContactPhone) }

    val profileMenuRows = listOf(
        Triple("Employee Details", Icons.Default.PersonOutline, "profile_row_employee_details"),
        Triple("Contact Information", Icons.Default.ContactMail, "profile_row_contact_info"),
        Triple("Documents", Icons.Default.Description, "profile_row_documents"),
        Triple("Bank & Payroll Details", Icons.Default.AccountBalance, "profile_row_bank_payroll"),
        Triple("Emergency Contacts", Icons.Default.ContactEmergency, "profile_row_emergency_contacts"),
        Triple("Biometric & Login MPIN", Icons.Default.LockReset, "profile_row_change_password"),
        Triple("Scan QR to Login Web", Icons.Default.QrCodeScanner, "profile_row_qr_web_login")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("my_profile_screen")
    ) {
        HrxTopBar(
            title = "My Profile",
            onBackClick = onBack,
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = "Open ID Card",
                        tint = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onOpenIdCard() }
                            .padding(5.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Sign Out",
                        tint = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onLogout() }
                            .padding(5.dp)
                            .testTag("logout_button")
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HrxEmployeeAvatar(
                        size = 96.dp,
                        showCameraBadge = true,
                        profilePictureUrl = state.profilePictureUrl,
                        userName = state.userName,
                        onClick = { onOpenIdCard() }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = state.userName.ifBlank { state.employeeCodeOrEmail },
                        color = HrxTextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val roleSubtitle = listOfNotNull(
                        state.employeeCode.takeIf { it.isNotBlank() },
                        state.designation.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    Text(
                        text = roleSubtitle.ifBlank { state.email },
                        color = HrxTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.6f))

                    profileMenuRows.forEach { (title, icon, tag) ->
                        val isSelected = selectedSection == title
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) HrxSoftMintBg.copy(alpha = 0.45f) else Color.Transparent)
                                .clickable {
                                    if (title == "Scan QR to Login Web") {
                                        onOpenQrWebSignIn()
                                    } else {
                                        selectedSection = title
                                    }
                                }
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .testTag(tag),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = title,
                                    color = HrxTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = HrxTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(color = HrxBorderLight.copy(alpha = 0.6f))
                    }
                }
            }

            // Live Profile Section Details from `/account/me`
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
                        text = "$selectedSection (Live from GET /account/me)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = HrxDarkTeal
                    )
                    when (selectedSection) {
                        "Employee Details" -> {
                            ProfileKeyValRow("Employee Code", state.employeeCode.ifBlank { "--" })
                            ProfileKeyValRow("Department", state.fullDepartmentName.ifBlank { "--" })
                            ProfileKeyValRow("Designation", state.designation.ifBlank { "--" })
                            ProfileKeyValRow("Reporting Manager", state.managerName.ifBlank { "--" })
                            ProfileKeyValRow("Employment Type", state.employmentType.ifBlank { "--" })
                            ProfileKeyValRow("Joined Date", state.joinedDate.ifBlank { "--" })
                            ProfileKeyValRow("Work Location", state.locationName.ifBlank { "--" })
                        }
                        "Contact Information" -> {
                            ProfileKeyValRow("Email", state.email.ifBlank { "--" })
                            ProfileKeyValRow("Blood Group", state.bloodGroup.ifBlank { "--" })
                            androidx.compose.material3.OutlinedTextField(
                                value = editPhone,
                                onValueChange = { editPhone = it },
                                label = { Text("Mobile Number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            androidx.compose.material3.OutlinedTextField(
                                value = editAddress,
                                onValueChange = { editAddress = it },
                                label = { Text("Current Address") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HrxPrimaryPillButton(
                                text = "Save Contact Info (POST /account/updateProfile)",
                                onClick = {
                                    onUpdateProfile(
                                        editPhone,
                                        editAddress,
                                        editEmergencyName,
                                        editEmergencyPhone
                                    )
                                },
                                testTag = "save_profile_contact_button"
                            )
                        }
                        "Documents" -> {
                            ProfileKeyValRow("Assigned HR Policies", "${state.policies.size} records from /hr-policies")
                            ProfileKeyValRow("Assigned Assets", "${state.assets.size} records from /my-assets")
                            val setupTasks = state.approvals.count { it.approvalKind == "setup_task" }
                            ProfileKeyValRow("Onboarding Tasks", "$setupTasks records from /employee-setup-tasks/pending")
                        }
                        "Bank & Payroll Details" -> {
                            ProfileKeyValRow("Bank Name", state.bankName.ifBlank { "--" })
                            ProfileKeyValRow("Account Number", state.bankAccountNumber.ifBlank { "--" })
                            ProfileKeyValRow("IFSC Code", state.bankIfsc.ifBlank { "--" })
                        }
                        "Emergency Contacts" -> {
                            ProfileKeyValRow("Relationship", state.emergencyContactRelation.ifBlank { "--" })
                            androidx.compose.material3.OutlinedTextField(
                                value = editEmergencyName,
                                onValueChange = { editEmergencyName = it },
                                label = { Text("Emergency Contact Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            androidx.compose.material3.OutlinedTextField(
                                value = editEmergencyPhone,
                                onValueChange = { editEmergencyPhone = it },
                                label = { Text("Emergency Contact Phone") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HrxPrimaryPillButton(
                                text = "Save Emergency Contact (POST /account/updateProfile)",
                                onClick = {
                                    onUpdateProfile(
                                        editPhone,
                                        editAddress,
                                        editEmergencyName,
                                        editEmergencyPhone
                                    )
                                },
                                testTag = "save_profile_emergency_button"
                            )
                        }
                        "Biometric & Login MPIN" -> {
                            ProfileKeyValRow("Biometric Keystore Enrolled", if (state.biometricEnrolled) "Enabled" else "Not Enrolled")
                            ProfileKeyValRow("6-Digit Login MPIN", if (state.savedMpin.length == 6) "Configured (••••••)" else "Not Set")
                            ProfileKeyValRow("Idle Session Lock Timeout", "${state.idleTimeoutMinutes} Minutes")
                            ProfileKeyValRow("Active Server", state.apiBaseUrl)
                            HrxPrimaryPillButton(
                                text = "Configure Biometric & Login MPIN   →",
                                onClick = onOpenBiometricSetup,
                                testTag = "profile_open_biometric_setup_button"
                            )
                            HrxPrimaryPillButton(
                                text = "Scan QR to Login on Web   →",
                                onClick = onOpenQrWebSignIn,
                                testTag = "profile_open_qr_web_login_button"
                            )
                            HrxPrimaryPillButton(
                                text = "Lock Session Now (Test Lock Screen)",
                                onClick = onLockWorkspace,
                                testTag = "profile_lock_workspace_button"
                            )
                            HrxPrimaryPillButton(
                                text = "Sign Out of HRX Session",
                                onClick = onLogout,
                                testTag = "profile_sign_out_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileKeyValRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = HrxTextSecondary, fontSize = 13.sp)
        Text(
            text = value,
            color = HrxTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}
