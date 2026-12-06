package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.HrxScreen
import com.example.ui.components.HrxBottomNavBar
import com.example.ui.screens.AnnouncementsAndConnectScreen
import com.example.ui.screens.ApplyLeaveScreen
import com.example.ui.screens.ApprovalsScreen
import com.example.ui.screens.AssetsAndUniformsScreen
import com.example.ui.screens.AttendanceCalendarScreen
import com.example.ui.screens.BiometricAuthScreen
import com.example.ui.screens.BiometricMpinSetupScreen
import com.example.ui.screens.EmergencySosAndAdminScreen
import com.example.ui.screens.ExpensesAndPayrollScreen
import com.example.ui.screens.FieldVisitScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MoreModulesScreen
import com.example.ui.screens.MyIdCardScreen
import com.example.ui.screens.MyPerformanceScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.MyRequestsScreen
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.PoliciesAndCareerScreen
import com.example.ui.screens.PunchGeoScreen
import com.example.ui.screens.QrWebSignInScreen
import androidx.compose.runtime.LaunchedEffect
import com.example.data.network.HrxSessionPrefs
import com.example.ui.screens.SessionLockScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TrainingAndLibraryScreen
import com.example.ui.screens.TravelClaimsScreen
import com.example.ui.screens.WorkOrdersAndErpScreen
import com.example.ui.theme.HrxBrightCyanMint
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.HrxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HrxSessionPrefs.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                HrxEnterpriseApp()
            }
        }
    }
}

