package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.chat.data.vm.ChatViewModel
import com.example.chat.ui.screens.MainScreen
import com.example.chat.ui.screens.SignUpWizardScreen
import com.example.ui.theme.GlobalChatTheme

import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
  private val chatViewModel: ChatViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val appTheme by chatViewModel.appTheme.collectAsState()
      val systemDark = isSystemInDarkTheme()
      val darkTheme = when (appTheme) {
        "Dark Mode" -> true
        "Light Mode" -> false
        else -> systemDark
      }
      GlobalChatTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
          val isLoggedIn by chatViewModel.isLoggedIn.collectAsState()
          if (isLoggedIn) {
            MainScreen(viewModel = chatViewModel)
          } else {
            SignUpWizardScreen(
              viewModel = chatViewModel,
              onSignUpComplete = {}
            )
          }
        }
      }
    }
  }
}

