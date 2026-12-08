package com.example.tp2applicationevenementsyassine.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CouleursClaires = lightColorScheme(
    primary = BleuPrincipal,
    onPrimary = Color.White,
    secondary = BleuSecondaire,
    onSecondary = Color.White,
    tertiary = VertSucces,
    background = FondClair,
    onBackground = TextePrincipal,
    surface = SurfaceClaire,
    onSurface = TextePrincipal,
    error = RougeErreur,
    onError = Color.White
)

private val CouleursSombres = darkColorScheme(
    primary = BleuSecondaire,
    onPrimary = Color.Black,
    secondary = BleuPrincipal,
    onSecondary = Color.White,
    tertiary = Color(0xFF81C784),
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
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
        typography = TypographiePersonnalisee,
        shapes = FormesPersonnalisees,
        content = content
    )
}