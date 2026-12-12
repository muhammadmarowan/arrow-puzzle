package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpuzzle.offline.data.LevelRecord
import com.arrowpuzzle.offline.ui.components.StitchTopBar
import com.arrowpuzzle.offline.ui.i18n.LocalAppStrings
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.launch

/**
 * True Unlimited Level Selection Screen:
 * - Dynamically expands infinitely as the user scrolls down (hundreds -> thousands -> millions of procedural levels!)
 * - Clean header: shows solved level count directly in the top-right badge (no "Unlimited" text and no redundant summary card below)
 */
@Composable
fun LevelSelectionScreen(
    highestUnlockedLevel: Int,
    levelRecords: Map<Int, LevelRecord>,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit
) {
    val colors = LocalArrowColors.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var loadedCount by rememberSaveable {
        mutableIntStateOf(maxOf(240, highestUnlockedLevel + 160))
    }
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = (highestUnlockedLevel - 5).coerceAtLeast(0)
    )

    val nearBottom by remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= loadedCount - 32
        }
    }

    LaunchedEffect(nearBottom) {
        if (nearBottom && loadedCount < 1_000_000) {
            loadedCount += 120
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StitchTopBar(
            title = strings.levelsTitle,
            onBack = onBack,
            trailing = {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            scope.launch {
                                gridState.animateScrollToItem((highestUnlockedLevel - 1).coerceAtLeast(0))
                            }
                        },
                    shape = RoundedCornerShape(999.dp),
                    color = colors.pillSurface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Solved Levels",
                            tint = colors.success,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${levelRecords.size} Solved",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.pillContent
                        )
                    }
                }
            }
        )

        // Virtually Infinite 4-Column Level Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            state = gridState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(count = loadedCount, key = { it + 1 }) { index ->
                val levelNum = index + 1
                val record = levelRecords[levelNum]
                val isCurrent = levelNum == highestUnlockedLevel
                val isUnlocked = levelNum <= highestUnlockedLevel || record != null

                LevelTile(
                    levelNumber = levelNum,
                    stars = record?.stars ?: 0,
                    isCompleted = record != null,
                    isCurrent = isCurrent,
                    isUnlocked = isUnlocked,
                    onClick = { if (isUnlocked) onSelectLevel(levelNum) }
                )
            }
        }
    }
}

@Composable
private fun LevelTile(
    levelNumber: Int,
    stars: Int,
    isCompleted: Boolean,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalArrowColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val tileScale by animateFloatAsState(
        targetValue = if (pressed && isUnlocked) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "levelTileScale_$levelNumber"
    )

    when {
        isCurrent -> {
            Surface(
                modifier = Modifier
                    .aspectRatio(1f)
                    .scale(tileScale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                shape = RoundedCornerShape(16.dp),
                color = colors.brightAccent,
                shadowElevation = if (colors.isDark) 0.dp else 5.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = levelNumber.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "PLAY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
        isCompleted -> {
            Surface(
                modifier = Modifier
                    .aspectRatio(1f)
                    .scale(tileScale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                shape = RoundedCornerShape(16.dp),
                color = colors.pillSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = levelNumber.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = if (s <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = if (s <= stars) colors.warning else colors.secondaryText.copy(alpha = 0.38f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
        isUnlocked -> {
            Surface(
                modifier = Modifier
                    .aspectRatio(1f)
                    .scale(tileScale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = levelNumber.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        else -> {
            Surface(
                modifier = Modifier
                    .aspectRatio(1f)
                    .alpha(0.55f),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = colors.secondaryText,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = levelNumber.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.secondaryText
                    )
                }
            }
        }
    }
}
