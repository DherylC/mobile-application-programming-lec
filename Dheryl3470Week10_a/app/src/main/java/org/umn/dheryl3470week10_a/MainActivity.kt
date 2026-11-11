package org.umn.dheryl3470week10_a

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.umn.dheryl3470week10_a.ui.screens.ProductScreen
import org.umn.dheryl3470week10_a.ui.theme.Dheryl3470Week10_aTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Dheryl3470Week10_aTheme {
                ProductScreen()
            }
        }
    }
}