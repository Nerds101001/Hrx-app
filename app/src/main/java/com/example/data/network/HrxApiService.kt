package com.example.data.network

import android.util.Base64
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

/**
 * Complete Retrofit API client matching the HRX Mobile API Reference V1:
 * Production: https://hrx.hitechgroup.in/api/V1/
 * Local dev:  http://localhost:8001/api/V1/
 */
interface HrxApiService {

    // =========================================================================
    // 1. SIGNING IN — FOUR WAYS (Nov 12, 2026 Login Security Reference)
    // =========================================================================

    // 1a. Password + Email OTP login (Step 1: POST /login -> { "otpRequired": true, "email": "..." })
    @POST("login")
    suspend fun loginPassword(@Body body: Map<String, String>): Response<Map<String, Any?>>

    // 1a. Password + Email OTP login (Step 2: POST /verify-login-otp -> { "token": "<jwt>", ... })
    @POST("verify-login-otp")
    suspend fun verifyLoginOtp(@Body body: Map<String, String>): Response<Map<String, Any?>>

    // 1a. Resend 6-digit login OTP without re-entering password (POST /resend-login-otp)
    @POST("resend-login-otp")
    suspend fun resendLoginOtp(@Body body: Map<String, String>): Response<Map<String, Any?>>

    // 2. Biometric login (hardware-backed ECDSA P-256 + HMAC-SHA256 fallback)
    @POST("auth/biometric/register")
    suspend fun registerBiometric(@Body body: Map<String, String>): Response<Map<String, Any?>>

    @POST("auth/biometric/challenge")
    suspend fun requestBiometricChallenge(@Body body: Map<String, String>): Response<Map<String, Any?>>

    @POST("auth/biometric/verify")
    suspend fun verifyBiometricChallenge(@Body body: Map<String, String>): Response<Map<String, Any?>>

    @POST("auth/biometric/disable")
    suspend fun disableBiometric(@Body body: Map<String, String>): Response<Map<String, Any?>>

    // 3. Device-UID silent re-login (Body is a plain JSON array: ["<device-uid>"])
    @POST("loginWithUid")
    suspend fun loginWithUid(@Body deviceUidArray: List<String>): Response<Map<String, Any?>>

    // 4. QR login + MPIN ("scan to sign in" on web — WhatsApp Web / Slack-style)
    @POST("auth/qr/start")
    suspend fun startQrLogin(): Response<Map<String, Any?>>

    @GET("auth/qr/status/{token}")
    suspend fun getQrLoginStatus(@Path("token") token: String): Response<Map<String, Any?>>

    @POST("auth/qr/exchange/{token}")
    suspend fun exchangeQrLogin(@Path("token") token: String): Response<Map<String, Any?>>

    @GET("auth/qr/{token}/details")
    suspend fun getQrLoginDetails(@Path("token") token: String): Response<Map<String, Any?>>

    @POST("auth/qr/{token}/approve")
    suspend fun approveQrLogin(
        @Path("token") token: String,
        @Body body: Map<String, String>
    ): Response<Map<String, Any?>>

    @POST("auth/qr/{token}/deny")
    suspend fun denyQrLogin(@Path("token") token: String): Response<Map<String, Any?>>

    // 4b. MPIN setup & disable (requires currentPassword + deviceId)
    @POST("auth/mpin/set")
    suspend fun setMpin(@Body body: Map<String, String>): Response<Map<String, Any?>>

    @POST("auth/mpin/disable")
    suspend fun disableMpin(@Body body: Map<String, String>): Response<Map<String, Any?>>

    // =========================================================================
    // 2. EVERYONE'S OWN DATA (SELF-SERVICE)
    // =========================================================================

    @GET("account/me")
    suspend fun getAccountMe(): Response<Map<String, Any?>>

    @GET("account/getProfilePicture")
    suspend fun getProfilePicture(): Response<Map<String, Any?>>

    @GET("account/getLanguage")
    suspend fun getLanguage(): Response<Map<String, Any?>>

    @GET("account/getAccountStatus")
    suspend fun getAccountStatus(): Response<Map<String, Any?>>

