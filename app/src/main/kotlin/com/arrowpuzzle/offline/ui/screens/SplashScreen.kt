package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.R
import com.arrowpuzzle.offline.ui.components.EmbossedArrowsBackground
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Classic splash (embossed arrows background + centered icon tile) with a glitch-free logo:
 * the tile is composited as ONE offscreen layer (shadow + logo fade/scale together), driven by
 * Animatables so no recomposition jumps occur.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.9f) }
    val alpha = remember { Animatable(0f) }
    val painter = painterResource(id = R.drawable.ic_app_logo)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { scale.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
            launch { alpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
        }
        delay(450L)
        alpha.animateTo(0f, tween(180))
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EmbossedArrowsBackground()

        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .padding(16.dp)
                .size(104.dp)
                .shadow(12.dp, RoundedCornerShape(26.dp), clip = false)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
        ) {
            Image(
                painter = painter,
                contentDescription = "Arrow Puzzle Icon",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
