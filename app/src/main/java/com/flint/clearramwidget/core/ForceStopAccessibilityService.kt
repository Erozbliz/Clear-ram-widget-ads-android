package com.flint.clearramwidget.core

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.ArrayDeque

/**
 * Service d'Accessibilité optionnel utilisé en fallback lorsque Shizuku n'est pas actif.
 * Ouvre brièvement les infos de chaque app ciblée et clique sur « Forcer l'arrêt » + « OK ».
 */
class ForceStopAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val queue = ArrayDeque<String>()
    private var isProcessing = false
    private var awaitingConfirmation = false
    private var stoppedCount = 0
    private var onCompleteCallback: ((Int) -> Unit)? = null

    private val forceStopLabels = listOf(
        "forcer l'arrêt",
        "forcer l’arrêt",
        "force stop",
        "arrêter"
    )

    private val confirmLabels = listOf(
        "ok",
        "forcer l'arrêt",
        "forcer l’arrêt",
        "force stop",
        "oui"
    )

    private val stepTimeoutRunnable = Runnable {
        if (isProcessing) {
            awaitingConfirmation = false
            processNextPackage()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) {
            instance = null
        }
        handler.removeCallbacksAndMessages(null)
    }

    override fun onInterrupt() {
        stopQueue()
    }

    fun startForceStopQueue(packages: List<String>, onComplete: (Int) -> Unit) {
        handler.post {
            queue.clear()
            queue.addAll(packages)
            stoppedCount = 0
            awaitingConfirmation = false
            onCompleteCallback = onComplete
            isProcessing = true
            processNextPackage()
        }
    }

    private fun processNextPackage() {
        handler.removeCallbacks(stepTimeoutRunnable)
        val nextPkg = queue.poll()
        if (nextPkg == null) {
            finishQueue()
            return
        }

        awaitingConfirmation = false
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", nextPkg, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        }
        try {
            startActivity(intent)
            handler.postDelayed(stepTimeoutRunnable, 2200L)
        } catch (_: Throwable) {
            processNextPackage()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isProcessing) return
        val root = rootInActiveWindow ?: return

        if (awaitingConfirmation) {
            if (clickMatchingButton(root, confirmLabels, requireEnabled = true)) {
                stoppedCount++
                awaitingConfirmation = false
                handler.removeCallbacks(stepTimeoutRunnable)
                handler.postDelayed({ processNextPackage() }, 250L)
            }
            return
        }

        val forceStopNode = findMatchingButton(root, forceStopLabels)
        if (forceStopNode != null) {
            if (forceStopNode.isEnabled) {
                if (performClickUpward(forceStopNode)) {
                    awaitingConfirmation = true
                    handler.removeCallbacks(stepTimeoutRunnable)
                    handler.postDelayed(stepTimeoutRunnable, 1500L)
                }
            } else {
                // Déjà arrêtée : on passe immédiatement à la suivante
                handler.removeCallbacks(stepTimeoutRunnable)
                handler.postDelayed({ processNextPackage() }, 150L)
            }
        }
    }

    private fun findMatchingButton(
        node: AccessibilityNodeInfo?,
        labels: List<String>
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        val text = node.text?.toString()?.trim()?.lowercase()
        val desc = node.contentDescription?.toString()?.trim()?.lowercase()
        if ((text != null && labels.any { text == it }) || (desc != null && labels.any { desc == it })) {
            return node
        }
        for (i in 0 until node.childCount) {
            val found = findMatchingButton(node.getChild(i), labels)
            if (found != null) return found
        }
        return null
    }

    private fun clickMatchingButton(
        root: AccessibilityNodeInfo,
        labels: List<String>,
        requireEnabled: Boolean
    ): Boolean {
        val node = findMatchingButton(root, labels) ?: return false
        if (requireEnabled && !node.isEnabled) return false
        return performClickUpward(node)
    }

    private fun performClickUpward(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable && current.isEnabled) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return false
    }

    private fun finishQueue() {
        isProcessing = false
        awaitingConfirmation = false
        handler.removeCallbacks(stepTimeoutRunnable)
        performGlobalAction(GLOBAL_ACTION_HOME)
        val callback = onCompleteCallback
        onCompleteCallback = null
        callback?.invoke(stoppedCount)
    }

    private fun stopQueue() {
        queue.clear()
        finishQueue()
    }

    companion object {
        @Volatile
        var instance: ForceStopAccessibilityService? = null
            private set

        fun isEnabled(): Boolean = instance != null
    }
}
