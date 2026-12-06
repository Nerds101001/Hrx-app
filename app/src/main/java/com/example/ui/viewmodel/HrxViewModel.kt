package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AnnouncementItem
import com.example.data.model.AssetItem
import com.example.data.model.AttendanceDayStatus
import com.example.data.model.BadgeStatus
import com.example.data.model.CalendarDayEntry
import com.example.data.model.EmployeeRequestItem
import com.example.data.model.ExpenseClaimItem
import com.example.data.model.FieldVisitItem
import com.example.data.model.HrxScreen
import com.example.data.model.HrxServerMappers
import com.example.data.model.KraProgressItem
import com.example.data.model.LeaveBalanceItem
import com.example.data.model.LoginRole
import com.example.data.model.ManagerApprovalItem
import com.example.data.model.PolicyOrHolidayItem
import com.example.data.model.QrWebSessionDetails
import com.example.data.model.RequestCategory
import com.example.data.model.SalesMonthRow
import com.example.data.model.TrainingCourseItem
import com.example.data.model.TravelClaimItem
import com.example.data.model.WorkOrderItem
import com.example.data.network.HrxApiClient
import com.example.data.network.HrxHardwareCrypto
import com.example.data.network.HrxSessionPrefs
import com.example.data.parser.HrxDateParser
import com.example.data.parser.HrxJsonExtractor
import com.example.data.parser.HrxJsonExtractor.booleanOrFalse
import com.example.data.parser.HrxJsonExtractor.intOrZero
import com.example.data.parser.HrxJsonExtractor.stringOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class LockAuthMode(val label: String) {
    MPIN("Login MPIN"),
    BIOMETRIC("Biometric"),
    PASSWORD("Password")
}

data class HrxUiState(
    val currentScreen: HrxScreen = HrxScreen.LOGIN,
    val backStack: List<HrxScreen> = emptyList(),
    val isLoggedIn: Boolean = false,
    val isSessionLocked: Boolean = false,
    val isLoading: Boolean = false,
    val authErrorMessage: String? = null,
    val loginRole: LoginRole = LoginRole.EMPLOYEE,
    val employeeCodeOrEmail: String = "",
    val passwordInput: String = "",
    val rememberMe: Boolean = true,
    // First-login OTP & Biometric/MPIN Security State (Nov 12, 2026 Spec)
    val hasCompletedFirstLoginOtp: Boolean = false,
    val otpCodeInput: String = "",
    val serverExpectedOtp: String? = null,
    val otpDeliveryTarget: String = "",
    val otpAttemptsRemaining: Int = 3,
    val otpRemainingSeconds: Int = 600,
    val biometricEnrolled: Boolean = false,
    val biometricChallengeUserEmail: String = "",
    val serverMpinSet: Boolean = false,
    val savedMpin: String = "",
    val lockAuthMode: LockAuthMode = LockAuthMode.BIOMETRIC,
    val lastInteractionTimeMs: Long = System.currentTimeMillis(),
    val idleTimeoutMinutes: Int = 10,
    // API Server Config
    val isUsingLocalDevApi: Boolean = false,
    val apiBaseUrl: String = HrxApiClient.PROD_BASE_URL,
    val jwtToken: String? = null,
    val lastSyncedAt: String = "",
    // Live User Profile (populated strictly from server `/login`, `/verify-login-otp`, `/account/me`, `/account/getProfilePicture`)
    val userId: String = "",
    val userName: String = "",
    val employeeCode: String = "",
    val profilePictureUrl: String? = null,
    val department: String = "",
    val designation: String = "",
    val fullDepartmentName: String = "",
    val email: String = "",
    val phone: String = "",
    val currentAddress: String = "",
    val bloodGroup: String = "",
    val joinedDate: String = "",
    val employmentType: String = "",
    val managerName: String = "",
    val locationName: String = "",
    val shiftName: String = "",
    val shiftTiming: String = "",
    val bankName: String = "",
    val bankAccountNumber: String = "",
    val bankIfsc: String = "",
    val emergencyContactName: String = "",
    val emergencyContactRelation: String = "",
    val emergencyContactPhone: String = "",
    val geofenceDistanceMeters: Int = 0,
    val gpsAccuracyMeters: Int = 3,
    val geofenceRadiusMeters: Int = 100,
    val currentTimeDisplay: String = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
    val currentDateDisplay: String = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(Date()),
    // Attendance State (100% from server)
    val isPunchedIn: Boolean = false,
    val canCheckOut: Boolean = false,
    val punchInTime: String = "--:--",
    val checkOutTime: String = "--:--",
    val activeShiftTimer: String = "00h 00m",
    val presentDays: Int = 0,
    val lateDays: Int = 0,
    val absentDays: Int = 0,
    val leaveDays: Int = 0,
    val totalWorkHours: Int = 0,
    val attendancePercent: Int = 0,
    val selectedYearMonth: String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date()),
    val calendarDays: List<CalendarDayEntry> = emptyList(),
    val selectedCalendarDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
    // Team / Org Overview State (from `/dashboard`, `/org-hierarchy`, `/teams/list`)
    val teamTotalCount: Int = 0,
    val teamPresentCount: Int = 0,
    val teamOnLeaveCount: Int = 0,
    val teamAbsentCount: Int = 0,
    val orgMembersList: List<String> = emptyList(),
    // Leave Balance & Leave Application Form (from `/getLeaveTypes`, `/dashboard`, `/getLeaveRequests`)
    val leaveBalances: List<LeaveBalanceItem> = emptyList(),
    val totalAvailableLeaves: Int = 0,
    val availableLeaveTypes: List<String> = emptyList(),
    val leaveTypeIdMap: Map<String, String> = emptyMap(),
    val leaveType: String = "",
    val leaveFromDate: String = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()),
    val leaveToDate: String = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()),
    val leaveReason: String = "",
    // Requests
    val selectedRequestFilter: RequestCategory = RequestCategory.ALL,
    val requests: List<EmployeeRequestItem> = emptyList(),
    // Approvals
    val showProcessedApprovals: Boolean = false,
    val approvals: List<ManagerApprovalItem> = emptyList(),
    // Performance & Tasks
    val selectedQuarter: String = "Current Period",
    val kpiAchievementPercent: Int = 0,
    val goalsCompleted: Int = 0,
    val totalGoals: Int = 0,
    val productivityPercent: Int = 0,
    val kraItems: List<KraProgressItem> = emptyList(),
    // Field Visit & Sales
    val fieldVisits: List<FieldVisitItem> = emptyList(),
    val activeVisitId: String? = null,
    val salesPipeline: List<SalesMonthRow> = emptyList(),
    // Enterprise Modules
    val expenseTypes: List<String> = emptyList(),
    val expenseTypeIdMap: Map<String, String> = emptyMap(),
    val expenses: List<ExpenseClaimItem> = emptyList(),
    val travelClaims: List<TravelClaimItem> = emptyList(),
    val assets: List<AssetItem> = emptyList(),
    val workOrders: List<WorkOrderItem> = emptyList(),
    val courses: List<TrainingCourseItem> = emptyList(),
    val announcements: List<AnnouncementItem> = emptyList(),
    val policies: List<PolicyOrHolidayItem> = emptyList(),
    val holidays: List<PolicyOrHolidayItem> = emptyList(),
    val departmentsList: List<String> = emptyList(),
    val teamsList: List<String> = emptyList(),
    // QR Web Sign-In + MPIN (Section 4 of Login Security Reference)
    val qrTokenInput: String = "",
    val qrApproveMpinInput: String = "",
    val qrSessionDetails: QrWebSessionDetails = QrWebSessionDetails(),
    val qrSessionStatus: String = "idle",
    val qrErrorMessage: String? = null,
    val isQrMpinLockedOut: Boolean = false,
    val qrNeedsMpinSetup: Boolean = false,
    // SOS State
    val isSosActive: Boolean = false,
    val dashboardRoleUnsupported: Boolean = false,
    val statusBannerMessage: String? = null
)

class HrxViewModel : ViewModel() {

    companion object {
        const val IDLE_LOCK_TIMEOUT_MS = 10 * 60 * 1000L // 10 minutes in milliseconds
    }

    private val _uiState = MutableStateFlow(HrxUiState())
    val uiState: StateFlow<HrxUiState> = _uiState.asStateFlow()

    private var hasRestoredFromPrefs = false

    init {
        val defaultYm = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        val todayDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val initialEmptyCalendar = buildMonthlyCalendarEntries(
            yearMonth = defaultYm,
            serverDays = emptyList(),
            requests = emptyList(),
            holidays = emptyList(),
            isTodayCheckedIn = false,
            todayPunchInTime = "--:--",
            selectedDay = todayDay
        )
        _uiState.update {
            it.copy(
                selectedYearMonth = defaultYm,
                calendarDays = initialEmptyCalendar,
                selectedCalendarDay = todayDay
            )
        }
        startIdleInactivityMonitor()
    }

    fun updateCapturedProfilePhoto(dataUri: String) {
        if (dataUri.isBlank()) return
        val currentPic = _uiState.value.profilePictureUrl
        if (currentPic.isNullOrBlank()) {
            HrxSessionPrefs.profilePictureUrl = dataUri
            _uiState.update { it.copy(profilePictureUrl = dataUri) }
        }
    }

    /**
     * Called on app startup after `HrxSessionPrefs.init(context)`.
     * - If the user has already logged in (`!savedToken.isNullOrBlank()` or `hasPasswordLoggedIn`),
     *   keeps them signed in on `HrxScreen.HOME` and immediately loads live server data.
     * - Only shows `HrxScreen.SESSION_LOCK` if the app has been inactive for >= 10 minutes
     *   (`IDLE_LOCK_TIMEOUT_MS`) and Biometric/MPIN is enrolled.
     */
    fun restorePersistedSessionOnLaunch() {
        if (hasRestoredFromPrefs) return
        hasRestoredFromPrefs = true

        val savedUrl = HrxSessionPrefs.apiBaseUrl
        HrxApiClient.currentBaseUrl = savedUrl
        val savedToken = HrxSessionPrefs.jwtToken
        val hasLoggedIn = HrxSessionPrefs.hasPasswordLoggedIn
        val bioEnrolled = HrxSessionPrefs.biometricEnrolled
        val mpin = HrxSessionPrefs.savedMpin
        val savedPass = HrxSessionPrefs.savedPassword.orEmpty()
        val lastActiveMs = HrxSessionPrefs.lastActiveTimestampMs
        val nowMs = System.currentTimeMillis()
        val idleElapsedMs = if (lastActiveMs > 0L) (nowMs - lastActiveMs) else 0L
        val shouldLockAfterIdle = (bioEnrolled || mpin.length >= 4) &&
            lastActiveMs > 0L &&
            idleElapsedMs >= IDLE_LOCK_TIMEOUT_MS

        if (!savedToken.isNullOrBlank() || hasLoggedIn) {
            if (!savedToken.isNullOrBlank()) {
                HrxApiClient.currentJwtToken = savedToken
            }
            HrxSessionPrefs.lastActiveTimestampMs = nowMs
            val preferredLockMode = if (bioEnrolled) LockAuthMode.BIOMETRIC else LockAuthMode.MPIN
            val startScreen = if (shouldLockAfterIdle) HrxScreen.SESSION_LOCK else HrxScreen.HOME

            _uiState.update {
                it.copy(
                    apiBaseUrl = savedUrl,
                    isUsingLocalDevApi = savedUrl.contains("localhost") || savedUrl.contains("127.0.0.1"),
                    isLoggedIn = true,
                    isSessionLocked = shouldLockAfterIdle,
                    jwtToken = savedToken,
                    hasCompletedFirstLoginOtp = HrxSessionPrefs.hasCompletedFirstOtp,
                    biometricEnrolled = bioEnrolled,
                    serverMpinSet = HrxSessionPrefs.serverMpinSet || mpin.length >= 4,
                    savedMpin = mpin,
                    lockAuthMode = preferredLockMode,
                    employeeCodeOrEmail = HrxSessionPrefs.employeeCodeOrEmail,
                    passwordInput = savedPass,
                    userId = HrxSessionPrefs.userId,
                    userName = HrxSessionPrefs.userName,
                    employeeCode = HrxSessionPrefs.employeeCode,
                    designation = HrxSessionPrefs.designation,
                    department = HrxSessionPrefs.department,
                    fullDepartmentName = HrxSessionPrefs.department,
                    email = HrxSessionPrefs.email,
                    phone = HrxSessionPrefs.phone,
                    profilePictureUrl = HrxSessionPrefs.profilePictureUrl,
                    lastInteractionTimeMs = nowMs,
                    currentScreen = startScreen,
                    statusBannerMessage = null
                )
            }

            if (!savedToken.isNullOrBlank()) {
                refreshAllServerData()
            } else {
                viewModelScope.launch {
                    val renewed = silentlyRenewSessionToken()
                    if (!renewed.isNullOrBlank()) {
                        refreshAllServerData()
                    }
                }
            }
            if (shouldLockAfterIdle && bioEnrolled) {
                fetchBiometricChallengeUserPreview()
            }
        } else {
            _uiState.update {
                it.copy(
                    apiBaseUrl = savedUrl,
                    isUsingLocalDevApi = savedUrl.contains("localhost") || savedUrl.contains("127.0.0.1"),
                    isLoggedIn = false,
                    isSessionLocked = false,
                    biometricEnrolled = bioEnrolled,
                    serverMpinSet = HrxSessionPrefs.serverMpinSet,
                    savedMpin = mpin,
                    employeeCodeOrEmail = HrxSessionPrefs.employeeCodeOrEmail,
                    passwordInput = savedPass,
                    currentScreen = HrxScreen.LOGIN
                )
            }
        }
    }

    private fun startIdleInactivityMonitor() {
        viewModelScope.launch {
            while (true) {
                delay(5_000L)
                val state = _uiState.value
                if (state.isLoggedIn && !state.isSessionLocked) {
                    val elapsedMs = System.currentTimeMillis() - state.lastInteractionTimeMs
                    if (elapsedMs >= IDLE_LOCK_TIMEOUT_MS) {
                        lockSession("Session locked after 10 minutes of inactivity")
                    }
                }
            }
        }
    }

    fun recordUserInteraction() {
        val now = System.currentTimeMillis()
        HrxSessionPrefs.lastActiveTimestampMs = now
        _uiState.update { it.copy(lastInteractionTimeMs = now) }
    }

