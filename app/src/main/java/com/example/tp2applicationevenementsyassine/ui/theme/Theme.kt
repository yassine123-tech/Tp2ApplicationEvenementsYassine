
package com.example.tp2applicationevenementsyassine.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CouleursClaires = lightColorScheme(
    primary = BleuPrincipal,
    secondary = BleuSecondaire,
    background = FondClair,
    surface = SurfaceClaire,
    error = RougeErreur
)

private val CouleursSombres = darkColorScheme(
    primary = BleuSecondaire,
    secondary = BleuPrincipal,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFCF6679),
    onError = Color.Black
)

@Composable
fun EvenementsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            CouleursSombres
        } else {
            CouleursClaires
        },
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
