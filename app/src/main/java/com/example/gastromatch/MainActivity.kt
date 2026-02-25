package com.example.gastromatch

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.LocalImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.example.gastromatch.presentation.navigation.GastroNavHost
import com.example.gastromatch.presentation.viewmodel.GastroViewModel
import com.example.gastromatch.ui.theme.GastroDark
import com.example.gastromatch.ui.theme.GastroMatchTheme
import com.example.gastromatch.util.LocationHelper
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as GastroMatchApplication
        val locationHelper = LocationHelper(this)
        
        // Coil image loader with disk cache
        val imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50 * 1024 * 1024) // 50MB
                    .build()
            }
            .respectCacheHeaders(false)
            .build()

        setContent {
            GastroMatchTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalImageLoader provides imageLoader
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = GastroDark
                    ) {
                    val viewModel: GastroViewModel = viewModel(
                        factory = GastroViewModel.provideFactory(app.container)
                    )

                    var permissionRequested by remember { mutableStateOf(false) }

                    // Permission launcher
                    val locationPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestMultiplePermissions()
                    ) { permissions ->
                        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

                        if (granted) {
                            // Permission granted → fetch real location
                            viewModel.fetchLiveLocation(locationHelper)
                        }
                        // If denied → viewModel keeps defaults (no location shown)
                        permissionRequested = true
                    }

                    // On first launch: set time & weather, request permission, load AI
                    LaunchedEffect(Unit) {
                        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val currentMinute = Calendar.getInstance().get(Calendar.MINUTE)
                        val weather = viewModel.estimateWeatherFromSeason()

                        // Set initial context with live time + weather estimate
                        viewModel.updateContext(
                            city = "", // empty until location resolved
                            hour = currentHour,
                            minute = currentMinute,
                            weather = weather
                        )

                        // Request location permission
                        if (locationHelper.hasLocationPermission()) {
                            viewModel.fetchLiveLocation(locationHelper)
                            permissionRequested = true
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }

                        // Load daily AI recommendation
                        viewModel.loadDailyRecommendation()
                    }

                    GastroNavHost(viewModel = viewModel)
                }
                }
            }
        }
    }
}