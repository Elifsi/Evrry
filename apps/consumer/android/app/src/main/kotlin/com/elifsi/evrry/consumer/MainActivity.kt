package com.elifsi.evrry.consumer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.elifsi.evrry.consumer.security.SessionManager
import com.elifsi.evrry.consumer.ui.navigation.EvrryConsumerNavHost
import com.elifsi.evrry.consumer.ui.theme.EvrryPaper
import com.elifsi.evrry.consumer.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(applicationContext)
        intent?.data?.let { handleDeepLink(it) }
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = EvrryPaper
                ) {
                    EvrryConsumerNavHost(authViewModel = authViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.let { handleDeepLink(it) }
    }

    private fun handleDeepLink(uri: android.net.Uri) {
        if (uri.scheme == "evrry" && uri.host == "auth-callback") {
            authViewModel.handleOAuthCallback(uri)
        }
    }
}
