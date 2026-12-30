package com.nexos.os.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexos.os.R
import com.nexos.os.ui.theme.NexosAzulHielo
import com.nexos.os.ui.theme.NexosCristal
import com.nexos.os.ui.theme.NexosNegroProfundo
import kotlinx.coroutines.delay

/**
 * Animación de entrada "Liquid Glass": el logo aparece con un resorte suave mientras un
 * brillo diagonal recorre un panel de cristal detrás suyo, y todo se desvanece hacia el
 * contenido real de la app. Dura ~1.7s y después llama a [onFinished] una sola vez.
 */
@Composable
fun IntroScreen(onFinished: () -> Unit) {
    val escala = remember { Animatable(0.75f) }
    val opacidadLogo = remember { Animatable(0f) }
    val opacidadPantalla = remember { Animatable(1f) }

    // Brillo diagonal en bucle mientras dura el intro (efecto "cristal")
    val transicionInfinita = rememberInfiniteTransition(label = "brilloCristal")
    val progresoBrillo by transicionInfinita.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "progresoBrillo",
    )

    LaunchedEffect(Unit) {
        escala.animateTo(1f, animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow,
        ))
    }
    LaunchedEffect(Unit) {
        opacidadLogo.animateTo(1f, animationSpec = tween(durationMillis = 500))
    }
    LaunchedEffect(Unit) {
        delay(1300)
        opacidadPantalla.animateTo(0f, animationSpec = tween(durationMillis = 400))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(opacidadPantalla.value)
            .background(NexosNegroProfundo),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(escala.value)
                .alpha(opacidadLogo.value),
            contentAlignment = Alignment.Center,
        ) {
            // Panel de cristal detrás del logo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(NexosCristal, NexosCristal.copy(alpha = 0f)),
                        ),
                    ),
            )
            // Brillo diagonal que recorre el panel (el efecto "liquid")
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { clip = true }
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NexosAzulHielo.copy(alpha = 0f),
                                NexosAzulHielo.copy(alpha = 0.35f),
                                NexosAzulHielo.copy(alpha = 0f),
                            ),
                            start = Offset(progresoBrillo * 400f - 200f, 0f),
                            end = Offset(progresoBrillo * 400f + 200f, 400f),
                        ),
                    ),
            )
            Image(
                painter = painterResource(R.drawable.nexos_logo),
                contentDescription = "NEXOS OS",
                modifier = Modifier.size(140.dp),
            )
        }
        Text(
            text = "NEXOS OS",
            color = NexosAzulHielo,
            fontSize = 14.sp,
            modifier = Modifier
                .alpha(opacidadLogo.value)
                .align(Alignment.BottomCenter)
                .graphicsLayer { translationY = -96f },
        )
    }
}
