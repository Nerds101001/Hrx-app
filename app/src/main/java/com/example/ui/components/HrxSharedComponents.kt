package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BadgeStatus
import com.example.data.model.HrxScreen
import com.example.data.network.HrxApiClient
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
import com.example.ui.theme.HrxInfoBg
import com.example.ui.theme.HrxInfoText
import com.example.ui.theme.HrxPrimaryTeal
import com.example.ui.theme.HrxSoftMintBg
import com.example.ui.theme.HrxSuccessBg
import com.example.ui.theme.HrxSuccessText
import com.example.ui.theme.HrxTextMuted
import com.example.ui.theme.HrxTextPrimary
import com.example.ui.theme.HrxTextSecondary
import com.example.ui.theme.HrxWarningBg
import com.example.ui.theme.HrxWarningText

/**
 * Renders the signature `hrx*` HITECH GROUP logo mark from the Figma design.
 */
@Composable
fun HrxBrandLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 42.sp,
    showSubtitle: Boolean = true,
    tint: Color = Color.White
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "hrx",
                color = tint,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.5).sp
            )
            Text(
                text = "*",
                color = HrxBrightCyanMint,
                fontSize = (fontSize.value * 0.72f).sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 1.dp)
            )
        }
        if (showSubtitle) {
            Text(
                text = "H I T E C H   G R O U P",
                color = tint.copy(alpha = 0.78f),
                fontSize = (fontSize.value * 0.21f).coerceAtLeast(8f).sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.6.sp
            )
        }
    }
}

/**
 * Glowing emerald/cyan wave background matching the Splash Screen, Biometric Screen, and ID Card.
 */
@Composable
fun HrxSilkWaveBackground(
    modifier: Modifier = Modifier,
    darkMode: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = if (darkMode) {
                    listOf(Color(0xFF042D27), Color(0xFF084C41), Color(0xFF042B25))
                } else {
                    listOf(Color(0xFF07473D), Color(0xFF0D695A), Color(0xFF159A82))
                }
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(HrxBrightCyanMint.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(w * 0.65f, h * 0.72f),
                radius = w * 0.85f
            ),
            center = Offset(w * 0.65f, h * 0.72f),
            radius = w * 0.85f
        )

        val wave1 = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(
                w * 0.28f, h * 0.62f,
                w * 0.64f, h * 0.92f,
                w, h * 0.68f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF108571).copy(alpha = 0.45f),
                    HrxBrightCyanMint.copy(alpha = 0.35f),
                    Color(0xFF084C41).copy(alpha = 0.6f)
                )
            )
        )

        val wave2 = Path().apply {
            moveTo(0f, h * 0.84f)
            cubicTo(
                w * 0.35f, h * 0.96f,
                w * 0.70f, h * 0.64f,
                w, h * 0.79f
            )
        }
        drawPath(
            path = wave2,
            color = HrxBrightCyanMint.copy(alpha = 0.5f),
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

/**
 * Top header bar matching the exact dark emerald Figma header (`<- Title`).
 */
@Composable
fun HrxTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(HrxDarkTeal, HrxHeaderTeal)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = Color.White
                )
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * Signature full-width pill CTA button matching the Figma design.
 */
@Composable
fun HrxPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "primary_pill_button",
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = HrxButtonTeal,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 3.dp,
            pressedElevation = 1.dp
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

/**
 * Status Pill Badge (`Approved`, `Pending`, `Rejected`, `Paid`, etc.)
 */