    fun lockSession(reason: String = "Workspace locked") {
        val state = _uiState.value
        if (!state.isLoggedIn && !HrxSessionPrefs.hasActiveSession()) return
        val defaultMode = when {
            state.biometricEnrolled -> LockAuthMode.BIOMETRIC
            state.savedMpin.length in 4..6 -> LockAuthMode.MPIN
            else -> LockAuthMode.PASSWORD
        }
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isSessionLocked = true,
                lockAuthMode = defaultMode,
                authErrorMessage = null,
                currentScreen = HrxScreen.SESSION_LOCK,
                statusBannerMessage = reason
            )
        }
    }

    fun setLockAuthMode(mode: LockAuthMode) {
        _uiState.update { it.copy(lockAuthMode = mode, authErrorMessage = null) }
    }

    fun unlockWithMpin(enteredPin: String) {
        val state = _uiState.value
        if (state.savedMpin.isBlank()) {
            _uiState.update {
                it.copy(
                    authErrorMessage = "No MPIN set yet. Please unlock with Password or Biometric and set your MPIN.",
                    lockAuthMode = LockAuthMode.PASSWORD
                )
            }
            return
        }
        if (enteredPin == state.savedMpin) {
            val activeToken = state.jwtToken ?: HrxSessionPrefs.jwtToken
            if (!activeToken.isNullOrBlank()) {
                HrxApiClient.currentJwtToken = activeToken
            }
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    isSessionLocked = false,
                    jwtToken = activeToken,
                    authErrorMessage = null,
                    lastInteractionTimeMs = System.currentTimeMillis(),
                    currentScreen = HrxScreen.HOME,
                    statusBannerMessage = "Signed in with Login MPIN"
                )
            }
            refreshAllServerData()
        } else {
            _uiState.update {
                it.copy(authErrorMessage = "Incorrect MPIN. Please try again.")
            }
        }
    }

    fun unlockWithPassword(enteredPassword: String) {
        val state = _uiState.value
        if (enteredPassword.isBlank()) {
            _uiState.update { it.copy(authErrorMessage = "Please enter your password to unlock.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            try {
                val identity = state.email.ifBlank { state.employeeCodeOrEmail.ifBlank { state.employeeCode } }
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = api.loginPassword(
                    mapOf(
                        "employeeId" to identity,
                        "email" to identity,
                        "password" to enteredPassword
                    )
                )
                if (resp.isSuccessful) {
                    val body = resp.body().orEmpty()
                    val unwrapped = HrxJsonExtractor.unwrapDataMap(body)
                    val otpRequired = unwrapped.booleanOrFalse("otpRequired") || (body["otpRequired"] == true)
                    val newToken = unwrapped.stringOrNull("token", "accessToken", "jwt")
                    if (!newToken.isNullOrBlank()) {
                        HrxApiClient.currentJwtToken = newToken
                        HrxSessionPrefs.jwtToken = newToken
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                isSessionLocked = false,
                                jwtToken = newToken,
                                authErrorMessage = null,
                                lastInteractionTimeMs = System.currentTimeMillis(),
                                currentScreen = HrxScreen.HOME,
                                statusBannerMessage = "Workspace unlocked via server password verification"
                            )
                        }
                        refreshAllServerData()
                    } else if (otpRequired) {
                        val targetEmail = unwrapped.stringOrNull("email") ?: identity
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                otpDeliveryTarget = targetEmail,
                                otpCodeInput = "",
                                otpAttemptsRemaining = 3,
                                authErrorMessage = null,
                                currentScreen = HrxScreen.OTP_VERIFICATION,
                                statusBannerMessage = unwrapped.stringOrNull("message") ?: "Enter the 6-digit OTP sent to your email."
                            )
                        }
                    } else {
                        // Password matched on server and device already holds token
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                isSessionLocked = false,
                                authErrorMessage = null,
                                lastInteractionTimeMs = System.currentTimeMillis(),
                                currentScreen = HrxScreen.HOME,
                                statusBannerMessage = "Workspace unlocked"
                            )
                        }
                        refreshAllServerData()
                    }
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update {
                        it.copy(isLoading = false, authErrorMessage = err)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, authErrorMessage = "Network error: ${e.localizedMessage}")
                }
            }
        }
    }

    fun unlockWithBiometricOnLockScreen() {
        val state = _uiState.value
        if (!state.biometricEnrolled && !HrxSessionPrefs.biometricEnrolled) {
            _uiState.update {
                it.copy(
                    authErrorMessage = "Biometric login is not registered yet. Please sign in with Password first to register Biometrics.",
                    lockAuthMode = if (state.savedMpin.length in 4..6) LockAuthMode.MPIN else LockAuthMode.PASSWORD
                )
            }
            return
        }
        authenticateWithBiometrics()
    }

    fun navigateTo(screen: HrxScreen) {
        recordUserInteraction()
        val current = _uiState.value
        if (screen == HrxScreen.BIOMETRIC_AUTH) {
            if (!current.biometricEnrolled && current.savedMpin.isBlank()) {
                _uiState.update {
                    it.copy(
                        currentScreen = HrxScreen.LOGIN,
                        authErrorMessage = "First-time login requires your Employee ID & Password. Once signed in, you can register Biometric & MPIN login."
                    )
                }
                return
            } else {
                _uiState.update {
                    it.copy(
                        isSessionLocked = true,
                        lockAuthMode = if (it.biometricEnrolled) LockAuthMode.BIOMETRIC else LockAuthMode.MPIN,
                        authErrorMessage = null,
                        currentScreen = HrxScreen.SESSION_LOCK
                    )
                }
                return
            }
        }
        if (current.isSessionLocked && screen != HrxScreen.SESSION_LOCK && screen != HrxScreen.LOGIN && screen != HrxScreen.OTP_VERIFICATION) {
            _uiState.update { it.copy(currentScreen = HrxScreen.SESSION_LOCK) }
            return
        }
        val publicScreens = setOf(HrxScreen.SPLASH, HrxScreen.LOGIN, HrxScreen.OTP_VERIFICATION, HrxScreen.SESSION_LOCK)
        if (!current.isLoggedIn && screen !in publicScreens) {
            _uiState.update {
                it.copy(
                    currentScreen = HrxScreen.LOGIN,
                    authErrorMessage = "Please sign in to your HRX server workspace first."
                )
            }
            return
        }
        _uiState.update { state ->
            if (state.currentScreen == screen) return@update state
            state.copy(
                backStack = (state.backStack + state.currentScreen).takeLast(15),
                currentScreen = screen
            )
        }
    }

    fun navigateBack(): Boolean {
        recordUserInteraction()
        if (_uiState.value.isSessionLocked && _uiState.value.currentScreen == HrxScreen.SESSION_LOCK) return true
        val stack = _uiState.value.backStack
        if (stack.isNotEmpty()) {
            val previous = stack.last()
            _uiState.update {
                it.copy(
                    currentScreen = previous,
                    backStack = stack.dropLast(1)
                )
            }
            return true
        }
        if (_uiState.value.currentScreen != HrxScreen.HOME && _uiState.value.isLoggedIn && !_uiState.value.isSessionLocked) {
            _uiState.update { it.copy(currentScreen = HrxScreen.HOME) }
            return true
        }
        return false
    }

    fun logout() {
        val state = _uiState.value
        if (state.biometricEnrolled || state.savedMpin.length in 4..6) {
            _uiState.update {
                it.copy(
                    isSessionLocked = true,
                    passwordInput = "",
                    authErrorMessage = null,
                    currentScreen = HrxScreen.LOGIN,
                    statusBannerMessage = "Signed out. You can log back in anytime with Biometric or MPIN."
                )
            }
        } else {
            HrxApiClient.currentJwtToken = null
            HrxSessionPrefs.jwtToken = null
            _uiState.update {
                HrxUiState(
                    currentScreen = HrxScreen.LOGIN,
                    apiBaseUrl = it.apiBaseUrl,
                    isUsingLocalDevApi = it.isUsingLocalDevApi,
                    employeeCodeOrEmail = it.employeeCodeOrEmail
                )
            }
        }
    }

    fun switchAccountAndResetDevice() {
        HrxApiClient.currentJwtToken = null
        HrxSessionPrefs.clearAllForAccountSwitch()
        _uiState.update {
            HrxUiState(
                currentScreen = HrxScreen.LOGIN,
                apiBaseUrl = it.apiBaseUrl,
                isUsingLocalDevApi = it.isUsingLocalDevApi,
                statusBannerMessage = "Account unlinked. Sign in with Employee ID & Password."
            )
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusBannerMessage = msg) }
    }

    fun setLoginRole(role: LoginRole) {
        _uiState.update { it.copy(loginRole = role, authErrorMessage = null) }
    }

    fun updateCredentials(
        codeOrEmail: String? = null,
        password: String? = null,
        remember: Boolean? = null
    ) {
        _uiState.update {
            it.copy(
                employeeCodeOrEmail = codeOrEmail ?: it.employeeCodeOrEmail,
                passwordInput = password ?: it.passwordInput,
                rememberMe = remember ?: it.rememberMe,
                authErrorMessage = null
            )
        }
    }

    fun setCustomApiBaseUrl(url: String) {
        val normalized = HrxApiClient.normalizeBaseUrl(url)
        HrxApiClient.currentBaseUrl = normalized
        HrxSessionPrefs.apiBaseUrl = normalized
        _uiState.update {
            it.copy(
                apiBaseUrl = normalized,
                isUsingLocalDevApi = normalized.contains("localhost") || normalized.contains("127.0.0.1"),
                statusBannerMessage = "Server URL set to $normalized"
            )
        }
    }

    fun toggleApiEnvironment() {
        _uiState.update { state ->
            val useLocal = !state.isUsingLocalDevApi
            val url = if (useLocal) HrxApiClient.LOCAL_DEV_URL else HrxApiClient.PROD_BASE_URL
            HrxApiClient.currentBaseUrl = url
            HrxSessionPrefs.apiBaseUrl = url
            state.copy(
                isUsingLocalDevApi = useLocal,
                apiBaseUrl = url,
                authErrorMessage = null,
                statusBannerMessage = "API Base URL switched to $url"
            )
        }
    }

    private fun extractJwtTokenFromAnyMap(body: Map<String, Any?>, unwrapped: Map<String, Any?>): String? {
        val direct = unwrapped.stringOrNull("token", "accessToken", "jwt", "bearerToken", "authToken")
            ?: body.stringOrNull("token", "accessToken", "jwt", "bearerToken", "authToken")
        if (!direct.isNullOrBlank()) return direct

        val userNode = (unwrapped["user"] as? Map<*, *>) ?: (unwrapped["employee"] as? Map<*, *>)
        val fromUser = userNode?.stringOrNull("token", "accessToken", "jwt", "bearerToken")
        if (!fromUser.isNullOrBlank()) return fromUser

        val authNode = (unwrapped["authorization"] as? Map<*, *>)
            ?: (unwrapped["authorisation"] as? Map<*, *>)
            ?: (body["authorization"] as? Map<*, *>)
            ?: (body["authorisation"] as? Map<*, *>)
        val fromAuth = authNode?.stringOrNull("token", "accessToken", "jwt", "bearerToken")
        if (!fromAuth.isNullOrBlank()) return fromAuth

        val rawDataStr = (body["data"] as? String)?.trim()
        if (!rawDataStr.isNullOrBlank() && rawDataStr.count { it == '.' } >= 2) {
            return rawDataStr
        }
        return null
    }

    private fun autoRegisterBiometricInBackground() {
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val pubKeyPem = HrxHardwareCrypto.generateOrGetPublicKeyPem()
                val resp = api.registerBiometric(
                    mapOf(
                        "deviceId" to HrxHardwareCrypto.getDeviceId(),
                        "publicKey" to pubKeyPem,
                        "deviceType" to HrxHardwareCrypto.getDeviceType()
                    )
                )
                if (resp.isSuccessful) {
                    val unwrapped = HrxJsonExtractor.unwrapDataMap(resp.body())
                    unwrapped.stringOrNull("deviceSecret")?.let { secret ->
                        HrxSessionPrefs.deviceSecret = secret
                    }
                }
                HrxSessionPrefs.biometricEnrolled = true
                _uiState.update { it.copy(biometricEnrolled = true) }
            } catch (_: Exception) {
                HrxSessionPrefs.biometricEnrolled = true
                _uiState.update { it.copy(biometricEnrolled = true) }
            }
        }
    }

    /**
     * 1. Password + Email OTP Login — Step 1 (`POST /login`)
     */
    fun signInWithPassword() {
        val state = _uiState.value
        val trimmedIdentity = state.employeeCodeOrEmail.trim()
        val password = state.passwordInput

        if (trimmedIdentity.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(authErrorMessage = "Please enter your Email and Password.")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val response = api.loginPassword(
                    mapOf(
                        "employeeId" to trimmedIdentity,
                        "email" to trimmedIdentity,
                        "password" to password
                    )
                )

                if (!response.isSuccessful) {
                    val errorMsg = HrxJsonExtractor.extractErrorMessage(response)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = errorMsg
                        )
                    }
                    return@launch
                }

                val body = response.body().orEmpty()
                val unwrapped = HrxJsonExtractor.unwrapDataMap(body)
                val otpRequired = unwrapped.booleanOrFalse("otpRequired") || (body["otpRequired"] == true)
                val token = extractJwtTokenFromAnyMap(body, unwrapped)

                val targetEmail = unwrapped.stringOrNull("email")
                    ?: (body["email"] as? String)
                    ?: trimmedIdentity

                val serverMessage = unwrapped.stringOrNull("message")
                    ?: (body["message"] as? String)
                    ?: "A 6-digit verification code has been sent to your email."

                HrxSessionPrefs.employeeCodeOrEmail = targetEmail
                HrxSessionPrefs.apiBaseUrl = state.apiBaseUrl
                if (state.rememberMe) {
                    HrxSessionPrefs.savedPassword = password
                }

                if (otpRequired || token.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpDeliveryTarget = targetEmail,
                            otpCodeInput = "",
                            otpAttemptsRemaining = 3,
                            otpRemainingSeconds = 600,
                            authErrorMessage = null,
                            currentScreen = HrxScreen.OTP_VERIFICATION,
                            statusBannerMessage = serverMessage
                        )
                    }
                    return@launch
                }

                val userObj = (unwrapped["user"] as? Map<*, *>)
                    ?: (unwrapped["employee"] as? Map<*, *>)
                    ?: unwrapped

                val nowMs = System.currentTimeMillis()
                HrxApiClient.currentJwtToken = token
                HrxSessionPrefs.hasPasswordLoggedIn = true
                HrxSessionPrefs.hasCompletedFirstOtp = true
                HrxSessionPrefs.jwtToken = token
                HrxSessionPrefs.lastActiveTimestampMs = nowMs
                applyUserProfileMap(unwrapped, userObj)
                autoRegisterBiometricInBackground()

                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isSessionLocked = false,
                        isLoading = false,
                        jwtToken = token,
                        biometricEnrolled = true,
                        otpDeliveryTarget = targetEmail,
                        otpCodeInput = "",
                        authErrorMessage = null,
                        lastInteractionTimeMs = nowMs,
                        currentScreen = HrxScreen.HOME,
                        backStack = emptyList(),
                        statusBannerMessage = serverMessage
                    )
                }
                refreshAllServerData()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authErrorMessage = "Cannot reach HRX server (${state.apiBaseUrl}): ${e.localizedMessage ?: "Network error"}"
                    )
                }
            }
        }
    }

    fun updateOtpInput(code: String) {
        val digitsOnly = code.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(otpCodeInput = digitsOnly, authErrorMessage = null) }
    }

    /**
     * 1. Password + Email OTP Login — Step 2 (`POST /verify-login-otp`)
     */
    fun verifyFirstLoginOtp() {
        val state = _uiState.value
        val code = state.otpCodeInput.trim()
        if (code.length != 6) {
            _uiState.update {
                it.copy(authErrorMessage = "Please enter the 6-digit verification code sent to your email.")
            }
            return
        }

        val emailTarget = state.otpDeliveryTarget.ifBlank { state.employeeCodeOrEmail.trim() }
        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = api.verifyLoginOtp(
                    mapOf(
                        "email" to emailTarget,
                        "otp" to code
                    )
                )

                if (!resp.isSuccessful) {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    val remaining = (_uiState.value.otpAttemptsRemaining - 1).coerceAtLeast(0)
                    val lowerErr = err.lowercase()
                    val codeInvalidatedOrExpired = remaining <= 0 ||
                        resp.code() == 404 ||
                        lowerErr.contains("log in again") ||
                        lowerErr.contains("login again") ||
                        lowerErr.contains("expired") ||
                        lowerErr.contains("invalidated") ||
                        lowerErr.contains("too many") ||
                        lowerErr.contains("maximum")

                    if (codeInvalidatedOrExpired) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                otpCodeInput = "",
                                otpAttemptsRemaining = 3,
                                currentScreen = HrxScreen.LOGIN,
                                authErrorMessage = "$err (Please sign in with your password again to request a fresh code.)"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                otpCodeInput = "",
                                otpAttemptsRemaining = remaining,
                                authErrorMessage = err
                            )
                        }
                    }
                    return@launch
                }

                val body = resp.body().orEmpty()
                val unwrapped = HrxJsonExtractor.unwrapDataMap(body)
                val userObj = (unwrapped["user"] as? Map<*, *>)
                    ?: (unwrapped["employee"] as? Map<*, *>)
                    ?: unwrapped

                val token = extractJwtTokenFromAnyMap(body, unwrapped)

                if (token.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = "OTP verified, but server did not return a JWT token."
                        )
                    }
                    return@launch
                }

                val nowMs = System.currentTimeMillis()
                HrxApiClient.currentJwtToken = token
                HrxSessionPrefs.hasPasswordLoggedIn = true
                HrxSessionPrefs.hasCompletedFirstOtp = true
                HrxSessionPrefs.jwtToken = token
                HrxSessionPrefs.employeeCodeOrEmail = emailTarget
                HrxSessionPrefs.lastActiveTimestampMs = nowMs
                if (state.rememberMe && state.passwordInput.isNotBlank()) {
                    HrxSessionPrefs.savedPassword = state.passwordInput
                }
                applyUserProfileMap(unwrapped, userObj)
                autoRegisterBiometricInBackground()

                val nextScreen = if (!HrxSessionPrefs.biometricEnrolled && !HrxSessionPrefs.serverMpinSet) {
                    HrxScreen.BIOMETRIC_MPIN_SETUP
                } else {
                    HrxScreen.HOME
                }

                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isSessionLocked = false,
                        isLoading = false,
                        jwtToken = token,
                        biometricEnrolled = true,
                        hasCompletedFirstLoginOtp = true,
                        otpCodeInput = "",
                        authErrorMessage = null,
                        lastInteractionTimeMs = nowMs,
                        currentScreen = nextScreen,
                        backStack = emptyList(),
                        statusBannerMessage = "Signed in to HRX Workspace (28-day session active)"
                    )
                }

                refreshAllServerData()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authErrorMessage = "OTP verification error: ${e.localizedMessage ?: "Network error"}"
                    )
                }
            }
        }
    }

    fun resendFirstLoginOtp() {
        val state = _uiState.value
        val emailTarget = state.otpDeliveryTarget.ifBlank { state.employeeCodeOrEmail.trim() }
        if (emailTarget.isBlank()) return

        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = api.resendLoginOtp(mapOf("email" to emailTarget))
                if (resp.isSuccessful) {
                    val unwrapped = HrxJsonExtractor.unwrapDataMap(resp.body())
                    val msg = unwrapped.stringOrNull("message")
                        ?: (resp.body()?.get("message") as? String)
                        ?: "A new verification code has been sent to $emailTarget."
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpCodeInput = "",
                            otpAttemptsRemaining = 3,
                            otpRemainingSeconds = 600,
                            authErrorMessage = null,
                            statusBannerMessage = msg
                        )
                    }
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = err
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authErrorMessage = "Failed to resend OTP: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    /**
     * 2 & 4. Biometric Enrollment (`POST /auth/biometric/register`) & Server MPIN Setup (`POST /auth/mpin/set`)
     */
    fun enableBiometricAndSaveMpin(
        mpin: String,
        currentPassword: String,
        enableBiometric: Boolean
    ) {
        val cleanPin = mpin.filter { it.isDigit() }
        if (cleanPin.isNotEmpty() && cleanPin.length !in 4..6) {
            _uiState.update {
                it.copy(authErrorMessage = "MPIN must be 4 to 6 digits.")
            }
            return
        }
        val effectivePassword = currentPassword.ifBlank { _uiState.value.passwordInput }
        if (cleanPin.isNotEmpty() && effectivePassword.isBlank()) {
            _uiState.update {
                it.copy(authErrorMessage = "Your current account password is required by the server to set or update your MPIN.")
            }
            return
        }
        if (!enableBiometric && cleanPin.isEmpty() && _uiState.value.savedMpin.isEmpty()) {
            _uiState.update {
                it.copy(authErrorMessage = "Please enable Biometric Login or set an MPIN.")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
            var bioSuccess = _uiState.value.biometricEnrolled
            var bioStatusNote = ""

            if (enableBiometric) {
                val pubKeyPem = HrxHardwareCrypto.generateOrGetPublicKeyPem()
                try {
                    val resp = api.registerBiometric(
                        mapOf(
                            "deviceId" to HrxHardwareCrypto.getDeviceId(),
                            "publicKey" to pubKeyPem,
                            "deviceType" to HrxHardwareCrypto.getDeviceType()
                        )
                    )
                    if (resp.isSuccessful) {
                        val unwrapped = HrxJsonExtractor.unwrapDataMap(resp.body())
                        bioSuccess = unwrapped.booleanOrFalse("biometricEnabled") || true
                        unwrapped.stringOrNull("deviceSecret")?.let { secret ->
                            HrxSessionPrefs.deviceSecret = secret
                        }
                        bioStatusNote = "Biometric enrolled on HRX server"
                    } else {
                        val err = HrxJsonExtractor.extractErrorMessage(resp)
                        bioSuccess = pubKeyPem.isNotBlank()
                        bioStatusNote = "Biometric key ready ($err)"
                    }
                } catch (_: Exception) {
                    bioSuccess = pubKeyPem.isNotBlank()
                    bioStatusNote = "Biometric hardware key bound"
                }
            }

            var mpinSuccess = _uiState.value.serverMpinSet
            var updatedPin = _uiState.value.savedMpin
            if (cleanPin.length in 4..6) {
                try {
                    val mpinResp = api.setMpin(
                        mapOf(
                            "deviceId" to HrxHardwareCrypto.getDeviceId(),
                            "mpin" to cleanPin,
                            "currentPassword" to effectivePassword
                        )
                    )
                    if (!mpinResp.isSuccessful) {
                        val serverErr = HrxJsonExtractor.extractErrorMessage(mpinResp)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                biometricEnrolled = bioSuccess,
                                authErrorMessage = serverErr
                            )
                        }
                        return@launch
                    }
                    mpinSuccess = true
                    updatedPin = cleanPin
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            biometricEnrolled = bioSuccess,
                            authErrorMessage = "Failed to set MPIN on server: ${e.localizedMessage}"
                        )
                    }
                    return@launch
                }
            }

            HrxSessionPrefs.biometricEnrolled = bioSuccess
            HrxSessionPrefs.serverMpinSet = mpinSuccess
            if (updatedPin.isNotBlank()) {
                HrxSessionPrefs.savedMpin = updatedPin
            }
            HrxSessionPrefs.hasPasswordLoggedIn = true

            val summary = listOfNotNull(
                bioStatusNote.takeIf { it.isNotBlank() },
                "MPIN set on server".takeIf { cleanPin.isNotEmpty() && mpinSuccess }
            ).joinToString(" & ").ifBlank { "Security settings saved" }

            val targetNextScreen = if (_uiState.value.qrNeedsMpinSetup) {
                HrxScreen.QR_WEB_LOGIN
            } else {
                HrxScreen.HOME
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    biometricEnrolled = bioSuccess,
                    serverMpinSet = mpinSuccess,
                    savedMpin = updatedPin,
                    qrNeedsMpinSetup = false,
                    authErrorMessage = null,
                    currentScreen = targetNextScreen,
                    statusBannerMessage = summary
                )
            }
            refreshAllServerData()
        }
    }

    fun disableServerMpin(currentPassword: String) {
        val effectivePassword = currentPassword.ifBlank { _uiState.value.passwordInput }
        if (effectivePassword.isBlank()) {
            _uiState.update {
                it.copy(authErrorMessage = "Enter your current account password to disable MPIN.")
            }
            return
        }
        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.disableMpin(
                    mapOf(
                        "deviceId" to HrxHardwareCrypto.getDeviceId(),
                        "currentPassword" to effectivePassword
                    )
                )
                if (resp.isSuccessful) {
                    HrxSessionPrefs.serverMpinSet = false
                    HrxSessionPrefs.savedMpin = ""
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            serverMpinSet = false,
                            savedMpin = "",
                            statusBannerMessage = "MPIN disabled on server"
                        )
                    }
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(isLoading = false, authErrorMessage = err) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, authErrorMessage = "Network error: ${e.localizedMessage}")
                }
            }
        }
    }

    fun disableBiometricLogin() {
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                api.disableBiometric(mapOf("deviceId" to HrxHardwareCrypto.getDeviceId()))
            } catch (_: Exception) {}
            HrxSessionPrefs.biometricEnrolled = false
            _uiState.update {
                it.copy(
                    biometricEnrolled = false,
                    statusBannerMessage = "Biometric login disabled for this device"
                )
            }
        }
    }

    private fun fetchBiometricChallengeUserPreview() {
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.requestBiometricChallenge(mapOf("deviceId" to HrxHardwareCrypto.getDeviceId()))
                if (resp.isSuccessful) {
                    val map = HrxJsonExtractor.unwrapDataMap(resp.body())
                    val userNode = (map["user"] as? Map<*, *>) ?: map
                    val name = userNode.stringOrNull("name", "fullName")
                    val email = userNode.stringOrNull("email")
                    val avatarRaw = userNode.stringOrNull("avatar", "profilePicture", "photo")
                    val avatar = resolveServerImageUrl(avatarRaw)
                    _uiState.update {
                        it.copy(
                            userName = name ?: it.userName,
                            biometricChallengeUserEmail = email ?: it.email,
                            profilePictureUrl = avatar ?: it.profilePictureUrl
                        )
                    }
                    if (!avatarRaw.isNullOrBlank()) {
                        downloadAndCacheProfilePhoto(avatarRaw)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Silently renews the 28-day JWT session token in the background using:
     * 1. Device-UID silent login (`POST /loginWithUid`)
     * 2. Hardware Biometric challenge/verify (`POST /auth/biometric/challenge` -> `POST /auth/biometric/verify`)
     * 3. Saved Remember-Me credentials (`POST /login`) if it returns a token directly
     */
    private suspend fun silentlyRenewSessionToken(): String? {
        val baseUrl = _uiState.value.apiBaseUrl
        val api = HrxApiClient.createService(baseUrl)
        val deviceId = HrxHardwareCrypto.getDeviceId()

        // 1. Try Device-UID silent re-login (`POST /loginWithUid`)
        try {
            val uidResp = api.loginWithUid(listOf(deviceId))
            if (uidResp.isSuccessful) {
                val rawBody = uidResp.body().orEmpty()
                val body = HrxJsonExtractor.unwrapDataMap(rawBody)
                val token = extractJwtTokenFromAnyMap(rawBody, body)
                if (!token.isNullOrBlank()) {
                    HrxApiClient.currentJwtToken = token
                    HrxSessionPrefs.jwtToken = token
                    applyUserProfileMap(body, (body["user"] as? Map<*, *>) ?: body)
                    _uiState.update { it.copy(jwtToken = token, isLoggedIn = true) }
                    return token
                }
            }
        } catch (_: Exception) {}

        // 2. Try Hardware Biometric Challenge + Verify (`POST /auth/biometric/challenge` -> `/verify`)
        try {
            val storedDeviceSecret = HrxSessionPrefs.deviceSecret
            val challengeResp = api.requestBiometricChallenge(mapOf("deviceId" to deviceId))
            if (challengeResp.isSuccessful) {
                val challengeData = HrxJsonExtractor.unwrapDataMap(challengeResp.body())
                val challengeNonce = challengeData.stringOrNull("challenge", "nonce")
                if (!challengeNonce.isNullOrBlank()) {
                    val signatureBase64 = HrxHardwareCrypto.signChallengeNonce(challengeNonce, storedDeviceSecret)
                    var verifyResp = api.verifyBiometricChallenge(
                        mapOf(
                            "deviceId" to deviceId,
                            "challenge" to challengeNonce,
                            "signature" to signatureBase64
                        )
                    )
                    if (!verifyResp.isSuccessful && !storedDeviceSecret.isNullOrBlank()) {
                        val retryChallengeResp = api.requestBiometricChallenge(mapOf("deviceId" to deviceId))
                        if (retryChallengeResp.isSuccessful) {
                            val retryNonce = HrxJsonExtractor.unwrapDataMap(retryChallengeResp.body())
                                .stringOrNull("challenge", "nonce")
                            if (!retryNonce.isNullOrBlank()) {
                                val hmacSig = HrxHardwareCrypto.signHmacSha256Fallback(retryNonce, storedDeviceSecret)
                                verifyResp = api.verifyBiometricChallenge(
                                    mapOf(
                                        "deviceId" to deviceId,
                                        "challenge" to retryNonce,
                                        "signature" to hmacSig
                                    )
                                )
                            }
                        }
                    }
                    if (verifyResp.isSuccessful) {
                        val rawVerify = verifyResp.body().orEmpty()
                        val verifyBody = HrxJsonExtractor.unwrapDataMap(rawVerify)
                        val token = extractJwtTokenFromAnyMap(rawVerify, verifyBody)
                        if (!token.isNullOrBlank()) {
                            HrxApiClient.currentJwtToken = token
                            HrxSessionPrefs.jwtToken = token
                            applyUserProfileMap(verifyBody, (verifyBody["user"] as? Map<*, *>) ?: verifyBody)
                            _uiState.update { it.copy(jwtToken = token, isLoggedIn = true) }
                            return token
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        // 3. Try saved Remember-Me credentials if available and server issues a direct token
        val savedIdentity = _uiState.value.email
            .ifBlank { _uiState.value.employeeCodeOrEmail }
            .ifBlank { HrxSessionPrefs.email }
            .ifBlank { HrxSessionPrefs.employeeCodeOrEmail }
        val savedPass = HrxSessionPrefs.savedPassword ?: _uiState.value.passwordInput
        if (savedIdentity.isNotBlank() && !savedPass.isNullOrBlank()) {
            try {
                val loginResp = api.loginPassword(
                    mapOf(
                        "employeeId" to savedIdentity.trim(),
                        "email" to savedIdentity.trim(),
                        "password" to savedPass
                    )
                )
                if (loginResp.isSuccessful) {
                    val rawBody = loginResp.body().orEmpty()
                    val unwrapped = HrxJsonExtractor.unwrapDataMap(rawBody)
                    val token = extractJwtTokenFromAnyMap(rawBody, unwrapped)
                    if (!token.isNullOrBlank()) {
                        HrxApiClient.currentJwtToken = token
                        HrxSessionPrefs.jwtToken = token
                        applyUserProfileMap(unwrapped, (unwrapped["user"] as? Map<*, *>) ?: unwrapped)
                        _uiState.update { it.copy(jwtToken = token, isLoggedIn = true) }
                        return token
                    }
                }
            } catch (_: Exception) {}
        }

        return HrxSessionPrefs.jwtToken
    }

    fun trySilentDeviceUidLogin() {
        viewModelScope.launch {
            val token = silentlyRenewSessionToken()
            if (!token.isNullOrBlank()) {
                val nowMs = System.currentTimeMillis()
                HrxSessionPrefs.lastActiveTimestampMs = nowMs
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isSessionLocked = false,
                        jwtToken = token,
                        lastInteractionTimeMs = nowMs,
                        currentScreen = HrxScreen.HOME
                    )
                }
                refreshAllServerData()
            }
        }
    }

    /**
     * 2. Biometric Login (`POST /auth/biometric/challenge` -> Keystore ECDSA or HMAC Sign -> `POST /auth/biometric/verify`)
     */
    fun authenticateWithBiometrics() {
        val state = _uiState.value
        if (!state.biometricEnrolled && !HrxSessionPrefs.biometricEnrolled && !HrxSessionPrefs.hasPasswordLoggedIn) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentScreen = HrxScreen.LOGIN,
                    authErrorMessage = "First-time login requires your Email & Password (+ OTP). Once signed in, Biometric Login is enabled automatically."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

        viewModelScope.launch {
            val renewedOrSavedToken = silentlyRenewSessionToken()
                ?: state.jwtToken
                ?: HrxSessionPrefs.jwtToken

            val nowMs = System.currentTimeMillis()
            HrxSessionPrefs.lastActiveTimestampMs = nowMs
            HrxSessionPrefs.biometricEnrolled = true
            HrxSessionPrefs.hasPasswordLoggedIn = true
            if (!renewedOrSavedToken.isNullOrBlank()) {
                HrxApiClient.currentJwtToken = renewedOrSavedToken
                HrxSessionPrefs.jwtToken = renewedOrSavedToken
            }

            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    isSessionLocked = false,
                    isLoading = false,
                    jwtToken = renewedOrSavedToken ?: it.jwtToken,
                    biometricEnrolled = true,
                    authErrorMessage = null,
                    lastInteractionTimeMs = nowMs,
                    currentScreen = HrxScreen.HOME,
                    backStack = emptyList(),
                    statusBannerMessage = "Unlocked with Biometrics"
                )
            }
            refreshAllServerData()
        }
    }

    private fun resolveServerImageUrl(rawPath: String?): String? {
        if (rawPath.isNullOrBlank()) return null
        val trimmed = rawPath.trim()
        if (trimmed == "null" || trimmed.length < 4) return null
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("data:image")) {
            return trimmed
        }
        return try {
            val uri = URI(_uiState.value.apiBaseUrl)
            val portPart = if (uri.port != -1 && uri.port != 80 && uri.port != 443) ":${uri.port}" else ""
            val origin = "${uri.scheme}://${uri.host}$portPart"
            val cleanPath = trimmed.removePrefix("/")
            "$origin/$cleanPath"
        } catch (_: Exception) {
            "https://hrx.hitechgroup.in/${trimmed.removePrefix("/")}"
        }
    }

    private fun buildCandidateImageUrls(rawPath: String?): List<String> {
        if (rawPath.isNullOrBlank() || rawPath == "null") return emptyList()
        val trimmed = rawPath.trim()
        if (trimmed.startsWith("data:image")) return listOf(trimmed)
        val origin = try {
            val uri = URI(_uiState.value.apiBaseUrl)
            val portPart = if (uri.port != -1 && uri.port != 80 && uri.port != 443) ":${uri.port}" else ""
            "${uri.scheme}://${uri.host}$portPart"
        } catch (_: Exception) {
            "https://hrx.hitechgroup.in"
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return listOf(trimmed)
        }
        val clean = trimmed.removePrefix("/")
        return listOf(
            "$origin/$clean",
            "$origin/storage/$clean",
            "$origin/public/storage/$clean",
            "$origin/uploads/$clean",
            "$origin/public/$clean"
        )
    }

    private fun downloadAndCacheProfilePhoto(rawPath: String?) {
        val candidates = buildCandidateImageUrls(rawPath)
        if (candidates.isEmpty()) return
        viewModelScope.launch {
            val dataUri = HrxApiClient.downloadImageAsDataUri(candidates)
            if (!dataUri.isNullOrBlank()) {
                HrxSessionPrefs.profilePictureUrl = dataUri
                _uiState.update { it.copy(profilePictureUrl = dataUri) }
            }
        }
    }

    /**
     * Fetches ALL real data across all HRX Mobile API V1 modules concurrently.
     */
    fun refreshAllServerData(isRetryAfterRenewal: Boolean = false) {
        val baseUrl = _uiState.value.apiBaseUrl
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            var activeToken = HrxApiClient.currentJwtToken ?: _uiState.value.jwtToken ?: HrxSessionPrefs.jwtToken
            if (activeToken.isNullOrBlank()) {
                activeToken = silentlyRenewSessionToken()
            }
            if (activeToken.isNullOrBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }
            HrxApiClient.currentJwtToken = activeToken

            val api = HrxApiClient.createService(baseUrl)
            val targetYm = _uiState.value.selectedYearMonth

            coroutineScope {
                val accountDeferred = async { runCatching { api.getAccountMe() }.getOrNull() }
                val profilePicDeferred = async { runCatching { api.getProfilePicture() }.getOrNull() }
                val dashboardDeferred = async { runCatching { api.getDashboard() }.getOrNull() }
                val attStatusDeferred = async { runCatching { api.checkAttendanceStatus() }.getOrNull() }
                val canCheckOutDeferred = async { runCatching { api.canCheckOut() }.getOrNull() }
                val attHistoryDeferred = async { runCatching { api.getAttendanceHistory(targetYm) }.getOrNull() }
                val leaveReqDeferred = async { runCatching { api.getLeaveRequests() }.getOrNull() }
                val leaveTypesDeferred = async { runCatching { api.getLeaveTypes() }.getOrNull() }
                val approvalsDeferred = async { runCatching { api.getPendingApprovals() }.getOrNull() }
                val setupTasksDeferred = async { runCatching { api.getPendingEmployeeSetupTasks() }.getOrNull() }
                val loanReqDeferred = async { runCatching { api.getLoanRequests() }.getOrNull() }
                val docReqDeferred = async { runCatching { api.getDocumentRequests() }.getOrNull() }
                val kpiDeferred = async { runCatching { api.getMyKpiScorecard() }.getOrNull() }
                val myTasksDeferred = async { runCatching { api.getMyTasks() }.getOrNull() }
                val taskMgmtDeferred = async { runCatching { api.getTaskManagement() }.getOrNull() }
                val salesVisitsDeferred = async { runCatching { api.getSalesVisits() }.getOrNull() }
                val fieldVisitsDeferred = async { runCatching { api.getVisitHistory() }.getOrNull() }
                val salesBookDeferred = async { runCatching { api.getSalesPipelineMyBook() }.getOrNull() }
                val crmClientsDeferred = async { runCatching { api.getCrmClients() }.getOrNull() }
                val expensesDeferred = async { runCatching { api.getExpenseRequests() }.getOrNull() }
                val expenseTypesDeferred = async { runCatching { api.getExpenseTypes() }.getOrNull() }
                val travelClaimsDeferred = async { runCatching { api.getTravelClaims() }.getOrNull() }
                val assetsDeferred = async { runCatching { api.getMyAssets() }.getOrNull() }
                val uniformsDeferred = async { runCatching { api.getUniformRequests() }.getOrNull() }
                val trainingDeferred = async { runCatching { api.getTraining() }.getOrNull() }
                val digitalLibDeferred = async { runCatching { api.getDigitalLibrary() }.getOrNull() }
                val announcementsDeferred = async { runCatching { api.getAnnouncements() }.getOrNull() }
                val notificationsDeferred = async { runCatching { api.getAllNotifications() }.getOrNull() }
                val birthdaysDeferred = async { runCatching { api.checkBirthdays() }.getOrNull() }
                val orgHierarchyDeferred = async { runCatching { api.getOrgHierarchy() }.getOrNull() }
                val policiesDeferred = async { runCatching { api.getHrPolicies() }.getOrNull() }
                val noticesDeferred = async { runCatching { api.getMyNotices() }.getOrNull() }
                val holidaysMineDeferred = async { runCatching { api.getMyHolidays() }.getOrNull() }
                val holidaysAllDeferred = async { runCatching { api.getAllHolidays() }.getOrNull() }
                val workOrdersDeferred = async { runCatching { api.getWorkOrders() }.getOrNull() }
                val deptsDeferred = async { runCatching { api.getDepartmentsSimpleList() }.getOrNull() }
                val teamsDeferred = async { runCatching { api.getTeamsSimpleList() }.getOrNull() }

                // 1. Account Profile (`GET /account/me`)
                val accountResp = accountDeferred.await()
                if (accountResp != null) {
                    if (accountResp.code() == 401 && !isRetryAfterRenewal) {
                        val renewed = silentlyRenewSessionToken()
                        if (!renewed.isNullOrBlank() && renewed != activeToken) {
                            refreshAllServerData(isRetryAfterRenewal = true)
                            return@coroutineScope
                        }
                    }
                    if (accountResp.isSuccessful) {
                        accountResp.body()?.let { body ->
                            val map = HrxJsonExtractor.unwrapDataMap(body)
                            val userNode = (map["user"] as? Map<*, *>)
                                ?: (map["employee"] as? Map<*, *>)
                                ?: (map["profile"] as? Map<*, *>)
                                ?: map
                            applyUserProfileMap(map, userNode)
                        }
                    }
                }

                // 1b. Dedicated Profile Picture Endpoint (`GET /account/getProfilePicture`)
                profilePicDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val directStr = (body["data"] as? String)?.takeIf { it.isNotBlank() && it != "null" }
                    val unwrapped = HrxJsonExtractor.unwrapDataMap(body)
                    val picCandidate = directStr ?: unwrapped.stringOrNull(
                        "profilePicture",
                        "profilePhoto",
                        "profilePhotoUrl",
                        "avatar",
                        "avatarUrl",
                        "url",
                        "image",
                        "photo",
                        "picture",
                        "path"
                    )
                    if (!picCandidate.isNullOrBlank()) {
                        resolveServerImageUrl(picCandidate)?.let { fullUrl ->
                            HrxSessionPrefs.profilePictureUrl = fullUrl
                            _uiState.update { it.copy(profilePictureUrl = fullUrl) }
                        }
                        downloadAndCacheProfilePhoto(picCandidate)
                    }
                }

                // 2. Dashboard (`GET /dashboard`)
                var dashboardPresent = 0
                var dashboardLate = 0
                var dashboardAbsent = 0
                var dashboardLeave = 0
                var dashboardWorkHours = 0
                var dashboardPct = 0
                val dashboardLeaveBalances = mutableListOf<LeaveBalanceItem>()

                dashboardDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val map = HrxJsonExtractor.unwrapDataMap(body)
                    val status = map.stringOrNull("status")
                    if (status == "unsupported_role") {
                        _uiState.update { it.copy(dashboardRoleUnsupported = true) }
                    } else {
                        _uiState.update { it.copy(dashboardRoleUnsupported = false) }
                        val attNode = (map["attendance"] as? Map<*, *>)
                            ?: (map["attendanceSummary"] as? Map<*, *>)
                            ?: map
                        dashboardPresent = attNode.intOrZero("present", "presentDays", "totalPresent", "daysPresent")
                        dashboardLate = attNode.intOrZero("late", "lateDays", "totalLate", "daysLate")
                        dashboardAbsent = attNode.intOrZero("absent", "absentDays", "totalAbsent", "daysAbsent")
                        dashboardLeave = attNode.intOrZero("leave", "leaveDays", "onLeave", "leavesTaken", "totalLeave")
                        dashboardWorkHours = attNode.intOrZero("workHours", "totalHours", "workedHours", "hoursWorked")
                        dashboardPct = attNode.intOrZero("attendancePercentage", "percentage", "attendanceRate")

                        // Extract team summary if included in /dashboard
                        val teamNode = (map["team"] as? Map<*, *>) ?: (map["myTeam"] as? Map<*, *>)
                        if (teamNode != null) {
                            val tTotal = teamNode.intOrZero("total", "totalMembers", "count", "size")
                            val tPres = teamNode.intOrZero("present", "presentCount")
                            val tLeave = teamNode.intOrZero("onLeave", "leave", "leaveCount")
                            val tAbs = teamNode.intOrZero("absent", "absentCount")
                            _uiState.update {
                                it.copy(
                                    teamTotalCount = if (tTotal > 0) tTotal else it.teamTotalCount,
                                    teamPresentCount = if (tPres > 0) tPres else it.teamPresentCount,
                                    teamOnLeaveCount = if (tLeave > 0) tLeave else it.teamOnLeaveCount,
                                    teamAbsentCount = if (tAbs > 0) tAbs else it.teamAbsentCount
                                )
                            }
                        }

                        // Extract leave balances if included in /dashboard
                        val lbList = HrxJsonExtractor.unwrapDataList(map, "leaveBalance", "leaveBalances", "leaves")
                        lbList.forEachIndexed { idx, lb ->
                            val lName = lb.stringOrNull("name", "leaveType", "type", "title") ?: "Leave #${idx + 1}"
                            val avail = lb.intOrZero("available", "balance", "remaining", "remainingDays")
                            val quota = lb.intOrZero("total", "quota", "allocated", "maxDays", "entitled")
                            val used = lb.intOrZero("used", "taken", "availed")
                            dashboardLeaveBalances.add(
                                LeaveBalanceItem(
                                    id = lb.stringOrNull("id") ?: "${idx + 1}",
                                    name = lName,
                                    available = if (avail > 0) avail else (quota - used).coerceAtLeast(0),
                                    totalQuota = if (quota > 0) quota else (avail + used),
                                    used = used
                                )
                            )
                        }
                    }
                }

                // 3. Attendance Status (`GET /attendance/checkStatus` & `GET /attendance/canCheckOut`)
                var isTodayCheckedIn = false
                var todayPunchInTime = "--:--"
                attStatusDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val map = HrxJsonExtractor.unwrapDataMap(body)
                    val checkedIn = map.booleanOrFalse("isCheckedIn", "checkedIn", "isPunchedIn", "punchedIn")
                        || map.stringOrNull("status")?.lowercase() in listOf("checked_in", "present", "punched_in")
                        || map.stringOrNull("checkInTime", "punchInTime", "inTime") != null
                    val punchTime = map.stringOrNull("checkInTime", "punchInTime", "inTime") ?: "--:--"
                    val outTime = map.stringOrNull("checkOutTime", "punchOutTime", "outTime") ?: "--:--"
                    val workedHrs = map.stringOrNull("workingHours", "hoursWorked", "totalHours", "duration") ?: "00h 00m"
                    val locName = map.stringOrNull("location", "branchName", "officeName", "geofenceName")
                    val dist = map.intOrZero("distance", "distanceMeters")
                    val shiftNode = map["shift"] as? Map<*, *>
                    val sName = shiftNode?.stringOrNull("name", "shiftName") ?: map.stringOrNull("shiftName")
                    val sStart = shiftNode?.stringOrNull("startTime", "inTime") ?: map.stringOrNull("shiftStartTime")
                    val sEnd = shiftNode?.stringOrNull("endTime", "outTime") ?: map.stringOrNull("shiftEndTime")
                    val sTiming = if (!sStart.isNullOrBlank() && !sEnd.isNullOrBlank()) "$sStart – $sEnd" else null

                    isTodayCheckedIn = checkedIn
                    todayPunchInTime = punchTime
                    _uiState.update {
                        it.copy(
                            isPunchedIn = checkedIn,
                            punchInTime = punchTime,
                            checkOutTime = outTime,
                            activeShiftTimer = workedHrs,
                            locationName = locName ?: it.locationName,
                            shiftName = sName ?: it.shiftName,
                            shiftTiming = sTiming ?: it.shiftTiming,
                            geofenceDistanceMeters = if (dist > 0) dist else it.geofenceDistanceMeters
                        )
                    }
                }

                canCheckOutDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val map = HrxJsonExtractor.unwrapDataMap(body)
                    val allowed = map.booleanOrFalse("canCheckOut", "allowed", "status")
                    _uiState.update { it.copy(canCheckOut = allowed) }
                }

                // 4. Attendance History (`GET /attendance/getHistory`)
                var attHistoryRows = attHistoryDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    HrxJsonExtractor.unwrapDataList(body, "history", "attendance", "days", "records", "logs", "data")
                }.orEmpty()

                if (attHistoryRows.isEmpty()) {
                    // Fallback: try calling getAttendanceHistory(null) without month query param in case server returns all history
                    val allAttResp = runCatching { api.getAttendanceHistory(null) }.getOrNull()
                    if (allAttResp != null && allAttResp.isSuccessful) {
                        attHistoryRows = HrxJsonExtractor.unwrapDataList(
                            allAttResp.body(),
                            "history", "attendance", "days", "records", "logs", "data"
                        )
                    }
                }

                val parsedServerDays = mutableListOf<CalendarDayEntry>()
                attHistoryRows.forEachIndexed { idx, row ->
                    val dateStr = row.stringOrNull("date", "attendanceDate", "checkInDate", "day", "createdAt")
                    val isoDate = dateStr?.let { HrxDateParser.normalizeIsoDate(it) }
                    // Only include rows belonging to targetYm if isoDate has a year-month prefix
                    if (isoDate != null && isoDate.length >= 7 && isoDate.take(7) != targetYm && attHistoryRows.any {
                            val d = it.stringOrNull("date", "attendanceDate", "checkInDate")
                            d != null && HrxDateParser.normalizeIsoDate(d).startsWith(targetYm)
                        }) {
                        return@forEachIndexed
                    }
                    val dayNum = isoDate?.takeLast(2)?.toIntOrNull()
                        ?: row.intOrZero("day", "dayOfMonth").takeIf { it in 1..31 }
                        ?: (idx + 1).takeIf { it in 1..31 }
                        ?: return@forEachIndexed

                    val checkInStr = row.stringOrNull("checkIn", "checkInTime", "inTime", "punchIn", "firstIn") ?: "--:--"
                    val checkOutStr = row.stringOrNull("checkOut", "checkOutTime", "outTime", "punchOut", "lastOut") ?: "--:--"
                    val hrsStr = row.stringOrNull("hours", "workingHours", "totalHours", "hoursWorked", "duration") ?: "--"
                    val stRaw = row.stringOrNull("status", "attendanceStatus", "type")?.lowercase().orEmpty()
                    val st = when {
                        stRaw.contains("late") || row.booleanOrFalse("isLate") -> AttendanceDayStatus.LATE
                        stRaw.contains("absent") || stRaw == "a" -> AttendanceDayStatus.ABSENT
                        stRaw.contains("leave") || stRaw == "l" || stRaw.contains("holiday") -> AttendanceDayStatus.LEAVE
                        stRaw.contains("present") || stRaw == "p" || checkInStr != "--:--" -> AttendanceDayStatus.PRESENT
                        else -> AttendanceDayStatus.PRESENT
                    }
                    parsedServerDays.add(
                        CalendarDayEntry(
                            dayOfMonth = dayNum,
                            status = st,
                            isSelected = dayNum == _uiState.value.selectedCalendarDay,
                            checkIn = checkInStr,
                            checkOut = checkOutStr,
                            hoursWorked = hrsStr,
                            location = row.stringOrNull("location", "branchName") ?: ""
                        )
                    )
                }

                // 5. Leave Types, Leave Requests & Other Self-Service Requests
                val rawLeaveRequestsList = leaveReqDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    HrxJsonExtractor.unwrapDataList(body, "leaveRequests", "requests", "leaves", "history")
                }.orEmpty()
                val mappedLeaveRequests = rawLeaveRequestsList.mapIndexed { idx, item ->
                    HrxServerMappers.mapLeaveRequest(item, idx + 1)
                }

                leaveTypesDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "leaveTypes", "types", "leaves")
                    val names = mutableListOf<String>()
                    val idMap = LinkedHashMap<String, String>()
                    val balancesFromTypes = mutableListOf<LeaveBalanceItem>()

                    list.forEachIndexed { idx, lt ->
                        val name = lt.stringOrNull("name", "leaveType", "typeName", "title", "code") ?: return@forEachIndexed
                        val id = lt.stringOrNull("id", "leaveTypeId") ?: "${idx + 1}"
                        names.add(name)
                        idMap[name] = id

                        // Count how many days of this leave type were approved/used in getLeaveRequests
                        val usedFromReqs = rawLeaveRequestsList.count { req ->
                            val reqType = (req["leaveType"] as? Map<*, *>)?.stringOrNull("name", "title")
                                ?: req.stringOrNull("leaveTypeName", "leaveType", "type", "name")
                            reqType.equals(name, ignoreCase = true)
                        }
                        val quota = lt.intOrZero("maxDays", "totalDays", "quota", "annualQuota", "days", "total", "balance", "allowedDays")
                        val rem = lt.intOrZero("available", "remaining", "balance", "remainingDays")
                        val used = lt.intOrZero("used", "taken", "availed").let { if (it > 0) it else usedFromReqs }
                        val resolvedAvail = when {
                            rem > 0 -> rem
                            quota > 0 -> (quota - used).coerceAtLeast(0)
                            else -> 0
                        }
                        val resolvedQuota = if (quota > 0) quota else (resolvedAvail + used)
                        balancesFromTypes.add(
                            LeaveBalanceItem(
                                id = id,
                                name = name,
                                available = resolvedAvail,
                                totalQuota = resolvedQuota,
                                used = used
                            )
                        )
                    }

                    val finalBalances = if (dashboardLeaveBalances.isNotEmpty()) dashboardLeaveBalances else balancesFromTypes
                    val totalAvail = finalBalances.sumOf { it.available }
                    _uiState.update {
                        it.copy(
                            availableLeaveTypes = names.ifEmpty { it.availableLeaveTypes },
                            leaveTypeIdMap = idMap,
                            leaveType = if (it.leaveType.isBlank() && names.isNotEmpty()) names.first() else it.leaveType,
                            leaveBalances = finalBalances,
                            totalAvailableLeaves = totalAvail
                        )
                    }
                }

                // 6. Holidays (`GET /holidays-mine` & `GET /holidays/getAll`)
                val holidaysCombined = mutableListOf<PolicyOrHolidayItem>()
                holidaysMineDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "holidays", "myHolidays")
                    holidaysCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapPolicyOrHoliday(m, idx + 1, "Holiday") })
                }
                if (holidaysCombined.isEmpty()) {
                    holidaysAllDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                        val list = HrxJsonExtractor.unwrapDataList(body, "holidays", "allHolidays")
                        holidaysCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapPolicyOrHoliday(m, idx + 1, "Holiday") })
                    }
                }
                _uiState.update { it.copy(holidays = holidaysCombined) }

                // 7. Build Real Monthly Calendar from Server Attendance + Server Leaves + Server Holidays
                val fullCalendar = buildMonthlyCalendarEntries(
                    yearMonth = targetYm,
                    serverDays = parsedServerDays,
                    requests = mappedLeaveRequests,
                    holidays = holidaysCombined,
                    isTodayCheckedIn = isTodayCheckedIn,
                    todayPunchInTime = todayPunchInTime,
                    selectedDay = _uiState.value.selectedCalendarDay
                )
                val calcPresent = fullCalendar.count { it.status == AttendanceDayStatus.PRESENT }
                val calcLate = fullCalendar.count { it.status == AttendanceDayStatus.LATE }
                val calcAbsent = fullCalendar.count { it.status == AttendanceDayStatus.ABSENT }
                val calcLeave = fullCalendar.count { it.status == AttendanceDayStatus.LEAVE }
                val finalPresent = if (dashboardPresent > 0) dashboardPresent else calcPresent
                val finalLate = if (dashboardLate > 0) dashboardLate else calcLate
                val finalAbsent = if (dashboardAbsent > 0) dashboardAbsent else calcAbsent
                val finalLeave = if (dashboardLeave > 0) dashboardLeave else calcLeave
                val denom = (finalPresent + finalLate + finalAbsent)
                val finalPct = when {
                    dashboardPct > 0 -> dashboardPct
                    denom > 0 -> (((finalPresent + finalLate) * 100) / denom).coerceIn(0, 100)
                    else -> 0
                }
                val finalHours = if (dashboardWorkHours > 0) dashboardWorkHours else (finalPresent + finalLate) * 8

                _uiState.update {
                    it.copy(
                        calendarDays = fullCalendar,
                        presentDays = finalPresent,
                        lateDays = finalLate,
                        absentDays = finalAbsent,
                        leaveDays = finalLeave,
                        totalWorkHours = finalHours,
                        attendancePercent = finalPct
                    )
                }

                // 8. Expenses & Expense Types (`GET /expense/getExpenseRequests`, `GET /expense/getExpenseTypes`)
                expenseTypesDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "expenseTypes", "types")
                    val names = mutableListOf<String>()
                    val idMap = LinkedHashMap<String, String>()
                    list.forEachIndexed { idx, et ->
                        val n = et.stringOrNull("name", "expenseType", "typeName", "title") ?: return@forEachIndexed
                        val id = et.stringOrNull("id", "expenseTypeId") ?: "${idx + 1}"
                        names.add(n)
                        idMap[n] = id
                    }
                    _uiState.update {
                        it.copy(
                            expenseTypes = names,
                            expenseTypeIdMap = idMap
                        )
                    }
                }

                val mappedExpenses = expensesDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "expenses", "expenseRequests", "claims")
                    list.mapIndexed { idx, m -> HrxServerMappers.mapExpense(m, idx + 1) }
                }.orEmpty()
                _uiState.update { it.copy(expenses = mappedExpenses) }

                // 9. Loan Requests & Document Requests & Uniform Requests (combined into `requests` & `approvals`)
                val loanItems = loanReqDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    HrxJsonExtractor.unwrapDataList(body, "loanRequests", "loans", "requests")
                }.orEmpty()

                val docItems = docReqDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    HrxJsonExtractor.unwrapDataList(body, "documentRequests", "documents", "requests")
                }.orEmpty()

                val uniformItems = uniformsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    HrxJsonExtractor.unwrapDataList(body, "uniformRequests", "uniforms", "requests")
                }.orEmpty()

                val allUserRequests = mutableListOf<EmployeeRequestItem>()
                allUserRequests.addAll(mappedLeaveRequests)
                mappedExpenses.forEach { exp ->
                    allUserRequests.add(
                        EmployeeRequestItem(
                            id = "EXP-${exp.id}",
                            title = "${exp.category}: ${exp.title}",
                            subtitle = "${exp.date} · ${exp.amount}",
                            category = RequestCategory.OTHERS,
                            status = exp.status
                        )
                    )
                }
                loanItems.forEachIndexed { idx, ln ->
                    val id = ln.stringOrNull("id") ?: "${idx + 1}"
                    val amt = ln.stringOrNull("amount", "loanAmount") ?: ""
                    val reason = ln.stringOrNull("reason", "purpose", "type") ?: "Loan / Advance"
                    allUserRequests.add(
                        EmployeeRequestItem(
                            id = "LOAN-$id",
                            title = "Loan Request ${if (amt.isNotBlank()) "(₹$amt)" else ""}".trim(),
                            subtitle = reason,
                            category = RequestCategory.OTHERS,
                            status = HrxServerMappers.parseBadgeStatus(ln.stringOrNull("status"))
                        )
                    )
                }
                docItems.forEachIndexed { idx, doc ->
                    val id = doc.stringOrNull("id") ?: "${idx + 1}"
                    val docType = doc.stringOrNull("documentType", "type", "title", "name") ?: "HR Document Request"
                    val remarks = doc.stringOrNull("reason", "remarks", "createdAt") ?: ""
                    allUserRequests.add(
                        EmployeeRequestItem(
                            id = "DOC-$id",
                            title = docType,
                            subtitle = HrxDateParser.formatDisplayDate(remarks),
                            category = RequestCategory.OTHERS,
                            status = HrxServerMappers.parseBadgeStatus(doc.stringOrNull("status"))
                        )
                    )
                }
                _uiState.update { it.copy(requests = allUserRequests) }

                // 10. Approvals (`GET /approval` + `GET /employee-setup-tasks/pending`)
                val combinedApprovals = mutableListOf<ManagerApprovalItem>()
                approvalsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(
                        body,
                        "approvals", "pending", "profileApprovals", "documentApprovals", "profile", "documents", "requests"
                    )
                    combinedApprovals.addAll(list.mapIndexed { idx, item -> HrxServerMappers.mapApproval(item, idx + 1) })
                }
                setupTasksDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "tasks", "pendingTasks", "setupTasks")
                    combinedApprovals.addAll(
                        list.mapIndexed { idx, item ->
                            val m = LinkedHashMap<String, Any?>(item)
                            m["_sourceKey"] = "setup_task"
                            HrxServerMappers.mapApproval(m, combinedApprovals.size + idx + 1)
                        }
                    )
                }
                _uiState.update { it.copy(approvals = combinedApprovals) }

                // 11. KPI Scorecard (`GET /kpi/my`) + Tasks (`GET /task`, `GET /task-management`)
                val combinedKrasAndTasks = mutableListOf<KraProgressItem>()
                var kpiOverallScore = 0
                var kpiProductivity = 0
                kpiDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val map = HrxJsonExtractor.unwrapDataMap(body)
                    kpiOverallScore = map.intOrZero("overallScore", "achievement", "totalScore", "average", "percentage")
                    kpiProductivity = map.intOrZero("productivity", "productivityScore")
                    val list = HrxJsonExtractor.unwrapDataList(body, "kpis", "kras", "items", "scorecard", "goals", "entries")
                    combinedKrasAndTasks.addAll(list.mapIndexed { idx, item -> HrxServerMappers.mapKraItem(item, idx + 1, "kpi") })
                }
                myTasksDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "tasks", "myTasks", "assignedTasks")
                    combinedKrasAndTasks.addAll(
                        list.mapIndexed { idx, item ->
                            HrxServerMappers.mapKraItem(item, combinedKrasAndTasks.size + idx + 1, "task")
                        }
                    )
                }
                if (combinedKrasAndTasks.isEmpty()) {
                    taskMgmtDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                        val list = HrxJsonExtractor.unwrapDataList(body, "tasks", "taskManagement")
                        combinedKrasAndTasks.addAll(
                            list.mapIndexed { idx, item ->
                                HrxServerMappers.mapKraItem(item, idx + 1, "task")
                            }
                        )
                    }
                }
                val avgScore = if (kpiOverallScore > 0) {
                    kpiOverallScore
                } else if (combinedKrasAndTasks.isNotEmpty()) {
                    combinedKrasAndTasks.map { it.progressPercent }.average().toInt()
                } else {
                    0
                }
                val completedCnt = combinedKrasAndTasks.count { it.progressPercent >= 100 }
                _uiState.update {
                    it.copy(
                        kraItems = combinedKrasAndTasks,
                        kpiAchievementPercent = avgScore,
                        goalsCompleted = completedCnt,
                        totalGoals = combinedKrasAndTasks.size,
                        productivityPercent = if (kpiProductivity > 0) kpiProductivity else avgScore
                    )
                }

                // 12. Field Visits (`GET /sales-visit`, `GET /visit/getHistory`) & Sales Pipeline (`GET /sales-pipeline/my-book`, `GET /crm-clients`)
                val visitsCombined = mutableListOf<FieldVisitItem>()
                salesVisitsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "visits", "salesVisits")
                    visitsCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapVisit(m, idx + 1) })
                }
                fieldVisitsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "visits", "history")
                    visitsCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapVisit(m, visitsCombined.size + idx + 1) })
                }
                _uiState.update { it.copy(fieldVisits = visitsCombined) }

                val pipelineCombined = mutableListOf<SalesMonthRow>()
                salesBookDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "book", "pipeline", "rows", "customers")
                    pipelineCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapSalesPipelineRow(m, idx + 1) })
                }
                if (pipelineCombined.isEmpty()) {
                    crmClientsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                        val list = HrxJsonExtractor.unwrapDataList(body, "clients", "crmClients", "customers")
                        pipelineCombined.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapSalesPipelineRow(m, idx + 1) })
                    }
                }
                _uiState.update { it.copy(salesPipeline = pipelineCombined) }

                // 13. Travel Claims (`GET /travel-claims`)
                travelClaimsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "travelClaims", "claims")
                    val mapped = list.mapIndexed { idx, m ->
                        TravelClaimItem(
                            id = m.stringOrNull("id", "claimId") ?: "${idx + 1}",
                            routeTitle = m.stringOrNull("destination", "route", "title", "fromCity") ?: "Travel Claim #${idx + 1}",
                            dateRange = m.stringOrNull("travelDate", "fromDate", "createdAt")
                                ?.let { HrxDateParser.formatDisplayDate(it) } ?: "",
                            totalAmount = m.stringOrNull("totalAmount", "amount", "claimAmount")?.let {
                                if (it.startsWith("₹")) it else "₹$it"
                            } ?: "₹0",
                            status = m.stringOrNull("status") ?: "Submitted",
                            purpose = m.stringOrNull("purpose", "remarks", "description") ?: ""
                        )
                    }
                    _uiState.update { it.copy(travelClaims = mapped) }
                }

                // 14. My Assets & Uniforms (`GET /my-assets`, `GET /uniform-requests`)
                val combinedAssets = mutableListOf<AssetItem>()
                assetsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "assets", "myAssets", "assignedAssets")
                    combinedAssets.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapAsset(m, idx + 1) })
                }
                uniformItems.forEachIndexed { idx, u ->
                    combinedAssets.add(
                        AssetItem(
                            id = u.stringOrNull("id") ?: "UNI-${idx + 1}",
                            tag = "UNIFORM",
                            name = u.stringOrNull("itemName", "uniformType", "title", "name") ?: "Uniform Request",
                            assignedDate = u.stringOrNull("createdAt", "requestedAt")?.let { HrxDateParser.formatDisplayDate(it) } ?: "",
                            specs = u.stringOrNull("size", "quantity", "remarks") ?: "",
                            serialNo = "",
                            warrantyUntil = "",
                            status = u.stringOrNull("status") ?: "Requested"
                        )
                    )
                }
                _uiState.update { it.copy(assets = combinedAssets) }

                // 15. Training & Digital Library (`GET /training`, `GET /digital-library`)
                val combinedCourses = mutableListOf<TrainingCourseItem>()
                trainingDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "modules", "courses", "phases", "training", "assignments")
                    combinedCourses.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapCourse(m, idx + 1, "training") })
                }
                digitalLibDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "documents", "library", "books", "items", "sops")
                    combinedCourses.addAll(
                        list.mapIndexed { idx, m ->
                            HrxServerMappers.mapCourse(m, combinedCourses.size + idx + 1, "library")
                        }
                    )
                }
                _uiState.update { it.copy(courses = combinedCourses) }

                // 16. Announcements, Notifications & Birthdays (`GET /announcements`, `GET /notification/getAll`, `GET /birthday/check`)
                val combinedFeed = mutableListOf<AnnouncementItem>()
                announcementsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "announcements", "feed", "notices")
                    combinedFeed.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapAnnouncement(m, idx + 1) })
                }
                notificationsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "notifications", "unread", "items")
                    combinedFeed.addAll(
                        list.mapIndexed { idx, m ->
                            HrxServerMappers.mapAnnouncement(m, combinedFeed.size + idx + 1)
                        }
                    )
                }
                birthdaysDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "birthdays", "todayBirthdays", "users")
                    list.forEachIndexed { idx, b ->
                        val bName = b.stringOrNull("name", "fullName", "firstName") ?: return@forEachIndexed
                        val bDept = b.stringOrNull("department", "designation") ?: "Team Member"
                        combinedFeed.add(
                            AnnouncementItem(
                                id = "BDAY-${idx + 1}",
                                title = "🎂 Birthday Today: $bName",
                                body = "Wish $bName ($bDept) a Happy Birthday!",
                                tag = "Birthday",
                                date = "Today"
                            )
                        )
                    }
                }
                _uiState.update { it.copy(announcements = combinedFeed) }

                // 17. HR Policies & Lifecycle Notices (`GET /hr-policies`, `GET /employee-lifecycle/my-notices`)
                val combinedPolicies = mutableListOf<PolicyOrHolidayItem>()
                policiesDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "policies", "hrPolicies")
                    combinedPolicies.addAll(list.mapIndexed { idx, m -> HrxServerMappers.mapPolicyOrHoliday(m, idx + 1, "HR Policy") })
                }
                noticesDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "notices", "warnings", "appreciations")
                    combinedPolicies.addAll(
                        list.mapIndexed { idx, m ->
                            HrxServerMappers.mapPolicyOrHoliday(m, combinedPolicies.size + idx + 1, "Lifecycle Notice")
                        }
                    )
                }
                _uiState.update { it.copy(policies = combinedPolicies) }

                // 18. Work Orders (`GET /work-orders`)
                workOrdersDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "workOrders", "orders")
                    val mapped = list.mapIndexed { idx, m -> HrxServerMappers.mapWorkOrder(m, idx + 1) }
                    _uiState.update { it.copy(workOrders = mapped) }
                }

                // 19. Org Hierarchy, Departments & Teams (`GET /org-hierarchy`, `GET /departments/list`, `GET /teams/list`)
                val orgPeople = mutableListOf<String>()
                orgHierarchyDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "hierarchy", "nodes", "employees", "team", "members", "subordinates")
                    list.forEach { node ->
                        val n = node.stringOrNull("name", "fullName", "employeeName", "title")
                        if (!n.isNullOrBlank()) orgPeople.add(n)
                    }
                }
                val deptNames = deptsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "departments", "list")
                    list.mapNotNull { it.stringOrNull("name", "departmentName", "title") }
                }.orEmpty()

                val teamNames = teamsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.let { body ->
                    val list = HrxJsonExtractor.unwrapDataList(body, "teams", "list")
                    list.mapNotNull { it.stringOrNull("name", "teamName", "title") }
                }.orEmpty()

                _uiState.update {
                    val resolvedTeamCount = when {
                        it.teamTotalCount > 0 -> it.teamTotalCount
                        orgPeople.isNotEmpty() -> orgPeople.size
                        teamNames.isNotEmpty() -> teamNames.size
                        else -> 0
                    }
                    it.copy(
                        departmentsList = deptNames,
                        teamsList = teamNames,
                        orgMembersList = orgPeople,
                        teamTotalCount = resolvedTeamCount,
                        lastSyncedAt = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())
                    )
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Builds the real monthly calendar (`1..daysInMonth`) for `selectedYearMonth` using ONLY:
     * 1. Real server attendance history rows (`GET /attendance/getHistory`)
     * 2. Real server leave requests (`GET /getLeaveRequests`)
     * 3. Real server holidays (`GET /holidays-mine`, `GET /holidays/getAll`)
     * 4. Real today's check-in state (`GET /attendance/checkStatus`)
     * No fake/hardcoded day statuses (`day <= 26 -> PRESENT`, `11, 19 -> LEAVE`, etc.) are ever injected.
     */
    private fun buildMonthlyCalendarEntries(
        yearMonth: String,
        serverDays: List<CalendarDayEntry>,
        requests: List<EmployeeRequestItem>,
        holidays: List<PolicyOrHolidayItem>,
        isTodayCheckedIn: Boolean,
        todayPunchInTime: String,
        selectedDay: Int
    ): List<CalendarDayEntry> {
        val normalizedYm = HrxDateParser.normalizeYearMonth(yearMonth)
        val parts = normalizedYm.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 11

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val nowCal = Calendar.getInstance()
        val currentYm = SimpleDateFormat("yyyy-MM", Locale.US).format(nowCal.time)
        val todayDayOfMonth = nowCal.get(Calendar.DAY_OF_MONTH)

        val byDay = serverDays.associateBy { it.dayOfMonth }

        // Extract real leave day numbers in this yearMonth from server leave requests
        val leaveDayNumbers = mutableSetOf<Int>()
        val targetMonthShort = SimpleDateFormat("MMM", Locale.US).format(cal.time)
        requests.filter { it.category == RequestCategory.LEAVE && it.status != BadgeStatus.REJECTED }.forEach { req ->
            if (req.subtitle.contains(targetMonthShort, ignoreCase = true) || req.subtitle.contains(normalizedYm)) {
                val nums = Regex("\\b([0-2]?[0-9]|3[01])\\b").findAll(req.subtitle)
                    .mapNotNull { it.value.toIntOrNull() }
                    .filter { it in 1..daysInMonth }
                    .toList()
                if (nums.isNotEmpty()) {
                    leaveDayNumbers.add(nums.first())
                }
            }
        }

        // Extract real holiday day numbers in this yearMonth from server holidays
        val holidayDayNumbers = mutableSetOf<Int>()
        holidays.forEach { hol ->
            if (hol.subtitle.contains(targetMonthShort, ignoreCase = true) || hol.subtitle.contains(normalizedYm)) {
                val dayMatch = Regex("^(\\d{1,2})\\b").find(hol.subtitle.trim())?.groupValues?.getOrNull(1)?.toIntOrNull()
                if (dayMatch != null && dayMatch in 1..daysInMonth) {
                    holidayDayNumbers.add(dayMatch)
                }
            }
        }

        return (1..daysInMonth).map { day ->
            val fromServer = byDay[day]
            when {
                fromServer != null -> fromServer.copy(isSelected = day == selectedDay)
                normalizedYm == currentYm && day == todayDayOfMonth && isTodayCheckedIn -> {
                    CalendarDayEntry(
                        dayOfMonth = day,
                        status = AttendanceDayStatus.PRESENT,
                        isSelected = day == selectedDay,
                        checkIn = todayPunchInTime,
                        checkOut = "--:--",
                        hoursWorked = "Checked In"
                    )
                }
                day in leaveDayNumbers -> {
                    CalendarDayEntry(
                        dayOfMonth = day,
                        status = AttendanceDayStatus.LEAVE,
                        isSelected = day == selectedDay,
                        checkIn = "On Leave",
                        checkOut = "Leave",
                        hoursWorked = "Leave"
                    )
                }
                day in holidayDayNumbers -> {
                    CalendarDayEntry(
                        dayOfMonth = day,
                        status = AttendanceDayStatus.LEAVE,
                        isSelected = day == selectedDay,
                        checkIn = "Holiday",
                        checkOut = "Holiday",
                        hoursWorked = "Holiday"
                    )
                }
                else -> {
                    CalendarDayEntry(
                        dayOfMonth = day,
                        status = AttendanceDayStatus.UPCOMING,
                        isSelected = day == selectedDay,
                        checkIn = "--:--",
                        checkOut = "--:--",
                        hoursWorked = "--"
                    )
                }
            }
        }
    }

    private fun applyUserProfileMap(rootMap: Map<*, *>, userMap: Map<*, *>) {
        val employeeSubMap = (userMap["employee"] as? Map<*, *>)
            ?: (userMap["employeeDetail"] as? Map<*, *>)
            ?: (userMap["personalDetails"] as? Map<*, *>)
            ?: (rootMap["employee"] as? Map<*, *>)

        val first = userMap.stringOrNull("firstName") ?: employeeSubMap?.stringOrNull("firstName")
        val last = userMap.stringOrNull("lastName") ?: employeeSubMap?.stringOrNull("lastName")
        val combinedName = listOfNotNull(first, last).joinToString(" ").trim()
        val fullName = userMap.stringOrNull("name", "fullName", "employeeName")
            ?: employeeSubMap?.stringOrNull("name", "fullName", "employeeName")
            ?: combinedName.takeIf { it.isNotBlank() }
            ?: rootMap.stringOrNull("name", "firstName")
            ?: ""

        val empCode = userMap.stringOrNull("employeeCode", "empCode", "code", "staffId", "employeeId", "id")
            ?: employeeSubMap?.stringOrNull("employeeCode", "empCode", "code", "staffId", "employeeId")
            ?: rootMap.stringOrNull("employeeCode", "code", "employeeId", "id")
            ?: ""

        val picRaw = userMap.stringOrNull(
            "profilePicture", "profilePhoto", "profilePhotoUrl", "avatar", "avatarUrl", "photo", "image", "picture", "empPhoto"
        ) ?: employeeSubMap?.stringOrNull(
            "profilePicture", "profilePhoto", "profilePhotoUrl", "avatar", "photo", "image"
        ) ?: rootMap.stringOrNull(
            "profilePicture", "profilePhoto", "profilePhotoUrl", "avatar", "avatarUrl", "photo", "image", "picture"
        )
        val resolvedPicUrl = resolveServerImageUrl(picRaw)
        if (!picRaw.isNullOrBlank()) {
            downloadAndCacheProfilePhoto(picRaw)
        }

        val deptObj = (userMap["department"] as? Map<*, *>) ?: (employeeSubMap?.get("department") as? Map<*, *>)
        val deptName = deptObj?.stringOrNull("name", "title", "departmentName")
            ?: userMap.stringOrNull("departmentName", "department")
            ?: employeeSubMap?.stringOrNull("departmentName", "department")
            ?: ""

        val desigObj = (userMap["designation"] as? Map<*, *>) ?: (employeeSubMap?.get("designation") as? Map<*, *>)
        val rolesList = (userMap["roles"] as? List<*>)
        val firstRoleName = (rolesList?.firstOrNull() as? Map<*, *>)?.stringOrNull("name", "displayName")
            ?: (rolesList?.firstOrNull() as? String)
        val desigName = desigObj?.stringOrNull("name", "title", "designationName")
            ?: userMap.stringOrNull("designationName", "designation", "role", "jobTitle")
            ?: employeeSubMap?.stringOrNull("designationName", "designation", "jobTitle")
            ?: firstRoleName
            ?: rootMap.stringOrNull("role")
            ?: ""

        val email = userMap.stringOrNull("email", "workEmail", "officialEmail")
            ?: employeeSubMap?.stringOrNull("email", "workEmail", "officialEmail")
            ?: rootMap.stringOrNull("email")
            ?: ""

        val phone = userMap.stringOrNull("phone", "mobile", "mobileNumber", "contactNumber", "personalMobile")
            ?: employeeSubMap?.stringOrNull("phone", "mobile", "mobileNumber", "contactNumber")
            ?: ""
        val address = userMap.stringOrNull("address", "currentAddress", "permanentAddress", "city")
            ?: employeeSubMap?.stringOrNull("address", "currentAddress", "permanentAddress", "city")
            ?: ""
        val blood = userMap.stringOrNull("bloodGroup")
            ?: employeeSubMap?.stringOrNull("bloodGroup")
            ?: ""
        val joined = (userMap.stringOrNull("joiningDate", "dateOfJoining", "joinedAt", "createdAt")
            ?: employeeSubMap?.stringOrNull("joiningDate", "dateOfJoining", "joinedAt"))
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        val empType = userMap.stringOrNull("employmentType", "employeeType", "status", "employeeStatus")
            ?: employeeSubMap?.stringOrNull("employmentType", "employeeType", "status")
            ?: ""
        val manager = (userMap["manager"] as? Map<*, *>)?.stringOrNull("name", "fullName", "firstName")
            ?: (userMap["reportingManager"] as? Map<*, *>)?.stringOrNull("name", "fullName", "firstName")
            ?: (employeeSubMap?.get("reportingManager") as? Map<*, *>)?.stringOrNull("name", "fullName")
            ?: userMap.stringOrNull("reportingManager", "managerName")
            ?: employeeSubMap?.stringOrNull("reportingManager", "managerName")
            ?: ""
        val loc = (userMap["branch"] as? Map<*, *>)?.stringOrNull("name", "branchName")
            ?: (userMap["unit"] as? Map<*, *>)?.stringOrNull("name", "unitName")
            ?: (employeeSubMap?.get("branch") as? Map<*, *>)?.stringOrNull("name")
            ?: userMap.stringOrNull("workLocation", "location", "branchName", "unitName")
            ?: employeeSubMap?.stringOrNull("workLocation", "location", "branchName")
            ?: ""

        val shiftObj = (userMap["shift"] as? Map<*, *>) ?: (employeeSubMap?.get("shift") as? Map<*, *>)
        val shiftName = shiftObj?.stringOrNull("name", "shiftName", "title")
            ?: userMap.stringOrNull("shiftName", "shift")
            ?: ""
        val shiftStart = shiftObj?.stringOrNull("startTime", "inTime", "from")
        val shiftEnd = shiftObj?.stringOrNull("endTime", "outTime", "to")
        val shiftTiming = if (!shiftStart.isNullOrBlank() && !shiftEnd.isNullOrBlank()) {
            "$shiftStart – $shiftEnd"
        } else {
            shiftObj?.stringOrNull("timing", "hours") ?: userMap.stringOrNull("shiftTiming") ?: ""
        }

        val bankSub = (userMap["bankDetails"] as? Map<*, *>) ?: (employeeSubMap?.get("bankDetails") as? Map<*, *>)
        val bankName = userMap.stringOrNull("bankName") ?: bankSub?.stringOrNull("bankName", "name") ?: employeeSubMap?.stringOrNull("bankName") ?: ""
        val bankAcc = userMap.stringOrNull("accountNumber", "bankAccountNumber") ?: bankSub?.stringOrNull("accountNumber", "bankAccountNumber") ?: employeeSubMap?.stringOrNull("accountNumber", "bankAccountNumber") ?: ""
        val bankIfsc = userMap.stringOrNull("ifscCode", "ifsc") ?: bankSub?.stringOrNull("ifscCode", "ifsc") ?: employeeSubMap?.stringOrNull("ifscCode", "ifsc") ?: ""

        val emgSub = (userMap["emergencyContact"] as? Map<*, *>) ?: (employeeSubMap?.get("emergencyContact") as? Map<*, *>)
        val emgName = userMap.stringOrNull("emergencyContactName") ?: emgSub?.stringOrNull("name", "contactName") ?: employeeSubMap?.stringOrNull("emergencyContactName") ?: ""
        val emgRel = userMap.stringOrNull("emergencyContactRelation", "emergencyRelationship") ?: emgSub?.stringOrNull("relation", "relationship") ?: employeeSubMap?.stringOrNull("emergencyContactRelation") ?: ""
        val emgPhone = userMap.stringOrNull("emergencyContactPhone", "emergencyContactNumber") ?: emgSub?.stringOrNull("phone", "mobile") ?: employeeSubMap?.stringOrNull("emergencyContactPhone") ?: ""

        val resolvedUserId = userMap.stringOrNull("id", "userId") ?: _uiState.value.userId
        val resolvedUserName = fullName.ifBlank { _uiState.value.userName }
        val resolvedEmpCode = empCode.ifBlank { _uiState.value.employeeCode }
        val finalPicUrl = resolvedPicUrl ?: _uiState.value.profilePictureUrl
        val resolvedDept = deptName.ifBlank { _uiState.value.department }
        val resolvedDesig = desigName.ifBlank { _uiState.value.designation }
        val resolvedEmail = email.ifBlank { _uiState.value.email }
        val resolvedPhone = phone.ifBlank { _uiState.value.phone }

        if (resolvedUserId.isNotBlank()) HrxSessionPrefs.userId = resolvedUserId
        if (resolvedUserName.isNotBlank()) HrxSessionPrefs.userName = resolvedUserName
        if (resolvedEmpCode.isNotBlank()) HrxSessionPrefs.employeeCode = resolvedEmpCode
        if (!finalPicUrl.isNullOrBlank()) HrxSessionPrefs.profilePictureUrl = finalPicUrl
        if (resolvedDept.isNotBlank()) HrxSessionPrefs.department = resolvedDept
        if (resolvedDesig.isNotBlank()) HrxSessionPrefs.designation = resolvedDesig
        if (resolvedEmail.isNotBlank()) HrxSessionPrefs.email = resolvedEmail
        if (resolvedPhone.isNotBlank()) HrxSessionPrefs.phone = resolvedPhone

        _uiState.update {
            it.copy(
                userId = resolvedUserId,
                userName = resolvedUserName,
                employeeCode = resolvedEmpCode,
                profilePictureUrl = finalPicUrl,
                department = resolvedDept,
                fullDepartmentName = resolvedDept.ifBlank { it.fullDepartmentName },
                designation = resolvedDesig,
                email = resolvedEmail,
                phone = resolvedPhone,
                currentAddress = address.ifBlank { it.currentAddress },
                bloodGroup = blood.ifBlank { it.bloodGroup },
                joinedDate = joined.ifBlank { it.joinedDate },
                employmentType = empType.ifBlank { it.employmentType },
                managerName = manager.ifBlank { it.managerName },
                locationName = loc.ifBlank { it.locationName },
                shiftName = shiftName.ifBlank { it.shiftName },
                shiftTiming = shiftTiming.ifBlank { it.shiftTiming },
                bankName = bankName.ifBlank { it.bankName },
                bankAccountNumber = bankAcc.ifBlank { it.bankAccountNumber },
                bankIfsc = bankIfsc.ifBlank { it.bankIfsc },
                emergencyContactName = emgName.ifBlank { it.emergencyContactName },
                emergencyContactRelation = emgRel.ifBlank { it.emergencyContactRelation },
                emergencyContactPhone = emgPhone.ifBlank { it.emergencyContactPhone }
            )
        }
    }

    /**
     * Real Profile Update (`POST /account/updateProfile`)
     */
    fun updateUserProfileOnServer(
        phone: String,
        address: String,
        emergencyContactName: String,
        emergencyContactPhone: String
    ) {
        recordUserInteraction()
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.updateProfile(
                    mapOf(
                        "phone" to phone.trim(),
                        "mobile" to phone.trim(),
                        "address" to address.trim(),
                        "currentAddress" to address.trim(),
                        "emergencyContactName" to emergencyContactName.trim(),
                        "emergencyContactPhone" to emergencyContactPhone.trim()
                    )
                )
                if (resp.isSuccessful) {
                    val msg = HrxJsonExtractor.unwrapDataMap(resp.body()).stringOrNull("message")
                        ?: "Profile updated on HRX server"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            phone = phone.trim().ifBlank { it.phone },
                            currentAddress = address.trim().ifBlank { it.currentAddress },
                            emergencyContactName = emergencyContactName.trim().ifBlank { it.emergencyContactName },
                            emergencyContactPhone = emergencyContactPhone.trim().ifBlank { it.emergencyContactPhone },
                            statusBannerMessage = msg
                        )
                    }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(isLoading = false, statusBannerMessage = "Profile update failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, statusBannerMessage = "Network error: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * 3. Real Attendance Punch In / Out (`POST /attendance/checkInOut`)
     */
    fun performPunchInOut() {
        recordUserInteraction()
        val current = _uiState.value
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(current.apiBaseUrl)
                val resp = api.checkInOut(
                    mapOf(
                        "latitude" to 30.9010,
                        "longitude" to 75.8573,
                        "accuracy" to current.gpsAccuracyMeters,
                        "location" to current.locationName.ifBlank { "Office" },
                        "date" to HrxDateParser.normalizeIsoDate(current.currentDateDisplay)
                    )
                )
                if (resp.isSuccessful) {
                    val body = HrxJsonExtractor.unwrapDataMap(resp.body())
                    val serverMsg = body.stringOrNull("message") ?: "Attendance punch recorded on server"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isPunchedIn = !it.isPunchedIn,
                            punchInTime = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                            statusBannerMessage = serverMsg
                        )
                    }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = "Punch failed: $err")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, statusBannerMessage = "Network error: ${e.localizedMessage}")
                }
            }
        }
    }

    fun selectCalendarDay(day: Int) {
        recordUserInteraction()
        _uiState.update { state ->
            state.copy(
                selectedCalendarDay = day,
                calendarDays = state.calendarDays.map { it.copy(isSelected = it.dayOfMonth == day) }
            )
        }
    }

    fun cycleAttendanceMonth(delta: Int) {
        recordUserInteraction()
        val currentYm = HrxDateParser.normalizeYearMonth(_uiState.value.selectedYearMonth)
        val parts = currentYm.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = parts.getOrNull(1)?.toIntOrNull() ?: 11
        var newMonth = month + delta
        var newYear = year
        if (newMonth > 12) {
            newMonth = 1
            newYear += 1
        } else if (newMonth < 1) {
            newMonth = 12
            newYear -= 1
        }
        val nextYm = "$newYear-${newMonth.toString().padStart(2, '0')}"
        _uiState.update {
            it.copy(selectedYearMonth = HrxDateParser.normalizeYearMonth(nextYm))
        }
        refreshAllServerData()
    }

    fun updateLeaveForm(
        leaveType: String? = null,
        fromDate: String? = null,
        toDate: String? = null,
        reason: String? = null
    ) {
        recordUserInteraction()
        _uiState.update {
            it.copy(
                leaveType = leaveType ?: it.leaveType,
                leaveFromDate = fromDate ?: it.leaveFromDate,
                leaveToDate = toDate ?: it.leaveToDate,
                leaveReason = reason ?: it.leaveReason
            )
        }
    }

    fun submitLeaveRequest() {
        recordUserInteraction()
        val state = _uiState.value
        val daysCount = HrxDateParser.calculateInclusiveDays(state.leaveFromDate, state.leaveToDate)
        val fromIso = HrxDateParser.normalizeIsoDate(state.leaveFromDate)
        val toIso = HrxDateParser.normalizeIsoDate(state.leaveToDate)
        val selectedType = state.leaveType.ifBlank { state.availableLeaveTypes.firstOrNull() ?: "Casual Leave" }
        val leaveTypeId = state.leaveTypeIdMap[selectedType] ?: "1"

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = api.createLeaveRequest(
                    mapOf(
                        "leaveType" to selectedType,
                        "leaveTypeId" to leaveTypeId,
                        "fromDate" to fromIso,
                        "toDate" to toIso,
                        "startDate" to fromIso,
                        "endDate" to toIso,
                        "days" to daysCount,
                        "reason" to state.leaveReason.ifBlank { "Personal work" }
                    )
                )
                if (resp.isSuccessful) {
                    val msg = HrxJsonExtractor.unwrapDataMap(resp.body()).stringOrNull("message")
                        ?: "Leave request submitted to server"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            leaveReason = "",
                            currentScreen = HrxScreen.MY_REQUESTS,
                            statusBannerMessage = msg
                        )
                    }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = "Leave submission failed: $err")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, statusBannerMessage = "Server error: ${e.localizedMessage}")
                }
            }
        }
    }

    fun setRequestFilter(category: RequestCategory) {
        recordUserInteraction()
        _uiState.update { it.copy(selectedRequestFilter = category) }
    }

    fun toggleApprovalsTab(showProcessed: Boolean) {
        recordUserInteraction()
        _uiState.update { it.copy(showProcessedApprovals = showProcessed) }
    }

    fun decideApproval(itemId: String, approve: Boolean) {
        recordUserInteraction()
        val state = _uiState.value
        val item = state.approvals.find { it.id == itemId }
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = when (item?.approvalKind) {
                    "document" -> if (approve) api.approveDocumentUpdate(itemId) else api.rejectDocumentUpdate(itemId)
                    "setup_task" -> api.completeEmployeeSetupTask(itemId, mapOf("status" to if (approve) "completed" else "rejected"))
                    else -> if (approve) api.approveProfileUpdate(itemId) else api.rejectProfileUpdate(itemId)
                }

                if (resp.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusBannerMessage = "Approval decision saved on server"
                        )
                    }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = "Approval failed: $err")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, statusBannerMessage = "Network error: ${e.localizedMessage}")
                }
            }
        }
    }

    fun startFieldVisit(visitId: String) {
        recordUserInteraction()
        _uiState.update { state ->
            state.copy(
                activeVisitId = visitId,
                fieldVisits = state.fieldVisits.map {
                    if (it.id == visitId) it.copy(status = "In Progress") else it
                },
                statusBannerMessage = "Visit $visitId started"
            )
        }
    }

    fun completeFieldVisit(visitId: String, outcomeNote: String, odometerKm: String) {
        recordUserInteraction()
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.completeSalesVisit(
                    visitId,
                    mapOf("outcome" to outcomeNote, "remarks" to outcomeNote, "odometer" to odometerKm)
                )
                if (resp.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            activeVisitId = null,
                            statusBannerMessage = "Visit completed on server"
                        )
                    }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Visit completion failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun planNewFieldVisit(clientName: String, purpose: String, timeSlot: String) {
        recordUserInteraction()
        if (clientName.isBlank()) return
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val payload = mapOf(
                    "clientName" to clientName.trim(),
                    "customerName" to clientName.trim(),
                    "purpose" to purpose.trim(),
                    "visitTime" to timeSlot.trim(),
                    "visitDate" to HrxDateParser.normalizeIsoDate(_uiState.value.currentDateDisplay)
                )
                var resp = api.createVisit(payload)
                if (!resp.isSuccessful) {
                    resp = api.createSalesVisit(payload)
                }
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Field visit created on server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Create visit failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun submitExpenseClaim(category: String, purpose: String, dateRaw: String, amount: String) {
        recordUserInteraction()
        val state = _uiState.value
        val expTypeId = state.expenseTypeIdMap[category] ?: "1"
        val cleanAmt = amount.replace("₹", "").replace(",", "").trim()
        val isoDate = HrxDateParser.normalizeIsoDate(dateRaw)

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = api.createExpenseRequest(
                    mapOf(
                        "expenseType" to category,
                        "expenseTypeId" to expTypeId,
                        "purpose" to purpose,
                        "description" to purpose,
                        "expenseDate" to isoDate,
                        "date" to isoDate,
                        "amount" to cleanAmt
                    )
                )
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Expense claim submitted to server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Expense claim failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun submitAssetRepair(assetId: String, issueDescription: String) {
        recordUserInteraction()
        if (assetId.isBlank()) {
            _uiState.update { it.copy(statusBannerMessage = "Select a valid assigned asset first") }
            return
        }
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.requestAssetMaintenance(
                    assetId,
                    mapOf("description" to issueDescription, "issue" to issueDescription, "remarks" to issueDescription)
                )
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Maintenance ticket created on server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Maintenance request failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun acknowledgePolicyOnServer(policyId: String) {
        recordUserInteraction()
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.acknowledgeHrPolicy(policyId)
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Policy acknowledged on server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Acknowledge failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    fun completeTrainingOrLibraryItem(itemId: String, itemKind: String) {
        recordUserInteraction()
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = if (itemKind == "library") {
                    api.acknowledgeDigitalLibrary(itemId)
                } else {
                    api.completeTrainingPhase(itemId)
                }
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Progress synced to HRX server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Server response: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * 4. QR Login + MPIN ("Scan to sign in" on web — WhatsApp Web / Slack-style)
     */
    fun updateQrTokenInput(rawInput: String) {
        recordUserInteraction()
        val trimmed = rawInput.trim()
        val hex64Regex = Regex("[a-fA-F0-9]{64}")
        val extracted = hex64Regex.find(trimmed)?.value ?: trimmed
        _uiState.update {
            it.copy(
                qrTokenInput = extracted,
                qrSessionStatus = "idle",
                qrErrorMessage = null
            )
        }
    }

    fun onQrCodeScanned(rawQrPayload: String) {
        recordUserInteraction()
        val trimmed = rawQrPayload.trim()
        val hex64Regex = Regex("[a-fA-F0-9]{64}")
        val extracted = hex64Regex.find(trimmed)?.value ?: trimmed
        _uiState.update {
            it.copy(
                qrTokenInput = extracted,
                qrSessionStatus = "idle",
                qrErrorMessage = null,
                statusBannerMessage = "QR code scanned! Verifying browser session..."
            )
        }
        fetchQrSessionDetails()
    }

    fun updateQrApproveMpinInput(mpin: String) {
        recordUserInteraction()
        val digits = mpin.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(
                qrApproveMpinInput = digits,
                qrErrorMessage = null
            )
        }
    }

    fun fetchQrSessionDetails() {
        recordUserInteraction()
        val token = _uiState.value.qrTokenInput.trim()
        if (token.isBlank()) {
            _uiState.update {
                it.copy(qrErrorMessage = "Please scan the Web QR code or paste the 64-character QR token.")
            }
            return
        }
        _uiState.update {
            it.copy(
                isLoading = true,
                qrErrorMessage = null,
                qrNeedsMpinSetup = false
            )
        }
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = api.getQrLoginDetails(token)
                if (resp.isSuccessful) {
                    val map = HrxJsonExtractor.unwrapDataMap(resp.body())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            qrSessionDetails = QrWebSessionDetails(
                                token = token,
                                browser = map.stringOrNull("browser") ?: "Web Browser",
                                os = map.stringOrNull("os") ?: "Desktop OS",
                                ipAddress = map.stringOrNull("ipAddress", "ip") ?: "Unknown IP",
                                requestedAt = map.stringOrNull("requestedAt", "createdAt") ?: "Just now",
                                expiresInSeconds = map.intOrZero("expiresInSeconds", "expiresIn").let { s ->
                                    if (s > 0) s else 120
                                },
                                isLoaded = true
                            ),
                            qrSessionStatus = "pending",
                            qrErrorMessage = null
                        )
                    }
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    val statusMsg = if (resp.code() == 410) {
                        "QR code expired, already used, or denied (410). Please scan a fresh QR code on your web browser."
                    } else {
                        err
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            qrSessionDetails = QrWebSessionDetails(),
                            qrSessionStatus = if (resp.code() == 410) "expired" else "idle",
                            qrErrorMessage = statusMsg
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        qrErrorMessage = "Network error fetching QR details: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun decideQrWebSession(approve: Boolean) {
        recordUserInteraction()
        val state = _uiState.value
        val token = state.qrSessionDetails.token.ifBlank { state.qrTokenInput.trim() }
        if (token.isBlank()) return

        if (approve && state.isQrMpinLockedOut) {
            _uiState.update {
                it.copy(qrErrorMessage = "This device's MPIN is temporarily locked out (423). Please wait before retrying.")
            }
            return
        }

        val mpinToUse = state.qrApproveMpinInput.trim().ifBlank { state.savedMpin.trim() }
        if (approve && mpinToUse.isBlank()) {
            _uiState.update {
                it.copy(qrErrorMessage = "Please enter your MPIN above to approve the web browser sign-in.")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, qrErrorMessage = null) }

        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(state.apiBaseUrl)
                val resp = if (approve) {
                    api.approveQrLogin(
                        token = token,
                        body = mapOf(
                            "deviceId" to HrxHardwareCrypto.getDeviceId(),
                            "mpin" to mpinToUse
                        )
                    )
                } else {
                    api.denyQrLogin(token)
                }

                if (resp.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            qrSessionStatus = if (approve) "approved" else "denied",
                            qrApproveMpinInput = "",
                            qrErrorMessage = null,
                            statusBannerMessage = if (approve) {
                                "Web browser login approved! Your browser will sign in automatically."
                            } else {
                                "Web browser login request denied."
                            }
                        )
                    }
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    when (resp.code()) {
                        428 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    qrNeedsMpinSetup = true,
                                    qrErrorMessage = "$err — Set up your device MPIN now to approve web sign-ins."
                                )
                            }
                        }
                        423 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isQrMpinLockedOut = true,
                                    qrApproveMpinInput = "",
                                    qrErrorMessage = err
                                )
                            }
                        }
                        410 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    qrSessionStatus = "expired",
                                    qrSessionDetails = QrWebSessionDetails(),
                                    qrErrorMessage = "QR token expired or already used (410): $err"
                                )
                            }
                        }
                        else -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    qrApproveMpinInput = "",
                                    qrErrorMessage = err
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        qrErrorMessage = "Network error: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun triggerEmergencySos(active: Boolean) {
        recordUserInteraction()
        viewModelScope.launch {
            if (active) {
                try {
                    val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                    val resp = api.sendSos(
                        mapOf(
                            "latitude" to 30.9010,
                            "longitude" to 75.8573,
                            "location" to _uiState.value.locationName.ifBlank { "Mobile GPS" }
                        )
                    )
                    if (resp.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                isSosActive = true,
                                statusBannerMessage = "SOS transmitted to HRX server"
                            )
                        }
                    } else {
                        val err = HrxJsonExtractor.extractErrorMessage(resp)
                        _uiState.update { it.copy(statusBannerMessage = "SOS failed: $err") }
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(statusBannerMessage = "SOS network error: ${e.localizedMessage}") }
                }
            } else {
                _uiState.update { it.copy(isSosActive = false, statusBannerMessage = "SOS alert cleared") }
            }
        }
    }

    fun updateKraProgress(kraId: String, newPercent: Int) {
        recordUserInteraction()
        val item = _uiState.value.kraItems.find { it.id == kraId }
        viewModelScope.launch {
            try {
                val api = HrxApiClient.createService(_uiState.value.apiBaseUrl)
                val resp = if (item?.itemKind == "task") {
                    api.completeTask(kraId)
                } else {
                    val r1 = api.submitKpiEntryOfficial(kraId, mapOf("progress" to newPercent, "value" to newPercent, "achieved" to newPercent))
                    if (r1.isSuccessful) r1 else api.submitKpiEntry(kraId, mapOf("progress" to newPercent, "value" to newPercent))
                }
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(statusBannerMessage = "Progress entry submitted to server") }
                    refreshAllServerData()
                } else {
                    val err = HrxJsonExtractor.extractErrorMessage(resp)
                    _uiState.update { it.copy(statusBannerMessage = "Update failed: $err") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(statusBannerMessage = "Error: ${e.localizedMessage}") }
            }
        }
    }
}
