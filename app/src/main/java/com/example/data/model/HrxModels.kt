package com.example.data.model

import com.example.data.parser.HrxDateParser
import com.example.data.parser.HrxJsonExtractor.intOrZero
import com.example.data.parser.HrxJsonExtractor.stringOrEmpty
import com.example.data.parser.HrxJsonExtractor.stringOrNull

enum class HrxScreen(val title: String) {
    SPLASH("Splash Screen"),
    LOGIN("Login Screen"),
    OTP_VERIFICATION("Verification Code"),
    BIOMETRIC_MPIN_SETUP("Biometric & MPIN Setup"),
    SESSION_LOCK("Workspace Locked"),
    BIOMETRIC_AUTH("Biometric Authentication"),
    HOME("Home Dashboard"),
    ATTENDANCE_CALENDAR("Attendance"),
    PUNCH_GEO("Punch In"),
    FIELD_VISIT("Field Visit"),
    APPLY_LEAVE("Apply Leave"),
    MY_REQUESTS("My Requests"),
    MY_ID_CARD("My ID Card"),
    MY_PROFILE("My Profile"),
    APPROVALS("Approvals"),
    MY_PERFORMANCE("My Performance"),
    MORE("More"),
    EXPENSES_PAYROLL("Payroll & Claims"),
    TRAVEL_CLAIMS("Travel & TA"),
    MY_ASSETS_UNIFORMS("Assets & Uniforms"),
    TRAINING_LIBRARY("Learning & Training"),
    ANNOUNCEMENTS_CONNECT("Announcements & Chat"),
    POLICIES_CAREER("Policies & Career"),
    WORK_ORDERS_ERP("Logistics & Work Orders"),
    EMERGENCY_SOS("Emergency SOS"),
    QR_WEB_LOGIN("QR Web Sign-In"),
    ADMIN_MASTER_DATA("Admin Master Data")
}

enum class LoginRole(val label: String) {
    EMPLOYEE("Employee"),
    ADMIN_HR("Admin / HR")
}

enum class AttendanceDayStatus {
    PRESENT, LATE, ABSENT, LEAVE, UPCOMING, WEEKEND
}

data class CalendarDayEntry(
    val dayOfMonth: Int,
    val status: AttendanceDayStatus,
    val isSelected: Boolean = false,
    val checkIn: String = "--:--",
    val checkOut: String = "--:--",
    val hoursWorked: String = "0h",
    val location: String = ""
)

data class LeaveBalanceItem(
    val id: String,
    val name: String,
    val available: Int,
    val totalQuota: Int,
    val used: Int
)

enum class RequestCategory(val label: String) {
    ALL("All"),
    LEAVE("Leave"),
    ATTENDANCE("Attendance"),
    OTHERS("Others")
}

enum class BadgeStatus(val label: String) {
    APPROVED("Approved"),
    PENDING("Pending"),
    REJECTED("Rejected"),
    PAID("Paid"),
    IN_USE("In use"),
    IN_PRODUCTION("In production"),
    READY("Ready"),
    IN_TRANSIT("In transit")
}

data class EmployeeRequestItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: RequestCategory,
    val status: BadgeStatus
)

data class ManagerApprovalItem(
    val id: String,
    val typeTitle: String,
    val employeeAndSummary: String,
    val timeAgo: String,
    val iconCategory: String, // "leave", "attendance", "travel", "expense", "wfh", "document", "profile"
    val approvalKind: String = "profile", // "profile", "document", "setup_task"
    val isProcessed: Boolean = false,
    val decision: String? = null
)

data class KraProgressItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val progressPercent: Int,
    val owner: String = "",
    val targetDate: String = "",
    val itemKind: String = "kpi" // "kpi" or "task"
)

data class FieldVisitItem(
    val id: String,
    val clientName: String,
    val purpose: String,
    val contactPerson: String,
    val timeSlot: String,
    val location: String,
    val status: String,
    val odometerKm: String = "",
    val gpsCoords: String = ""
)

data class SalesMonthRow(
    val month: String, // Canonical "YYYY-MM" from {"month": "2026-11", ...}
    val customerName: String,
    val product: String,
    val stage: String,
    val amountDisplay: String,
    val followUpDate: String
)

data class ExpenseClaimItem(
    val id: String,
    val code: String,
    val title: String,
    val category: String,
    val date: String,
    val amount: String,
    val status: BadgeStatus
)

data class TravelClaimItem(
    val id: String,
    val routeTitle: String,
    val dateRange: String,
    val totalAmount: String,
    val status: String,
    val purpose: String
)

