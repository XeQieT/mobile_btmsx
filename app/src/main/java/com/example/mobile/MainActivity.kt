package com.example.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.mobile.data.AppContainer
import com.example.mobile.ui.AppRoot

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = AppContainer(this)

        setContent {
            val token by container.sessionManager.token.collectAsState()

            LaunchedEffect(Unit) {
                container.sessionManager.loadFromStorage()
            }

            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppRoot(
                        container = container,
                        hasToken = token != null
                    )
                }
            }
        }
    }
}

