package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EngineStatus
import com.example.data.GamepadLiveState
import com.example.ui.theme.AshTextSecondary
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.BoneTextPrimary
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.ConcreteTextMuted
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SteelSurfaceElevated
import com.example.ui.theme.SubwayObsidian
import com.example.ui.theme.WarriorsAmber
import com.example.ui.theme.WarriorsCrimson
import com.example.ui.theme.WarriorsCrimsonBorder
import com.example.ui.theme.WarriorsCrimsonBright
import com.example.ui.theme.WarriorsOnCrimson

@Composable
fun WarriorsCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CarbonOutline.copy(alpha = 0.85f),
    backgroundColor: Color = AsphaltSurface.copy(alpha = 0.90f),
    accentStripeColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column {
            if (accentStripeColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(accentStripeColor)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                content = content
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SettingSectionCard(
    title: String,
    subtitle: String? = null,
    accentColor: Color = WarriorsCrimsonBright,
    content: @Composable ColumnScope.() -> Unit
) {
    WarriorsCard(
        borderColor = CarbonOutline,
        accentStripeColor = accentColor.copy(alpha = 0.75f)
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = BoneTextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ConcreteTextMuted
            )
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = BoneTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ConcreteTextMuted
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = WarriorsOnCrimson,
                checkedTrackColor = WarriorsCrimson,
                uncheckedThumbColor = AshTextSecondary,
                uncheckedTrackColor = SteelSurfaceElevated
            )
        )
    }
}

@Composable
fun EngineStatusStrip(status: EngineStatus) {
    val isReady = status.isPlayable
    val accent = if (isReady) StatusSuccess else WarriorsAmber
    WarriorsCard(
        borderColor = accent.copy(alpha = 0.45f),
        backgroundColor = SteelSurfaceElevated.copy(alpha = 0.90f),
        accentStripeColor = accent
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = if (isReady) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isReady) "ENGINE PPSSPP ARM64 AKTIF" else "MODE PREVIEW — SIAP RAKIT DI GITHUB",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isReady) {
                        "Core PPSSPP (%.1f MB) • %s • GLES %s".format(
                            status.coreSizeMb,
                            status.gpuName,
                            status.glesVersion
                        )
                    } else {
                        "Semua fitur UI, kunci ISO The Warriors, grafik, audio anti-gremesek & gamepad aktif. Push ke GitHub agar Actions merakit core ARM64 otomatis."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AshTextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = if (status.bridgeLoaded) "Bridge OK" else "Bridge: CI",
                        color = if (status.bridgeLoaded) StatusSuccess else WarriorsAmber
                    )
                    StatusPill(
                        label = if (status.corePresent) "Core OK" else "Core: CI",
                        color = if (status.corePresent) StatusSuccess else StatusInfo
                    )
                    StatusPill(
                        label = if (status.assetsReady) "Assets OK" else "Assets: CI",
                        color = if (status.assetsReady) StatusSuccess else StatusInfo
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveGamepadTesterCard(liveState: GamepadLiveState) {
    WarriorsCard(
        borderColor = WarriorsCrimsonBorder,
        accentStripeColor = WarriorsCrimson
    ) {
        Text(
            text = "LIVE GAMEPAD TESTER",
            style = MaterialTheme.typography.titleSmall,
            color = WarriorsCrimsonBright
        )
        Text(
            text = "Tekan tombol, gerakkan analog, atau tarik trigger L2/R2 di controller untuk menguji input real-time.",
            style = MaterialTheme.typography.bodySmall,
            color = ConcreteTextMuted
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(92.dp)) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f - 4f
                    drawCircle(color = SubwayObsidian, radius = r, center = c)
                    drawCircle(color = CarbonOutline, radius = r, center = c, style = Stroke(width = 3f))
                    drawCircle(
                        color = WarriorsCrimson.copy(alpha = 0.25f),
                        radius = r * 0.45f,
                        center = c,
                        style = Stroke(width = 1.5f)
                    )
                    drawLine(
                        color = CarbonOutline.copy(alpha = 0.6f),
                        start = Offset(c.x - r, c.y),
                        end = Offset(c.x + r, c.y),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = CarbonOutline.copy(alpha = 0.6f),
                        start = Offset(c.x, c.y - r),
                        end = Offset(c.x, c.y + r),
                        strokeWidth = 2f
                    )
                    val dot = Offset(
                        c.x + liveState.analogX.coerceIn(-1f, 1f) * (r - 12f),
                        c.y + liveState.analogY.coerceIn(-1f, 1f) * (r - 12f)
                    )
                    drawCircle(color = WarriorsCrimsonBright, radius = 11f, center = dot)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ANALOG  X=%.2f  Y=%.2f".format(liveState.analogX, liveState.analogY),
                    style = MaterialTheme.typography.labelSmall,
                    color = AshTextSecondary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "D-PAD   X=%.1f   Y=%.1f".format(liveState.hatX, liveState.hatY),
                    style = MaterialTheme.typography.labelSmall,
                    color = AshTextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("L2", style = MaterialTheme.typography.labelSmall, color = ConcreteTextMuted)
                        LinearProgressIndicator(
                            progress = { liveState.triggerL.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = WarriorsCrimsonBright,
                            trackColor = SubwayObsidian
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("R2", style = MaterialTheme.typography.labelSmall, color = ConcreteTextMuted)
                        LinearProgressIndicator(
                            progress = { liveState.triggerR.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = WarriorsCrimsonBright,
                            trackColor = SubwayObsidian
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (liveState.pressedButtons.isEmpty()) {
                    Text(
                        text = "Menunggu tekanan tombol...",
                        style = MaterialTheme.typography.bodySmall,
                        color = ConcreteTextMuted
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        liveState.pressedButtons.forEach { btn ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(WarriorsCrimson)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = btn,
                                    color = WarriorsOnCrimson,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GpuAdvisoryCard(
    gpuName: String,
    gpuVendor: String,
    isAdreno: Boolean,
    glesVersion: String
) {
    val accent = if (isAdreno) StatusInfo else WarriorsAmber
    val vendorPart = if (gpuVendor.isNotBlank()) " ($gpuVendor)" else ""
    val message = if (isAdreno) {
        "GPU terdeteksi: $gpuName$vendorPart. Perangkat Snapdragon Adreno mendukung driver custom Turnip (.zip/.adpkg), atau tetap gunakan 'System $gpuName (Default)' untuk kestabilan OpenGL ES $glesVersion."
    } else {
        "GPU terdeteksi: $gpuName$vendorPart. Gunakan 'System $gpuName (Default)' agar OpenGL ES $glesVersion stabil dan anti-glitch saat tawuran ramai di The Warriors."
    }
    WarriorsCard(
        borderColor = accent.copy(alpha = 0.48f),
        backgroundColor = SteelSurfaceElevated.copy(alpha = 0.90f),
        accentStripeColor = accent
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = if (isAdreno) Icons.Rounded.Info else Icons.Rounded.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = AshTextSecondary
            )
        }
    }
}