data class AssetItem(
    val id: String,
    val tag: String,
    val name: String,
    val assignedDate: String,
    val specs: String,
    val serialNo: String,
    val warrantyUntil: String,
    val status: String,
    val openTicket: String? = null
)

data class WorkOrderItem(
    val orderNo: String,
    val customer: String,
    val productSpec: String,
    val dueDate: String,
    val statusLabel: String,
    val dispatchedKg: Int,
    val totalKg: Int,
    val transporter: String,
    val lrNumber: String
)

data class TrainingCourseItem(
    val id: String,
    val title: String,
    val durationAndChapters: String,
    val status: String,
    val progressPercent: Int,
    val itemKind: String = "training" // "training" or "library"
)

data class AnnouncementItem(
    val id: String,
    val title: String,
    val body: String,
    val tag: String,
    val date: String
)

data class PolicyOrHolidayItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val statusOrType: String,
    val acknowledged: Boolean = false
)

data class QrWebSessionDetails(
    val token: String = "",
    val browser: String = "",
    val os: String = "",
    val ipAddress: String = "",
    val requestedAt: String = "",
    val expiresInSeconds: Int = 0,
    val isLoaded: Boolean = false
)

/**
 * Pure mappers that transform real camelCase responses from the HRX API into UI domain models.
 */
object HrxServerMappers {

    fun parseBadgeStatus(raw: String?): BadgeStatus {
        val lower = raw?.lowercase()?.trim().orEmpty()
        return when {
            lower.contains("approv") || lower.contains("active") || lower.contains("complet") || lower.contains("verif") || lower == "1" -> BadgeStatus.APPROVED
            lower.contains("reject") || lower.contains("deni") || lower.contains("cancel") || lower == "2" -> BadgeStatus.REJECTED
            lower.contains("paid") || lower.contains("disburs") -> BadgeStatus.PAID
            lower.contains("transit") -> BadgeStatus.IN_TRANSIT
            lower.contains("prod") -> BadgeStatus.IN_PRODUCTION
            lower.contains("ready") -> BadgeStatus.READY
            else -> BadgeStatus.PENDING
        }
    }

    fun mapLeaveRequest(map: Map<String, Any?>, index: Int): EmployeeRequestItem {
        val id = map.stringOrNull("id", "requestId", "leaveId", "leaveRequestId") ?: "LR-$index"
        val nestedLeaveType = (map["leaveType"] as? Map<*, *>) ?: (map["type"] as? Map<*, *>)
        val title = nestedLeaveType?.stringOrNull("name", "leaveType", "title", "typeName")
            ?: map.stringOrNull("leaveTypeName", "leaveType", "type", "title", "name")
            ?: "Leave Request"
        val fromRaw = map.stringOrNull("fromDate", "startDate", "from", "date", "leaveFrom")
        val toRaw = map.stringOrNull("toDate", "endDate", "to", "leaveTo")
        val days = map.intOrZero("days", "totalDays", "duration", "numberOfDays", "leaveDays")
        val dateDisplay = when {
            !fromRaw.isNullOrBlank() && !toRaw.isNullOrBlank() -> {
                val f = HrxDateParser.formatDisplayDate(fromRaw)
                val t = HrxDateParser.formatDisplayDate(toRaw)
                val d = if (days > 0) days else HrxDateParser.calculateInclusiveDays(f, t)
                "$f – $t ($d ${if (d == 1) "Day" else "Days"})"
            }
            !fromRaw.isNullOrBlank() -> HrxDateParser.formatDisplayDate(fromRaw)
            else -> map.stringOrEmpty("reason", "remarks", "createdAt")
        }
        val status = parseBadgeStatus(map.stringOrNull("status", "approvalStatus", "leaveStatus", "state"))
        return EmployeeRequestItem(
            id = id,
            title = title,
            subtitle = dateDisplay,
            category = RequestCategory.LEAVE,
            status = status
        )
    }

