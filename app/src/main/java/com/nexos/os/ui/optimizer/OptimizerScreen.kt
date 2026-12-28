package com.nexos.os.ui.optimizer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nexos.os.R
import com.nexos.os.ui.components.GlassCard

@Composable
fun OptimizerScreen() {
    val context = LocalContext.current
    val viewModel = remember { OptimizerViewModel() }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.refrescar(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.optimizer_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                MetricRow(
                    titulo = stringResource(R.string.optimizer_ram),
                    valor = "${state.ramUsadaMb} / ${state.ramTotalMb} MB",
                    progreso = if (state.ramTotalMb > 0) state.ramUsadaMb.toFloat() / state.ramTotalMb else 0f,
                )
                MetricRow(
                    titulo = stringResource(R.string.optimizer_storage),
                    valor = "%.1f / %.1f GB".format(state.almacenamientoUsadoGb, state.almacenamientoTotalGb),
                    progreso = if (state.almacenamientoTotalGb > 0) {
                        (state.almacenamientoUsadoGb / state.almacenamientoTotalGb).toFloat()
                    } else 0f,
                )
                MetricRow(
                    titulo = stringResource(R.string.optimizer_battery),
                    valor = "${state.bateriaPorcentaje}%",
                    progreso = state.bateriaPorcentaje / 100f,
                )
            }
        }

        Button(
            onClick = { viewModel.optimizarAhora(context) },
            enabled = !state.optimizando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.optimizando) {
                CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
            }
            Text(stringResource(R.string.optimizer_action))
        }

        state.ultimaLiberacionMb?.let { liberado ->
            Text(
                text = "Memoria disponible liberada en el último intento: ${liberado} MB",
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        Text(
            text = stringResource(R.string.optimizer_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun MetricRow(titulo: String, valor: String, progreso: Float) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = "$titulo: $valor", color = MaterialTheme.colorScheme.onBackground)
        LinearProgressIndicator(
            progress = progreso.coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
    }
}
