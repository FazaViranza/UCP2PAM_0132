package com.example.ucp2pam_0132

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.ucp2pam_0132.navigation.AppNavigation
import com.example.ucp2pam_0132.ui.theme.UCP2PAM_0132Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            UCP2PAM_0132Theme {
                AppNavigation()
            }
        }
    }
}
