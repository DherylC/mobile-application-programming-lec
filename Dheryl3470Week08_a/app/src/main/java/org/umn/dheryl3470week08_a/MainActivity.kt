package org.umn.dheryl3470week08_a

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.umn.dheryl3470week08_a.data.remote.RemoteDataSource
import org.umn.dheryl3470week08_a.ui.theme.Dheryl3470Week08_aTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            try {
                val json = RemoteDataSource()
                    .fetchRawProducts()

                Log.d("Electronic_Products", json)
            } catch (e: Exception) {
                Log.e("Electronic_Products", "Failed to fetch product data", e)
            }
        }
        enableEdgeToEdge()
        setContent {
            Dheryl3470Week08_aTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Dheryl3470Week08_aTheme {
        Greeting("Android")
    }
}