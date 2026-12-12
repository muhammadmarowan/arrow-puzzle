package com.arrowpuzzle.offline.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.R
import com.arrowpuzzle.offline.data.DeveloperAppItem
import com.arrowpuzzle.offline.data.GitHubService
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/**
 * Redesigned Pro About Game Screen:
 * - Sculpted Brand Showcase Hero Card with official logo, exact "Arrow Puzzle" title,
 *   and 3-column game capability highlights (48 Shapes • ∞ Levels • 5 Languages)
 * - Elevated Developer Profile Card with GitHub avatar, handle, and direct GitHub mark CTA on the far right
 * - Interactive Open-Source Repository Card with MIT License badge & source link
 * - "MORE FROM DEVELOPER" app showcase cards with icons, descriptions, and gradient "Get App" buttons
 */
@Composable
fun AboutGameScreen(
    onBack: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var remoteAvatar by remember { mutableStateOf<Bitmap?>(null) }
    var devApps by remember { mutableStateOf(GitHubService.defaultOfflineDeveloperApps()) }

    LaunchedEffect(Unit) {
        val fetchedAvatar = GitHubService.fetchDeveloperAvatar()
        if (fetchedAvatar != null) remoteAvatar = fetchedAvatar
        devApps = GitHubService.fetchDeveloperApps()
    }

    fun openUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StitchTopBar(
            title = strings.aboutGameTitle,
            onBack = onBack
        )

        // 1. Sculpted Brand Identity Showcase Card ("Arrow Puzzle" ONLY — no Offline suffix, no version text, no Zero Ads pill)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Soft top ambient radial sheen
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.brightAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.5f, 0f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(92.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, colors.outlineVariant),
                        shadowElevation = if (colors.isDark) 0.dp else 6.dp
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_app_logo),
                            contentDescription = "Arrow Puzzle Logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Arrow Puzzle",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Procedural Logic Labyrinth Puzzle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                            textAlign = TextAlign.Center
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        thickness = 0.7.dp,
                        color = colors.outlineVariant.copy(alpha = 0.7f)
                    )

                    // 3-Column Feature Highlight Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AboutHighlightMetric(value = "48", label = "Board Shapes")
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(colors.outlineVariant.copy(alpha = 0.7f))
                        )
                        AboutHighlightMetric(value = "∞", label = "Levels")
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(colors.outlineVariant.copy(alpha = 0.7f))
                        )
                        AboutHighlightMetric(value = "5", label = "Languages")
                    }
                }
            }
        }

        // 2. Developer Card (GitHub Avatar + Name + Handle + GitHub Mark on Far Right -> Opens Profile)
        val devInteraction = remember { MutableInteractionSource() }
        val devPressed by devInteraction.collectIsPressedAsState()
        val devScale by animateFloatAsState(
            targetValue = if (devPressed) 0.98f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "devCardScale"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .scale(devScale)
                .clip(RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = devInteraction,
                    indication = null,
                    onClick = { openUrl(GitHubService.DEVELOPER_PROFILE_URL) }
                ),
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.brightAccent.copy(alpha = 0.65f), CircleShape)
                            .padding(2.dp)
                            .clip(CircleShape)
                    ) {
                        if (remoteAvatar != null) {
                            Image(
                                bitmap = remoteAvatar!!.asImageBitmap(),
                                contentDescription = GitHubService.DEVELOPER_NAME,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.dev_avatar),
                                contentDescription = GitHubService.DEVELOPER_NAME,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "DEVELOPER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.brightAccent
                        )
                        Text(
                            text = GitHubService.DEVELOPER_NAME,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = GitHubService.DEVELOPER_HANDLE,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                // GitHub Icon Button on the Far Right
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { openUrl(GitHubService.DEVELOPER_PROFILE_URL) },
                    shape = CircleShape,
                    color = colors.pillSurface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        GitHubMarkIcon(
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 3. Redesigned Open-Source Project Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable { openUrl(GitHubService.CURRENT_REPO_URL) },
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.outlineVariant)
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.brightAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = colors.brightAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Open-Source Project",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.pillSurface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Text(
                            text = "MIT License",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.pillContent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Crafted natively in Kotlin & Jetpack Compose with an array-backed Onion-Peeling labyrinth generator, topological cycle-free solver, procedural PCM audio, and 60/120Hz vector physics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "View Source Repository",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.brightAccent
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = colors.brightAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // 4. "MORE FROM DEVELOPER" Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "MORE FROM DEVELOPER",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.0.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.secondaryText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            devApps.forEach { app ->
                DeveloperAppCard(
                    app = app,
                    onGetApp = { openUrl(app.downloadUrl) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun AboutHighlightMetric(
    value: String,
    label: String
) {
    val colors = LocalArrowColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.brightAccent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText
        )
    }
}

@Composable
private fun DeveloperAppCard(
    app: DeveloperAppItem,
    onGetApp: () -> Unit
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onGetApp),
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(14.dp),
                color = colors.pillSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                when {
                    app.remoteIconBitmap != null -> {
                        Image(
                            bitmap = app.remoteIconBitmap.asImageBitmap(),
                            contentDescription = app.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    app.fallbackIconRes != null -> {
                        Image(
                            painter = painterResource(id = app.fallbackIconRes),
                            contentDescription = app.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.name,
                                tint = colors.brightAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF338FFF), Color(0xFF1972EE))
                        )
                    )
                    .clickable(onClick = onGetApp)
                    .padding(horizontal = 13.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Get App",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/** Crisp vector GitHub Octocat silhouette icon. */
@Composable
private fun GitHubMarkIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val p = Path().apply {
            fillType = PathFillType.EvenOdd
            moveTo(12f * s, 2f * s)
            cubicTo(6.475f * s, 2f * s, 2f * s, 6.475f * s, 2f * s, 12f * s)
            cubicTo(2f * s, 16.425f * s, 4.8625f * s, 20.1625f * s, 8.8375f * s, 21.4875f * s)
            cubicTo(9.3375f * s, 21.575f * s, 9.525f * s, 21.275f * s, 9.525f * s, 21.0125f * s)
            cubicTo(9.525f * s, 20.775f * s, 9.5125f * s, 19.9875f * s, 9.5125f * s, 19.15f * s)
            cubicTo(7f * s, 19.6125f * s, 6.35f * s, 18.5375f * s, 6.15f * s, 17.975f * s)
            cubicTo(6.0375f * s, 17.6875f * s, 5.55f * s, 16.8f * s, 5.125f * s, 16.5625f * s)
            cubicTo(4.775f * s, 16.375f * s, 4.275f * s, 15.9125f * s, 5.1125f * s, 15.9f * s)
            cubicTo(5.9f * s, 15.8875f * s, 6.4625f * s, 16.625f * s, 6.65f * s, 16.925f * s)
            cubicTo(7.55f * s, 18.4375f * s, 8.9875f * s, 18.0125f * s, 9.5625f * s, 17.75f * s)
            cubicTo(9.65f * s, 17.1f * s, 9.9125f * s, 16.6625f * s, 10.2f * s, 16.4125f * s)
            cubicTo(7.975f * s, 16.1625f * s, 5.65f * s, 15.3f * s, 5.65f * s, 11.475f * s)
            cubicTo(5.65f * s, 10.3875f * s, 6.0375f * s, 9.4875f * s, 6.675f * s, 8.7875f * s)
            cubicTo(6.575f * s, 8.5375f * s, 6.225f * s, 7.5125f * s, 6.775f * s, 6.1375f * s)
            cubicTo(6.775f * s, 6.1375f * s, 7.6125f * s, 5.875f * s, 9.525f * s, 7.1625f * s)
            cubicTo(10.325f * s, 6.9375f * s, 11.175f * s, 6.825f * s, 12.025f * s, 6.825f * s)
            cubicTo(12.875f * s, 6.825f * s, 13.725f * s, 6.9375f * s, 14.525f * s, 7.1625f * s)
            cubicTo(16.4375f * s, 5.8625f * s, 17.275f * s, 6.1375f * s, 17.275f * s, 6.1375f * s)
            cubicTo(17.825f * s, 7.5125f * s, 17.475f * s, 8.5375f * s, 17.375f * s, 8.7875f * s)
            cubicTo(18.0125f * s, 9.4875f * s, 18.4f * s, 10.375f * s, 18.4f * s, 11.475f * s)
            cubicTo(18.4f * s, 15.3125f * s, 16.0625f * s, 16.1625f * s, 13.8375f * s, 16.4125f * s)
            cubicTo(14.2f * s, 16.725f * s, 14.5125f * s, 17.325f * s, 14.5125f * s, 18.2625f * s)
            cubicTo(14.5125f * s, 19.6f * s, 14.5f * s, 20.675f * s, 14.5f * s, 21.0125f * s)
            cubicTo(14.5f * s, 21.275f * s, 14.6875f * s, 21.5875f * s, 15.1875f * s, 21.4875f * s)
            cubicTo(19.1375f * s, 20.1625f * s, 22f * s, 16.4125f * s, 22f * s, 12f * s)
            cubicTo(22f * s, 6.475f * s, 17.525f * s, 2f * s, 12f * s, 2f * s)
            close()
        }
        drawPath(path = p, color = tint)
    }
}
