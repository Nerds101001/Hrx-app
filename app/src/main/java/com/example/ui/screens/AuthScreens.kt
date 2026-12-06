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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LoginRole
import com.example.ui.components.HrxAutoFaceBiometricScanner
import com.example.ui.components.HrxBrandLogo
import com.example.ui.components.HrxEmployeeAvatar
import com.example.ui.components.HrxPrimaryPillButton
import com.example.ui.components.HrxQrCameraScannerCard
import com.example.ui.components.HrxSilkWaveBackground
import com.example.ui.components.HrxTopBar
import com.example.ui.theme.HrxAccentMint
import com.example.ui.theme.HrxBorderLight
import com.example.ui.theme.HrxBrightCyanMint
import com.example.ui.theme.HrxButtonTeal
import com.example.ui.theme.HrxCardWhite
import com.example.ui.theme.HrxDangerBg
import com.example.ui.theme.HrxDangerText
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxDeepTeal
import com.example.ui.theme.HrxHeaderTeal
import com.example.ui.theme.HrxInputBorder
import com.example.ui.theme.HrxPageSurface
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintBg
import com.example.ui.theme.HrxSuccessBg
import com.example.ui.theme.HrxSuccessText
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.viewmodel.HrxUiState
import com.example.ui.viewmodel.LockAuthMode

/**
 * Screen 1 in Figma: Splash Screen
 */
