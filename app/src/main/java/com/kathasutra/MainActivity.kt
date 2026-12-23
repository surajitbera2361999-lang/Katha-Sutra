package com.kathasutra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kathasutra.ui.KathaApp
import com.kathasutra.ui.KathaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KathaTheme {
                val vm: AppViewModel = viewModel()
                KathaApp(vm)
            }
        }
    }
}
