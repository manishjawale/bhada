package com.bhada.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.BhadaApp
import com.bhada.app.ui.theme.BhadaTheme

class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BhadaTheme {
                BhadaApp(vm)
            }
        }
    }
}
