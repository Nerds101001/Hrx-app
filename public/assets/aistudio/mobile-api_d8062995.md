# HRX Mobile API Reference

Everything the HRX mobile app talks to. This covers the three ways to sign in, and
then every other endpoint grouped by module.

## Base URL

```
Production:  https://hrx.hitechgroup.in/api/V1
Local dev:    http://localhost:8001/api/V1
```

## Auth model

Every endpoint below except the three sign-in flows requires:

```
Authorization: Bearer <jwt>
```

Tokens are issued by `tymon/jwt-auth`, last 28 days, and work identically no matter
which of the three flows produced them. A token only works while its owner is
**current staff** (active, onboarding, or in onboarding review) — a terminated
employee's old token stops working immediately, not just at expiry.

Response bodies come back **camelCase** regardless of how the endpoint is written
server-side (`App\Http\Middleware\TransformApiResponse` converts every key). Most
endpoints wrap their payload as `{"statusCode":200,"status":"success","data":{...}}`
(the `Success`/`Error` classes) or a plain `{"status":"success", ...}` — check the
example for the specific endpoint.

---

## 1. Signing in — three ways

### 1a. Password login (always the first one — now 2 steps, email OTP in the middle)

```
POST /login
Body: { "employeeId": "...", "password": "..." }
(The field is misleadingly named -- `LoginRequest::rules()` validates it as
`exists:users,email`, so the value sent here must be the user's **email**, not
an employee code, despite the field name. An optional `isManager` boolean is
also accepted but never read anywhere in `AuthController::login()` -- safe to
omit.)
→ { "otpRequired": true, "email": "...", "message": "A verification code has been sent to your email." }
```

