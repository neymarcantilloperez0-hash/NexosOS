package com.nexos.os.ui.control

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nexos.os.R
import com.nexos.os.ui.components.GlassCard

/**
 * NEXOS CONTROL, versión Fase 1 (ver prompt maestro, sección 6): por ahora es una pantalla
 * dentro de la app, no todavía el panel superpuesto sobre cualquier app que pide el prompt
 * maestro (eso necesita permiso de superposición + servicio de accesibilidad: Fase 2).
 */
@Composable
fun ControlCenterScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlashlightCard(context = context)
        BrightnessCard(context = context)
        QuickLinksCard(context = context)

        Text(
            text = stringResource(R.string.control_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun FlashlightCard(context: Context) {
    var encendida by remember { mutableStateOf(false) }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.control_flashlight), color = MaterialTheme.colorScheme.onBackground)
            Switch(
                checked = encendida,
                onCheckedChange = { activar ->
                    val camaraId = toggleFlashlight(context, activar)
                    if (camaraId) encendida = activar
                },
            )
        }
    }
}

private fun toggleFlashlight(context: Context, encender: Boolean): Boolean {
    return try {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val idCamara = cameraManager.cameraIdList.firstOrNull() ?: return false
        cameraManager.setTorchMode(idCamara, encender)
        true
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun BrightnessCard(context: Context) {
    var brillo by remember {
        mutableFloatStateOf(
            try {
                Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS).toFloat()
            } catch (_: Exception) {
                125f
            },
        )
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.control_brightness), color = MaterialTheme.colorScheme.onBackground)
            if (!Settings.System.canWrite(context)) {
                Button(onClick = { abrirPermisoEscrituraAjustes(context) }) {
                    Text("Dar permiso para controlar el brillo")
                }
            } else {
                Slider(
                    value = brillo,
                    valueRange = 10f..255f,
                    onValueChange = { nuevoValor ->
                        brillo = nuevoValor
                        Settings.System.putInt(
                            context.contentResolver,
                            Settings.System.SCREEN_BRIGHTNESS,
                            nuevoValor.toInt(),
                        )
                    },
                )
            }
        }
    }
}

private fun abrirPermisoEscrituraAjustes(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
        data = android.net.Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

@Composable
private fun QuickLinksCard(context: Context) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickLinkRow(stringResource(R.string.control_wifi)) {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            QuickLinkRow(stringResource(R.string.control_bluetooth)) {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            QuickLinkRow(stringResource(R.string.control_location)) {
                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}

@Composable
private fun QuickLinkRow(titulo: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(titulo, color = MaterialTheme.colorScheme.onBackground)
        Button(onClick = onClick) { Text("Abrir") }
    }
}
