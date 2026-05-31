package com.primaryschool.nbgps.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.primaryschool.nbgps.ui.theme.BanglaFont
import kotlinx.coroutines.delay

/**
 * Branded splash shown when the app launches.
 *
 * - Renders the school crest (book icon for now), the app name "NBGPS",
 *   the full school name in Bangla, and a small circular progress.
 * - The crest fades in & bounces; after [DELAY_MS] the screen calls
 *   [onTimeout] so the navigation graph can swap in the home destination.
 *
 * Replace [Icons.AutoMirrored.Rounded.MenuBook] with the school's actual
 * logo (vector drawable) when the design system has one.
 */
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.85f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 600))
        scale.animateTo(
            1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )
        delay(DELAY_MS)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF064E3B), // BrandPrimaryDark
                        Color(0xFF0F766E), // BrandPrimary
                        Color(0xFF14B8A6)  // BrandPrimaryLight
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 12.dp,
                modifier = Modifier.size(120.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "NBGPS",
                color = Color.White,
                fontFamily = BanglaFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "North Bengal Govt. Primary School",
                color = Color.White.copy(alpha = 0.92f),
                fontFamily = BanglaFont,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "প্রথম শ্রেণি থেকে পঞ্চম শ্রেণি",
                color = Color.White.copy(alpha = 0.78f),
                fontFamily = BanglaFont,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(48.dp))
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

private const val DELAY_MS = 1600L