    fun mapApproval(map: Map<String, Any?>, index: Int): ManagerApprovalItem {
        val id = map.stringOrNull("id", "approvalId", "requestId", "taskId") ?: "$index"
        val sourceKey = map.stringOrNull("_sourceKey")?.lowercase().orEmpty()
        val rawType = map.stringOrNull("type", "requestType", "category", "module", "title", "taskType", "documentType")
        val typeTitle = rawType ?: when {
            sourceKey.contains("doc") -> "Document Verification"
            sourceKey.contains("profile") -> "Profile Update Request"
            sourceKey.contains("setup") -> "Employee Setup Task"
            sourceKey.contains("loan") -> "Loan / Advance Request"
            sourceKey.contains("uniform") -> "Uniform Request"
            else -> "Approval Request #$id"
        }

        val userObj = (map["user"] as? Map<*, *>) ?: (map["employee"] as? Map<*, *>)
        val userFirst = userObj?.stringOrNull("firstName")
        val userLast = userObj?.stringOrNull("lastName")
        val combinedUser = listOfNotNull(userFirst, userLast).joinToString(" ").trim()
        val empName = map.stringOrNull("employeeName", "userName", "name", "requesterName", "fullName")
            ?: userObj?.stringOrNull("name", "fullName")
            ?: combinedUser.takeIf { it.isNotBlank() }
            ?: map.stringOrNull("firstName")
            ?: "Employee"

        val detail = map.stringOrNull("summary", "reason", "description", "field", "fieldName", "documentType", "remarks", "amount") ?: ""
        val summary = if (detail.isNotBlank()) "$empName • $detail" else empName
        val timeAgo = map.stringOrNull("createdAtHuman", "timeAgo", "requestedAt", "createdAt", "updatedAt", "date") ?: ""
        val statusStr = map.stringOrNull("status", "state", "approvalStatus")?.lowercase().orEmpty()
        val isProcessed = statusStr in listOf("approved", "rejected", "completed", "processed", "verified")
        val kind = when {
            sourceKey.contains("doc") || typeTitle.lowercase().contains("doc") -> "document"
            sourceKey.contains("setup") || typeTitle.lowercase().contains("setup") -> "setup_task"
            else -> "profile"
        }
        val iconCat = when {
            typeTitle.lowercase().contains("leave") -> "leave"
            typeTitle.lowercase().contains("attend") || typeTitle.lowercase().contains("punch") -> "attendance"
            typeTitle.lowercase().contains("travel") -> "travel"
            typeTitle.lowercase().contains("expense") || typeTitle.lowercase().contains("claim") || typeTitle.lowercase().contains("loan") -> "expense"
            else -> "wfh"
        }
        return ManagerApprovalItem(
            id = id,
            typeTitle = typeTitle,
            employeeAndSummary = summary,
            timeAgo = if (timeAgo.isNotBlank()) HrxDateParser.formatDisplayDate(timeAgo) else "Pending Review",
            iconCategory = iconCat,
            approvalKind = kind,
            isProcessed = isProcessed,
            decision = if (isProcessed) statusStr.replaceFirstChar { it.uppercase() } else null
        )
    }

