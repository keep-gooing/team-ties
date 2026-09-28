package com.oleshchuk.teamties.core.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.R
import com.oleshchuk.teamties.core.theme.material.BrandVerticalGradient
import com.oleshchuk.teamties.core.theme.material.OnBrand
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview

@Composable
fun BrandSplashView(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val logoScale = remember { Animatable(if (animate) 0.94f else 1f) }
    val textAlpha = remember { Animatable(if (animate) 0f else 1f) }
    LightStatusBarIcons()
    LaunchedEffect(Unit) {
        if (!animate) return@LaunchedEffect
        logoScale.animateTo(1f, tween(durationMillis = 350, easing = FastOutSlowInEasing))
        textAlpha.animateTo(1f, tween(durationMillis = 300))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandVerticalGradient),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_teamties_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(Dimens.SplashLogoSize)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    },
            )
            Text(
                text = stringResource(R.string.brand_name),
                color = OnBrand,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .offset(y = Dimens.SplashWordmarkOffset)
                    .alpha(textAlpha.value),
            )
        }
        Text(
            text = stringResource(R.string.brand_tagline),
            color = OnBrand.copy(alpha = 0.75f),
            style = MaterialTheme.typography.bodyMedium,
            letterSpacing = 1.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = Dimens.LargeSpace)
                .alpha(textAlpha.value),
        )
    }
}

@ScreenPreview
@Composable
private fun BrandSplashViewPreview() = PreviewScreenContent {
    BrandSplashView(animate = false)
}
