package com.example

import android.content.Intent
import android.hardware.input.InputManager
import android.os.Build
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GamepadDeviceInfo
import com.example.data.GamepadLiveState
import com.example.data.LauncherRepository
import com.example.ui.DriversTab
import com.example.ui.GamepadTab
import com.example.ui.GamesTab
import com.example.ui.GraphicsTab
import com.example.ui.LauncherViewModel
import com.example.ui.StatusPill
import com.example.ui.theme.AshTextSecondary
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.BoneTextPrimary
import com.example.ui.theme.CarbonOutline
import com.example.ui.theme.ConcreteTextMuted
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SteelSurfaceElevated
import com.example.ui.theme.SubwayNight
import com.example.ui.theme.SubwayObsidian
import com.example.ui.theme.TheWarriorsPspTheme
import com.example.ui.theme.WarriorsAmber
import com.example.ui.theme.WarriorsCrimson
import com.example.ui.theme.WarriorsCrimsonBorder
import com.example.ui.theme.WarriorsCrimsonBright
import com.example.ui.theme.WarriorsCrimsonContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private val repo by lazy { LauncherRepository(applicationContext) }
    private val viewModel: LauncherViewModel by viewModels { LauncherViewModel.Factory(repo) }

    private val _livePadState = MutableStateFlow(GamepadLiveState())
    val livePadState: StateFlow<GamepadLiveState> = _livePadState.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            TheWarriorsPspTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val padState by livePadState.collectAsStateWithLifecycle()

                LauncherScreen(
                    viewModel = viewModel,
                    uiState = uiState,
                    settings = settings,
                    livePadState = padState
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAll()
        viewModel.updateConnectedPads(scanGamepads())
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val label = keyLabel(keyCode)
        if (label != null && viewModel.uiState.value.selectedTab == 3) {
            _livePadState.update { it.copy(pressedButtons = it.pressedButtons + label) }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val label = keyLabel(keyCode)
        if (label != null && viewModel.uiState.value.selectedTab == 3) {
            _livePadState.update { it.copy(pressedButtons = it.pressedButtons - label) }
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val isJoystick = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        val isGamepad = (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (viewModel.uiState.value.selectedTab == 3 &&
            (isJoystick || isGamepad) &&
            event.action == MotionEvent.ACTION_MOVE
        ) {
            val lx = deadzone(event.getAxisValue(MotionEvent.AXIS_X))
            val ly = deadzone(event.getAxisValue(MotionEvent.AXIS_Y))
            val hx = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            val tl = maxOf(
                event.getAxisValue(MotionEvent.AXIS_LTRIGGER),
                event.getAxisValue(MotionEvent.AXIS_BRAKE)
            ).coerceIn(0f, 1f)
            val tr = maxOf(
                event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
                event.getAxisValue(MotionEvent.AXIS_GAS)
            ).coerceIn(0f, 1f)
            _livePadState.update {
                it.copy(analogX = lx, analogY = ly, hatX = hx, hatY = hy, triggerL = tl, triggerR = tr)
            }
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    private fun deadzone(v: Float): Float = if (abs(v) < 0.12f) 0f else v.coerceIn(-1f, 1f)

    private fun keyLabel(keyCode: Int): String? = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_A -> "A / Cross"
        KeyEvent.KEYCODE_BUTTON_B -> "B / Circle"
        KeyEvent.KEYCODE_BUTTON_X -> "X / Square"
        KeyEvent.KEYCODE_BUTTON_Y -> "Y / Triangle"
        KeyEvent.KEYCODE_BUTTON_L1 -> "L1"
        KeyEvent.KEYCODE_BUTTON_R1 -> "R1"
        KeyEvent.KEYCODE_BUTTON_L2 -> "L2"
        KeyEvent.KEYCODE_BUTTON_R2 -> "R2"
        KeyEvent.KEYCODE_BUTTON_THUMBL -> "L3"
        KeyEvent.KEYCODE_BUTTON_THUMBR -> "R3"
        KeyEvent.KEYCODE_BUTTON_SELECT -> "SELECT"
        KeyEvent.KEYCODE_BUTTON_START -> "START"
        KeyEvent.KEYCODE_BUTTON_MODE -> "MODE"
        KeyEvent.KEYCODE_DPAD_UP -> "UP"
        KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN"
        KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT"
        else -> null
    }
}

private data class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun LauncherScreen(
    viewModel: LauncherViewModel,
    uiState: com.example.ui.LauncherUiState,
    settings: com.example.data.GraphicsSettings,
    livePadState: GamepadLiveState
) {
    val ctx = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = uiState.selectedTab != 0) {
        viewModel.selectTab(0)
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    DisposableEffect(ctx) {
        val im = ctx.getSystemService(InputManager::class.java)
        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(id: Int) {
                viewModel.updateConnectedPads(scanGamepads())
            }

            override fun onInputDeviceRemoved(id: Int) {
                viewModel.updateConnectedPads(scanGamepads())
            }

            override fun onInputDeviceChanged(id: Int) {
                viewModel.updateConnectedPads(scanGamepads())
            }
        }
        im?.registerInputDeviceListener(listener, null)
        onDispose { im?.unregisterInputDeviceListener(listener) }
    }

    val gamePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importGame(uri)
    }

    val driverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importDriver(uri)
    }

    val tabs = listOf(
        NavTab(stringResource(R.string.tab_games), Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
        NavTab(stringResource(R.string.tab_graphics), Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_graphics"),
        NavTab(stringResource(R.string.tab_drivers), Icons.Rounded.Memory, Icons.Outlined.Memory, "nav_drivers"),
        NavTab(stringResource(R.string.tab_gamepad), Icons.Rounded.Gamepad, Icons.Outlined.Gamepad, "nav_gamepad")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed The Warriors subway artwork background
        Image(
            painter = painterResource(R.drawable.img_bg_launcher),
            contentDescription = stringResource(R.string.cd_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to SubwayObsidian.copy(alpha = 0.72f),
                            0.28f to SubwayNight.copy(alpha = 0.85f),
                            0.68f to SubwayObsidian.copy(alpha = 0.94f),
                            1.0f to SubwayObsidian.copy(alpha = 0.98f)
                        )
                    )
                )
        )
        // Subtle crimson top-edge atmospheric glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            WarriorsCrimson.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SteelSurfaceElevated,
                        contentColor = BoneTextPrimary,
                        shape = RoundedCornerShape(6.dp)
                    )
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    WarriorsTopHeader(
                        connectedPadName = uiState.connectedPads.firstOrNull()?.name,
                        gameCount = uiState.games.size
                    )

                    Spacer(Modifier.height(10.dp))

                    // Sharp Top Segmented Street-Tab Bar (totally distinct from bottom nav)
                    WarriorsTabStrip(
                        tabs = tabs,
                        selectedIndex = uiState.selectedTab,
                        onSelect = viewModel::selectTab
                    )

                    Spacer(Modifier.height(12.dp))

                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            0 -> GamesTab(
                                uiState = uiState,
                                onAddGame = { gamePicker.launch(arrayOf("*/*")) },
                                onSearchChange = viewModel::updateSearchQuery,
                                onPlay = { game ->
                                    viewModel.markGamePlayed(game.name)
                                    val intent = Intent(ctx, EmulationActivity::class.java).apply {
                                        putExtra(EmulationActivity.EXTRA_GAME_PATH, game.path)
                                        putExtra(EmulationActivity.EXTRA_GAME_NAME, game.name)
                                        putExtra(EmulationActivity.EXTRA_GAME_TITLE, game.displayTitle)
                                        putExtra(EmulationActivity.EXTRA_RESOLUTION, settings.resolution)
                                        putExtra(EmulationActivity.EXTRA_FRAMESKIP, settings.frameskip)
                                        putExtra(EmulationActivity.EXTRA_TARGET_FPS, settings.targetFps)
                                        putExtra(EmulationActivity.EXTRA_AUDIO_MODE, settings.audioMode)
                                        putExtra(EmulationActivity.EXTRA_ASPECT_MODE, settings.aspectMode)
                                        putExtra(EmulationActivity.EXTRA_RENDERING_MODE, settings.renderingMode)
                                        putExtra(EmulationActivity.EXTRA_LINEAR_FILTER, settings.linearFilter)
                                        putExtra(EmulationActivity.EXTRA_HW_TRANSFORM, settings.hardwareTransform)
                                        putExtra(EmulationActivity.EXTRA_VERTEX_CACHE, settings.vertexCache)
                                        putExtra(EmulationActivity.EXTRA_FAST_MEMORY, settings.fastMemory)
                                        putExtra(EmulationActivity.EXTRA_DISABLE_SLOW_EFFECTS, settings.disableSlowEffects)
                                        putExtra(EmulationActivity.EXTRA_LAZY_TEX_CACHE, settings.lazyTextureCaching)
                                        putExtra(EmulationActivity.EXTRA_SW_SKINNING, settings.softwareSkinning)
                                        putExtra(EmulationActivity.EXTRA_CACHE_ISO, settings.cacheIsoInRam)
                                        putExtra(EmulationActivity.EXTRA_DEVICE_TIER, uiState.deviceProfile.tier.name)
                                        putExtra(EmulationActivity.EXTRA_SHOW_FPS, settings.showFps)
                                        putExtra(EmulationActivity.EXTRA_VIRTUAL_PAD, settings.showVirtualPad)
                                        putExtra(EmulationActivity.EXTRA_PAD_OPACITY, settings.padOpacity)
                                        putExtra(EmulationActivity.EXTRA_PAD_SCALE, settings.padScale)
                                        putExtra(EmulationActivity.EXTRA_HAPTIC, settings.hapticFeedback)
                                    }
                                    ctx.startActivity(intent)
                                },
                                onDelete = viewModel::deleteGame,
                                onMigrateGame = viewModel::migrateGame,
                                onPreviewPad = {
                                    val intent = Intent(ctx, EmulationActivity::class.java).apply {
                                        putExtra(EmulationActivity.EXTRA_PREVIEW_MODE, true)
                                        putExtra(EmulationActivity.EXTRA_GAME_TITLE, "The Warriors — Uji Kontrol")
                                        putExtra(EmulationActivity.EXTRA_AUDIO_MODE, settings.audioMode)
                                        putExtra(EmulationActivity.EXTRA_SHOW_FPS, settings.showFps)
                                        putExtra(EmulationActivity.EXTRA_VIRTUAL_PAD, true)
                                        putExtra(EmulationActivity.EXTRA_PAD_OPACITY, settings.padOpacity)
                                        putExtra(EmulationActivity.EXTRA_PAD_SCALE, settings.padScale)
                                        putExtra(EmulationActivity.EXTRA_HAPTIC, settings.hapticFeedback)
                                    }
                                    ctx.startActivity(intent)
                                }
                            )
                            1 -> GraphicsTab(
                                settings = settings,
                                deviceProfile = uiState.deviceProfile,
                                savesUsageKb = uiState.savesUsageKb,
                                onSave = viewModel::saveSettings,
                                onApplyPreset = viewModel::applyGraphicsPreset,
                                onAutoOptimize = viewModel::autoOptimizeForDevice,
                                onClearSaveStates = viewModel::clearAllSaveStates
                            )
                            2 -> DriversTab(
                                uiState = uiState,
                                activeDriver = settings.activeDriverName,
                                onImportDriver = { driverPicker.launch(arrayOf("*/*")) },
                                onSelectDriver = viewModel::selectDriver,
                                onDeleteDriver = viewModel::deleteDriver
                            )
                            3 -> GamepadTab(
                                connectedPads = uiState.connectedPads,
                                liveState = livePadState,
                                settings = settings,
                                onSave = viewModel::saveSettings
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarriorsTopHeader(
    connectedPadName: String?,
    gameCount: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AsphaltSurface.copy(alpha = 0.88f))
            .border(1.dp, WarriorsCrimsonBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_app_logo),
            contentDescription = stringResource(R.string.cd_app_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.5.dp, WarriorsCrimson, RoundedCornerShape(6.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarriorsCrimsonBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "ARM64 PSP • ${Build.MODEL}",
                style = MaterialTheme.typography.labelSmall,
                color = AshTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    label = if (gameCount > 0) "$gameCount ISO SIAP" else "LOCKED",
                    color = if (gameCount > 0) StatusSuccess else WarriorsAmber
                )
                StatusPill(
                    label = if (connectedPadName != null) "PAD AKTIF" else "TOUCH PAD",
                    color = if (connectedPadName != null) StatusSuccess else ConcreteTextMuted
                )
            }
        }
    }
}

@Composable
private fun WarriorsTabStrip(
    tabs: List<NavTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = SubwayObsidian.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CarbonOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) WarriorsCrimsonContainer else Color.Transparent)
                        .clickable { onSelect(index) }
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.title,
                            tint = if (selected) WarriorsCrimsonBright else ConcreteTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.title.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) BoneTextPrimary else ConcreteTextMuted,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(2.dp)
                            .background(if (selected) WarriorsCrimson else Color.Transparent)
                    )
                }
            }
        }
    }
}

private fun scanGamepads(): List<GamepadDeviceInfo> = buildList {
    for (id in InputDevice.getDeviceIds()) {
        val dev = InputDevice.getDevice(id) ?: continue
        val sources = dev.sources
        val isPad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        if (isPad && !dev.isVirtual) {
            add(
                GamepadDeviceInfo(
                    id = dev.id,
                    name = dev.name ?: "Bluetooth Gamepad",
                    vendorId = dev.vendorId,
                    productId = dev.productId
                )
            )
        }
    }
}
