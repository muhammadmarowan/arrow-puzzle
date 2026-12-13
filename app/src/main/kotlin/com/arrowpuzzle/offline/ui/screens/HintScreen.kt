package com.arrowpuzzle.offline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.engine.GameSessionState
import com.arrowpuzzle.offline.engine.PuzzleSolver
import com.arrowpuzzle.offline.ui.board.MiniBoardPreview
import com.arrowpuzzle.offline.ui.components.StitchElevatedCard
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.components.TactilePrimaryButton
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors

/** Screen 12: Smart Hint Screen matching Stitch design with live highlighted safe move preview. */
@Composable
fun HintScreen(
    session: GameSessionState,
    hintsAvailable: Int,
    onClose: () -> Unit,
    onConfirmUseHint: () -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current

    val previewBoard = remember(session.level.seed, session.clearedArrowIds) {
        session.level.copy(arrows = session.remainingArrows)
    }
    val nextSafeId = remember(previewBoard) {
        PuzzleSolver.bestHintArrow(
            remainingArrows = previewBoard.arrows,
            width = previewBoard.mask.width,
            height = previewBoard.mask.height
        )
    }
    val canApply = hintsAvailable > 0 && nextSafeId != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.warningContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            StitchTopBar(
                title = strings.smartHintTitle,
                onBack = onClose,
                backIcon = Icons.Rounded.Close
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Available Hints Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.warningContainer,
                    border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = colors.onWarningContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "$hintsAvailable Hints Available",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onWarningContainer
                        )
                    }
                }

                // Hint Demonstration Card
                StitchElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadiusDp = 28
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(180.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    color = colors.boardCanvasBg,
                                    border = BorderStroke(1.5.dp, colors.outlineVariant)
                                ) {
                                    MiniBoardPreview(
                                        level = previewBoard,
                                        highlightedArrowId = if (canApply) nextSafeId else null,
                                        muteOtherArrows = canApply,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(10.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (canApply) "Next Safe Move" else "Out of Hints",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (canApply) {
                                    "Using a hint highlights one unblocked arrow that can be cleared immediately. You get 5 hints on every level and on every retry."
                                } else {
                                    "All 5 hints used on this attempt — advance to the next level or retry to refill all 5 hints!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            TactilePrimaryButton(
                onClick = if (canApply) onConfirmUseHint else onClose,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (canApply) {
                    Icon(Icons.Rounded.Lightbulb, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.useHint, style = MaterialTheme.typography.titleLarge)
                } else {
                    Text(strings.continueLabel, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
