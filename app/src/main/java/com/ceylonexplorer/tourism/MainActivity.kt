package com.ceylonexplorer.tourism

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ceylonexplorer.tourism.core.navigation.Screen
import com.ceylonexplorer.tourism.ui.navigation.AppNavGraph
import com.ceylonexplorer.tourism.ui.theme.CeylonExplorerTheme

class MainActivity : ComponentActivity() {

    private var navController: NavHostController? = null
    private var pendingDestinationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as CeylonExplorerApplication
        val preferences = app.appContainer.preferences

        extractDeepLink(intent)

        setContent {
            val userThemePreference by preferences.isDarkTheme.collectAsState(initial = null)
            val isDark = userThemePreference ?: isSystemInDarkTheme()

            CeylonExplorerTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val controller = rememberNavController().also { navController = it }

                    LaunchedEffect(controller) {
                        pendingDestinationId?.let { id ->
                            controller.navigate(Screen.DestinationDetail.createRoute(id))
                            pendingDestinationId = null
                        }
                    }

                    AppNavGraph(
                        navController = controller,
                        appContainer = app.appContainer
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractDeepLink(intent)
        pendingDestinationId?.let { id ->
            navController?.navigate(Screen.DestinationDetail.createRoute(id))
            pendingDestinationId = null
        }
    }

    private fun extractDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "ceylonexplorer" && data.host == "destination") {
            val destinationId = data.lastPathSegment
            if (!destinationId.isNullOrBlank()) {
                pendingDestinationId = destinationId
            }
        }
    }
}
