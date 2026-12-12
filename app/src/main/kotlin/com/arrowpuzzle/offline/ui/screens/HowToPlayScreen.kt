package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/** Screen 11: How to Play Screen matching Stitch 3-card illustrated layout. */
@Composable
fun HowToPlayScreen(
    onBack: () -> Unit,
    onGotIt: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        StitchTopBar(
            title = strings.howToPlayTitle,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RuleIllustrationCard(
                title = "Follow the Arrow",
                description = "Each block slides only in the direction its arrowhead points.",
                illustrationBg = MaterialTheme.colorScheme.primaryContainer,
                illustrationBorder = colors.outlineVariant
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    val c = colors.arrowPrimary
                    val w = size.width
                    val h = size.height
                    drawLine(c, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.68f, h * 0.5f), 8.dp.toPx(), StrokeCap.Round)
                    val tri = Path().apply {
                        moveTo(w * 0.82f, h * 0.5f)
                        lineTo(w * 0.62f, h * 0.34f)
                        lineTo(w * 0.62f, h * 0.66f)
                        close()
                    }
                    drawPath(tri, c)
                }
            }

            RuleIllustrationCard(
                title = "Tap to Clear",
                description = "Tap any arrow with a clear path to slide it off the board.",
                illustrationBg = MaterialTheme.colorScheme.primaryContainer,
                illustrationBorder = colors.outlineVariant
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    val c = colors.arrowSecondary
                    val w = size.width
                    val h = size.height
                    val p = Path().apply {
                        moveTo(w * 0.20f, h * 0.70f)
                        lineTo(w * 0.20f, h * 0.36f)
                        quadraticTo(w * 0.20f, h * 0.28f, w * 0.30f, h * 0.28f)
                        lineTo(w * 0.68f, h * 0.28f)
                    }
                    drawPath(p, c, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    val tri = Path().apply {
                        moveTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.62f, h * 0.16f)
                        lineTo(w * 0.62f, h * 0.40f)
                        close()
                    }
                    drawPath(tri, c)
                    drawCircle(colors.success, radius = w * 0.16f, center = Offset(w * 0.75f, h * 0.75f))
                    val check = Path().apply {
                        moveTo(w * 0.68f, h * 0.75f)
                        lineTo(w * 0.73f, h * 0.80f)
                        lineTo(w * 0.83f, h * 0.70f)
                    }
                    drawPath(check, Color.White, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            RuleIllustrationCard(
                title = "Watch for Blockers",
                description = "If another arrow stands in the way, clear that blocker first. Avoid 3 blocked taps!",
                illustrationBg = colors.errorContainer,
                illustrationBorder = colors.error.copy(alpha = 0.25f)
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    val c = colors.arrowPrimary
                    val w = size.width
                    val h = size.height
                    drawLine(c, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.50f, h * 0.5f), 8.dp.toPx(), StrokeCap.Round)
                    val tri = Path().apply {
                        moveTo(w * 0.60f, h * 0.5f)
                        lineTo(w * 0.44f, h * 0.38f)
                        lineTo(w * 0.44f, h * 0.62f)
                        close()
                    }
                    drawPath(tri, c)
                    drawLine(colors.error, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), 8.dp.toPx(), StrokeCap.Round)
                }
            }
        }

        TactilePrimaryButton(
            onClick = onGotIt,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.gotItLetsPlay, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun RuleIllustrationCard(
    title: String,
    description: String,
    illustrationBg: Color,
    illustrationBorder: Color,
    illustration: @Composable () -> Unit
) {
    val colors = LocalArrowColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(16.dp),
                color = illustrationBg,
                border = BorderStroke(1.dp, illustrationBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    illustration()
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }
    }
}
