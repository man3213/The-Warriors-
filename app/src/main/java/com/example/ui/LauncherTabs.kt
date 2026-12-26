package com.example.ui

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceHardwareProfile
import com.example.data.DeviceTier
import com.example.data.DriverEntry
import com.example.data.GamepadDeviceInfo
import com.example.data.GamepadLiveState
import com.example.data.GraphicsSettings
import com.example.data.ImportedGame
import com.example.nativebridge.LibretroNative
import com.example.ui.theme.AshTextSecondary
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.BoneTextPrimary
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.ConcreteTextMuted
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.SteelSurfaceElevated
import com.example.ui.theme.SubwayObsidian
import com.example.ui.theme.WarriorsAmber
import com.example.ui.theme.WarriorsCrimson
import com.example.ui.theme.WarriorsCrimsonBorder
import com.example.ui.theme.WarriorsCrimsonBright
import com.example.ui.theme.WarriorsCrimsonContainer
import com.example.ui.theme.WarriorsOnCrimson
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamesTab(
    uiState: LauncherUiState,
    onAddGame: () -> Unit,
    onSearchChange: (String) -> Unit,
    onPlay: (ImportedGame) -> Unit,
    onDelete: (ImportedGame) -> Unit,
    onMigrateGame: (ImportedGame) -> Unit,
    onPreviewPad: () -> Unit
) {
    var gameToDelete by remember { mutableStateOf<ImportedGame?>(null) }

    val filteredGames = remember(uiState.games, uiState.searchQuery) {
        if (uiState.searchQuery.isBlank()) uiState.games
        else uiState.games.filter {
            it.displayTitle.contains(uiState.searchQuery, ignoreCase = true) ||
                it.name.contains(uiState.searchQuery, ignoreCase = true) ||
                it.discId.contains(uiState.searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dramatic The Warriors Poster Hero Showcase
        item {
            WarriorsHeroShowcase(
                primaryGame = uiState.games.firstOrNull(),
                onPlayPrimary = { game -> onPlay(game) },
                onAddGame = onAddGame,
                onPreviewPad = onPreviewPad
            )
        }

        item {
            EngineStatusStrip(status = uiState.engineStatus)
        }

        if (uiState.importProgress != null) {
            item {
                WarriorsCard(
                    borderColor = WarriorsCrimsonBorder,
                    accentStripeColor = WarriorsCrimson
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.importLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = BoneTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${uiState.importProgress}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarriorsCrimsonBright
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (uiState.importProgress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = WarriorsCrimson,
                        trackColor = CarbonOutline.copy(alpha = 0.5f)
                    )
                }
            }
        }

        if (uiState.games.size >= 2) {
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari file The Warriors / Disc ID...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = WarriorsCrimsonBright) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarriorsCrimson,
                        unfocusedBorderColor = CarbonOutline,
                        focusedContainerColor = AsphaltSurface.copy(alpha = 0.90f),
                        unfocusedContainerColor = AsphaltSurface.copy(alpha = 0.80f),
                        focusedTextColor = BoneTextPrimary,
                        unfocusedTextColor = BoneTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_games_input")
                )
            }
        }

        if (filteredGames.isEmpty()) {
            item {
                WarriorsCard(
                    borderColor = CarbonOutline,
                    accentStripeColor = WarriorsCrimson.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(WarriorsCrimsonContainer)
                                .border(1.dp, WarriorsCrimsonBorder, RoundedCornerShape(6.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = WarriorsCrimsonBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.empty_games_title).uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = BoneTextPrimary
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.empty_games_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = AshTextSecondary
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FILE GAME TERVERIFIKASI",
                        style = MaterialTheme.typography.titleSmall,
                        color = AshTextSecondary
                    )
                    StatusPill(label = "${filteredGames.size} FILE", color = WarriorsCrimsonBright)
                }
            }
            items(filteredGames, key = { it.path }) { game ->
                WarriorsGameRowCard(
                    game = game,
                    onPlay = { onPlay(game) },
                    onDeleteRequest = { gameToDelete = game },
                    onMigrate = { onMigrateGame(game) }
                )
            }
        }

        // Strict Lock Info Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SubwayObsidian.copy(alpha = 0.72f))
                    .border(1.dp, CarbonOutline, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = WarriorsAmber,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Kunci Disc: Hanya menerima PSP The Warriors (ULUS-10213 USA • ULES-00483 EUR). Game lain diblokir otomatis.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AshTextSecondary
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    gameToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { gameToDelete = null },
            containerColor = SteelSurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            title = { Text("HAPUS FILE GAME?", style = MaterialTheme.typography.titleLarge, color = WarriorsCrimsonBright) },
            text = {
                Text(
                    "File '${target.name}' dan save state terkait akan dihapus dari penyimpanan aplikasi.",
                    color = AshTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        gameToDelete = null
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = WarriorsOnCrimson)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { gameToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = AshTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun WarriorsHeroShowcase(
    primaryGame: ImportedGame?,
    onPlayPrimary: (ImportedGame) -> Unit,
    onAddGame: () -> Unit,
    onPreviewPad: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SubwayObsidian,
        border = BorderStroke(1.2.dp, WarriorsCrimsonBorder)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(R.drawable.img_bg_launcher),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
            )
            // Dramatic subway vignette overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to SubwayObsidian.copy(alpha = 0.94f),
                                0.55f to SubwayObsidian.copy(alpha = 0.72f),
                                1.0f to SubwayObsidian.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.65f to SubwayObsidian.copy(alpha = 0.55f),
                                1.0f to SubwayObsidian.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(label = "ROCKSTAR • 2007", color = WarriorsCrimsonBright)
                        StatusPill(label = "PSP", color = WarriorsAmber)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "THE WARRIORS",
                        style = MaterialTheme.typography.displaySmall,
                        color = BoneTextPrimary
                    )
                    Text(
                        text = "Coney Island to The Bronx • Edisi Launcher Khusus",
                        style = MaterialTheme.typography.bodySmall,
                        color = AshTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    if (primaryGame != null) {
                        Button(
                            onClick = { onPlayPrimary(primaryGame) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("hero_play_button"),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarriorsCrimson,
                                contentColor = WarriorsOnCrimson
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.action_play_now),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onAddGame,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, CarbonOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("add_game_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = BoneTextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah ISO", color = BoneTextPrimary, maxLines = 1, fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = onPreviewPad,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, WarriorsCrimsonBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_emulation_button")
                            ) {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = WarriorsCrimsonBright, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Uji Pad", color = WarriorsCrimsonBright, maxLines = 1, fontSize = 11.sp)
                            }
                        }
                    } else {
                        Button(
                            onClick = onAddGame,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_game_button"),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarriorsCrimson,
                                contentColor = WarriorsOnCrimson
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "PILIH ISO / CSO",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onPreviewPad,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, BoneTextPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("preview_emulation_button")
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = BoneTextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Uji Layar Emulasi & Kontrol", color = BoneTextPrimary, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Image(
                    painter = painterResource(R.drawable.img_game_cover),
                    contentDescription = stringResource(R.string.cd_game_cover),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(96.dp)
                        .height(144.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.5.dp, WarriorsCrimson, RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

@Composable
private fun WarriorsGameRowCard(
    game: ImportedGame,
    onPlay: () -> Unit,
    onDeleteRequest: () -> Unit,
    onMigrate: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    WarriorsCard(
        borderColor = WarriorsCrimsonBorder,
        accentStripeColor = WarriorsCrimson,
        modifier = Modifier.testTag("game_item_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_game_cover),
                contentDescription = stringResource(R.string.cd_game_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(56.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, CarbonOutline, RoundedCornerShape(6.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = BoneTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    StatusPill(label = game.discId, color = WarriorsCrimsonBright)
                    StatusPill(label = game.extension, color = WarriorsAmber)
                    StatusPill(label = "${game.sizeMb} MB", color = StatusInfo)
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (game.hasSaveState) {
                        StatusPill(label = "STATE", color = StatusSuccess)
                    }
                    if (game.isSlowStorage) {
                        StatusPill(label = "SLOW", color = StatusWarning)
                    }
                    if (game.lastPlayedMs > 0L) {
                        Text(
                            text = "Terakhir: ${dateFormat.format(Date(game.lastPlayedMs))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ConcreteTextMuted
                        )
                    }
                }
                if (game.isSlowStorage) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onMigrate,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("migrate_game_button")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Percepat Baca File", color = StatusWarning, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Button(
                    onClick = onPlay,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarriorsCrimson, contentColor = WarriorsOnCrimson),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("play_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(stringResource(R.string.action_play), fontWeight = FontWeight.ExtraBold)
                }
                IconButton(
                    onClick = onDeleteRequest,
                    modifier = Modifier.testTag("delete_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = StatusError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GraphicsTab(
    settings: GraphicsSettings,
    deviceProfile: DeviceHardwareProfile,
    savesUsageKb: Long,
    onSave: (GraphicsSettings) -> Unit,
    onApplyPreset: (String) -> Unit,
    onAutoOptimize: () -> Unit,
    onClearSaveStates: () -> Unit
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = WarriorsCrimsonContainer,
        selectedLabelColor = WarriorsCrimsonBright,
        containerColor = SteelSurfaceElevated,
        labelColor = AshTextSecondary
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Audio Anti-Gremesek & Low Latency Control
        item {
            val audioSubtitle = when (settings.audioMode) {
                LibretroNative.AUDIO_MODE_LOW -> "Delay paling minim (~23 ms). Terbaik untuk HP kencang & headset kabel."
                LibretroNative.AUDIO_MODE_STABLE -> "Paling anti-gremesek (~52 ms). Terbaik untuk tawuran ramai & HP ringan."
                else -> "Seimbang (~35 ms): suara jernih tanpa gremesek dengan delay minimal & resampler otomatis."
            }
            SettingSectionCard(
                title = "Audio Anti-Gremesek & Delay",
                subtitle = audioSubtitle,
                accentColor = StatusSuccess
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(LibretroNative.AUDIO_MODE_LOW, "Rendah", "~23 ms"),
                        Triple(LibretroNative.AUDIO_MODE_BALANCED, "Seimbang", "~35 ms"),
                        Triple(LibretroNative.AUDIO_MODE_STABLE, "Halus", "~52 ms")
                    ).forEach { (mode, title, sub) ->
                        val active = settings.audioMode == mode
                        Surface(
                            onClick = { onSave(settings.copy(audioMode = mode)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("audio_mode_$mode"),
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) WarriorsCrimsonContainer else SteelSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) WarriorsCrimson else CarbonOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (active) WarriorsCrimsonBright else ConcreteTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) BoneTextPrimary else AshTextSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) WarriorsCrimsonBright else ConcreteTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            WarriorsCard(
                borderColor = WarriorsCrimsonBorder,
                accentStripeColor = WarriorsCrimson
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DETEKSI OTOMATIS PERANGKAT",
                        style = MaterialTheme.typography.titleSmall,
                        color = BoneTextPrimary
                    )
                    StatusPill(
                        label = deviceProfile.tier.badge,
                        color = when (deviceProfile.tier) {
                            DeviceTier.LOW -> StatusInfo
                            DeviceTier.BALANCED -> WarriorsAmber
                            DeviceTier.HIGH -> StatusSuccess
                        }
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "%.1f GB RAM • %d Core • %s • %s • GLES %s".format(
                        deviceProfile.totalRamGb,
                        deviceProfile.cpuCores,
                        if (deviceProfile.is64Bit) "64-bit" else "32-bit",
                        deviceProfile.gpuName,
                        deviceProfile.glesVersion
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarriorsAmber
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = deviceProfile.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = AshTextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onAutoOptimize,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auto_optimize_button"),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarriorsCrimson,
                        contentColor = WarriorsOnCrimson
                    )
                ) {
                    Text("AUTO-OPTIMALKAN SESUAI HP INI", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            SettingSectionCard(
                title = "Preset Manual The Warriors",
                subtitle = "Hemat (HP ringan) • Optimal (stabil anti-drop) • Tajam (2x HD / flagship)."
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetButton(
                        title = "Hemat",
                        sub = "1x Skip FX",
                        icon = Icons.Rounded.BatteryChargingFull,
                        active = settings.resolution == "480x272" && settings.renderingMode == "Skip buffer effects",
                        onClick = { onApplyPreset("battery") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_battery")
                    )
                    PresetButton(
                        title = "Optimal",
                        sub = "1x Lancar",
                        icon = Icons.Rounded.Speed,
                        active = settings.resolution == "480x272" && settings.renderingMode != "Skip buffer effects",
                        onClick = { onApplyPreset("balanced") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_balanced")
                    )
                    PresetButton(
                        title = "Tajam",
                        sub = "2x HD",
                        icon = Icons.Rounded.Hd,
                        active = settings.resolution == "960x544" || settings.resolution == "1440x816",
                        onClick = { onApplyPreset("sharp") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_sharp")
                    )
                }
            }
        }

        item {
            val fpsSubtitle = when (settings.targetFps) {
                30 -> "Terkunci 30 FPS stabil & dingin — cocok saat tawuran ramai banyak karakter."
                45 -> "Seimbang antara halus & ringan (paling presisi di layar 90 Hz / 120 Hz)."
                60 -> "Target 60 FPS penuh dengan auto-frameskip darurat saat adegan berat."
                else -> "Auto: target 60 FPS, sesuaikan frameskip otomatis saat kerumunan gang ramai."
            }
            SettingSectionCard(
                title = "Target FPS (30 / 45 / 60)",
                subtitle = fpsSubtitle
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        0 to "Auto",
                        30 to "30 Stabil",
                        45 to "45 Halus",
                        60 to "60 Maks"
                    ).forEach { (fps, label) ->
                        FilterChip(
                            selected = settings.targetFps == fps,
                            onClick = { onSave(settings.copy(targetFps = fps)) },
                            label = { Text(label) },
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = settings.targetFps == fps,
                                borderColor = CarbonOutline,
                                selectedBorderColor = WarriorsCrimson
                            ),
                            modifier = Modifier.testTag("fps_option_$fps")
                        )
                    }
                }
            }
        }

        item {
            SettingSectionCard(
                title = "Resolusi Render Internal",
                subtitle = "1x PSP paling stabil & ringan di ${deviceProfile.gpuName}; naikkan ke 2x HD jika FPS aman."
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("480x272" to "1x (PSP)", "960x544" to "2x HD", "1440x816" to "3x FHD").forEach { (res, label) ->
                        FilterChip(
                            selected = settings.resolution == res,
                            onClick = { onSave(settings.copy(resolution = res)) },
                            label = { Text(label) },
                            colors = chipColors
                        )
                    }
                }
            }
        }

        item {
            SettingSectionCard(title = "Rasio Layar") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "16:9 PSP", 1 to "4:3 Klasik", 2 to "Penuh").forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.aspectMode == mode,
                            onClick = { onSave(settings.copy(aspectMode = mode)) },
                            label = { Text(label) },
                            colors = chipColors
                        )
                    }
                }
            }
        }

        item {
            SettingSectionCard(title = "Frameskip") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("0" to "Off", "1" to "1 Frame", "2" to "2 Frame", "auto" to "Auto").forEach { (fs, label) ->
                        FilterChip(
                            selected = settings.frameskip == fs,
                            onClick = { onSave(settings.copy(frameskip = fs)) },
                            label = { Text(label) },
                            colors = chipColors
                        )
                    }
                }
            }
        }

        item {
            SettingSectionCard(title = "Mode Rendering") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Buffered rendering" to "Buffered (Akurat)", "Skip buffer effects" to "Skip Effects (Cepat)").forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.renderingMode == mode,
                            onClick = { onSave(settings.copy(renderingMode = mode)) },
                            label = { Text(label) },
                            colors = chipColors
                        )
                    }
                }
            }
        }

        item {
            SettingSectionCard(title = "Optimasi Hardware & Stabilitas") {
                SettingSwitchRow(
                    title = "Filter Tekstur Bilinear",
                    subtitle = "Haluskan tampilan tekstur saat di-upscale ke 2x/3x.",
                    checked = settings.linearFilter,
                    onCheckedChange = { onSave(settings.copy(linearFilter = it)) }
                )
                SettingSwitchRow(
                    title = "Hardware Transform",
                    subtitle = "Pindahkan kalkulasi geometri 3D ke GPU ${deviceProfile.gpuName}.",
                    checked = settings.hardwareTransform,
                    onCheckedChange = { onSave(settings.copy(hardwareTransform = it)) }
                )
                SettingSwitchRow(
                    title = "Vertex Cache",
                    subtitle = "Mengurangi beban draw-call saat kerumunan gang ramai.",
                    checked = settings.vertexCache,
                    onCheckedChange = { onSave(settings.copy(vertexCache = it)) }
                )
                SettingSwitchRow(
                    title = "Fast Memory (JIT)",
                    subtitle = "Akses memori lebih cepat untuk CPU ARM64.",
                    checked = settings.fastMemory,
                    onCheckedChange = { onSave(settings.copy(fastMemory = it)) }
                )
                SettingSwitchRow(
                    title = "Matikan Efek Berat (Boost FPS)",
                    subtitle = "Lewati efek framebuffer lambat yang memicu lag & suara gremesek.",
                    checked = settings.disableSlowEffects,
                    onCheckedChange = { onSave(settings.copy(disableSlowEffects = it)) }
                )
                SettingSwitchRow(
                    title = "Lazy Texture Caching",
                    subtitle = "Hemat bandwidth GPU saat memuat tekstur berulang.",
                    checked = settings.lazyTextureCaching,
                    onCheckedChange = { onSave(settings.copy(lazyTextureCaching = it)) }
                )
                SettingSwitchRow(
                    title = "Software Skinning",
                    subtitle = "Optimasi animasi karakter 3D agar lebih ringan di CPU mobile.",
                    checked = settings.softwareSkinning,
                    onCheckedChange = { onSave(settings.copy(softwareSkinning = it)) }
                )
                SettingSwitchRow(
                    title = "Cache ISO di RAM (RAM ≥ 5 GB)",
                    subtitle = "Kurangi lag loading & audio putus-putus saat streaming map.",
                    checked = settings.cacheIsoInRam,
                    onCheckedChange = { onSave(settings.copy(cacheIsoInRam = it)) }
                )
                SettingSwitchRow(
                    title = "Tampilkan FPS Overlay",
                    subtitle = "Pantau kestabilan frame rate di layar saat bermain.",
                    checked = settings.showFps,
                    onCheckedChange = { onSave(settings.copy(showFps = it)) }
                )
            }
        }

        item {
            SettingSectionCard(
                title = "Penyimpanan Save & State",
                subtitle = "Total terpakai: $savesUsageKb KB"
            ) {
                OutlinedButton(
                    onClick = onClearSaveStates,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("clear_states_button")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bersihkan Semua Save State", color = StatusError)
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun PresetButton(
    title: String,
    sub: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = if (active) WarriorsCrimsonContainer else SteelSurfaceElevated,
        border = BorderStroke(1.dp, if (active) WarriorsCrimson else CarbonOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) WarriorsCrimsonBright else AshTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) BoneTextPrimary else AshTextSecondary
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) WarriorsCrimsonBright else ConcreteTextMuted
            )
        }
    }
}