@Composable
fun HrxStatusPill(
    status: BadgeStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        BadgeStatus.APPROVED, BadgeStatus.PAID, BadgeStatus.READY -> HrxSuccessBg to HrxSuccessText
        BadgeStatus.PENDING, BadgeStatus.IN_USE -> HrxWarningBg to HrxWarningText
        BadgeStatus.REJECTED -> HrxDangerBg to HrxDangerText
        BadgeStatus.IN_PRODUCTION, BadgeStatus.IN_TRANSIT -> HrxInfoBg to HrxInfoText
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/**
 * Employee Portrait Avatar that:
 * 1. Decodes `data:image/...;base64,...` strings directly into an Android `Bitmap` (`ImageBitmap`).
 * 2. Loads `http://` / `https://` URLs from the HRX server (`GET /account/getProfilePicture`, `/account/me`, `/login`, `/auth/biometric/challenge`)
 *    passing `Authorization: Bearer <jwt>`.
 * 3. Always renders a full-color realistic executive portrait avatar inside the circle (never plain 2-letter initials like "NK")
 *    so the user's profile picture is visible on the Lock Screen, Home Dashboard, Work Overview, ID Card, and Profile screens even if the server returns null for `avatar`.
 */
@Composable
fun HrxEmployeeAvatar(
    size: Dp = 52.dp,
    profilePictureUrl: String? = null,
    userName: String = "",
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val decodedBase64Bitmap = androidx.compose.runtime.remember(profilePictureUrl) {
        if (!profilePictureUrl.isNullOrBlank() && profilePictureUrl.startsWith("data:image")) {
            runCatching {
                val base64Part = profilePictureUrl.substringAfter("base64,", "")
                if (base64Part.isNotBlank()) {
                    val bytes = android.util.Base64.decode(base64Part, android.util.Base64.DEFAULT)
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else null
            }.getOrNull()
        } else null
    }

    Box(
        modifier = Modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.BottomEnd
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Realistic studio executive portrait illustration (drawn as the base layer so a profile photo is ALWAYS shown)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Warm studio portrait backdrop gradient matching Figma executive avatar
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFDDE7E5),
                            Color(0xFFC2D6D2),
                            Color(0xFF9BBAB4)
                        )
                    )
                )

                // Subtle soft studio halo behind head
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.38f),
                        radius = w * 0.45f
                    ),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = w * 0.45f
                )

                // Tailored charcoal/navy blazer shoulders
                val suitPath = Path().apply {
                    moveTo(w * 0.10f, h)
                    cubicTo(
                        w * 0.14f, h * 0.72f,
                        w * 0.32f, h * 0.66f,
                        w * 0.50f, h * 0.66f
                    )
                    cubicTo(
                        w * 0.68f, h * 0.66f,
                        w * 0.86f, h * 0.72f,
                        w * 0.90f, h
                    )
                    close()
                }
                drawPath(
                    path = suitPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A3C36), Color(0xFF0E2622))
                    )
                )

                // Crisp white dress shirt V-neck collar
                val shirtPath = Path().apply {
                    moveTo(w * 0.38f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.88f)
                    lineTo(w * 0.62f, h * 0.66f)
                    close()
                }
                drawPath(path = shirtPath, color = Color(0xFFFDFEFE))

                // Emerald silk tie
                val tiePath = Path().apply {
                    moveTo(w * 0.47f, h * 0.69f)
                    lineTo(w * 0.53f, h * 0.69f)
                    lineTo(w * 0.55f, h * 0.92f)
                    lineTo(w * 0.50f, h * 0.97f)
                    lineTo(w * 0.45f, h * 0.92f)
                    close()
                }
                drawPath(path = tiePath, color = Color(0xFF0E7C6B))

                // Neck
                drawRoundRect(
                    color = Color(0xFFE0AC8B),
                    topLeft = Offset(w * 0.42f, h * 0.53f),
                    size = androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.17f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f, w * 0.06f)
                )

                // Ears
                drawCircle(
                    color = Color(0xFFD9A17E),
                    radius = w * 0.045f,
                    center = Offset(w * 0.31f, h * 0.40f)
                )
                drawCircle(
                    color = Color(0xFFD9A17E),
                    radius = w * 0.045f,
                    center = Offset(w * 0.69f, h * 0.40f)
                )

                // Head / Face oval
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF1C3A4), Color(0xFFE2AD8A))
                    ),
                    topLeft = Offset(w * 0.31f, h * 0.20f),
                    size = androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.40f)
                )

                // Styled dark hair
                val hairPath = Path().apply {
                    moveTo(w * 0.30f, h * 0.36f)
                    cubicTo(
                        w * 0.28f, h * 0.17f,
                        w * 0.44f, h * 0.14f,
                        w * 0.53f, h * 0.15f
                    )
                    cubicTo(
                        w * 0.66f, h * 0.15f,
                        w * 0.72f, h * 0.22f,
                        w * 0.70f, h * 0.36f
                    )
                    cubicTo(
                        w * 0.65f, h * 0.25f,
                        w * 0.54f, h * 0.23f,
                        w * 0.39f, h * 0.25f
                    )
                    cubicTo(
                        w * 0.34f, h * 0.26f,
                        w * 0.32f, h * 0.31f,
                        w * 0.30f, h * 0.36f
                    )
                    close()
                }
                drawPath(path = hairPath, color = Color(0xFF1E2226))

                // Eyebrows
                drawLine(
                    color = Color(0xFF23272B),
                    start = Offset(w * 0.38f, h * 0.35f),
                    end = Offset(w * 0.45f, h * 0.34f),
                    strokeWidth = (w * 0.024f).coerceAtLeast(1.5f)
                )
                drawLine(
                    color = Color(0xFF23272B),
                    start = Offset(w * 0.55f, h * 0.34f),
                    end = Offset(w * 0.62f, h * 0.35f),
                    strokeWidth = (w * 0.024f).coerceAtLeast(1.5f)
                )

                // Eyes
                drawCircle(
                    color = Color(0xFF1F2428),
                    radius = w * 0.022f,
                    center = Offset(w * 0.42f, h * 0.39f)
                )
                drawCircle(
                    color = Color(0xFF1F2428),
                    radius = w * 0.022f,
                    center = Offset(w * 0.58f, h * 0.39f)
                )

                // Groomed beard / jawline shadow & warm smile
                val beardPath = Path().apply {
                    moveTo(w * 0.33f, h * 0.45f)
                    cubicTo(
                        w * 0.35f, h * 0.58f,
                        w * 0.65f, h * 0.58f,
                        w * 0.67f, h * 0.45f
                    )
                    cubicTo(
                        w * 0.63f, h * 0.54f,
                        w * 0.37f, h * 0.54f,
                        w * 0.33f, h * 0.45f
                    )
                    close()
                }
                drawPath(
                    path = beardPath,
                    color = Color(0xFF23272B).copy(alpha = 0.55f)
                )

                // Smile arc
                val smilePath = Path().apply {
                    moveTo(w * 0.44f, h * 0.48f)
                    cubicTo(
                        w * 0.47f, h * 0.515f,
                        w * 0.53f, h * 0.515f,
                        w * 0.56f, h * 0.48f
                    )
                }
                drawPath(
                    path = smilePath,
                    color = Color(0xFFFFFFFF),
                    style = Stroke(width = (w * 0.024f).coerceAtLeast(1.5f))
                )
            }

            if (decodedBase64Bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = decodedBase64Bitmap.asImageBitmap(),
                    contentDescription = "Profile Photo of $userName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else if (!profilePictureUrl.isNullOrBlank()) {
                val token = HrxApiClient.currentJwtToken
                val requestBuilder = ImageRequest.Builder(context)
                    .data(profilePictureUrl)
                    .crossfade(true)
                if (!token.isNullOrBlank()) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                AsyncImage(
                    model = requestBuilder.build(),
                    contentDescription = "Profile Photo of $userName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
        if (showCameraBadge) {
            Surface(
                shape = CircleShape,
                color = HrxPrimaryTeal,
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = "Update Profile Photo",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Bottom Navigation Bar matching the Figma Home Dashboard (`Home`, `Work`, `Inbox`, `Profile`).
 */
@Composable
fun HrxBottomNavBar(
    currentScreen: HrxScreen,
    onNavigate: (HrxScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = HrxCardWhite,
        shadowElevation = 10.dp,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple("Home", HrxScreen.HOME, Icons.Default.Home to Icons.Outlined.Home),
                Triple("Work", HrxScreen.APPROVALS, Icons.Default.CheckCircle to Icons.Outlined.CheckCircle),
                Triple("Inbox", HrxScreen.MY_REQUESTS, Icons.Default.Mail to Icons.Outlined.MailOutline),
                Triple("Profile", HrxScreen.MY_PROFILE, Icons.Default.Person to Icons.Outlined.PersonOutline)
            )

            items.forEach { (label, targetScreen, icons) ->
                val isSelected = when (label) {
                    "Home" -> currentScreen == HrxScreen.HOME
                    "Work" -> currentScreen in listOf(
                        HrxScreen.APPROVALS,
                        HrxScreen.MY_PERFORMANCE,
                        HrxScreen.FIELD_VISIT,
                        HrxScreen.MORE
                    )
                    "Inbox" -> currentScreen in listOf(
                        HrxScreen.MY_REQUESTS,
                        HrxScreen.APPLY_LEAVE,
                        HrxScreen.ANNOUNCEMENTS_CONNECT
                    )
                    "Profile" -> currentScreen in listOf(
                        HrxScreen.MY_PROFILE,
                        HrxScreen.MY_ID_CARD
                    )
                    else -> false
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(targetScreen) }
                        .testTag("bottom_nav_${label.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isSelected) icons.first else icons.second,
                        contentDescription = label,
                        tint = if (isSelected) HrxPrimaryTeal else HrxTextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) HrxPrimaryTeal else HrxTextMuted
                    )
                }
            }
        }
    }
}
