package com.sirine.peachy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.navigation.PeachyNavHost
import dagger.hilt.android.AndroidEntryPoint

/** The only Activity. Every screen is a composable destination inside [PeachyNavHost]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeachyTheme {
                PeachyNavHost()
            }
        }
    }
}
