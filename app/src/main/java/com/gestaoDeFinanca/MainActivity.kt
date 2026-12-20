package com.gestaoDeFinanca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gestaoDeFinanca.ui.theme.GestaoDeFinancasTheme
import com.gestaoDeFinanca.feature.app.FinanceApp
import com.gestaoDeFinanca.core.firebase.configureAppCheck
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            configureAppCheck()
        }
        enableEdgeToEdge()
        setContent {
            GestaoDeFinancasTheme(dynamicColor = false, darkTheme = false) {
                FinanceApp()
            }
        }
    }
}
