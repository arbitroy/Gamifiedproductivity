package com.gamifiedproductivityapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gamifiedproductivityapp.data.model.AuthUser
import com.gamifiedproductivityapp.ui.AppEvent
import com.gamifiedproductivityapp.ui.MainViewModel
import com.gamifiedproductivityapp.ui.MainViewModelFactory
import com.gamifiedproductivityapp.ui.screens.AuthScreen
import com.gamifiedproductivityapp.ui.screens.HomeScreen
import com.gamifiedproductivityapp.ui.screens.OnboardingScreen
import com.gamifiedproductivityapp.ui.theme.GamifiedproductivityappTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamifiedproductivityappTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QuestDoApp()
                }
            }
        }
    }
}

@Composable
private fun QuestDoApp() {
    val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(
        androidx.compose.ui.platform.LocalContext.current
    ))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    // One-shot event handler (toasts)
    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AppEvent.ShowToast -> {
                    val msg = if (event.icon.isNotEmpty()) "${event.icon} ${event.message}" else event.message
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    when {
        !state.isAuthenticated -> {
            AuthScreen(
                onGetStarted = {
                    viewModel.login(AuthUser(email = "user@questdo.com", name = "Hero", isGuest = false))
                },
                onTryDemo = { viewModel.loginAsGuest() }
            )
        }
        state.showOnboarding -> {
            OnboardingScreen(
                userName = state.profile.name,
                onComplete = viewModel::completeOnboarding
            )
        }
        else -> {
            HomeScreen(viewModel = viewModel, state = state)
        }
    }
}
