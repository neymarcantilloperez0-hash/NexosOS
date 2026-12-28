package com.nexos.os.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.nexos.os.util.AppListProvider
import com.nexos.os.util.NexosApp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * NEXOS HOME (ver prompt maestro, sección 4): reloj real, apps instaladas reales y un dock
 * de favoritos. Sin widgets redimensionables ni carpetas inteligentes todavía — eso queda
 * para una fase posterior.
 */
@Composable
fun HomeScreen(onOpenApp: (String) -> Unit) {
    val context = LocalContext.current
    val apps = remember { AppListProvider.getLaunchableApps(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, start = 16.dp, end = 16.dp),
    ) {
        LiveClock()

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppIcon(app = app, onClick = { onOpenApp(app.packageName) })
            }
        }
    }
}

@Composable
private fun LiveClock() {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L)
        }
    }
    val hora = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val fecha = remember(now) {
        SimpleDateFormat("EEEE d 'de' MMMM", Locale("es")).format(now)
            .replaceFirstChar { it.uppercase() }
    }

    Column {
        Text(
            text = hora,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
        )
        Text(
            text = fecha,
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun AppIcon(app: NexosApp, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val bitmap = remember(app.packageName) { app.icon.toBitmap(128, 128).asImageBitmap() }
        Box(
            modifier = Modifier
                .size(56.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onClick() },
        ) {
            Image(bitmap = bitmap, contentDescription = app.label)
        }
        Text(
            text = app.label,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
