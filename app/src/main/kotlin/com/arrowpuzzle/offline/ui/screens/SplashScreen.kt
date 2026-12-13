package com.arrowpuzzle.offline.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.arrowpuzzle.offline.R
import com.arrowpuzzle.offline.ui.theme.LocalArrowColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Clean, glitch-free splash: solid themed background + circular logo that springs in, then fades out. */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val colors = LocalArrowColors.current
    val scale = remember { Animatable(0.82f) }
    val alpha = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { scale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow)) }
            launch { alpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
        }
        kotlinx.coroutines.delay(520L)
        exit.animateTo(0f, tween(220))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(124.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value * exit.value
                },
            shape = CircleShape,
            color = Color.White,
            shadowElevation = if (colors.isDark) 0.dp else 12.dp
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo),
                contentDescription = "Arrow Puzzle Icon",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(10.dp).clip(CircleShape)
            )
        }
    }
}
