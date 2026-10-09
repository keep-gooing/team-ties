package com.oleshchuk.teamties

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.oleshchuk.teamties.core.common.android.AndroidExceptionHandler
import com.oleshchuk.teamties.core.common.android.locale.AppLanguage
import com.oleshchuk.teamties.core.theme.components.BrandSplashView
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import com.oleshchuk.teamties.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

private const val SplashDurationMillis = 1400L
private const val SplashFadeOutMillis = 400

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var exceptionHandler: AndroidExceptionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        AppLanguage.applyDefault(this)
        enableEdgeToEdge()

        setContent {
            MessengerTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    if (showSplash) {
                        delay(SplashDurationMillis)
                        showSplash = false
                    }
                }
                Box(Modifier.fillMaxSize()) {
                    AppNavHost(Modifier.fillMaxSize())
                    exceptionHandler.ErrorDialog()
                    AnimatedVisibility(
                        visible = showSplash,
                        enter = EnterTransition.None,
                        exit = fadeOut(tween(SplashFadeOutMillis)),
                    ) {
                        BrandSplashView()
                    }
                }
            }
        }
    }

}
