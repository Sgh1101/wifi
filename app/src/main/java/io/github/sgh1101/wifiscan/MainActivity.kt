package io.github.sgh1101.wifiscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.sgh1101.wifiscan.ui.WifiScanApp
import io.github.sgh1101.wifiscan.ui.theme.WifiScanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WifiScanTheme {
                WifiScanApp()
            }
        }
    }
}
