package com.flint.clearramwidget.core

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.flint.clearramwidget.BuildConfig
import com.flint.clearramwidget.IShizukuKillerService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

data class CleanResult(
    val freedMb: Long,
    val killedCount: Int,
    val modeUsed: String,
    val statsAfter: RamStats
)

data class EngineAvailability(
    val shizukuInstalled: Boolean,
    val shizukuRunning: Boolean,
    val shizukuGranted: Boolean,
    val accessibilityEnabled: Boolean
) {
    val shizukuReady: Boolean
        get() = shizukuRunning && shizukuGranted
}

class ProcessKillerEngine(private val context: Context) {

    private val ramMonitor = RamMonitor(context)
    private val whitelistManager = WhitelistManager(context)
    private val appInfoProvider = AppInfoProvider(context)

    fun checkAvailability(): EngineAvailability {
        val shizukuRunning = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val shizukuGranted = if (shizukuRunning) {
            runCatching {
                !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
        } else {
            false
        }
        val shizukuInstalled = runCatching {
            context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        }.getOrDefault(false)

        return EngineAvailability(
            shizukuInstalled = shizukuInstalled,
            shizukuRunning = shizukuRunning,
            shizukuGranted = shizukuGranted,
            accessibilityEnabled = ForceStopAccessibilityService.isEnabled()
        )
    }

    suspend fun cleanNow(): CleanResult = withContext(Dispatchers.IO) {
        val ramBefore = ramMonitor.getCurrentStats()
        val prefs = whitelistManager.getPreferences()
        val availability = checkAvailability()

        val targetPackages = WhitelistFilter.filterTargetPackages(
            candidatePackages = appInfoProvider.getActiveTargetPackages(),
            selfPackage = context.packageName,
            launcherPackage = appInfoProvider.getDefaultLauncherPackage(),
            userWhitelist = prefs.whitelistedPackages
        )

        val (killedCount, modeUsed) = when (prefs.preferredMode) {
            CleanMode.SHIZUKU -> {
                if (availability.shizukuReady) {
                    val count = forceStopWithShizuku(targetPackages)
                    if (count >= 0) count to "Shizuku" else killStandard(targetPackages) to "Standard (fallback)"
                } else {
                    killStandard(targetPackages) to "Standard (Shizuku inactif)"
                }
            }
            CleanMode.ACCESSIBILITY -> {
                if (availability.accessibilityEnabled) {
                    forceStopWithAccessibility(targetPackages) to "Accessibilité"
                } else {
                    killStandard(targetPackages) to "Standard (Accessibilité inactive)"
                }
            }
            CleanMode.STANDARD -> {
                killStandard(targetPackages) to "Standard"
            }
            CleanMode.AUTO -> {
                when {
                    availability.shizukuReady -> {
                        val count = forceStopWithShizuku(targetPackages)
                        if (count >= 0) count to "Shizuku" else killStandard(targetPackages) to "Standard"
                    }
                    availability.accessibilityEnabled -> {
                        forceStopWithAccessibility(targetPackages) to "Accessibilité"
                    }
                    else -> {
                        killStandard(targetPackages) to "Standard"
                    }
                }
            }
        }

        // Laisse au noyau Linux un court instant pour récupérer la mémoire
        System.gc()
        delay(350L)

        val ramAfter = ramMonitor.getCurrentStats()
        val freedMb = RamStats.calculateFreedMb(ramBefore, ramAfter)

        whitelistManager.saveLastClean(
            freedMb = freedMb,
            killedCount = killedCount,
            modeUsed = modeUsed
        )

        CleanResult(
            freedMb = freedMb,
            killedCount = killedCount,
            modeUsed = modeUsed,
            statsAfter = ramAfter
        )
    }

    private suspend fun forceStopWithShizuku(packages: List<String>): Int {
        if (packages.isEmpty()) return 0
        val userServiceArgs = Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShizukuKillerService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("killer")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        return withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine { cont ->
                var connection: ServiceConnection? = null
                connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                        val count = try {
                            val killer = IShizukuKillerService.Stub.asInterface(service)
                            killer.forceStopPackages(packages)
                        } catch (_: Throwable) {
                            -1
                        } finally {
                            runCatching {
                                connection?.let { Shizuku.unbindUserService(userServiceArgs, it, true) }
                            }
                        }
                        if (cont.isActive) cont.resume(count)
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        if (cont.isActive) cont.resume(-1)
                    }
                }

                try {
                    Shizuku.bindUserService(userServiceArgs, connection)
                } catch (_: Throwable) {
                    if (cont.isActive) cont.resume(-1)
                }

                cont.invokeOnCancellation {
                    runCatching {
                        connection?.let { Shizuku.unbindUserService(userServiceArgs, it, true) }
                    }
                }
            }
        } ?: -1
    }

    private suspend fun forceStopWithAccessibility(packages: List<String>): Int {
        val service = ForceStopAccessibilityService.instance ?: return 0
        if (packages.isEmpty()) return 0
        return withTimeoutOrNull(packages.size * 3_000L + 5_000L) {
            suspendCancellableCoroutine { cont ->
                service.startForceStopQueue(packages) { stopped ->
                    if (cont.isActive) cont.resume(stopped)
                }
            }
        } ?: 0
    }

    private fun killStandard(packages: List<String>): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        var count = 0
        for (pkg in packages) {
            try {
                am.killBackgroundProcesses(pkg)
                count++
            } catch (_: Throwable) {
                // Ignore
            }
        }
        return count
    }
}
