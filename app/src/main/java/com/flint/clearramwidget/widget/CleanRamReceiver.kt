package com.flint.clearramwidget.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import com.flint.clearramwidget.core.ProcessKillerEngine
import com.flint.clearramwidget.core.RamMonitor
import com.flint.clearramwidget.core.WhitelistManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CleanRamReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_REFRESH_RAM -> {
                val stats = RamMonitor(context).getCurrentStats()
                RamStatsWidgetProvider.refreshAll(context, stats)
                QuickCleanWidgetProvider.refreshAll(context)
            }
            ACTION_CLEAN_RAM -> {
                val pendingResult = goAsync()
                val appContext = context.applicationContext
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val prefs = WhitelistManager(appContext).getPreferences()
                        if (prefs.hapticFeedback) {
                            triggerHaptic(appContext)
                        }

                        val result = ProcessKillerEngine(appContext).cleanNow()
                        RamStatsWidgetProvider.refreshAll(appContext, result.statsAfter)
                        QuickCleanWidgetProvider.refreshAll(appContext)

                        if (prefs.showToast) {
                            val appWord = if (result.killedCount > 1) "apps fermées" else "app fermée"
                            val message = "⚡ ${result.freedMb} Mo libérés · ${result.killedCount} $appWord (${result.modeUsed})"
                            Handler(Looper.getMainLooper()).post {
                                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private fun triggerHaptic(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(35L, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Throwable) {
            // Ignore if vibration unavailable
        }
    }

    companion object {
        const val ACTION_CLEAN_RAM = "com.flint.clearramwidget.ACTION_CLEAN_RAM"
        const val ACTION_REFRESH_RAM = "com.flint.clearramwidget.ACTION_REFRESH_RAM"
    }
}
