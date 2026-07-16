package com.nunuchek.tradernet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.nunuchek.tradernet.design.theme.TradernetTheme
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationScreen

class AppMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradernetTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    QuotesPresentationScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