@Composable
fun SplashScreen(
    onContinueToLogin: () -> Unit,
    onContinueToHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onContinueToLogin() }
            .testTag("splash_screen")
    ) {
        HrxSilkWaveBackground(modifier = Modifier.fillMaxSize(), darkMode = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.32f))
            HrxBrandLogo(fontSize = 64.sp, showSubtitle = true)
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = "HRX",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Workforce  ·  Operations  ·  Performance",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(0.45f))
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HrxBrightCyanMint.copy(alpha = 0.45f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onContinueToLogin() }
                    .padding(bottom = 4.dp)
                    .testTag("splash_enter_workspace_button")
            ) {
                Text(
                    text = "Sign In to HRX Server →",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

/**
 * Screen 2 in Figma: Login Screen (Real Server Authentication via `POST /login`)
 */
@Composable
fun LoginScreen(
    state: HrxUiState,
    onRoleSelected: (LoginRole) -> Unit,
    onCredentialsChanged: (String?, String?, Boolean?) -> Unit,
    onSignInClick: () -> Unit,
    onBiometricClick: () -> Unit,
    onToggleApiEnv: () -> Unit,
    onCustomBaseUrlChange: (String) -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var showServerUrlEditor by remember { mutableStateOf(false) }
    var customUrlDraft by remember(state.apiBaseUrl) { mutableStateOf(state.apiBaseUrl) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
    ) {
        // Deep Emerald Top Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(HrxDarkTeal, HrxDeepTeal, HrxHeaderTeal)
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HrxBrandLogo(fontSize = 46.sp, showSubtitle = true)
            }
        }

        // Main overlapping white sheet matching Figma
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 135.dp)
        ) {
            Surface(
                color = HrxCardWhite,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome to HRX",
                        color = HrxTextPrimary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sign in to your enterprise workspace",
                        color = HrxTextSecondary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Segmented Toggle: Employee | Admin / HR
                    Surface(
                        color = Color(0xFFEEF3F2),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        ) {
                            LoginRole.entries.forEach { role ->
                                val selected = state.loginRole == role
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) HrxButtonTeal else Color.Transparent)
                                        .clickable { onRoleSelected(role) }
                                        .testTag("role_tab_${role.name.lowercase()}")
                                ) {
                                    Text(
                                        text = role.label,
                                        color = if (selected) Color.White else HrxTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Real Server Error Banner if authentication fails
                    if (!state.authErrorMessage.isNullOrBlank()) {
                        Surface(
                            color = HrxDangerBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HrxDangerText.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .testTag("login_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Authentication Error",
                                    tint = HrxDangerText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = state.authErrorMessage,
                                    color = HrxDangerText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Employee Code / Email Input
                    OutlinedTextField(
                        value = state.employeeCodeOrEmail,
                        onValueChange = { onCredentialsChanged(it, null, null) },
                        placeholder = { Text("Employee Code / Email", color = HrxTextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = "Employee Code or Email",
                                tint = HrxTextSecondary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HrxPrimaryTeal,
                            unfocusedBorderColor = HrxInputBorder,
                            focusedContainerColor = Color(0xFFFAFDFC),
                            unfocusedContainerColor = Color(0xFFFAFDFC)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password Input
                    OutlinedTextField(
                        value = state.passwordInput,
                        onValueChange = { onCredentialsChanged(null, it, null) },
                        placeholder = { Text("Password", color = HrxTextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password",
                                tint = HrxTextSecondary
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = HrxTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HrxPrimaryTeal,
                            unfocusedBorderColor = HrxInputBorder,
                            focusedContainerColor = Color(0xFFFAFDFC),
                            unfocusedContainerColor = Color(0xFFFAFDFC)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Remember me + Forgot Password?
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onCredentialsChanged(null, null, !state.rememberMe) }
                                .padding(vertical = 4.dp)
                                .testTag("remember_me_toggle")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (state.rememberMe) HrxPrimaryTeal else Color.Transparent)
                                    .border(
                                        1.5.dp,
                                        if (state.rememberMe) HrxPrimaryTeal else HrxInputBorder,
                                        RoundedCornerShape(5.dp)
                                    )
                            ) {
                                if (state.rememberMe) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Remember me",
                                color = HrxTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Forgot Password?",
                            color = HrxPrimaryTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onForgotPasswordClick() }
                                .padding(vertical = 4.dp)
                                .testTag("forgot_password_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Sign In -> Button or Loading Spinner
                    if (state.isLoading) {
                        Surface(
                            color = HrxButtonTeal,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Connecting to HRX Server...",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        HrxPrimaryPillButton(
                            text = "Sign In   →",
                            onClick = onSignInClick,
                            testTag = "sign_in_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    val isDeviceEnrolled = state.biometricEnrolled || state.savedMpin.length == 6
                    if (isDeviceEnrolled) {
                        // Returning user who has ALREADY logged in with Password & registered Biometric/MPIN
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onBiometricClick() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("use_biometric_login_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                HrxAccentMint.copy(alpha = 0.25f),
                                                HrxSoftMintBg
                                            )
                                        )
                                    )
                                    .border(1.5.dp, HrxAccentMint.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "Use Biometric or MPIN Login",
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (state.userName.isNotBlank()) {
                                    "Login with Biometric / MPIN (${state.userName})"
                                } else {
                                    "Login with Biometric / MPIN"
                                },
                                color = HrxPrimaryTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // First-time user: must sign in with Employee ID & Password first before registering Biometric/MPIN
                        Surface(
                            color = HrxSoftMintBg.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HrxBorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "First-time login requires Employee ID & Password. You will register Biometric & MPIN right after signing in.",
                                    color = HrxTextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Server Endpoint Selector (`https://hrx.hitechgroup.in/api/V1/` vs `http://localhost:8001/api/V1/` or custom)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = HrxSoftMintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onToggleApiEnv() }
                                .testTag("toggle_api_env_chip")
                        ) {
                            Text(
                                text = "Server: ${state.apiBaseUrl}",
                                color = HrxDarkTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            color = HrxSoftMintBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showServerUrlEditor = !showServerUrlEditor }
                                .testTag("edit_server_url_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dns,
                                    contentDescription = "Configure Server URL",
                                    tint = HrxDarkTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Edit URL",
                                    color = HrxDarkTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (showServerUrlEditor) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customUrlDraft,
                                onValueChange = { customUrlDraft = it },
                                label = { Text("HRX API Base URL") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onCustomBaseUrlChange(customUrlDraft)
                                    showServerUrlEditor = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HrxButtonTeal)
                            ) {
                                Text("Save", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * First-Login Step 2 of 2: OTP Account Verification Screen
 * Matches Figma `01 Access & security - Verification code` (`STEP 2 OF 2 · ACCOUNT VERIFICATION`)
 */
@Composable
fun OtpVerificationScreen(
    state: HrxUiState,
    onOtpChanged: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onBackToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("otp_verification_screen")
    ) {
        HrxTopBar(
            title = "Account Verification",
            onBackClick = onBackToLogin
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // User avatar preview + badge if profile picture already resolved
            if (state.userName.isNotBlank() || !state.profilePictureUrl.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(HrxSoftMintBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    HrxEmployeeAvatar(
                        size = 44.dp,
                        profilePictureUrl = state.profilePictureUrl,
                        userName = state.userName
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userName.ifBlank { state.employeeCodeOrEmail },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = HrxTextPrimary
                        )
                        Text(
                            text = "${state.employeeCode.ifBlank { "Authenticated" }} · First Login Security Verification",
                            fontSize = 12.sp,
                            color = HrxTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            Surface(
                color = HrxSoftMintBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "STEP 2 OF 2 · ACCOUNT VERIFICATION",
                    color = HrxDarkTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Enter 6-digit code",
                color = HrxTextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sent to ${state.otpDeliveryTarget.ifBlank { state.employeeCodeOrEmail }} · ${state.otpAttemptsRemaining} attempts left · valid for 10 mins",
                color = HrxTextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            if (!state.authErrorMessage.isNullOrBlank()) {
                Surface(
                    color = HrxDangerBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Text(
                        text = state.authErrorMessage,
                        color = HrxDangerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 6 OTP Digit Boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                for (i in 0 until 6) {
                    val char = state.otpCodeInput.getOrNull(i)?.toString() ?: ""
                    val isFocused = state.otpCodeInput.length == i
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = 46.dp, height = 54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (char.isNotEmpty()) HrxCardWhite else Color(0xFFF5F9F8))
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused || char.isNotEmpty()) HrxPrimaryTeal else HrxInputBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("otp_box_$i")
                    ) {
                        Text(
                            text = char,
                            color = HrxTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Resend + Change account row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Didn't get it? Resend code",
                    color = HrxPrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onResendClick() }
                        .padding(vertical = 4.dp)
                        .testTag("otp_resend_button")
                )
                Text(
                    text = "Change account",
                    color = HrxTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clickable { onBackToLogin() }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Built-in Numeric Keypad (matches Figma `01 Access & security - Verification code`)
            NumericPinKeypad(
                currentValue = state.otpCodeInput,
                maxDigits = 6,
                onValueChange = onOtpChanged
            )

            Spacer(modifier = Modifier.height(20.dp))

            HrxPrimaryPillButton(
                text = if (state.isLoading) "Verifying OTP Code..." else "Verify & Continue   →",
                onClick = onVerifyClick,
                testTag = "otp_verify_continue_button"
            )
        }
    }
}

/**
 * Biometric & 4-6 Digit MPIN Setup Screen
 * Calls `POST /auth/biometric/register` (saving `deviceSecret` encrypted in Android Keystore)
 * and `POST /auth/mpin/set` (requiring `currentPassword` and rejecting weak PINs like `0000`, `1234`).
 */
@Composable
fun BiometricMpinSetupScreen(
    state: HrxUiState,
    onSaveBiometricAndMpin: (String, String, Boolean) -> Unit,
    onDisableBiometric: () -> Unit,
    onDisableMpin: (String) -> Unit = {},
    onSkipOrBack: () -> Unit
) {
    var mpinDraft by remember(state.savedMpin) { mutableStateOf(state.savedMpin) }
    var currentPasswordInput by remember(state.passwordInput) { mutableStateOf(state.passwordInput) }
    var passwordVisible by remember { mutableStateOf(false) }
    var enableBiometricToggle by remember(state.biometricEnrolled) {
        mutableStateOf(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("biometric_mpin_setup_screen")
    ) {
        HrxTopBar(
            title = "Biometric & MPIN Security",
            onBackClick = onSkipOrBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Header Card with Real Profile Photo
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HrxEmployeeAvatar(
                        size = 64.dp,
                        profilePictureUrl = state.profilePictureUrl,
                        userName = state.userName
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userName.ifBlank { state.employeeCodeOrEmail },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HrxTextPrimary
                        )
                        Text(
                            text = "${state.employeeCode.ifBlank { "Employee" }} · ${state.designation.ifBlank { state.department }}",
                            fontSize = 13.sp,
                            color = HrxTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "28-Day Session · Idle Auto-Lock (10 mins) · QR Web Approval",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HrxPrimaryTeal
                        )
                    }
                }
            }

            // Card 1: Hardware-Backed Biometric Login (`POST /auth/biometric/register`)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = HrxSoftMintBg,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Biometric Login",
                                        tint = HrxPrimaryTeal,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Enable Biometric Login",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HrxTextPrimary
                                )
                                Text(
                                    text = "Fingerprint / Face ID via Android Keystore",
                                    fontSize = 12.sp,
                                    color = HrxTextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = enableBiometricToggle,
                            onCheckedChange = { enableBiometricToggle = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = HrxPrimaryTeal
                            ),
                            modifier = Modifier.testTag("biometric_enable_switch")
                        )
                    }

                    Text(
                        text = "Enrolls an Android Keystore ECDSA P-256 key & encrypted deviceSecret via POST /auth/biometric/register for one-tap challenge/verify sign-in.",
                        fontSize = 12.sp,
                        color = HrxTextSecondary,
                        lineHeight = 17.sp
                    )

                    if (state.biometricEnrolled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = HrxSuccessText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Biometric Enrolled on Device",
                                    color = HrxSuccessText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Disable on Server",
                                color = HrxDangerText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onDisableBiometric() }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }

            // Card 2: Create 4-6 Digit MPIN (`POST /auth/mpin/set` for QR Web Login & Idle Lock)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HrxSoftMintBg,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "Login MPIN",
                                    tint = HrxPrimaryTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.serverMpinSet || state.savedMpin.length in 4..6) {
                                    "Update 4–6 Digit MPIN"
                                } else {
                                    "Create 4–6 Digit MPIN"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            Text(
                                text = "Required for Web QR Approval (/auth/mpin/set) & 10-min Idle Lock. Avoid weak PINs (0000, 1234, 4321).",
                                fontSize = 11.sp,
                                color = HrxTextSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    if (state.serverMpinSet) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = HrxSuccessText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MPIN Registered on Server",
                                    color = HrxSuccessText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Disable MPIN",
                                color = HrxDangerText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onDisableMpin(currentPasswordInput) }
                                    .padding(4.dp)
                                    .testTag("disable_server_mpin_button")
                            )
                        }
                    }

                    // Current Account Password required by `POST /auth/mpin/set` and `POST /auth/mpin/disable`
                    OutlinedTextField(
                        value = currentPasswordInput,
                        onValueChange = { currentPasswordInput = it },
                        label = { Text("Current Account Password (for /auth/mpin/set)") },
                        placeholder = { Text("Enter your HRX password", color = HrxTextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Current Password",
                                tint = HrxTextSecondary
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = HrxTextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mpin_current_password_input")
                    )

                    // 6 MPIN Dots/Boxes (4 to 6 digits supported)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        for (i in 0 until 6) {
                            val char = mpinDraft.getOrNull(i)?.toString() ?: ""
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 44.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (char.isNotEmpty()) HrxSoftMintBg else Color(0xFFF5F9F8))
                                    .border(
                                        width = 1.5.dp,
                                        color = if (char.isNotEmpty()) HrxPrimaryTeal else HrxInputBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Text(
                                    text = if (char.isNotEmpty()) "●" else "",
                                    color = HrxDarkTeal,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    NumericPinKeypad(
                        currentValue = mpinDraft,
                        maxDigits = 6,
                        onValueChange = { mpinDraft = it }
                    )
                }
            }

            if (!state.authErrorMessage.isNullOrBlank()) {
                Surface(
                    color = HrxDangerBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.authErrorMessage,
                        color = HrxDangerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            HrxPrimaryPillButton(
                text = if (state.isLoading) "Saving Security Setup..." else "Enable Biometric & Save MPIN   →",
                onClick = { onSaveBiometricAndMpin(mpinDraft, currentPasswordInput, enableBiometricToggle) },
                testTag = "save_biometric_mpin_button"
            )

            Text(
                text = "Skip for now & Continue to Dashboard",
                color = HrxTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onSkipOrBack() }
                    .padding(vertical = 8.dp)
                    .testTag("skip_biometric_setup_button")
            )
        }
    }
}

/**
 * 10-Minute Idle Session Lock Screen
 * Shows the user's real profile photo (`state.profilePictureUrl`), name, employee ID,
 * and allows unlocking via Biometric, 6-Digit Login MPIN, or Password.
 */
@Composable
fun SessionLockScreen(
    state: HrxUiState,
    onSelectMode: (LockAuthMode) -> Unit,
    onUnlockMpin: (String) -> Unit,
    onUnlockBiometric: () -> Unit,
    onUnlockPassword: (String) -> Unit,
    onUsePasswordScreen: () -> Unit = {},
    onSwitchAccountLogout: () -> Unit,
    onCapturePortraitPhoto: (String) -> Unit = {}
) {
    var mpinInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(HrxDarkTeal, HrxDeepTeal, Color(0xFF042620))
                )
            )
            .testTag("session_lock_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Pill: Quick Biometric / MPIN Login & 10-Min Idle Lock
            Surface(
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HrxBrightCyanMint.copy(alpha = 0.35f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = HrxBrightCyanMint,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HRX QUICK SIGN-IN · BIOMETRIC & MPIN",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Prominent User Profile Photo on Lock Screen (Always shows real photo or studio portrait — never plain initials)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .border(2.5.dp, HrxBrightCyanMint, CircleShape)
                    .padding(4.dp)
            ) {
                HrxEmployeeAvatar(
                    size = 92.dp,
                    profilePictureUrl = state.profilePictureUrl,
                    userName = state.userName,
                    showCameraBadge = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = state.userName.ifBlank { state.employeeCodeOrEmail.ifBlank { "HRX Employee" } },
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = listOfNotNull(
                    state.employeeCode.takeIf { it.isNotBlank() },
                    state.designation.ifBlank { state.department }.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { state.email },
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3 Unlock Method Tabs: Biometric | Login MPIN | Password
            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    LockAuthMode.entries.forEach { mode ->
                        val selected = state.lockAuthMode == mode
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) HrxBrightCyanMint else Color.Transparent)
                                .clickable { onSelectMode(mode) }
                                .testTag("lock_mode_tab_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) HrxDarkTeal else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!state.authErrorMessage.isNullOrBlank()) {
                Surface(
                    color = HrxDangerBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Text(
                        text = state.authErrorMessage,
                        color = HrxDangerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // White Surface Card for Active Unlock Mode
            Surface(
                color = HrxCardWhite,
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (state.lockAuthMode) {
                        LockAuthMode.BIOMETRIC -> {
                            Text(
                                text = "Auto Face ID & Biometric Scan",
                                color = HrxTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Front camera active — automatically detecting your face to unlock without waiting",
                                color = HrxTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            // Live Front Camera Face Detection (automatically scans 0% -> 100% and unlocks immediately)
                            HrxAutoFaceBiometricScanner(
                                isLoading = state.isLoading,
                                darkTheme = false,
                                capturePortraitIfMissing = state.profilePictureUrl.isNullOrBlank(),
                                onPortraitFrameCaptured = onCapturePortraitPhoto,
                                onAutoFaceVerified = onUnlockBiometric
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            HrxPrimaryPillButton(
                                text = if (state.isLoading) "Verifying Biometric Challenge..." else "Authenticate Immediately   →",
                                onClick = onUnlockBiometric,
                                testTag = "lock_biometric_confirm_button"
                            )
                        }

                        LockAuthMode.MPIN -> {
                            Text(
                                text = "Enter 6-Digit Login MPIN",
                                color = HrxTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enter your personal 6-digit security MPIN to resume",
                                color = HrxTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                for (i in 0 until 6) {
                                    val filled = i < mpinInput.length
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(width = 42.dp, height = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (filled) HrxSoftMintBg else Color(0xFFF5F9F8))
                                            .border(
                                                1.5.dp,
                                                if (filled) HrxPrimaryTeal else HrxInputBorder,
                                                RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Text(
                                            text = if (filled) "●" else "",
                                            color = HrxDarkTeal,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            NumericPinKeypad(
                                currentValue = mpinInput,
                                maxDigits = 6,
                                onValueChange = { newPin ->
                                    mpinInput = newPin
                                    if (newPin.length == 6) {
                                        onUnlockMpin(newPin)
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            HrxPrimaryPillButton(
                                text = "Unlock with MPIN   →",
                                onClick = { onUnlockMpin(mpinInput) },
                                testTag = "lock_mpin_unlock_button"
                            )
                        }

                        LockAuthMode.PASSWORD -> {
                            Text(
                                text = "Unlock with Account Password",
                                color = HrxTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Verifies your password directly with HRX Server",
                                color = HrxTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                placeholder = { Text("Enter HRX Password", color = HrxTextMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = HrxTextSecondary
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password",
                                            tint = HrxTextSecondary
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lock_password_input")
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            HrxPrimaryPillButton(
                                text = if (state.isLoading) "Verifying Password..." else "Unlock Workspace   →",
                                onClick = { onUnlockPassword(passwordInput) },
                                testTag = "lock_password_unlock_button"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Use Password Login Screen Instead",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onUsePasswordScreen() }
                    .padding(vertical = 6.dp)
                    .testTag("lock_use_password_screen_button")
            )

            Text(
                text = "Not ${state.userName.ifBlank { "you" }}? Unlink Device & Switch Account",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onSwitchAccountLogout() }
                    .padding(vertical = 6.dp)
                    .testTag("lock_switch_account_button")
            )
        }
    }
}

@Composable
private fun NumericPinKeypad(
    currentValue: String,
    maxDigits: Int,
    onValueChange: (String) -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("CLR", "0", "DEL")
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowKeys.forEach { key ->
                    Surface(
                        color = Color(0xFFF2F7F6),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HrxBorderLight),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                when (key) {
                                    "CLR" -> onValueChange("")
                                    "DEL" -> if (currentValue.isNotEmpty()) {
                                        onValueChange(currentValue.dropLast(1))
                                    }
                                    else -> if (currentValue.length < maxDigits) {
                                        onValueChange(currentValue + key)
                                    }
                                }
                            }
                            .testTag("keypad_key_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Backspace",
                                    tint = HrxTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = key,
                                    color = if (key == "CLR") HrxTextSecondary else HrxTextPrimary,
                                    fontSize = if (key == "CLR") 13.sp else 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 3 in Figma: Biometric Authentication Screen
 * Calls real `/auth/biometric/challenge` and `/auth/biometric/verify` on the HRX server.
 */
@Composable
fun BiometricAuthScreen(
    state: HrxUiState,
    onAuthenticateSuccess: () -> Unit,
    onUsePasswordInstead: () -> Unit,
    onCapturePortraitPhoto: (String) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF042B25), Color(0xFF07453C), Color(0xFF042A24))
                )
            )
            .testTag("biometric_auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Prominent Profile Photo at top of Biometric Auth Screen
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(2.dp, HrxBrightCyanMint, CircleShape)
                    .padding(3.dp)
            ) {
                HrxEmployeeAvatar(
                    size = 78.dp,
                    profilePictureUrl = state.profilePictureUrl,
                    userName = state.userName
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.userName.ifBlank { state.employeeCodeOrEmail.ifBlank { "HRX Employee" } },
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = listOfNotNull(
                    state.employeeCode.takeIf { it.isNotBlank() },
                    state.designation.ifBlank { state.department }.takeIf { it.isNotBlank() }
                ).joinToString(" · "),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Automatic Live Front-Camera Face Detection (no button click required)
            HrxAutoFaceBiometricScanner(
                isLoading = state.isLoading,
                darkTheme = true,
                capturePortraitIfMissing = state.profilePictureUrl.isNullOrBlank(),
                onPortraitFrameCaptured = onCapturePortraitPhoto,
                onAutoFaceVerified = onAuthenticateSuccess
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Auto Face ID & Biometric Login",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Camera is automatically scanning your face to verify\nyour hardware-backed HRX session",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )

            if (!state.authErrorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = HrxDangerBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.authErrorMessage,
                        color = HrxDangerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Two Circular Action Buttons: Face ID & Fingerprint
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.5.dp, HrxBrightCyanMint.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !state.isLoading) { onAuthenticateSuccess() }
                        .testTag("biometric_face_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = "Face ID Login",
                            tint = HrxBrightCyanMint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.5.dp, HrxBrightCyanMint.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !state.isLoading) { onAuthenticateSuccess() }
                        .testTag("biometric_fingerprint_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Fingerprint Login",
                            tint = HrxBrightCyanMint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Divider "— or —"
            Row(
                modifier = Modifier.fillMaxWidth(0.75f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.25f))
                )
                Text(
                    text = "  or  ",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.25f))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Use Password Instead",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onUsePasswordInstead() }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("use_password_instead_button")
            )
        }
    }
}

/**
 * 4. Real QR Web Sign-In + MPIN Approval Screen ("Scan to Sign In" on Web — WhatsApp Web / Slack-style)
 * Calls `GET /auth/qr/{token}/details` first (rendering Browser/OS/IP before any Approve/Deny buttons),
 * then `POST /auth/qr/{token}/approve` with `{ "deviceId": "...", "mpin": "..." }` or `POST /auth/qr/{token}/deny`.
 */
@Composable
fun QrWebSignInScreen(
    state: HrxUiState,
    onBack: () -> Unit,
    onTokenInputChange: (String) -> Unit,
    onQrCodeScanned: (String) -> Unit = {},
    onMpinInputChange: (String) -> Unit = {},
    onFetchDetails: () -> Unit,
    onApprove: () -> Unit,
    onDeny: () -> Unit,
    onOpenMpinSetup: () -> Unit = {},
    onShowError: (String) -> Unit = {}
) {
    val details = state.qrSessionDetails
    var isCameraScannerExpanded by remember(details.isLoaded) {
        mutableStateOf(!details.isLoaded)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HrxPageSurface)
            .testTag("qr_web_sign_in_screen")
    ) {
        HrxTopBar(title = "Scan QR to Login Web", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live CameraX QR Code Scanner + Gallery Screenshot QR Decoder
            HrxQrCameraScannerCard(
                isScannerExpanded = isCameraScannerExpanded,
                onToggleScannerExpanded = { isCameraScannerExpanded = it },
                onQrCodeDetected = { rawQr ->
                    isCameraScannerExpanded = false
                    onQrCodeScanned(rawQr)
                },
                onDecodeError = { errMsg ->
                    onShowError(errMsg)
                }
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HrxCardWhite),
                border = BorderStroke(1.dp, HrxBorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = HrxSoftMintBg,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = HrxPrimaryTeal
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Step 1: Inspect Browser Session",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = HrxTextPrimary
                            )
                            Text(
                                text = "GET /auth/qr/{token}/details · Anti-QRLjacking check",
                                fontSize = 12.sp,
                                color = HrxTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.qrTokenInput,
                        onValueChange = onTokenInputChange,
                        label = { Text("64-Char Hex QR Token from Web Browser") },
                        placeholder = { Text("Paste 64-character hex token...", color = HrxTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_token_input")
                    )

                    HrxPrimaryPillButton(
                        text = if (state.isLoading && !details.isLoaded) {
                            "Checking Browser Session..."
                        } else {
                            "Fetch Browser Details from Server   →"
                        },
                        onClick = onFetchDetails,
                        testTag = "qr_fetch_details_button"
                    )

                    if (!state.qrErrorMessage.isNullOrBlank()) {
                        Surface(
                            color = HrxDangerBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HrxDangerText.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_error_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.qrErrorMessage,
                                    color = HrxDangerText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (state.qrNeedsMpinSetup) {
                                    Button(
                                        onClick = onOpenMpinSetup,
                                        colors = ButtonDefaults.buttonColors(containerColor = HrxPrimaryTeal),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("qr_setup_mpin_redirect_button")
                                    ) {
                                        Text(
                                            text = "Set Up MPIN Now (/auth/mpin/set) →",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (details.isLoaded) {
                        Surface(
                            color = HrxSoftMintBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HrxPrimaryTeal.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "CONFIRM THIS IS YOUR BROWSER BEFORE APPROVING:",
                                    color = HrxDarkTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                QrDetailRow("Browser", details.browser)
                                QrDetailRow("Operating System", details.os)
                                QrDetailRow("IP Address", details.ipAddress)
                                QrDetailRow("Requested At", details.requestedAt)
                                QrDetailRow("Expires In", "${details.expiresInSeconds} seconds")
                            }
                        }

                        // Step 2: Enter MPIN to Approve (`POST /auth/qr/{token}/approve`)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Step 2: Enter Your MPIN to Approve Web Login",
                                color = HrxTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "POST /auth/qr/{token}/approve requires deviceId + mpin (3 wrong attempts locks MPIN for 15 mins)",
                                color = HrxTextSecondary,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                for (i in 0 until 6) {
                                    val char = state.qrApproveMpinInput.getOrNull(i)?.toString() ?: ""
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(width = 42.dp, height = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (char.isNotEmpty()) HrxSoftMintBg else Color(0xFFF5F9F8))
                                            .border(
                                                width = 1.5.dp,
                                                color = if (char.isNotEmpty()) HrxPrimaryTeal else HrxInputBorder,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Text(
                                            text = if (char.isNotEmpty()) "●" else "",
                                            color = HrxDarkTeal,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            NumericPinKeypad(
                                currentValue = state.qrApproveMpinInput,
                                maxDigits = 6,
                                onValueChange = onMpinInputChange
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDeny,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, HrxDangerText),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_deny_button")
                            ) {
                                Text("Deny Session", color = HrxDangerText, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onApprove,
                                enabled = !state.isQrMpinLockedOut && !state.isLoading,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = HrxButtonTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_approve_button")
                            ) {
                                Text(
                                    text = if (state.isQrMpinLockedOut) "Locked (15m)" else "Approve Login",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (state.qrSessionStatus == "approved" || state.qrSessionStatus == "denied") {
                        Surface(
                            color = if (state.qrSessionStatus == "approved") HrxSuccessBg else HrxDangerBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Server response: Session ${state.qrSessionStatus.uppercase()}",
                                color = if (state.qrSessionStatus == "approved") HrxSuccessText else HrxDangerText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QrDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = HrxTextSecondary, fontSize = 13.sp)
        Text(text = value, color = HrxTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
