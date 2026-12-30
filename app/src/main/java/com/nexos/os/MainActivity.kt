package com.nexos.os

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nexos.os.ui.control.ControlCenterScreen
import com.nexos.os.ui.home.HomeScreen
import com.nexos.os.ui.intro.IntroScreen
import com.nexos.os.ui.optimizer.OptimizerScreen
import com.nexos.os.ui.theme.NexosOSTheme
import com.nexos.os.util.AppListProvider

private sealed class NexosDestino(val ruta: String, val etiqueta: String) {
    data object Inicio : NexosDestino("inicio", "Inicio")
    data object Centro : NexosDestino("centro", "Centro")
    data object Optimizador : NexosDestino("optimizador", "Optimizador")
}

private data class NexosTab(
    val destino: NexosDestino,
    val etiqueta: String,
    val icono: @Composable () -> Unit,
)

class MainActivity : ComponentActivity() {

    private val pedirPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* si lo rechaza, la linterna del Centro simplemente no hace nada al tocarla */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash del sistema: tapa el instante entre tocar el ícono y que Compose dibuje
        // algo. Tiene que llamarse ANTES de super.onCreate (así lo pide androidx).
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // NEXOS OS es un launcher: el botón "atrás" no debe cerrar la app, solo mandarla
        // a segundo plano (igual que cualquier escritorio de Android).
        onBackPressedDispatcher.addCallback(this) { moveTaskToBack(true) }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA)
        }

        setContent {
            NexosOSTheme {
                var mostrandoIntro by remember { mutableStateOf(true) }
                if (mostrandoIntro) {
                    IntroScreen(onFinished = { mostrandoIntro = false })
                } else {
                    NexosApp()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun NexosApp() {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val rutaActual = backStackEntry?.destination

            val tabs = listOf(
                NexosTab(NexosDestino.Inicio, "Inicio") {
                    Icon(Icons.Filled.Home, contentDescription = "Inicio")
                },
                NexosTab(NexosDestino.Centro, "Centro") {
                    Icon(painterResource(R.drawable.ic_bolt), contentDescription = "Centro")
                },
                NexosTab(NexosDestino.Optimizador, "Optimizador") {
                    Icon(painterResource(R.drawable.ic_speed), contentDescription = "Optimizador")
                },
            )

            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = rutaActual?.hierarchy?.any { it.route == tab.destino.ruta } == true,
                        onClick = {
                            navController.navigate(tab.destino.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = tab.icono,
                        label = { Text(tab.etiqueta) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NexosDestino.Inicio.ruta,
            modifier = Modifier.padding(padding),
        ) {
            composable(NexosDestino.Inicio.ruta) {
                HomeScreen(onOpenApp = { paquete -> AppListProvider.launch(context, paquete) })
            }
            composable(NexosDestino.Centro.ruta) { ControlCenterScreen() }
            composable(NexosDestino.Optimizador.ruta) { OptimizerScreen() }
        }
    }
}
