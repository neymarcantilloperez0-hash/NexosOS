package com.nexos.os.ui.optimizer

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexos.os.util.AppListProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OptimizerState(
    val ramUsadaMb: Long = 0,
    val ramTotalMb: Long = 0,
    val almacenamientoUsadoGb: Double = 0.0,
    val almacenamientoTotalGb: Double = 0.0,
    val bateriaPorcentaje: Int = 0,
    val bateriaTemperaturaC: Float = 0f,
    val ultimaLiberacionMb: Long? = null,
    val optimizando: Boolean = false,
)

/**
 * NEXOS PERFORMANCE / NEXOS BATTERY, versión Fase 1 (ver prompt maestro, secciones 10 y 12):
 * solo lecturas reales del sistema. No se inventa ningún dato de CPU/GPU que Android no
 * exponga de forma fiable a una app normal.
 */
class OptimizerViewModel : ViewModel() {

    private val _state = MutableStateFlow(OptimizerState())
    val state: StateFlow<OptimizerState> = _state.asStateFlow()

    fun refrescar(context: Context) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val ramTotalMb = memInfo.totalMem / (1024 * 1024)
        val ramUsadaMb = ramTotalMb - (memInfo.availMem / (1024 * 1024))

        val statFs = StatFs(context.filesDir.path)
        val totalBytes = statFs.totalBytes
        val libreBytes = statFs.availableBytes
        val totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0)
        val usadoGb = totalGb - (libreBytes / (1024.0 * 1024.0 * 1024.0))

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val porcentaje = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

        _state.value = _state.value.copy(
            ramUsadaMb = ramUsadaMb,
            ramTotalMb = ramTotalMb,
            almacenamientoUsadoGb = usadoGb,
            almacenamientoTotalGb = totalGb,
            bateriaPorcentaje = porcentaje,
        )
    }

    /**
     * Le pide al sistema que libere procesos en segundo plano de otras apps no-sistema.
     * Es una acción real (ActivityManager#killBackgroundProcesses), pero Android ya
     * administra la memoria por su cuenta: el efecto puede ser pequeño o nulo según la
     * versión y el fabricante. Nunca se muestra una cifra inventada.
     */
    fun optimizarAhora(context: Context) {
        viewModelScope.launch {
            _state.value = _state.value.copy(optimizando = true)

            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memAntes = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }

            AppListProvider.getBackgroundCandidates(context).forEach { packageName ->
                try {
                    activityManager.killBackgroundProcesses(packageName)
                } catch (_: SecurityException) {
                    // Algunas apps del sistema rechazan la petición; se ignoran sin romper el flujo
                }
            }

            val memDespues = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
            val liberadoMb = ((memDespues.availMem - memAntes.availMem) / (1024 * 1024))
                .coerceAtLeast(0)

            refrescar(context)
            _state.value = _state.value.copy(
                optimizando = false,
                ultimaLiberacionMb = liberadoMb,
            )
        }
    }
}
