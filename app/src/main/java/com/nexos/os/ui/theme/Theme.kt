package com.nexos.os.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * NEXOS OS siempre usa el esquema oscuro "Liquid Glass": es la identidad visual del
 * producto (ver prompt maestro, sección 3), no depende del modo claro/oscuro del sistema.
 */
private val NexosDarkColors = darkColorScheme(
    background = NexosNegroProfundo,
    surface = NexosGrisGrafito,
    primary = NexosAzulElectrico,
    secondary = NexosAzulHielo,
    tertiary = NexosAzulOscuro,
    onBackground = NexosBlancoTitanio,
    onSurface = NexosBlancoTitanio,
    onPrimary = NexosNegroProfundo,
)

@Composable
fun NexosOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexosDarkColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
