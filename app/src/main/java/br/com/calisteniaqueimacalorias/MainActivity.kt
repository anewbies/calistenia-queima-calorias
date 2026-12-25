package br.com.calisteniaqueimacalorias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.calisteniaqueimacalorias.ui.navigation.AppNavigation
import br.com.calisteniaqueimacalorias.ui.theme.CalisteniaTheme
import br.com.calisteniaqueimacalorias.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as CalisteniaApp

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.factory(
                    repository = app.repository,
                    healthConnectManager = app.healthConnectManager
                )
            )
            val settings by mainViewModel.settings.collectAsState()

            CalisteniaTheme(themeMode = settings.themeMode) {
                AppNavigation(
                    mainViewModel = mainViewModel,
                    repository = app.repository,
                    feedbackManager = app.feedbackManager,
                    healthConnectManager = app.healthConnectManager
                )
            }
        }
    }
}
