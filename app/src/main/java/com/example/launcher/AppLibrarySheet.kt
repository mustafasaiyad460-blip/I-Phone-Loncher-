package com.example.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.IosAppIconTile
import com.example.ui.theme.frostedGlass

@Composable
fun AppLibraryPage(
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val grouped = remember(apps) {
        apps.groupBy { it.category }.toSortedMap(compareBy { it.ordinal })
    }
    val filtered = remember(apps, query) {
        if (query.isBlank()) emptyList()
        else apps.filter { it.displayLabel.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Frosted Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .frostedGlass(cornerRadius = 16.dp, tintAlpha = 0.4f, borderAlpha = 0.2f)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search App Library",
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "App Library",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.58f)
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (query.isNotBlank()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onLaunchApp(app) }
                    ) {
                        IosAppIconTile(
                            iconId = app.iosIconId,
                            customImageUri = app.customImageUri,
                            originalIcon = app.originalIcon,
                            iconBitmap = app.iconBitmap,
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "App Library",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
                items(grouped.entries.toList(), key = { it.key.name }) { (category, catApps) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(162.dp)
                                .frostedGlass(cornerRadius = 26.dp, tintAlpha = 0.34f, borderAlpha = 0.18f)
                                .padding(14.dp)
                        ) {
                            val topThree = catApps.take(3)
                            val remainder = catApps.drop(3).take(4)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    topThree.getOrNull(0)?.let { app ->
                                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                                            IosAppIconTile(app.iosIconId, app.customImageUri, app.originalIcon, app.iconBitmap, 60.dp)
                                        }
                                    }
                                    topThree.getOrNull(1)?.let { app ->
                                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                                            IosAppIconTile(app.iosIconId, app.customImageUri, app.originalIcon, app.iconBitmap, 60.dp)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    topThree.getOrNull(2)?.let { app ->
                                        Box(modifier = Modifier.clickable { onLaunchApp(app) }) {
                                            IosAppIconTile(app.iosIconId, app.customImageUri, app.originalIcon, app.iconBitmap, 60.dp)
                                        }
                                    }
                                    if (remainder.isNotEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.12f))
                                                .padding(4.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                remainder.getOrNull(0)?.let { a ->
                                                    Box(modifier = Modifier.clickable { onLaunchApp(a) }) {
                                                        IosAppIconTile(a.iosIconId, a.customImageUri, a.originalIcon, a.iconBitmap, 24.dp)
                                                    }
                                                }
                                                remainder.getOrNull(1)?.let { a ->
                                                    Box(modifier = Modifier.clickable { onLaunchApp(a) }) {
                                                        IosAppIconTile(a.iosIconId, a.customImageUri, a.originalIcon, a.iconBitmap, 24.dp)
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                remainder.getOrNull(2)?.let { a ->
                                                    Box(modifier = Modifier.clickable { onLaunchApp(a) }) {
                                                        IosAppIconTile(a.iosIconId, a.customImageUri, a.originalIcon, a.iconBitmap, 24.dp)
                                                    }
                                                }
                                                remainder.getOrNull(3)?.let { a ->
                                                    Box(modifier = Modifier.clickable { onLaunchApp(a) }) {
                                                        IosAppIconTile(a.iosIconId, a.customImageUri, a.originalIcon, a.iconBitmap, 24.dp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
