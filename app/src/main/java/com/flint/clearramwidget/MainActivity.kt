package com.flint.clearramwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.flint.clearramwidget.core.AppInfoProvider
import com.flint.clearramwidget.core.EngineAvailability
import com.flint.clearramwidget.core.InstalledAppInfo
import com.flint.clearramwidget.core.ProcessKillerEngine
import com.flint.clearramwidget.core.RamMonitor
import com.flint.clearramwidget.core.RamStats
import com.flint.clearramwidget.core.UserPreferences
import com.flint.clearramwidget.core.WhitelistManager
import com.flint.clearramwidget.ui.DashboardScreen
import com.flint.clearramwidget.ui.SettingsScreen
import com.flint.clearramwidget.ui.WhitelistScreen
import com.flint.clearramwidget.ui.theme.ClearRamTheme
import com.flint.clearramwidget.widget.QuickCleanWidgetProvider
import com.flint.clearramwidget.widget.RamStatsWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private lateinit var ramMonitor: RamMonitor
    private lateinit var whitelistManager: WhitelistManager
    private lateinit var engine: ProcessKillerEngine
    private lateinit var appInfoProvider: AppInfoProvider

    private var ramStatsState by mutableStateOf(RamStats(1L, 0L))
    private var availabilityState by mutableStateOf(
        EngineAvailability(
            shizukuInstalled = false,
            shizukuRunning = false,
            shizukuGranted = false,
            accessibilityEnabled = false
        )
    )
    private var installedAppsState by mutableStateOf<List<InstalledAppInfo>>(emptyList())
    private var isCleaningState by mutableStateOf(false)

    private val shizukuPermissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_CODE) {
                availabilityState = engine.checkAvailability()
                val msg = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    "Shizuku autorisé ! Le nettoyage silencieux est prêt."
                } else {
                    "Autorisation Shizuku refusée."
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ramMonitor = RamMonitor(this)
        whitelistManager = WhitelistManager(this)
        engine = ProcessKillerEngine(this)
        appInfoProvider = AppInfoProvider(this)

        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)

        setContent {
            ClearRamTheme {
                val preferences by whitelistManager.preferencesFlow.collectAsState(
                    initial = UserPreferences()
                )
                val scope = rememberCoroutineScope()
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }

                // Rafraîchissement périodique de la RAM pendant que l'app est ouverte
                LaunchedEffect(Unit) {
                    launch(Dispatchers.IO) {
                        val apps = appInfoProvider.getUserInstalledApps()
                        withContext(Dispatchers.Main) {
                            installedAppsState = apps
                        }
                    }
                    while (true) {
                        ramStatsState = ramMonitor.getCurrentStats()
                        availabilityState = engine.checkAvailability()
                        delay(3_000L)
                    }
                }

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = "Clear RAM",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Rounded.Dashboard, contentDescription = null) },
                                label = { Text("Accueil") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Rounded.Security, contentDescription = null) },
                                label = { Text("Protégées") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                                label = { Text("Réglages") }
                            )
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> DashboardScreen(
                            ramStats = ramStatsState,
                            availability = availabilityState,
                            lastClean = preferences.lastClean,
                            isCleaning = isCleaningState,
                            onCleanNow = {
                                if (!isCleaningState) {
                                    scope.launch {
                                        isCleaningState = true
                                        try {
                                            val result = engine.cleanNow()
                                            ramStatsState = result.statsAfter
                                            RamStatsWidgetProvider.refreshAll(this@MainActivity, result.statsAfter)
                                            QuickCleanWidgetProvider.refreshAll(this@MainActivity)
                                            val appWord = if (result.killedCount > 1) "apps fermées" else "app fermée"
                                            Toast.makeText(
                                                this@MainActivity,
                                                "⚡ ${result.freedMb} Mo libérés · ${result.killedCount} $appWord (${result.modeUsed})",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } finally {
                                            isCleaningState = false
                                        }
                                    }
                                }
                            },
                            onRequestShizuku = { requestShizukuAccess() },
                            onOpenAccessibilitySettings = { openAccessibilitySettings() },
                            onPinQuickWidget = { pinWidget(QuickCleanWidgetProvider::class.java) },
                            onPinStatsWidget = { pinWidget(RamStatsWidgetProvider::class.java) },
                            modifier = Modifier.padding(innerPadding)
                        )
                        1 -> WhitelistScreen(
                            installedApps = installedAppsState,
                            whitelistedPackages = preferences.whitelistedPackages,
                            onToggleWhitelist = { pkg, enabled ->
                                scope.launch {
                                    whitelistManager.setPackageWhitelisted(pkg, enabled)
                                }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        else -> SettingsScreen(
                            preferences = preferences,
                            onSelectMode = { mode ->
                                scope.launch { whitelistManager.setPreferredMode(mode) }
                            },
                            onToggleHaptic = { enabled ->
                                scope.launch { whitelistManager.setHapticFeedback(enabled) }
                            },
                            onToggleToast = { enabled ->
                                scope.launch { whitelistManager.setShowToast(enabled) }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ramStatsState = ramMonitor.getCurrentStats()
        availabilityState = engine.checkAvailability()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
    }

    private fun requestShizukuAccess() {
        val status = engine.checkAvailability()
        when {
            status.shizukuReady -> {
                Toast.makeText(this, "Shizuku est déjà actif et autorisé.", Toast.LENGTH_SHORT).show()
            }
            status.shizukuRunning -> {
                if (Shizuku.isPreV11()) {
                    Toast.makeText(this, "Veuillez mettre à jour l'app Shizuku.", Toast.LENGTH_LONG).show()
                } else {
                    Shizuku.requestPermission(SHIZUKU_PERMISSION_CODE)
                }
            }
            status.shizukuInstalled -> {
                val launchIntent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                if (launchIntent != null) {
                    Toast.makeText(this, "Démarrez le service Shizuku puis revenez ici.", Toast.LENGTH_LONG).show()
                    startActivity(launchIntent)
                }
            }
            else -> {
                Toast.makeText(
                    this,
                    "Installez l'app gratuite Shizuku (Play Store / GitHub) pour activer le mode silencieux.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(
                this,
                "Activez « Clear RAM » dans les services d'accessibilité.",
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Throwable) {
            Toast.makeText(this, "Impossible d'ouvrir les paramètres d'accessibilité.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pinWidget(providerClass: Class<*>) {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, providerClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(
                this,
                "Ajoutez le widget par appui long sur votre écran d'accueil.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    companion object {
        private const val SHIZUKU_PERMISSION_CODE = 4201
    }
}
