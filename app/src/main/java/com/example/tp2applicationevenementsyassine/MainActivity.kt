
package com.example.tp2applicationevenementsyassine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.tp2applicationevenementsyassine.navigation.Navigation
import com.example.tp2applicationevenementsyassine.ui.theme.EvenementsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeSombreSysteme = isSystemInDarkTheme()

            var darkTheme by rememberSaveable {
                mutableStateOf(themeSombreSysteme)
            }

            EvenementsTheme(darkTheme = darkTheme) {
                Navigation(
                    darkTheme = darkTheme,
                    surBasculerTheme = {
                        darkTheme = !darkTheme
                    }
                )
            }
        }
    }
}
