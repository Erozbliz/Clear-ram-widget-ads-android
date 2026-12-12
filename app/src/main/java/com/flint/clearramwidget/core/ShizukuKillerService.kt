package com.flint.clearramwidget.core

import com.flint.clearramwidget.IShizukuKillerService
import kotlin.system.exitProcess

/**
 * Shizuku UserService exécuté avec les privilèges shell (UID 2000).
 * Permet d'exécuter un vrai `am force-stop` silencieux sans root.
 */
class ShizukuKillerService : IShizukuKillerService.Stub() {

    private val validPackageRegex = Regex("^[a-zA-Z0-9._]+$")

    override fun destroy() {
        exitProcess(0)
    }

    override fun forceStopPackages(packages: MutableList<String>?): Int {
        if (packages.isNullOrEmpty()) return 0
        var stoppedCount = 0
        for (pkg in packages) {
            if (!validPackageRegex.matches(pkg)) continue
            try {
                val process = Runtime.getRuntime().exec(arrayOf("am", "force-stop", pkg))
                val exitCode = process.waitFor()
                if (exitCode == 0) {
                    stoppedCount++
                }
            } catch (_: Throwable) {
                // Ignore individual package failure and continue
            }
        }
        return stoppedCount
    }
}
