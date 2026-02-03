package fr.app.step

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import fr.app.step.ui.theme.StepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StepTheme {
                val viewModel by viewModels<StepViewModel>(factoryProducer = {
                    object : ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            return StepViewModel(StepSensor(this@MainActivity)) as T
                        }}
                })
                val state by viewModel.state.collectAsState()

                val stepPermissionsLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                    onResult = { perms -> viewModel.updatePermission(perms.values.all { it }) }
                )
                val permissions = mutableListOf(
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                )

                if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    permissions.add(android.Manifest.permission.FOREGROUND_SERVICE_HEALTH)
                if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU)
                    permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)

                LaunchedEffect(Unit) {
                    stepPermissionsLauncher.launch(permissions.toTypedArray())
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when(state) {
                        is StepState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "Loading...", modifier = Modifier.padding(innerPadding))
                            }
                        }
                        is StepState.Content -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "Steps from last reboot : ${(state as StepState.Content).steps}", modifier = Modifier.padding(innerPadding))
                            }
                        }
                        is StepState.Error -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = (state as StepState.Error).message, modifier = Modifier.padding(innerPadding))
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        Intent(this, StepForegroundService::class.java).also {
            it.setAction(StepForegroundService.StepAction.START.toString())
            startService(it)
        }
        super.onStop()
    }

    override fun onRestart() {
        Intent(this, StepForegroundService::class.java).also {
            it.setAction(StepForegroundService.StepAction.STOP.toString())
            startService(it)
        }
        super.onRestart()
    }

    override fun onDestroy() {
        Intent(this, StepForegroundService::class.java).also {
            it.setAction(StepForegroundService.StepAction.STOP.toString())
            startService(it)
        }
        super.onDestroy()
    }
}