package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioToneItem
import com.example.model.LiveWallpaperItem
import com.example.model.WallpaperColorVariant
import com.example.model.WallpaperItem
import com.example.model.WallpaperTarget
import com.example.ui.components.ColorVariantSelectorStrip
import com.example.ui.components.LiveWallpaperCanvas
import com.example.ui.components.WallpaperVisual
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun FullScreenWallpaperPreview(
    item: WallpaperItem,
    selectedVariant: WallpaperColorVariant,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    onSelectVariant: (WallpaperColorVariant) -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onApply: (WallpaperTarget) -> Unit,
    onDownload: () -> Unit
) {
    BackHandler(onBack = onClose)

    var showClockMock by remember { mutableStateOf(true) }
    var showTargetPicker by remember { mutableStateOf(false) }
    val activeAccent = if (selectedVariant == WallpaperColorVariant.ORIGINAL) item.accentColor else selectedVariant.primaryColor

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperVisual(
            item = item,
            variant = selectedVariant,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color(0x9906090D), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDF06090D), Color(0xF706090D))))
        )

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onClose,
                shape = CircleShape,
                color = Color(0xAA07090C),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("preview_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showClockMock = !showClockMock },
                    shape = CircleShape,
                    color = if (showClockMock) activeAccent else Color(0xAA07090C),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_clock_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Toggle Clock Preview",
                            tint = if (showClockMock) Color(0xFF06090D) else Color.White
                        )
                    }
                }
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = Color(0xAA07090C),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_favorite_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle Favorite",
                            tint = if (isFavorite) activeAccent else Color.White
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showClockMock,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 82.dp)
        ) {
            MockSl8ClockOverlay(accent = activeAccent)
        }

        // Bottom Controls + Live Color Variations + Set / Download
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = activeAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.resolution,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFC8D4E0)
                )
            }

            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC2CFD9)
                )
            }

            ColorVariantSelectorStrip(
                selectedVariant = selectedVariant,
                originalAccent = item.accentColor,
                onSelectVariant = onSelectVariant
            )

            AnimatedVisibility(visible = showTargetPicker) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xE60D1218),
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetOptionButton(
                            label = "Home",
                            icon = Icons.Filled.Home,
                            onClick = {
                                showTargetPicker = false
                                onApply(WallpaperTarget.HOME)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_target_home")
                        )
                        TargetOptionButton(
                            label = "Lock",
                            icon = Icons.Filled.Lock,
                            onClick = {
                                showTargetPicker = false
                                onApply(WallpaperTarget.LOCK)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_target_lock")
                        )
                        TargetOptionButton(
                            label = "Both",
                            icon = Icons.Filled.Smartphone,
                            onClick = {
                                showTargetPicker = false
                                onApply(WallpaperTarget.BOTH)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_target_both")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDownload,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(52.dp)
                        .testTag("preview_download_button")
                ) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isDownloaded) "Saved" else "Download")
                }

                Button(
                    onClick = { showTargetPicker = !showTargetPicker },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeAccent,
                        contentColor = Color(0xFF06090D)
                    ),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(52.dp)
                        .testTag("preview_set_wallpaper_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Wallpaper,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set Wallpaper")
                }
            }
        }
    }
}

@Composable
fun FullScreenLivePreview(
    item: LiveWallpaperItem,
    selectedVariant: WallpaperColorVariant,
    isActive: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    onSelectVariant: (WallpaperColorVariant) -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onApplyLive: () -> Unit,
    onDownloadSnapshot: () -> Unit
) {
    BackHandler(onBack = onClose)

    var showClockMock by remember { mutableStateOf(true) }
    var xOffset by remember { mutableFloatStateOf(0.5f) }
    var touchX by remember { mutableFloatStateOf(-1f) }
    var touchY by remember { mutableFloatStateOf(-1f) }
    val activeAccent = if (selectedVariant == WallpaperColorVariant.ORIGINAL) item.primaryColor else selectedVariant.primaryColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(item.id) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        touchX = change.position.x
                        touchY = change.position.y
                        xOffset = (xOffset + dragAmount.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    }
                )
            }
    ) {
        LiveWallpaperCanvas(
            item = item,
            variant = selectedVariant,
            xOffset = xOffset,
            touchX = touchX,
            touchY = touchY,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDF06090D), Color(0xF706090D))))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onClose,
                shape = CircleShape,
                color = Color(0xAA07090C),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("live_preview_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { showClockMock = !showClockMock },
                    shape = CircleShape,
                    color = if (showClockMock) activeAccent else Color(0xAA07090C),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Toggle Clock Preview",
                            tint = if (showClockMock) Color(0xFF06090D) else Color.White
                        )
                    }
                }
                Surface(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    color = Color(0xAA07090C),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Toggle Favorite",
                            tint = if (isFavorite) activeAccent else Color.White
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showClockMock,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 82.dp)
        ) {
            MockSl8ClockOverlay(accent = activeAccent)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = activeAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (isActive) "ACTIVE PRESET" else item.fpsLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "DRAG TO INTERACT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFC2CFD9)
                )
            }

            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC2CFD9)
                )
            }

            ColorVariantSelectorStrip(
                selectedVariant = selectedVariant,
                originalAccent = item.primaryColor,
                onSelectVariant = onSelectVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadSnapshot,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(52.dp)
                        .testTag("live_download_button")
                ) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Still")
                }

                Button(
                    onClick = onApplyLive,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeAccent,
                        contentColor = Color(0xFF06090D)
                    ),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(52.dp)
                        .testTag("live_set_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set Live Wallpaper")
                }
            }
        }
    }
}

@Composable
private fun MockSl8ClockOverlay(accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "SL8 OS // TUE DEC 01",
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )
        Text(
            text = "09:42",
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 68.sp,
            letterSpacing = (-2).sp,
            color = Color.White
        )
    }
}

@Composable
private fun TargetOptionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(52.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun WriteSettingsPermissionDialog(
    tone: AudioToneItem,
    onOpenSettings: () -> Unit,
    onDownloadInstead: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Allow System Audio Access",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "To set \"${tone.title}\" directly as your system tone, Android requires 'Modify system settings' access for SKN. Or download the WAV file straight to your device storage.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("write_settings_open_btn")
            ) {
                Text("Open Settings")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDownloadInstead,
                modifier = Modifier.testTag("write_settings_download_btn")
            ) {
                Text("Download Instead")
            }
        }
    )
}
