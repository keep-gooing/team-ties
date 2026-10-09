package com.oleshchuk.teamties.demo

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.common.android.AndroidExceptionHandler
import com.oleshchuk.teamties.core.common.android.locale.AppLanguage
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import com.oleshchuk.teamties.navigation.AppNavHost
import com.oleshchuk.teamties.navigation.InitRoute
import com.oleshchuk.teamties.navigation.Route
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var exceptionHandler: AndroidExceptionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLanguage.applyDefault(this)
        enableEdgeToEdge()

        val route = intent.getStringExtra(ROUTE_ARG)
            ?.let(Class<*>::forName)
            ?.kotlin
            ?.objectInstance as? Route
            ?: InitRoute

        setContent {
            MessengerTheme {
                AppNavHost(
                    modifier = Modifier.fillMaxSize(),
                    startDestination = route,
                )
                exceptionHandler.ErrorDialog()
            }
        }
    }

    private companion object {
        const val ROUTE_ARG = "route"
    }

}