    fun mapKraItem(map: Map<String, Any?>, index: Int, itemKind: String = "kpi"): KraProgressItem {
        val id = map.stringOrNull("id", "kpiId", "kraId", "entryId", "taskId") ?: "$index"
        val nestedKpi = (map["kpi"] as? Map<*, *>) ?: (map["kra"] as? Map<*, *>)
        val title = map.stringOrNull("title", "name", "kpiName", "kraTitle", "metric", "subject", "taskName")
            ?: nestedKpi?.stringOrNull("title", "name", "kpiName")
            ?: if (itemKind == "task") "Task #$id" else "KPI #$id"
        val subtitle = map.stringOrNull("description", "targetDescription", "remarks", "unit", "status", "priority")
            ?: nestedKpi?.stringOrNull("description", "unit")
            ?: ""
        val statusLower = map.stringOrNull("status")?.lowercase().orEmpty()
        val rawPct = map.intOrZero("progress", "achievement", "percentage", "score", "completionPercentage", "achieved")
        val pct = when {
            rawPct > 0 -> rawPct.coerceIn(0, 100)
            statusLower.contains("complet") || statusLower.contains("done") || map["completedAt"] != null -> 100
            statusLower.contains("progress") -> 50
            else -> 0
        }
        val targetDate = map.stringOrNull("dueDate", "targetDate", "endDate", "deadline", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        return KraProgressItem(
            id = id,
            title = title,
            subtitle = subtitle,
            progressPercent = pct,
            targetDate = targetDate,
            itemKind = itemKind
        )
    }

    fun mapVisit(map: Map<String, Any?>, index: Int): FieldVisitItem {
        val id = map.stringOrNull("id", "visitId") ?: "$index"
        val clientObj = (map["client"] as? Map<*, *>) ?: (map["customer"] as? Map<*, *>)
        val client = map.stringOrNull("clientName", "customerName", "companyName", "accountName", "partyName", "title")
            ?: clientObj?.stringOrNull("name", "companyName", "clientName")
            ?: "Client Visit #$id"
        val purpose = map.stringOrNull("purpose", "agenda", "notes", "remarks", "description", "visitType") ?: ""
        val contact = map.stringOrNull("contactPerson", "contactName", "pocName")
            ?: clientObj?.stringOrNull("contactPerson", "phone")
            ?: ""
        val dateRaw = map.stringOrNull("visitDate", "scheduledAt", "date", "createdAt", "checkInAt")
        val timeRaw = map.stringOrNull("visitTime", "timeSlot", "startTime")
        val slot = listOfNotNull(
            dateRaw?.let { HrxDateParser.formatDisplayDate(it) },
            timeRaw
        ).joinToString(" · ").ifBlank { "Scheduled" }
        val loc = map.stringOrNull("location", "address", "city")
            ?: clientObj?.stringOrNull("address", "city")
            ?: ""
        val status = map.stringOrNull("status", "visitStatus") ?: "Scheduled"
        return FieldVisitItem(
            id = id,
            clientName = client,
            purpose = purpose,
            contactPerson = contact,
            timeSlot = slot,
            location = loc,
            status = status
        )
    }

    fun mapSalesPipelineRow(map: Map<String, Any?>, index: Int): SalesMonthRow {
        val rawMonth = map.stringOrNull("month", "yearMonth", "period", "createdAt")?.take(7) ?: "2026-11"
        val month = HrxDateParser.normalizeYearMonth(rawMonth)
        val clientObj = (map["client"] as? Map<*, *>) ?: (map["customer"] as? Map<*, *>)
        val customer = map.stringOrNull("customerName", "clientName", "partyName", "companyName", "name", "customer")
            ?: clientObj?.stringOrNull("name", "companyName")
            ?: "Account #$index"
        val product = map.stringOrNull("product", "itemName", "category", "remarks", "city", "industry") ?: "Sales Book Entry"
        val stage = map.stringOrNull("stage", "status", "pipelineStage", "type") ?: "Active"
        val saleAmt = map.stringOrNull("sale", "amount", "forecast", "value", "totalSale", "pending", "turnover") ?: "0"
        val formattedAmt = if (saleAmt.startsWith("₹")) saleAmt else "₹$saleAmt"
        val followUp = map.stringOrNull("followUpDate", "updatedAt", "nextActionDate", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: month
        return SalesMonthRow(
            month = month,
            customerName = customer,
            product = product,
            stage = stage,
            amountDisplay = formattedAmt,
            followUpDate = followUp
        )
    }

    fun mapExpense(map: Map<String, Any?>, index: Int): ExpenseClaimItem {
        val id = map.stringOrNull("id", "expenseId", "requestId") ?: "$index"
        val code = map.stringOrNull("code", "claimCode", "referenceNo") ?: "EXP-$id"
        val nestedType = (map["expenseType"] as? Map<*, *>) ?: (map["type"] as? Map<*, *>)
        val category = nestedType?.stringOrNull("name", "typeName", "title")
            ?: map.stringOrNull("expenseTypeName", "expenseType", "category", "typeName", "type")
            ?: "Expense"
        val title = map.stringOrNull("title", "purpose", "description", "remarks", "merchant") ?: category
        val date = map.stringOrNull("expenseDate", "date", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        val amt = map.stringOrNull("amount", "claimAmount", "totalAmount") ?: "0"
        val cleanAmt = if (amt.startsWith("₹")) amt else "₹$amt"
        val status = parseBadgeStatus(map.stringOrNull("status", "approvalStatus"))
        return ExpenseClaimItem(
            id = id,
            code = code,
            title = title,
            category = category,
            date = date,
            amount = cleanAmt,
            status = status
        )
    }

    fun mapAsset(map: Map<String, Any?>, index: Int): AssetItem {
        val id = map.stringOrNull("id", "assetId") ?: "$index"
        val nestedAsset = (map["asset"] as? Map<*, *>)
        val tag = map.stringOrNull("assetTag", "assetCode", "code", "tag")
            ?: nestedAsset?.stringOrNull("assetTag", "assetCode", "code")
            ?: "AST-$id"
        val name = map.stringOrNull("name", "assetName", "model", "title", "itemName")
            ?: nestedAsset?.stringOrNull("name", "assetName", "model")
            ?: "Assigned Asset #$id"
        val assignedDate = map.stringOrNull("assignedAt", "assignedDate", "issueDate", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        val specs = map.stringOrNull("specifications", "description", "category", "brand", "size")
            ?: nestedAsset?.stringOrNull("specifications", "description", "category", "brand")
            ?: ""
        val serial = map.stringOrNull("serialNumber", "serialNo", "imei")
            ?: nestedAsset?.stringOrNull("serialNumber", "serialNo")
            ?: ""
        val warranty = map.stringOrNull("warrantyExpiry", "warrantyUntil") ?: ""
        val status = map.stringOrNull("status", "condition") ?: "Assigned"
        val ticket = map.stringOrNull("maintenanceStatus", "openTicket")
        return AssetItem(
            id = id,
            tag = tag,
            name = name,
            assignedDate = assignedDate,
            specs = specs,
            serialNo = serial,
            warrantyUntil = warranty,
            status = status,
            openTicket = ticket
        )
    }

    fun mapWorkOrder(map: Map<String, Any?>, index: Int): WorkOrderItem {
        val orderNo = map.stringOrNull("orderNo", "workOrderNo", "woNumber", "orderNumber", "id") ?: "WO-$index"
        val customer = map.stringOrNull("customerName", "partyName", "clientName", "customer", "companyName") ?: ""
        val product = map.stringOrNull("itemName", "productName", "product", "description", "grade") ?: ""
        val due = map.stringOrNull("dueDate", "deliveryDate", "orderDate", "date", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        val status = map.stringOrNull("status", "dispatchStatus", "orderStatus") ?: "Open"
        val dispatched = map.intOrZero("dispatchedQty", "dispatchedKg", "dispatched", "deliveredQty")
        val total = map.intOrZero("orderedQty", "totalKg", "quantity", "total", "orderQty")
        val transporter = map.stringOrNull("transporterName", "transporter", "carrier", "city") ?: ""
        val lr = map.stringOrNull("lrNo", "lrNumber", "vehicleNo") ?: ""
        return WorkOrderItem(
            orderNo = orderNo,
            customer = customer,
            productSpec = product,
            dueDate = due,
            statusLabel = status,
            dispatchedKg = dispatched,
            totalKg = total,
            transporter = transporter,
            lrNumber = lr
        )
    }

    fun mapCourse(map: Map<String, Any?>, index: Int, itemKind: String = "training"): TrainingCourseItem {
        val id = map.stringOrNull("id", "moduleId", "courseId", "phaseId") ?: "$index"
        val title = map.stringOrNull("title", "name", "moduleName", "phaseName", "documentTitle") ?: "Module #$id"
        val desc = map.stringOrNull("description", "duration", "category", "author", "department") ?: ""
        val status = map.stringOrNull("status", "completionStatus", "acknowledgmentStatus")
            ?: if (map["acknowledgedAt"] != null || map["completedAt"] != null) "Completed" else "Assigned"
        val pct = map.intOrZero("progress", "progressPercent", "completionPercentage")
            .let { if (it == 0 && status.equals("Completed", ignoreCase = true)) 100 else it }
        return TrainingCourseItem(
            id = id,
            title = title,
            durationAndChapters = desc,
            status = status,
            progressPercent = pct,
            itemKind = itemKind
        )
    }

    fun mapAnnouncement(map: Map<String, Any?>, index: Int): AnnouncementItem {
        val id = map.stringOrNull("id", "notificationId") ?: "$index"
        val title = map.stringOrNull("title", "subject", "heading", "type") ?: "Update"
        val body = map.stringOrNull("body", "message", "description", "content", "notice") ?: ""
        val tag = map.stringOrNull("priority", "type", "category", "department") ?: "Official"
        val date = map.stringOrNull("createdAt", "publishedAt", "date", "updatedAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        return AnnouncementItem(id = id, title = title, body = body, tag = tag, date = date)
    }

    fun mapPolicyOrHoliday(map: Map<String, Any?>, index: Int, defaultType: String): PolicyOrHolidayItem {
        val id = map.stringOrNull("id", "policyId", "holidayId") ?: "$index"
        val title = map.stringOrNull("title", "name", "holidayName", "policyName", "occasion", "subject") ?: defaultType
        val dateOrSub = map.stringOrNull("date", "holidayDate", "fromDate", "effectiveDate", "description", "category", "createdAt")
            ?.let { HrxDateParser.formatDisplayDate(it) } ?: ""
        val status = map.stringOrNull("type", "holidayType", "status", "acknowledgmentStatus") ?: defaultType
        val ack = map.stringOrNull("acknowledged", "isAcknowledged", "acknowledgedAt") != null
        return PolicyOrHolidayItem(
            id = id,
            title = title,
            subtitle = dateOrSub,
            statusOrType = status,
            acknowledged = ack
        )
    }
}