    @POST("account/updateProfile")
    suspend fun updateProfile(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("account/deleteAccountRequest")
    suspend fun deleteAccountRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("dashboard")
    suspend fun getDashboard(): Response<Map<String, Any?>>

    @GET("task")
    suspend fun getMyTasks(): Response<Map<String, Any?>>

    @GET("task/{id}/thread")
    suspend fun getTaskThread(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("task/{id}/complete")
    suspend fun completeTask(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("task/{id}/reply")
    suspend fun replyTask(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("kpi/my")
    suspend fun getMyKpiScorecard(): Response<Map<String, Any?>>

    @POST("kpi/{id}/complete")
    suspend fun completeKpi(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("kpi/entries/{entry}")
    suspend fun submitKpiEntryOfficial(
        @Path("entry") entryId: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @POST("kpi/{id}/submit-entry")
    suspend fun submitKpiEntry(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("holidays-mine")
    suspend fun getMyHolidays(): Response<Map<String, Any?>>

    @GET("my-assets")
    suspend fun getMyAssets(): Response<Map<String, Any?>>

    @GET("my-assets/{id}")
    suspend fun getMyAssetDetail(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("my-assets/{id}/request-maintenance")
    suspend fun requestAssetMaintenance(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("birthday/check")
    suspend fun checkBirthdays(): Response<Map<String, Any?>>

    @POST("birthday/wish")
    suspend fun wishBirthday(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("birthday/mark-read")
    suspend fun markBirthdayRead(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("announcements")
    suspend fun getAnnouncements(): Response<Map<String, Any?>>

    @GET("org-hierarchy")
    suspend fun getOrgHierarchy(): Response<Map<String, Any?>>

    @GET("training")
    suspend fun getTraining(): Response<Map<String, Any?>>

    @POST("training/phase/{id}/complete")
    suspend fun completeTrainingPhase(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("training/report-card/{userId}")
    suspend fun getTrainingReportCard(@Path("userId") userId: String): Response<Map<String, Any?>>

    @GET("training/module/{id}/assessment")
    suspend fun getTrainingAssessment(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("training/module/{id}/assessment")
    suspend fun submitTrainingAssessment(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("digital-library")
    suspend fun getDigitalLibrary(): Response<Map<String, Any?>>

    @POST("digital-library/{id}/acknowledge")
    suspend fun acknowledgeDigitalLibrary(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("digital-library/access/{id}")
    suspend fun getDigitalLibraryAccessUrl(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("digital-library/chat")
    suspend fun askDigitalLibraryChat(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("hr-policies")
    suspend fun getHrPolicies(): Response<Map<String, Any?>>

    @POST("hr-policies/{id}/acknowledge")
    suspend fun acknowledgeHrPolicy(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("hr-policies/{id}/embed-url")
    suspend fun getHrPolicyEmbedUrl(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("employee-lifecycle/my-notices")
    suspend fun getMyNotices(): Response<Map<String, Any?>>

    @POST("employee-lifecycle/warning/{id}/acknowledge")
    suspend fun acknowledgeWarning(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("onboarding")
    suspend fun getOnboarding(): Response<Map<String, Any?>>

    @POST("onboarding")
    suspend fun submitOnboarding(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("onboarding/auto-save")
    suspend fun autoSaveOnboarding(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("exit-clearance")
    suspend fun getExitClearance(): Response<Map<String, Any?>>

    @POST("exit-clearance/{id}")
    suspend fun signOffExitClearance(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("travel-claims")
    suspend fun getTravelClaims(): Response<Map<String, Any?>>

    @POST("travel-claims")
    suspend fun createTravelClaim(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("travel-claims/{id}")
    suspend fun showTravelClaim(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("travel-claims/{id}/verify")
    suspend fun verifyTravelClaim(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("travel-claims/{id}/approve")
    suspend fun approveTravelClaim(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("probation/{id}/evaluate")
    suspend fun getProbationEvaluation(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("probation/{id}/evaluate")
    suspend fun evaluateProbation(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    // =========================================================================
    // 3. ATTENDANCE, LEAVE, EXPENSE, SOS, VISITS
    // =========================================================================

    @POST("attendance/checkInOut")
    suspend fun checkInOut(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("attendance/checkStatus")
    suspend fun checkAttendanceStatus(): Response<Map<String, Any?>>

    @GET("attendance/canCheckOut")
    suspend fun canCheckOut(): Response<Map<String, Any?>>

    @GET("attendance/getHistory")
    suspend fun getAttendanceHistory(@Query("month") month: String? = null): Response<Map<String, Any?>>

    @POST("attendance/setEarlyCheckoutReason")
    suspend fun setEarlyCheckoutReason(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("attendance/statusUpdate")
    suspend fun updateAttendanceStatus(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("getLeaveRequests")
    suspend fun getLeaveRequests(): Response<Map<String, Any?>>

    @GET("getLeaveTypes")
    suspend fun getLeaveTypes(): Response<Map<String, Any?>>

    @POST("createLeaveRequest")
    suspend fun createLeaveRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("cancelLeaveRequest")
    suspend fun cancelLeaveRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("expense/getExpenseRequests")
    suspend fun getExpenseRequests(): Response<Map<String, Any?>>

    @GET("expense/getExpenseTypes")
    suspend fun getExpenseTypes(): Response<Map<String, Any?>>

    @POST("expense/createExpenseRequest")
    suspend fun createExpenseRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("expense/cancel")
    suspend fun cancelExpenseRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("sos/getAllSOS")
    suspend fun getAllSos(): Response<Map<String, Any?>>

    @POST("sos/sendSOS")
    suspend fun sendSos(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("visit/getHistory")
    suspend fun getVisitHistory(): Response<Map<String, Any?>>

    @GET("visit/getVisitsCount")
    suspend fun getVisitsCount(): Response<Map<String, Any?>>

    @POST("visit/create")
    suspend fun createVisit(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("holidays/getAll")
    suspend fun getAllHolidays(): Response<Map<String, Any?>>

    @GET("notification/getAll")
    suspend fun getAllNotifications(): Response<Map<String, Any?>>

    @POST("notification/markAsRead/{id}")
    suspend fun markNotificationRead(@Path("id") id: String): Response<Map<String, Any?>>

    // =========================================================================
    // 4. SALES FIELD TOOLS
    // =========================================================================

    @GET("sales-visit")
    suspend fun getSalesVisits(): Response<Map<String, Any?>>

    @POST("sales-visit")
    suspend fun createSalesVisit(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("sales-visit/{id}")
    suspend fun getSalesVisitDetail(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("sales-visit/{id}/complete")
    suspend fun completeSalesVisit(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @POST("sales-visit/{id}/cancel")
    suspend fun cancelSalesVisit(
        @Path("id") id: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("sales-pipeline/my-book")
    suspend fun getSalesPipelineMyBook(
        @Query("team") team: Int? = null,
        @Query("sp") salesPersonId: String? = null
    ): Response<Map<String, Any?>>

    @GET("sales-pipeline/search")
    suspend fun searchSalesPipeline(@Query("q") query: String): Response<Map<String, Any?>>

    @POST("sales-pipeline")
    suspend fun createSalesPipelineRow(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("sales-analytics/data")
    suspend fun getSalesAnalyticsData(): Response<Map<String, Any?>>

    @GET("crm-clients")
    suspend fun getCrmClients(): Response<Map<String, Any?>>

    @GET("work-orders")
    suspend fun getWorkOrders(): Response<Map<String, Any?>>

    @GET("work-orders/{orderNo}")
    suspend fun getWorkOrderDetails(@Path("orderNo") orderNo: String): Response<Map<String, Any?>>

    // =========================================================================
    // 5, 6 & 7. HR LIFECYCLE, APPROVALS, ADMIN MASTER DATA & TASKS
    // =========================================================================

    @GET("uniform-entitlements")
    suspend fun getUniformEntitlements(): Response<Map<String, Any?>>

    @GET("uniform-requests")
    suspend fun getUniformRequests(): Response<Map<String, Any?>>

    @POST("uniform-requests")
    suspend fun createUniformRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @POST("uniform-requests/{id}/cancel")
    suspend fun cancelUniformRequest(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("uniform-requests/manage")
    suspend fun getManageUniformRequests(): Response<Map<String, Any?>>

    @GET("loan-requests")
    suspend fun getLoanRequests(): Response<Map<String, Any?>>

    @POST("loan-requests")
    suspend fun createLoanRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("document-requests")
    suspend fun getDocumentRequests(): Response<Map<String, Any?>>

    @POST("document-requests")
    suspend fun createDocumentRequest(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @GET("employee-setup-tasks/pending")
    suspend fun getPendingEmployeeSetupTasks(): Response<Map<String, Any?>>

    @POST("employee-setup-tasks/{task}/complete")
    suspend fun completeEmployeeSetupTask(
        @Path("task") taskId: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("approval")
    suspend fun getPendingApprovals(): Response<Map<String, Any?>>

    @POST("approval/profile/{id}/approve")
    suspend fun approveProfileUpdate(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("approval/profile/{id}/reject")
    suspend fun rejectProfileUpdate(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("approval/document/{id}/approve")
    suspend fun approveDocumentUpdate(@Path("id") id: String): Response<Map<String, Any?>>

    @POST("approval/document/{id}/reject")
    suspend fun rejectDocumentUpdate(@Path("id") id: String): Response<Map<String, Any?>>

    @GET("departments/list")
    suspend fun getDepartmentsSimpleList(): Response<Map<String, Any?>>

    @GET("departments")
    suspend fun getDepartmentsDataTables(@QueryMap params: Map<String, String>): Response<Map<String, Any?>>

    @GET("teams/list")
    suspend fun getTeamsSimpleList(): Response<Map<String, Any?>>

    @GET("designations")
    suspend fun getDesignations(@QueryMap params: Map<String, String>): Response<Map<String, Any?>>

    @GET("shifts")
    suspend fun getShifts(@QueryMap params: Map<String, String>): Response<Map<String, Any?>>

    @GET("leave-types")
    suspend fun getLeaveTypesDataTables(@QueryMap params: Map<String, String>): Response<Map<String, Any?>>

    @GET("expense-types")
    suspend fun getExpenseTypesDataTables(@QueryMap params: Map<String, String>): Response<Map<String, Any?>>

    @GET("geofence-groups")
    suspend fun getGeofenceGroups(): Response<Map<String, Any?>>

    @GET("ip-groups")
    suspend fun getIpGroups(): Response<Map<String, Any?>>

    @GET("qr-groups")
    suspend fun getQrGroups(): Response<Map<String, Any?>>

    @GET("task-management")
    suspend fun getTaskManagement(): Response<Map<String, Any?>>

    @POST("task-management")
    suspend fun createTaskManagement(@Body body: Map<String, Any?>): Response<Map<String, Any?>>

    @PUT("task-management/{task}/status")
    suspend fun updateTaskManagementStatus(
        @Path("task") taskId: String,
        @Body body: Map<String, Any?>
    ): Response<Map<String, Any?>>

    @GET("task-assign/{id}/attachment")
    suspend fun streamTaskAttachment(@Path("id") id: String): Response<ResponseBody>
}

/**
 * Universal converter factory that prevents Moshi `JsonDataException: Expected BEGIN_OBJECT but was BEGIN_ARRAY`
 * whenever an HRX endpoint returns a top-level JSON array `[...]`, a plain string, empty body, or raw binary image bytes.
 */
private class HrxUniversalMapConverterFactory(
    private val moshi: Moshi
) : Converter.Factory() {

    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<ResponseBody, *>? {
        val rawType = (type as? ParameterizedType)?.rawType
        if (rawType != Map::class.java) return null

        val anyAdapter = moshi.adapter(Any::class.java).lenient()

        return Converter<ResponseBody, Map<String, Any?>> { body ->
            body.use { rb ->
                val bytes = try {
                    rb.bytes()
                } catch (_: Exception) {
                    ByteArray(0)
                }
                if (bytes.isEmpty()) return@use emptyMap<String, Any?>()

                val contentType = rb.contentType()
                val isBinaryImage = (contentType?.type.equals("image", ignoreCase = true)) ||
                    (bytes.size > 4 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) || // JPEG
                    (bytes.size > 4 && bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() && bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()) // PNG

                if (isBinaryImage) {
                    val mime = if (bytes.size > 4 && bytes[0] == 0x89.toByte()) "image/png" else "image/jpeg"
                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    val dataUri = "data:$mime;base64,$b64"
                    return@use mapOf(
                        "statusCode" to 200,
                        "status" to "success",
                        "data" to dataUri,
                        "profilePicture" to dataUri
                    )
                }

                val text = String(bytes, Charsets.UTF_8).trim()
                if (text.isEmpty()) return@use emptyMap<String, Any?>()

                try {
                    when (val parsed = anyAdapter.fromJson(text)) {
                        is Map<*, *> -> {
                            val result = LinkedHashMap<String, Any?>()
                            for ((k, v) in parsed) {
                                if (k != null) result[k.toString()] = v
                            }
                            result
                        }
                        is List<*> -> {
                            mapOf(
                                "statusCode" to 200,
                                "status" to "success",
                                "data" to parsed,
                                "items" to parsed
                            )
                        }
                        is String -> {
                            mapOf(
                                "statusCode" to 200,
                                "status" to "success",
                                "data" to parsed
                            )
                        }
                        else -> emptyMap()
                    }
                } catch (_: Exception) {
                    mapOf(
                        "statusCode" to 200,
                        "status" to "success",
                        "data" to text.trim('"')
                    )
                }
            }
        }
    }
}

object HrxApiClient {
    const val PROD_BASE_URL = "https://hrx.hitechgroup.in/api/V1/"
    const val LOCAL_DEV_URL = "http://localhost:8001/api/V1/"

    @Volatile
    var currentJwtToken: String? = null

    @Volatile
    var currentBaseUrl: String = PROD_BASE_URL

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifBlank { PROD_BASE_URL }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun buildOkHttpClient(): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val reqBuilder = original.newBuilder()
                .header("Accept", "application/json")
            if (original.body != null && original.header("Content-Type") == null) {
                reqBuilder.header("Content-Type", "application/json")
            }
            val token = currentJwtToken
            if (!token.isNullOrBlank()) {
                reqBuilder.header("Authorization", "Bearer $token")
            }
            chain.proceed(reqBuilder.build())
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun createService(baseUrl: String = currentBaseUrl): HrxApiService {
        val safeUrl = try {
            normalizeBaseUrl(baseUrl)
        } catch (_: Exception) {
            PROD_BASE_URL
        }

        return Retrofit.Builder()
            .baseUrl(safeUrl)
            .client(buildOkHttpClient())
            .addConverterFactory(HrxUniversalMapConverterFactory(moshi))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(HrxApiService::class.java)
    }

    /**
     * Downloads an image URL (with `Authorization: Bearer <jwt>` and candidate URL fallbacks)
     * and returns a `data:image/...;base64,...` URI so the profile photo renders reliably everywhere.
     */
    suspend fun downloadImageAsDataUri(candidateUrls: List<String>): String? = withContext(Dispatchers.IO) {
        val client = buildOkHttpClient()
        for (url in candidateUrls.distinct()) {
            if (url.isBlank()) continue
            if (url.startsWith("data:image")) return@withContext url
            try {
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("Accept", "image/*,*/*;q=0.8")
                val token = currentJwtToken
                if (!token.isNullOrBlank()) {
                    reqBuilder.header("Authorization", "Bearer $token")
                }
                client.newCall(reqBuilder.build()).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val bytes = resp.body?.bytes()
                        if (bytes != null && bytes.size > 64) {
                            val isHtmlOrJson = (bytes[0] == '{'.code.toByte() || bytes[0] == '<'.code.toByte())
                            if (!isHtmlOrJson) {
                                val mime = if (bytes.size > 4 && bytes[0] == 0x89.toByte()) "image/png" else "image/jpeg"
                                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                return@withContext "data:$mime;base64,$b64"
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Try next candidate URL
            }
        }
        null
    }
}
