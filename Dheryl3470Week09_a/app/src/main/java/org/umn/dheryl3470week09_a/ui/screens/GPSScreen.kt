package org.umn.dheryl3470week09_a.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import org.umn.dheryl3470week09_a.data.GPSLocation
import java.util.Locale

@Composable
fun GPSScreen() {
    val context = LocalContext.current
    // State to save location
    var location by remember {
        mutableStateOf<GPSLocation?>(null)
    }
    var states by remember { mutableStateOf("Get Location.") }
    // State loading
    var loading by remember { mutableStateOf(false) }

    // GPSHelper calling function
    fun requestLocation() {
        loading = true
        states = "Getting location..."
        getLocation(
            context = context,
            onSuccess = { result ->
                location = result
                loading = false
                states = "Location successfully retrieved."
            },
            onError = { error ->
                loading = false
                states = error

            }
        )
    }

    // Permission launcher
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                requestLocation()
            } else {
                states = "Location permission denied"
            }
        }

    // UI
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "GPS Location", style = MaterialTheme.typography.headlineSmall)
        Text(text = states)
        // Button to Get Location
        Button(
            onClick = {
                val fineGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                val coarseGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                if (fineGranted || coarseGranted) {
                    requestLocation()
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) { Text("Get Location") }
        if (loading) {
            CircularProgressIndicator() // Loading indicator
        }
        location?.let { result ->
            Text(
                text = "Latitude: ${
                    String.format(Locale.US, "%.6f", result.latitude)
                }"
            )
            Text(
                text = "Longitude: ${
                    String.format(Locale.US, "%.6f", result.longitude)
                }"
            )
            Text(
                text = "Accuracy: ${
                    String.format(
                        Locale.US,
                        "%.1f", result.accuracy
                    )
                } meters"
            )
        }
    }
}

fun getLocation(
    context: Context,
    onSuccess: (GPSLocation) -> Unit,
    onError: (String) -> Unit
) {
    // Check location permission
    val fineGranted = ContextCompat.checkSelfPermission(context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!fineGranted && !coarseGranted) {
        onError("Location permission has not been granted")
        return
    }
    // Create Fused Location Client
    val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    // Determining GPS Accuracy Level
    val priority = if (fineGranted) {
        Priority.PRIORITY_HIGH_ACCURACY
    } else {
        Priority.PRIORITY_BALANCED_POWER_ACCURACY
    }
    try {
        fusedClient.getCurrentLocation(
            priority,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->
            if (location != null) {
                val result = GPSLocation(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy
                )
                onSuccess(result)
            } else {
                onError("Location is unavailable. Please check your GPS settings.")
            }
        }.addOnFailureListener { error ->
            onError("Failed to retrieve location: ${error.message}")
        }
    } catch (e: SecurityException) {
        onError("Location access denied.")
    }
}