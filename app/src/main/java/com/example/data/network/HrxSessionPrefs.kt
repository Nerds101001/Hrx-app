package com.example.data.network

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists the HRX Enterprise authentication, device-UID, Keystore-encrypted `deviceSecret`,
 * biometric enrollment, and server MPIN status across app restarts.
 */
object HrxSessionPrefs {

    private const val PREFS_NAME = "hrx_enterprise_session_prefs"

    private const val KEY_HAS_PASSWORD_LOGGED_IN = "has_password_logged_in"
    private const val KEY_HAS_COMPLETED_FIRST_OTP = "has_completed_first_otp"
    private const val KEY_BIOMETRIC_ENROLLED = "biometric_enrolled"
    private const val KEY_ENCRYPTED_DEVICE_SECRET = "keystore_encrypted_device_secret"
    private const val KEY_SERVER_MPIN_SET = "server_mpin_set"
    private const val KEY_SAVED_MPIN = "saved_mpin"
    private const val KEY_JWT_TOKEN = "jwt_token"
    private const val KEY_EMPLOYEE_CODE_OR_EMAIL = "employee_code_or_email"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_EMPLOYEE_CODE = "employee_code"
    private const val KEY_DESIGNATION = "designation"
    private const val KEY_DEPARTMENT = "department"
    private const val KEY_EMAIL = "email"
    private const val KEY_PHONE = "phone"
    private const val KEY_PROFILE_PICTURE_URL = "profile_picture_url"
    private const val KEY_API_BASE_URL = "api_base_url"
    private const val KEY_LAST_ACTIVE_MS = "last_active_timestamp_ms"
    private const val KEY_ENCRYPTED_PASSWORD = "keystore_encrypted_saved_password"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    var hasPasswordLoggedIn: Boolean
        get() = prefs?.getBoolean(KEY_HAS_PASSWORD_LOGGED_IN, false) ?: false
        set(value) {
            prefs?.edit()?.putBoolean(KEY_HAS_PASSWORD_LOGGED_IN, value)?.apply()
        }

    var hasCompletedFirstOtp: Boolean
        get() = prefs?.getBoolean(KEY_HAS_COMPLETED_FIRST_OTP, false) ?: false
        set(value) {
            prefs?.edit()?.putBoolean(KEY_HAS_COMPLETED_FIRST_OTP, value)?.apply()
        }

    var biometricEnrolled: Boolean
        get() = prefs?.getBoolean(KEY_BIOMETRIC_ENROLLED, false) ?: false
        set(value) {
            prefs?.edit()?.putBoolean(KEY_BIOMETRIC_ENROLLED, value)?.apply()
        }

    /**
     * Stores `deviceSecret` encrypted with Android Keystore AES-256-GCM (never in plaintext).
     */
    var deviceSecret: String?
        get() {
            val encrypted = prefs?.getString(KEY_ENCRYPTED_DEVICE_SECRET, null)
            return HrxHardwareCrypto.decryptDeviceSecretFromKeystore(encrypted)
        }
        set(value) {
            val encrypted = if (value.isNullOrBlank()) "" else HrxHardwareCrypto.encryptDeviceSecretForKeystore(value)
            prefs?.edit()?.putString(KEY_ENCRYPTED_DEVICE_SECRET, encrypted)?.apply()
        }

    /**
     * Stores user's password encrypted with Android Keystore AES-256-GCM when "Remember me" is enabled.
     */
    var savedPassword: String?
        get() {
            val encrypted = prefs?.getString(KEY_ENCRYPTED_PASSWORD, null)
            return HrxHardwareCrypto.decryptDeviceSecretFromKeystore(encrypted)
        }
        set(value) {
            val encrypted = if (value.isNullOrBlank()) "" else HrxHardwareCrypto.encryptDeviceSecretForKeystore(value)
            prefs?.edit()?.putString(KEY_ENCRYPTED_PASSWORD, encrypted)?.apply()
        }

    var lastActiveTimestampMs: Long
        get() = prefs?.getLong(KEY_LAST_ACTIVE_MS, 0L) ?: 0L
        set(value) {
            prefs?.edit()?.putLong(KEY_LAST_ACTIVE_MS, value)?.apply()
        }

    var serverMpinSet: Boolean
        get() = prefs?.getBoolean(KEY_SERVER_MPIN_SET, false) ?: false
        set(value) {
            prefs?.edit()?.putBoolean(KEY_SERVER_MPIN_SET, value)?.apply()
        }

    var savedMpin: String
        get() = prefs?.getString(KEY_SAVED_MPIN, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_SAVED_MPIN, value)?.apply()
        }

    var jwtToken: String?
        get() = prefs?.getString(KEY_JWT_TOKEN, null)
        set(value) {
            prefs?.edit()?.putString(KEY_JWT_TOKEN, value)?.apply()
        }

    var employeeCodeOrEmail: String
        get() = prefs?.getString(KEY_EMPLOYEE_CODE_OR_EMAIL, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_EMPLOYEE_CODE_OR_EMAIL, value)?.apply()
        }

    var userId: String
        get() = prefs?.getString(KEY_USER_ID, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_USER_ID, value)?.apply()
        }

    var userName: String
        get() = prefs?.getString(KEY_USER_NAME, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_USER_NAME, value)?.apply()
        }

    var employeeCode: String
        get() = prefs?.getString(KEY_EMPLOYEE_CODE, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_EMPLOYEE_CODE, value)?.apply()
        }

    var designation: String
        get() = prefs?.getString(KEY_DESIGNATION, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_DESIGNATION, value)?.apply()
        }

    var department: String
        get() = prefs?.getString(KEY_DEPARTMENT, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_DEPARTMENT, value)?.apply()
        }

    var email: String
        get() = prefs?.getString(KEY_EMAIL, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_EMAIL, value)?.apply()
        }

    var phone: String
        get() = prefs?.getString(KEY_PHONE, "") ?: ""
        set(value) {
            prefs?.edit()?.putString(KEY_PHONE, value)?.apply()
        }

    var profilePictureUrl: String?
        get() = prefs?.getString(KEY_PROFILE_PICTURE_URL, null)
        set(value) {
            prefs?.edit()?.putString(KEY_PROFILE_PICTURE_URL, value)?.apply()
        }

    var apiBaseUrl: String
        get() = prefs?.getString(KEY_API_BASE_URL, HrxApiClient.PROD_BASE_URL) ?: HrxApiClient.PROD_BASE_URL
        set(value) {
            prefs?.edit()?.putString(KEY_API_BASE_URL, value)?.apply()
        }

    fun isQuickAuthAvailable(): Boolean {
        return hasPasswordLoggedIn && (biometricEnrolled || savedMpin.length >= 4)
    }

    fun hasActiveSession(): Boolean {
        return !jwtToken.isNullOrBlank() || hasPasswordLoggedIn
    }

    fun clearAllForAccountSwitch() {
        prefs?.edit()?.clear()?.apply()
    }
}
