package com.nexos.os.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.nexos.os.ui.theme.NexosCristal

/**
 * Panel de "cristal" reutilizable: la pieza visual base de NEXOS OS (ver prompt maestro,
 * sección 3: "paneles de cristal translúcido, desenfoques, bordes redondeados, reflejos").
 *
 * El desenfoque real (Modifier.blur) solo se renderiza desde Android 12 (API 31); en
 * versiones anteriores el modifier no falla, simplemente no aplica blur y el panel se ve
 * como un cristal translúcido liso. Tu OPPO A79 5G con Android 15 sí renderiza el blur.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 28,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .blur(18.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(NexosCristal, NexosCristal.copy(alpha = 0.08f))
                ),
                shape = RoundedCornerShape(cornerRadius.dp),
            )
            .border(
                width = 1.dp,
                color = NexosCristal,
                shape = RoundedCornerShape(cornerRadius.dp),
            ),
    ) {
        content()
    }
}
