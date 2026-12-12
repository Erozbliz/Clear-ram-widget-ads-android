package com.flint.clearramwidget.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flint.clearramwidget.core.InstalledAppInfo
import com.flint.clearramwidget.ui.theme.BrandCyan
import com.flint.clearramwidget.ui.theme.BrandGreen
import com.flint.clearramwidget.ui.theme.CardSurface
import com.flint.clearramwidget.ui.theme.ClearRamTheme
import com.flint.clearramwidget.ui.theme.TextSecondary

@Composable
fun WhitelistScreen(
    installedApps: List<InstalledAppInfo>,
    whitelistedPackages: Set<String>,
    onToggleWhitelist: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, query, whitelistedPackages) {
        val q = query.trim().lowercase()
        installedApps
            .filter { app ->
                q.isEmpty() ||
                    app.label.lowercase().contains(q) ||
                    app.packageName.lowercase().contains(q)
            }
            .sortedByDescending { it.packageName in whitelistedPackages }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Applications protégées",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Les applications activées ci-dessous ne seront jamais fermées lors du nettoyage.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Rechercher une application...") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aucune application trouvée.",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val isProtected = app.packageName in whitelistedPackages
                    AppWhitelistRow(
                        app = app,
                        isProtected = isProtected,
                        onCheckedChange = { checked -> onToggleWhitelist(app.packageName, checked) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppWhitelistRow(
    app: InstalledAppInfo,
    isProtected: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        app.icon?.toImageBitmap()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = app.label,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Android,
                    contentDescription = app.label,
                    tint = BrandCyan,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isProtected) "Protégée" else app.packageName,
                    fontSize = 12.sp,
                    color = if (isProtected) BrandGreen else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isProtected,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

private fun Drawable.toImageBitmap(): ImageBitmap? {
    return runCatching {
        val width = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(128) else 96
        val height = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(128) else 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1320)
@Composable
private fun WhitelistScreenPreview() {
    ClearRamTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            WhitelistScreen(
                installedApps = listOf(
                    InstalledAppInfo("com.spotify.music", "Spotify", null, false),
                    InstalledAppInfo("com.whatsapp", "WhatsApp", null, false),
                    InstalledAppInfo("com.google.android.youtube", "YouTube", null, false)
                ),
                whitelistedPackages = setOf("com.spotify.music"),
                onToggleWhitelist = { _, _ -> }
            )
        }
    }
}
