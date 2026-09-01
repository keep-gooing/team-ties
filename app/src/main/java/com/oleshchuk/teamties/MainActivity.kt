package com.oleshchuk.teamties

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.common.android.AndroidExceptionHandler
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import com.oleshchuk.teamties.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var exceptionHandler: AndroidExceptionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MessengerTheme {
                AppNavHost(Modifier.fillMaxSize())
                exceptionHandler.ErrorDialog()
            }
        }
    }

}