@Composable
fun DriversTab(
    uiState: LauncherUiState,
    activeDriver: String,
    onImportDriver: () -> Unit,
    onSelectDriver: (String) -> Unit,
    onDeleteDriver: (DriverEntry) -> Unit
) {
    var driverToDelete by remember { mutableStateOf<DriverEntry?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GpuAdvisoryCard(
                gpuName = uiState.engineStatus.gpuName,
                gpuVendor = uiState.engineStatus.gpuVendor,
                isAdreno = uiState.engineStatus.isAdreno,
                glesVersion = uiState.engineStatus.glesVersion
            )
        }

        item {
            SettingSectionCard(title = "Info Hardware Perangkat") {
                SpecRow("Model", "${Build.MANUFACTURER} ${Build.MODEL}", BoneTextPrimary)
                SpecRow("GPU Asli", uiState.engineStatus.gpuName, WarriorsCrimsonBright, bold = true)
                if (uiState.engineStatus.gpuVendor.isNotBlank()) {
                    SpecRow("Vendor GPU", uiState.engineStatus.gpuVendor, BoneTextPrimary)
                }
                SpecRow("Chipset / Board", "${Build.HARDWARE} / ${Build.BOARD}", BoneTextPrimary)
                SpecRow("ABI", uiState.engineStatus.supportedAbis, WarriorsAmber)
                SpecRow("OpenGL ES", uiState.engineStatus.glesVersion, StatusSuccess)
            }
        }

        item {
            Button(
                onClick = onImportDriver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("import_driver_button"),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarriorsCrimson, contentColor = WarriorsOnCrimson)
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_import_driver), style = MaterialTheme.typography.labelLarge)
            }
        }

        items(uiState.drivers, key = { it.name }) { driver ->
            val selected = if (driver.isBuiltIn) {
                GraphicsSettings.isBuiltInDriverName(activeDriver)
            } else {
                driver.name == activeDriver
            }
            val builtInDesc = buildString {
                append("Driver bawaan sistem")
                if (uiState.engineStatus.gpuVendor.isNotBlank()) {
                    append(" (${uiState.engineStatus.gpuVendor})")
                }
                append(" — stabil untuk OpenGL ES ${uiState.engineStatus.glesVersion}")
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectDriver(driver.name) },
                shape = RoundedCornerShape(8.dp),
                color = if (selected) WarriorsCrimsonContainer.copy(alpha = 0.85f) else AsphaltSurface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, if (selected) WarriorsCrimson else CarbonOutline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelectDriver(driver.name) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = WarriorsCrimsonBright,
                            unselectedColor = ConcreteTextMuted
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driver.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BoneTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (driver.isBuiltIn) builtInDesc
                            else "Custom driver • ${driver.sizeBytes / 1024L} KB",
                            style = MaterialTheme.typography.bodySmall,
                            color = ConcreteTextMuted
                        )
                    }
                    if (!driver.isBuiltIn) {
                        IconButton(onClick = { driverToDelete = driver }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = StatusError,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Icon(
                            Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = WarriorsAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    driverToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { driverToDelete = null },
            containerColor = SteelSurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            title = { Text("HAPUS DRIVER?", style = MaterialTheme.typography.titleLarge, color = WarriorsCrimsonBright) },
            text = { Text("Hapus file driver '${target.name}'?", color = AshTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDriver(target)
                        driverToDelete = null
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = WarriorsOnCrimson)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { driverToDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = AshTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String, valueColor: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = ConcreteTextMuted)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GamepadTab(
    connectedPads: List<GamepadDeviceInfo>,
    liveState: GamepadLiveState,
    settings: GraphicsSettings,
    onSave: (GraphicsSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingSectionCard(title = "Status Controller Bluetooth / USB") {
                if (connectedPads.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Gamepad,
                            contentDescription = null,
                            tint = ConcreteTextMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Belum ada gamepad terhubung. Sambungkan controller Bluetooth / OTG USB di Pengaturan HP — otomatis terbaca tanpa izin tambahan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AshTextSecondary
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        connectedPads.forEach { pad ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(StatusSuccess.copy(alpha = 0.12f))
                                    .border(1.dp, StatusSuccess.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(label = "AKTIF", color = StatusSuccess)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = pad.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BoneTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "VID:%04X PID:%04X".format(pad.vendorId, pad.productId),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ConcreteTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            LiveGamepadTesterCard(liveState = liveState)
        }

        item {
            SettingSectionCard(title = "Virtual Gamepad PSP di Layar") {
                SettingSwitchRow(
                    title = "Tampilkan Virtual Gamepad",
                    subtitle = if (settings.showVirtualPad) "Aktif saat bermain" else "Sembunyikan (khusus controller fisik)",
                    checked = settings.showVirtualPad,
                    onCheckedChange = { onSave(settings.copy(showVirtualPad = it)) }
                )
                SettingSwitchRow(
                    title = "Getaran Sentuh (Haptic)",
                    subtitle = "Getaran halus saat menekan tombol virtual.",
                    checked = settings.hapticFeedback,
                    onCheckedChange = { onSave(settings.copy(hapticFeedback = it)) }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Transparansi Tombol: ${(settings.padOpacity * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshTextSecondary
                )
                Slider(
                    value = settings.padOpacity,
                    onValueChange = { onSave(settings.copy(padOpacity = it)) },
                    valueRange = 0.25f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarriorsCrimsonBright,
                        activeTrackColor = WarriorsCrimson,
                        inactiveTrackColor = CarbonOutline
                    )
                )
                Text(
                    text = "Ukuran Tombol: ${(settings.padScale * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshTextSecondary
                )
                Slider(
                    value = settings.padScale,
                    onValueChange = { onSave(settings.copy(padScale = it)) },
                    valueRange = 0.75f..1.25f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarriorsCrimsonBright,
                        activeTrackColor = WarriorsCrimson,
                        inactiveTrackColor = CarbonOutline
                    )
                )
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        onSave(settings.copy(showVirtualPad = true, padOpacity = 0.72f, padScale = 1.0f, hapticFeedback = true))
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, CarbonOutline),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reset_gamepad_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AshTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Ukuran & Transparansi Default", color = AshTextSecondary)
                }
            }
        }

        item {
            SettingSectionCard(
                title = "Mapping Kontrol The Warriors (PSP)",
                subtitle = "Mapping otomatis untuk controller Xbox, DualShock/DualSense & Bluetooth."
            ) {
                val mappings = listOf(
                    "Analog Kiri / D-Pad" to "Gerak / Perintah Gang",
                    "X / Square (□)" to "Pukulan Cepat (Light)",
                    "Y / Triangle (△)" to "Pukulan Keras / Grab (Heavy)",
                    "A / Cross (✕)" to "Lari / Lompat / Interaksi",
                    "B / Circle (○)" to "Tangkis / Aksi Sekunder",
                    "L1 / R1" to "Lock-On Target / Kamera / Rage",
                    "L2 / R2 (Analog)" to "Trigger Tambahan Otomatis",
                    "Select / Start" to "Peta / Pause Game",
                    "Home / Mode / Back" to "Buka Menu Emulasi"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    mappings.forEach { (hw, psp) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(hw, style = MaterialTheme.typography.bodySmall, color = WarriorsCrimsonBright, fontWeight = FontWeight.SemiBold)
                            Text(psp, style = MaterialTheme.typography.bodySmall, color = AshTextSecondary)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
