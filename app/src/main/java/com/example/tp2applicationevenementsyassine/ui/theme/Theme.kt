package com.example.tp2applicationevenementsyassine.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CouleursClaires = lightColorScheme(
    primary = BleuPrincipal,
    secondary = BleuSecondaire,
    background = FondClair,
    surface = SurfaceClaire,
    error = RougeErreur
)

private val CouleursSombres = darkColorScheme(
    primary = BleuSecondaire,
    secondary = BleuPrincipal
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