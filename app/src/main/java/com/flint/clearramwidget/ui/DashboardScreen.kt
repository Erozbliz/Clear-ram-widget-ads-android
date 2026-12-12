package com.flint.clearramwidget.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flint.clearramwidget.core.EngineAvailability
import com.flint.clearramwidget.core.LastCleanSummary
import com.flint.clearramwidget.core.RamStats
import com.flint.clearramwidget.ui.theme.BrandAmber
import com.flint.clearramwidget.ui.theme.BrandCyan
import com.flint.clearramwidget.ui.theme.BrandGreen
import com.flint.clearramwidget.ui.theme.CardSurface
import com.flint.clearramwidget.ui.theme.ClearRamTheme
import com.flint.clearramwidget.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    ramStats: RamStats,
    availability: EngineAvailability,
    lastClean: LastCleanSummary,
    isCleaning: Boolean,
    onCleanNow: () -> Unit,
    onRequestShizuku: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onPinQuickWidget: () -> Unit,
    onPinStatsWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Jauge circulaire RAM
        RamGaugeCard(
            ramStats = ramStats,
            isCleaning = isCleaning,
            onCleanNow = onCleanNow
        )

        if (lastClean.timestampMillis > 0L) {
            Spacer(modifier = Modifier.height(14.dp))
            LastCleanCard(lastClean = lastClean)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Statut du moteur hybride
        EngineStatusCard(
            availability = availability,
            onRequestShizuku = onRequestShizuku,
            onOpenAccessibilitySettings = onOpenAccessibilitySettings
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Raccourcis pour épingler les widgets
        WidgetsSectionCard(
            onPinQuickWidget = onPinQuickWidget,
            onPinStatsWidget = onPinStatsWidget
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun RamGaugeCard(
    ramStats: RamStats,
    isCleaning: Boolean,
    onCleanNow: () -> Unit
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (ramStats.usedPercent / 100f) * 270f,
        animationSpec = tween(durationMillis = 650),
        label = "ramSweep"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 16.dp.toPx()
                    drawArc(
                        color = Color(0xFF1F334D),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(BrandCyan, BrandGreen, BrandCyan)
                        ),
                        startAngle = 135f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${ramStats.usedPercent}%",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ramStats.usedGbFormatted} / ${ramStats.totalGbFormatted} Go",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${ramStats.availableMb} Mo libres",
                        fontSize = 12.sp,
                        color = BrandGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onCleanNow,
                enabled = !isCleaning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandCyan,
                    contentColor = Color(0xFF041421)
                )
            ) {
                if (isCleaning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = Color(0xFF041421)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Nettoyage en cours...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                } else {
                    Icon(Icons.Rounded.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Nettoyer la RAM maintenant",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LastCleanCard(lastClean: LastCleanSummary) {
    val timeStr = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(lastClean.timestampMillis))
    val appWord = if (lastClean.killedCount > 1) "apps fermées" else "app fermée"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF102A2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = BrandGreen,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Dernier nettoyage à $timeStr (${lastClean.modeUsed})",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Text(
                    text = "${lastClean.freedMb} Mo libérés · ${lastClean.killedCount} $appWord",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun EngineStatusCard(
    availability: EngineAvailability,
    onRequestShizuku: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val (statusLabel, statusColor, statusDetail) = when {
        availability.shizukuReady -> Triple(
            "Shizuku actif (Mode optimal)",
            BrandGreen,
            "Force-stop silencieux en 1 clic sans ouvrir de fenêtre."
        )
        availability.shizukuRunning -> Triple(
            "Shizuku détecté — autorisation requise",
            BrandAmber,
            "Autorisez Clear RAM dans Shizuku pour le nettoyage silencieux."
        )
        availability.accessibilityEnabled -> Triple(
            "Accessibilité active (Fallback)",
            BrandCyan,
            "Clique automatiquement sur « Forcer l'arrêt » pour chaque app."
        )
        else -> Triple(
            "Mode Standard Android",
            TextSecondary,
            "Activez Shizuku (recommandé) ou l'Accessibilité pour un vrai force-stop."
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Moteur de nettoyage",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusLabel,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusDetail,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!availability.shizukuReady) {
                    FilledTonalButton(
                        onClick = onRequestShizuku,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (availability.shizukuRunning) "Autoriser Shizuku" else "Shizuku",
                            fontSize = 13.sp
                        )
                    }
                }

                if (!availability.accessibilityEnabled) {
                    OutlinedButton(
                        onClick = onOpenAccessibilitySettings,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AccessibilityNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Accessibilité", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsSectionCard(
    onPinQuickWidget: () -> Unit,
    onPinStatsWidget: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = BrandCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Widgets d'écran d'accueil",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ajoutez un raccourci direct sur votre écran d'accueil.",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onPinQuickWidget,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Widget 1×1", fontSize = 13.sp)
                }
                FilledTonalButton(
                    onClick = onPinStatsWidget,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Widget 2×1", fontSize = 13.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1320)
@Composable
private fun DashboardScreenPreview() {
    ClearRamTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                ramStats = RamStats(
                    totalBytes = 8L * 1024 * 1024 * 1024,
                    availableBytes = 3_600L * 1024 * 1024
                ),
                availability = EngineAvailability(
                    shizukuInstalled = true,
                    shizukuRunning = true,
                    shizukuGranted = true,
                    accessibilityEnabled = false
                ),
                lastClean = LastCleanSummary(
                    freedMb = 420L,
                    killedCount = 8,
                    modeUsed = "Shizuku",
                    timestampMillis = System.currentTimeMillis()
                ),
                isCleaning = false,
                onCleanNow = {},
                onRequestShizuku = {},
                onOpenAccessibilitySettings = {},
                onPinQuickWidget = {},
                onPinStatsWidget = {}
            )
        }
    }
}