A correct password no longer returns a token directly — a 6-digit code is
emailed (same template/notification as the web login's own 2-step verification)
and must be confirmed before a JWT is issued:

```
POST /verify-login-otp
Body: { "email": "...", "otp": "123456" }
→ { "id", "firstName", ..., "token", "expiresIn" }   -- same shape login() used to return directly
```

The code is valid for 10 minutes, single-use (cleared the instant it's verified,
successfully or not — see below), and locked out after 3 wrong attempts (all of
which require logging in again for a fresh one):

```
POST /resend-login-otp
Body: { "email": "..." }
→ { "message": "A new verification code has been sent to your email." }
```

This 2-step flow is also the **only** way a device can ever get its first
token — biometric and QR login both require a device or phone that's already
proven itself once via password+OTP. In practice this means a person only ever
sees the OTP step once per device: right after it succeeds, the app enrolls
biometric (below) on that device, and every later login on it skips straight to
Face ID/fingerprint, with the hardware-backed signature itself standing in for
the second factor instead of another emailed code.

### 1b. Biometric login (Face ID / fingerprint — hardware-backed, bank-style)

The biometric scan **never leaves the phone and never reaches the server.** The
phone's secure hardware (Secure Enclave on iOS, Keystore on Android) holds a
private key that only unlocks behind Face ID/fingerprint; the server only ever
sees a public key and a signed one-time challenge.

**Enroll once** (needs a password-login JWT already):
```
POST /auth/biometric/register
Headers: Authorization: Bearer <jwt>
Body: { "deviceId": "...", "publicKey": "<base64 or PEM>", "deviceType": "ios|android" }
→ { "biometricEnabled": true, "deviceSecret": "..." }
```

**Every later login** (no JWT needed yet):
```
POST /auth/biometric/challenge
Body: { "deviceId": "..." }
→ { "challenge": "<nonce>", "expiresInSeconds": 120, "user": { "name", "email", "avatar" } }
```
Phone shows the Face ID/fingerprint prompt, signs the nonce locally with the
hardware-held private key, then:
```
POST /auth/biometric/verify
Body: { "deviceId": "...", "challenge": "<same nonce>", "signature": "<base64 signature>" }
→ { "token": "<jwt>", "id", "firstName", "lastName", "email", "role", ... }
```
The challenge is single-use (deleted from cache the instant `verify` reads it) and
expires in 120 seconds.

```
POST /auth/biometric/disable
Headers: Authorization: Bearer <jwt>
Body: { "deviceId": "..." }
```

### 1c. QR login — "scan to sign in" on web (WhatsApp Web / Slack-style)

For an already-logged-in **phone** to sign a **browser** into the web app, with no
password typed on a possibly-untrusted machine. Same single-use, short-lived,
random-token discipline as biometric — see "Why this is safe" below.

**Browser (logged out) — steps 1, 2, 5:**
```
POST /auth/qr/start
→ { "token": "<64-char hex>", "expiresInSeconds": 120 }
```
Render `token` as a QR code. Then poll:
```
GET /auth/qr/status/{token}
→ { "status": "pending" | "approved" | "denied" | "expired" }
```
Poll every ~2 seconds. The instant `status` first says `"approved"`:
```
POST /auth/qr/exchange/{token}
→ { "token": "<jwt>", "id", "firstName", "lastName", "email", "expiresIn" }
```
`exchange` can only ever succeed **once** per token — a second call (retry, replay,
leaked token) gets `410 Gone`.

**Phone (already logged in) — steps 3, 4, after scanning the QR:**
```
GET /auth/qr/{token}/details
Headers: Authorization: Bearer <jwt>
→ { "browser": "Chrome", "os": "Windows", "ipAddress": "...", "requestedAt": "...", "expiresInSeconds": 103 }
```
**Show this to the person before any Approve/Deny button.** Then, only on an
explicit tap:
```
POST /auth/qr/{token}/approve
Headers: Authorization: Bearer <jwt>
Body: { "deviceId": "...", "mpin": "1234" }   // mpin required once ANY device on this account has one set
```
or
```
POST /auth/qr/{token}/deny
Headers: Authorization: Bearer <jwt>
```

**MPIN — a typed-PIN alternative to Face ID/fingerprint for confirming the tap
above.** The app being open/already unlocked is not itself proof of intent to
sign a *new* browser in — same reasoning as `details()` requiring a real look
before approving.

```
POST /auth/mpin/set
Headers: Authorization: Bearer <jwt>
Body: { "deviceId": "...", "mpin": "1234", "currentPassword": "..." }
→ { "mpinSet": true }
```
```
POST /auth/mpin/disable
Headers: Authorization: Bearer <jwt>
Body: { "deviceId": "...", "currentPassword": "..." }
```

Security properties, all enforced server-side (never trust the app alone):
- **Account-wide once enabled, not an opt-out per call.** The instant ANY device
  on the account has an MPIN set, `approve()` requires `deviceId` to name a
  device that itself has one, and a correct `mpin` — omitting `deviceId`, or
  naming a different/unprotected device, is rejected exactly like a wrong PIN
  (`428`), never silently treated as "that device doesn't need one."
- **Setting or removing an MPIN needs the account password**, not just a valid
  JWT — a token that's been sitting on the phone for weeks must not, by itself,
  be enough to plant (or quietly switch off) this second factor.
- **Weak PINs are rejected** (`422`): all-same-digit, ascending/descending runs,
  and the handful of PINs every "most common PIN" study puts at the top.
- **Brute-force lockout, per device**: 3 wrong attempts locks that device's MPIN
  for 15 minutes (`423` — even a since-correct PIN is refused while locked), and
  triggers the same security-alert email the web login's brute-force lock does.
  10,000-1,000,000 raw combinations is far too few to rely on request throttling
  alone against a caller who already holds a valid JWT.
- **`device_secret`** (the biometric HMAC fallback's shared secret) and `mpin_hash`
  are both unreadable at rest — `mpin_hash` is one-way (bcrypt, same as a
  password: nothing to decrypt even with full DB + app-key access), and
  `device_secret` (which, unlike a password, must be recoverable to compute an
  HMAC) is AES-256-CBC encrypted under `APP_KEY` rather than sitting in plaintext.
- **`exchange()` is atomically single-use**: claimed with one conditional `UPDATE`
  before a JWT is ever minted, closing a race where two near-simultaneous calls
  could otherwise both read "not yet exchanged" and both get a real token.

Per-**device**, not per-user — same reasoning as biometric's public key: losing
one phone must not hand over every other device's unlock secret too.

**Why this is safe, and the one thing the app must never do:** the token is a
64-char crypto-random secret known only to the browser (in the QR image) and
whichever phone scans it — nobody can guess or brute-force it, it dies in 120
seconds, and it can be redeemed for a JWT exactly once. The one real risk is
**social engineering** ("QRLjacking"): someone shows you *their* QR code (a fake
kiosk, a phishing screenshot) hoping you scan it and approve *their* browser
session as if it were your own. The `details()` call above is the defense — the
phone app must render browser/OS/IP/time and require a real tap to approve, never
auto-approve or show a blind "Approve?" button.

---

## 2. Everyone's own data (self-service)

| Method | Path | What |
|---|---|---|
| GET | `account/me` | Current user profile |
| GET | `account/getProfilePicture`, `getLanguage`, `getAccountStatus` | Profile bits |
| POST | `account/updateProfile`, `updateProfilePicture`, `updateLanguage` | Edit own profile |
| POST | `account/deleteAccountRequest` | Request account deletion |
| GET | `dashboard` | Personal "my dashboard" — attendance, leave balance, KRA/KPI, timeline, docs, sales board if applicable. Returns `{"status":"unsupported_role"}` for managers/HR/admin (their dashboard isn't on mobile) |
| GET | `task` | My assigned tasks, bucketed | 
| GET | `task/{id}/thread` | Task comment thread |
| POST | `task/{id}/complete`, `resubmit`, `status`, `reply` | Act on my own task |
| GET | `kpi/my` | My KPI scorecard |
| POST | `kpi/{id}/complete`, `kpi/{id}/submit-entry` | Act on my own KPI |
| GET | `holidays-mine` | My applicable holidays |
| GET | `my-assets`, `my-assets/{id}` | Assets issued to me |
| POST | `my-assets/{id}/request-maintenance` | Report a problem with my asset |
| GET | `birthday/check` | Today's/upcoming birthdays |
| POST | `birthday/wish`, `birthday/mark-read` | Wish a colleague / clear the badge |
| GET | `announcements` | My announcement feed |
| GET | `org-hierarchy` | Org chart |
| GET | `training` | My training phases/modules/progress |
| GET | `training/report-card/{userId}` | Training report card (own, or a report's if you're their manager/HR) |
| GET/POST | `training/module/{id}/assessment` | Take a module's quiz |
| POST | `training/library-video/{id}/watched`, `library-video-order` | Training video library |
| GET | `digital-library` | Browse the brand/document archive (open to everyone) |
| GET | `digital-library/access/{id}` | Get a document/video's signed URL |
| POST | `digital-library/chat` | Ask the AI library assistant |
| GET | `hr-policies` | My assigned HR policies + acknowledgment status |
| POST | `hr-policies/{id}/acknowledge` | Acknowledge a policy |
| GET | `hr-policies/{id}/embed-url`, `/stream` | View a policy PDF |
| GET | `employee-lifecycle/my-notices` | My own warnings/complaints + read-only view of a direct report's |
| POST | `employee-lifecycle/warning/{id}/acknowledge`, `/reply` (and `complaint/...`) | Act on my own record |
| GET | `employee-lifecycle/warning/{id}/attachment` (and `complaint/...`) | Signed URL for the attachment |
| GET | `onboarding` | My onboarding status + pre-fill data |
| POST | `onboarding`, `onboarding/auto-save`, `onboarding/upload-file` | Submit/save onboarding |
| GET | `exit-clearance` | NOC tracker — mine, or everyone's if HR |
| POST | `exit-clearance/{id}` | Sign off a clearance step |
| GET | `travel-claims`, `travel-claims/{id}` | My travel claims |
| POST | `travel-claims/{id}/verify`, `/approve`, `/pay` | Approver actions |
| GET | `probation/{id}/evaluate` | My report's evaluation form (pre-fill) |
| POST | `probation/{id}/evaluate` | Submit the evaluation (manager/HR/admin only — enforced server-side) |

## 3. Attendance, leave, expense, SOS, visits (pre-existing APIs, not built this round)

| Method | Path | What |
|---|---|---|
| POST | `attendance/checkInOut` | Punch in/out |
| GET | `attendance/checkStatus`, `canCheckOut`, `getHistory` | Attendance state |
| POST | `attendance/setEarlyCheckoutReason`, `statusUpdate` | |
| GET | `getLeaveRequests`, `getLeaveTypes` | |
| POST | `createLeaveRequest`, `cancelLeaveRequest`, `uploadLeaveDocument` | |
| GET | `expense/getExpenseRequests`, `getExpenseTypes` | |
| POST | `expense/createExpenseRequest`, `cancel`, `uploadExpenseDocument` | |
| GET | `sos/getAllSOS` / POST `sos/sendSOS` | Panic button |
| GET | `visit/getHistory`, `getVisitsCount` / POST `visit/create` | Field visit log |
| GET | `holidays/getAll` | |
| GET | `notification/getAll` / POST `notification/markAsRead/{id}` | |
| GET/POST | `chats/*` | In-app chat/messaging |
| GET/POST | `calls/*` | VOIP call signaling |
| POST | `registerDevice`, `messagingToken`, `updateDeviceStatus`, GET `checkDevice`, `validateDevice` | Push notification device registration (Firebase) — **this**, not `PushSubscriptionController`, is the mobile push path |
| GET/POST | `userSettings/*` | App preferences |

## 4. Sales field tools

| Method | Path | What |
|---|---|---|
| GET | `sales-visit`, `sales-visit/{id}` | My scheduled visits |
| POST | `sales-visit/{id}/complete`, `/cancel` | |
| GET | `sales-pipeline/my-book` | My sales book — per-customer, per-month sale/forecast/pending, paginated. Managers can add `?team=1` or `?sp=<id>` |
| GET | `sales-pipeline/search` | Search the customer book |
| POST | `sales-pipeline`, `sales-pipeline/{id}` | Create/update a pipeline row |
| POST | `sales-pipeline/{id}/claim`, `/extra-rep`, DELETE `/extra-rep/{userId}` | Claim a customer / manage extra reps |
| GET | `sales-pipeline/{id}/transfer-history` | |
| GET | `sales-analytics/data`, `/bill`, `/item`, `/customer` | Company-wide Tally dashboard (admin/HR/accounts only) |
| POST | `sales-target` | Set a target (admin/HR only) |
| GET | `click-to-call/dispositions`, `/sub-dispositions` | Call outcome reference data |
| POST | `click-to-call/dial`, `/hangup`, `/dispose` | **Never call these in a test — they ring a real phone** |
| GET | `crm-clients`, `crm-clients/{id}` | Account book + contacts + activity |
| POST | `crm-clients/{mappingId}/contacts`, `crm-clients/contacts/{id}` | Manage contacts |
| GET/POST | `work-orders`, `work-orders/{orderNo}` | Company-wide work-order dashboard (admin/HR/accounts) |
| POST | `leaver-handover/preview`, `/apply`, `{id}/revert` | Reassign a departing rep's book (admin/sales-ops, allow-listed emails only) |

## 5. HR lifecycle (admin/HR — some self-service noted above)

| Method | Path | What |
|---|---|---|
| GET | `uniform-requests`, POST `/`, `/{id}/cancel` | Employee self-service |
| GET | `uniform-requests/manage`, POST `/{id}/decide` | HR approve/reject |
| GET | `loan-requests`, `loan-requests/{id}`, POST `/action` | Admin/HR only — no self-service form exists |
| GET | `document-requests`, `document-requests/{id}`, POST `/action` | Admin/HR only |
| GET | `employee-setup-tasks/pending`, POST `/{id}/complete` | New-joiner setup queue (accounts/admin/HR) |
| GET | `approval` | Pending profile/document-update approvals |
| POST | `approval/profile/{id}/approve`, `/reject`, `approval/document/{id}/approve`, `/reject` | Decide one |

## 6. Admin/config master data (admin/HR setup screens)

Every group below follows the same shape: list/add/edit/delete/status-toggle, all
JSON. Full CRUD for **Departments, Designations, Teams, Units, Shifts, Leave
Types, Expense Types, Document Types**; read-only lists for **Geofence Groups, IP
Groups, QR Groups** (their web app has no add/edit UI either).

| Base path | Controller |
|---|---|
| `departments` | DepartmentsController |
| `designations` | DesignationController |
| `teams` | TeamController |
| `units` | UnitController |
| `shifts` | ShiftController (route-model-bound on `{shift}`) |
| `leave-types` | LeaveTypeController |
| `expense-types` (+ `/rule`) | ExpenseTypeController |
| `document-types` | DocumentTypeController |
| `geofence-groups`, `ip-groups`, `qr-groups` | read-only |

**Gotcha**: the hand-rolled "list" endpoints on `departments`, `teams`,
`leave-types`, `expense-types` (the ones that return `draw`/`recordsTotal`/
`recordsFiltered`) expect jQuery-DataTables-shape query params — `draw`, `start`,
`length`, `order[0][column]`, `order[0][dir]` — omit them and you get a 400. The
simpler `departments/list` and `teams/list` endpoints need none of that.

## 7. Task management

| Method | Path | What |
|---|---|---|
| GET | `task-management` | List + stats, scoped to mine (or everyone's for admin/HR) |
| POST | `task-management` | Assign a task — single person, a list, or whole departments, one-off or recurring |
| GET | `task-management/batch/{batchId}` | One batch's rows |
| POST | `task-management/bulk-destroy`, `{id}` (update), DELETE `{id}`, POST `{id}/objection` | |
| POST/GET | `task-management/schedule/{id}/*` | Recurring-task schedule control |
| POST | `task-assign`, `{id}` (update), `{id}/status`, DELETE `{id}` | The older single-target "Add Task" modal, team-scoped |
| GET | `task-assign/{id}/attachment`, `update/{id}/attachment` | Binary file stream |

---

## Known rough edges

- `travel-claims/{id}` is `show`, not `apiShow` — same for a couple of other
  directly-routed legacy methods; check the action column above if a name looks
  unfamiliar.
- `work-orders`/`work-orders/{orderNo}` here are the admin/HR company-wide
  dashboard (`mobileIndex`/`mobileShow`). A *separate*, bearer-token-signed
  external API for a third-party integration lives at `/api/work-orders` (no
  `/V1`, no login) — different auth model entirely, not for the mobile app.
- Date-like strings (e.g. `"2026-11"`) are never used as JSON object *keys*
  anywhere in these responses — the global response-transform middleware
  camelCases every key including dict keys, which silently mangles a dash. Where
  a month needs to come back, it's a `{"month": "2026-11", ...}` list entry.
