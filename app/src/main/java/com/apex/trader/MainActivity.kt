package com.apex.trader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import com.apex.trader.ui.navigation.ApexNavHost
import com.apex.trader.ui.theme.ApexBackground
import com.apex.trader.ui.theme.ApexTraderTheme
import com.apex.trader.util.LocalL10n

/**
 * Main entry point for the Apex Trader Android application.
 * Sets up edge-to-edge display and the Compose UI tree.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexTraderTheme {
                CompositionLocalProvider(LocalL10n provides com.apex.trader.util.L10n.current) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = ApexBackground,
                    ) {
                        ApexNavHost()
                    }
                }
            }
        }
    }
}