@Composable
fun HrxEnterpriseApp(
    viewModel: HrxViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.restorePersistedSessionOnLaunch()
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(
        enabled = state.currentScreen !in listOf(
            HrxScreen.HOME,
            HrxScreen.LOGIN,
            HrxScreen.SESSION_LOCK
        )
    ) {
        viewModel.navigateBack()
    }

    val showBottomNav = state.isLoggedIn && !state.isSessionLocked && state.currentScreen !in listOf(
        HrxScreen.SPLASH,
        HrxScreen.LOGIN,
        HrxScreen.OTP_VERIFICATION,
        HrxScreen.BIOMETRIC_MPIN_SETUP,
        HrxScreen.BIOMETRIC_AUTH,
        HrxScreen.SESSION_LOCK
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomNav) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HrxBottomNavBar(
                        currentScreen = state.currentScreen,
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(pass = PointerEventPass.Initial)
                            viewModel.recordUserInteraction()
                        }
                    }
                }
        ) {
            when (state.currentScreen) {
                HrxScreen.SPLASH -> SplashScreen(
                    onContinueToLogin = { viewModel.navigateTo(HrxScreen.LOGIN) },
                    onContinueToHome = { viewModel.navigateTo(HrxScreen.HOME) }
                )

                HrxScreen.LOGIN -> LoginScreen(
                    state = state,
                    onRoleSelected = { viewModel.setLoginRole(it) },
                    onCredentialsChanged = { email, pass, rem ->
                        viewModel.updateCredentials(email, pass, rem)
                    },
                    onSignInClick = { viewModel.signInWithPassword() },
                    onBiometricClick = { viewModel.navigateTo(HrxScreen.BIOMETRIC_AUTH) },
                    onToggleApiEnv = { viewModel.toggleApiEnvironment() },
                    onCustomBaseUrlChange = { viewModel.setCustomApiBaseUrl(it) },
                    onForgotPasswordClick = {
                        viewModel.showMessage("Contact HR administrator or use web portal to reset password")
                    }
                )

                HrxScreen.OTP_VERIFICATION -> OtpVerificationScreen(
                    state = state,
                    onOtpChanged = { viewModel.updateOtpInput(it) },
                    onVerifyClick = { viewModel.verifyFirstLoginOtp() },
                    onResendClick = { viewModel.resendFirstLoginOtp() },
                    onBackToLogin = { viewModel.logout() }
                )

                HrxScreen.BIOMETRIC_MPIN_SETUP -> BiometricMpinSetupScreen(
                    state = state,
                    onSaveBiometricAndMpin = { mpin, currentPassword, enableBio ->
                        viewModel.enableBiometricAndSaveMpin(mpin, currentPassword, enableBio)
                    },
                    onDisableBiometric = { viewModel.disableBiometricLogin() },
                    onDisableMpin = { viewModel.disableServerMpin(it) },
                    onSkipOrBack = { viewModel.navigateTo(HrxScreen.HOME) }
                )

                HrxScreen.SESSION_LOCK -> SessionLockScreen(
                    state = state,
                    onSelectMode = { viewModel.setLockAuthMode(it) },
                    onUnlockMpin = { viewModel.unlockWithMpin(it) },
                    onUnlockBiometric = { viewModel.unlockWithBiometricOnLockScreen() },
                    onUnlockPassword = { viewModel.unlockWithPassword(it) },
                    onUsePasswordScreen = { viewModel.logout() },
                    onSwitchAccountLogout = { viewModel.switchAccountAndResetDevice() },
                    onCapturePortraitPhoto = { viewModel.updateCapturedProfilePhoto(it) }
                )

                HrxScreen.BIOMETRIC_AUTH -> BiometricAuthScreen(
                    state = state,
                    onAuthenticateSuccess = { viewModel.authenticateWithBiometrics() },
                    onUsePasswordInstead = { viewModel.navigateTo(HrxScreen.LOGIN) },
                    onCapturePortraitPhoto = { viewModel.updateCapturedProfilePhoto(it) }
                )

                HrxScreen.HOME -> HomeDashboardScreen(
                    state = state,
                    onNavigate = { viewModel.navigateTo(it) },
                    onQuickPunch = { viewModel.performPunchInOut() },
                    onRefreshServer = { viewModel.refreshAllServerData() },
                    onLockWorkspace = { viewModel.lockSession("Workspace locked") }
                )

                HrxScreen.ATTENDANCE_CALENDAR -> AttendanceCalendarScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onSelectDay = { viewModel.selectCalendarDay(it) },
                    onCycleMonth = { viewModel.cycleAttendanceMonth(it) },
                    onOpenPunchGeo = { viewModel.navigateTo(HrxScreen.PUNCH_GEO) }
                )

                HrxScreen.PUNCH_GEO -> PunchGeoScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onPunchNow = { viewModel.performPunchInOut() }
                )

                HrxScreen.FIELD_VISIT -> FieldVisitScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onStartVisit = { viewModel.startFieldVisit(it) },
                    onCompleteVisit = { id, note, odo -> viewModel.completeFieldVisit(id, note, odo) },
                    onPlanNewVisit = { client, purpose, slot ->
                        viewModel.planNewFieldVisit(client, purpose, slot)
                    }
                )

                HrxScreen.APPLY_LEAVE -> ApplyLeaveScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onUpdateForm = { type, from, to, reason ->
                        viewModel.updateLeaveForm(type, from, to, reason)
                    },
                    onSubmitLeave = { viewModel.submitLeaveRequest() }
                )

                HrxScreen.MY_REQUESTS -> MyRequestsScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onSelectFilter = { viewModel.setRequestFilter(it) },
                    onCreateNewLeave = { viewModel.navigateTo(HrxScreen.APPLY_LEAVE) }
                )

                HrxScreen.MY_ID_CARD -> MyIdCardScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onDownloadIdCard = {
                        viewModel.showMessage("Digital ID Card (${state.employeeCode}) saved to device")
                    },
                    onOpenQrWebSignIn = { viewModel.navigateTo(HrxScreen.QR_WEB_LOGIN) }
                )

                HrxScreen.MY_PROFILE -> MyProfileScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onOpenIdCard = { viewModel.navigateTo(HrxScreen.MY_ID_CARD) },
                    onOpenBiometricSetup = { viewModel.navigateTo(HrxScreen.BIOMETRIC_MPIN_SETUP) },
                    onOpenQrWebSignIn = { viewModel.navigateTo(HrxScreen.QR_WEB_LOGIN) },
                    onLockWorkspace = { viewModel.lockSession("Workspace locked") },
                    onUpdateProfile = { phone, addr, emName, emPhone ->
                        viewModel.updateUserProfileOnServer(phone, addr, emName, emPhone)
                    },
                    onLogout = { viewModel.logout() },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.APPROVALS -> ApprovalsScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onToggleTab = { viewModel.toggleApprovalsTab(it) },
                    onDecideApproval = { id, approve -> viewModel.decideApproval(id, approve) }
                )

                HrxScreen.MY_PERFORMANCE -> MyPerformanceScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onUpdateKra = { id, pct -> viewModel.updateKraProgress(id, pct) }
                )

                HrxScreen.MORE -> MoreModulesScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onNavigateModule = { viewModel.navigateTo(it) },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.EXPENSES_PAYROLL -> ExpensesAndPayrollScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onSubmitExpense = { cat, purp, date, amt ->
                        viewModel.submitExpenseClaim(cat, purp, date, amt)
                    },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.TRAVEL_CLAIMS -> TravelClaimsScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.MY_ASSETS_UNIFORMS -> AssetsAndUniformsScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onSubmitRepair = { id, desc -> viewModel.submitAssetRepair(id, desc) },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.TRAINING_LIBRARY -> TrainingAndLibraryScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onCompleteCourse = { id, kind -> viewModel.completeTrainingOrLibraryItem(id, kind) },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.ANNOUNCEMENTS_CONNECT -> AnnouncementsAndConnectScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.POLICIES_CAREER -> PoliciesAndCareerScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onAcknowledgePolicy = { id -> viewModel.acknowledgePolicyOnServer(id) },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.WORK_ORDERS_ERP -> WorkOrdersAndErpScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.EMERGENCY_SOS, HrxScreen.ADMIN_MASTER_DATA -> EmergencySosAndAdminScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onTriggerSos = { viewModel.triggerEmergencySos(it) },
                    onToggleApiEnv = { viewModel.toggleApiEnvironment() },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                HrxScreen.QR_WEB_LOGIN -> QrWebSignInScreen(
                    state = state,
                    onBack = { viewModel.navigateBack() },
                    onTokenInputChange = { viewModel.updateQrTokenInput(it) },
                    onQrCodeScanned = { viewModel.onQrCodeScanned(it) },
                    onMpinInputChange = { viewModel.updateQrApproveMpinInput(it) },
                    onFetchDetails = { viewModel.fetchQrSessionDetails() },
                    onApprove = { viewModel.decideQrWebSession(true) },
                    onDeny = { viewModel.decideQrWebSession(false) },
                    onOpenMpinSetup = { viewModel.navigateTo(HrxScreen.BIOMETRIC_MPIN_SETUP) },
                    onShowError = { viewModel.showMessage(it) }
                )
            }

            // Floating Status Toast Banner
            AnimatedVisibility(
                visible = state.statusBannerMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Surface(
                    color = HrxDarkTeal,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.clearStatusBanner() }
                        .testTag("status_toast_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = HrxBrightCyanMint
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = state.statusBannerMessage.orEmpty(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
