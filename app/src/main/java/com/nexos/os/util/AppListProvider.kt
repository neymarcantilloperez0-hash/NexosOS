package com.nexos.os.util

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

data class NexosApp(
    val label: String,
    val packageName: String,
    val icon: Drawable,
)

/**
 * Lista real de apps que se pueden abrir desde el escritorio (las que aparecen en
 * cualquier launcher). No es una lista simulada: viene directo de PackageManager.
 */
object AppListProvider {

    fun getLaunchableApps(context: Context): List<NexosApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        return resolved
            .mapNotNull { info ->
                val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
                val label = info.loadLabel(pm)?.toString() ?: packageName
                val icon = info.loadIcon(pm) ?: return@mapNotNull null
                NexosApp(label = label, packageName = packageName, icon = icon)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    /** Apps "en segundo plano" que no son del sistema: candidatas reales para el Optimizador. */
    fun getBackgroundCandidates(context: Context): List<String> {
        val pm = context.packageManager
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { app ->
                (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0 &&
                    app.packageName != context.packageName
            }
            .map { it.packageName }
    }

    fun launch(context: Context, packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
