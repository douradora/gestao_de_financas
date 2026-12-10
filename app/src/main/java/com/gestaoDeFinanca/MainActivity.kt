package com.gestaoDeFinanca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gestaoDeFinanca.ui.theme.GestaoDeFinancasTheme
import com.gestaoDeFinanca.feature.app.FinanceApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestaoDeFinancasTheme(dynamicColor = false, darkTheme = false) {
                FinanceApp()
            }
        }
    }
}
