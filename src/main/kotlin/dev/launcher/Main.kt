package dev.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.awt.Frame
import java.awt.Image
import java.awt.Taskbar
import java.awt.RenderingHints
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.util.concurrent.TimeUnit
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.imageio.ImageIO
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.writeText
import kotlin.math.roundToInt

private var BgDark by mutableStateOf(Color(0xFF0E1016))
private var SidebarBg by mutableStateOf(Color(0xFF131624))
private var PanelBg by mutableStateOf(Color(0xFF1A1D2E))
private var CardBg by mutableStateOf(Color(0xFF232840))
private var AccentPurple by mutableStateOf(Color(0xFFA855F7))
private var AccentPurpleDark by mutableStateOf(Color(0xFF7C3AED))
private var AccentPink by mutableStateOf(Color(0xFFE879F9))
private var TextDim by mutableStateOf(Color(0xFF9E9EB0))
private var TextPrimary by mutableStateOf(Color.White)
private val DangerRed = Color(0xFFEF5350)

// Settings modal palette — tinted to match the launcher theme
private var ModalBg by mutableStateOf(Color(0xFF1A1D2E))
private var ModalBg2 by mutableStateOf(Color(0xFF232840))
private var ModalBorder by mutableStateOf(Color(0xFF33364A))
private var ModalAccent by mutableStateOf(Color(0xFFA855F7))
private var ModalAccentDark by mutableStateOf(Color(0xFF7C3AED))
private var ModalPink by mutableStateOf(Color(0xFFE879F9))
private var ModalText by mutableStateOf(Color(0xFFE8E8E8))
private var ModalDim by mutableStateOf(Color(0xFF9E9EB0))

private fun applyTheme(theme: String) {
    when (theme) {
        "light" -> {
            BgDark = Color(0xFFF2F3F7)
            SidebarBg = Color(0xFFFFFFFF)
            PanelBg = Color(0xFFFFFFFF)
            CardBg = Color(0xFFE9EBF2)
            AccentPurple = Color(0xFF7C3AED)
            AccentPurpleDark = Color(0xFF6D28D9)
            AccentPink = Color(0xFFA855F7)
            TextDim = Color(0xFF5B5F6E)
            TextPrimary = Color(0xFF1A1D2E)
            ModalBg = Color(0xFFF2F3F7)
            ModalBg2 = Color(0xFFE9EBF2)
            ModalBorder = Color(0xFFD3D6E0)
            ModalAccent = Color(0xFF7C3AED)
            ModalAccentDark = Color(0xFF6D28D9)
            ModalPink = Color(0xFFA855F7)
            ModalText = Color(0xFF1A1D2E)
            ModalDim = Color(0xFF5B5F6E)
        }
        "oled" -> {
            BgDark = Color(0xFF000000)
            SidebarBg = Color(0xFF0A0A0C)
            PanelBg = Color(0xFF0E0E10)
            CardBg = Color(0xFF17171A)
            AccentPurple = Color(0xFFA855F7)
            AccentPurpleDark = Color(0xFF7C3AED)
            AccentPink = Color(0xFFE879F9)
            TextDim = Color(0xFF9E9EB0)
            TextPrimary = Color.White
            ModalBg = Color(0xFF000000)
            ModalBg2 = Color(0xFF0E0E10)
            ModalBorder = Color(0xFF292B34)
            ModalAccent = Color(0xFFA855F7)
            ModalAccentDark = Color(0xFF7C3AED)
            ModalPink = Color(0xFFE879F9)
            ModalText = Color(0xFFE8E8E8)
            ModalDim = Color(0xFF9E9EB0)
        }
        else -> {
            BgDark = Color(0xFF0E1016)
            SidebarBg = Color(0xFF131624)
            PanelBg = Color(0xFF1A1D2E)
            CardBg = Color(0xFF232840)
            AccentPurple = Color(0xFFA855F7)
            AccentPurpleDark = Color(0xFF7C3AED)
            AccentPink = Color(0xFFE879F9)
            TextDim = Color(0xFF9E9EB0)
            TextPrimary = Color.White
            ModalBg = Color(0xFF1A1D2E)
            ModalBg2 = Color(0xFF232840)
            ModalBorder = Color(0xFF33364A)
            ModalAccent = Color(0xFFA855F7)
            ModalAccentDark = Color(0xFF7C3AED)
            ModalPink = Color(0xFFE879F9)
            ModalText = Color(0xFFE8E8E8)
            ModalDim = Color(0xFF9E9EB0)
        }
    }
}

private enum class Page { PLAY, VERSIONS, MODS, CONSOLE, SETTINGS, INSTANCE, PROFILE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf(Page.PLAY) }
    var nickname by remember { mutableStateOf("") }
    var versions by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedVersion by remember { mutableStateOf<String?>(null) }
    var manifestError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var account by remember { mutableStateOf<McAccount?>(null) }
    var signingIn by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(Settings()) }
    var instances by remember { mutableStateOf<List<Instance>>(emptyList()) }
    var selectedInstance by remember { mutableStateOf<Instance?>(null) }
    var showNameDialog by remember { mutableStateOf(false) }
    var instanceFormOpen by remember { mutableStateOf(false) }
    var instancesOpen by remember { mutableStateOf(false) }
    var showScreenshots by remember { mutableStateOf(false) }
    var rightPanelOpen by remember { mutableStateOf(true) }
    val logs = remember { mutableStateListOf<String>() }
    val listState = rememberLazyListState()
    val skinOwner = account?.username ?: nickname.ifBlank { "Player" }

    LaunchedEffect(skinOwner) {
        SkinStateStore.publish(skinOwner, null)
        val savedSkin = withContext(Dispatchers.IO) { SkinStateStore.load(skinOwner) }
        SkinStateStore.publish(skinOwner, savedSkin)
    }

    fun log(msg: String) {
        logs.add(msg)
        while (logs.size > 500) logs.removeAt(0)
    }

    fun startMicrosoftSignIn() {
        if (signingIn) return
        signingIn = true
        scope.launch {
            try {
                log("Starting Microsoft sign-in…")
                val signedInAccount = MicrosoftAuth.login { code, uri ->
                    scope.launch(Dispatchers.Main) {
                        log("==================================================")
                        log("GO TO: $uri")
                        log("ENTER CODE: $code")
                        log("==================================================")
                    }
                    runCatching { Desktop.getDesktop().browse(URI(uri)) }
                }
                MicrosoftAuth.addOrReplace(MicrosoftAuth.loadAccounts(), signedInAccount)
                account = signedInAccount
                log("Signed in as ${signedInAccount.username}")
            } catch (e: Exception) {
                log("Sign-in failed: ${e.message}")
            } finally {
                signingIn = false
            }
        }
    }

    /** Apply side-effects for settings that changed between [prev] and [next]. */
    fun applySettingSideEffects(prev: Settings, next: Settings) {
        if (next.language != prev.language) I18n.set(next.language)
        Telemetry.setEnabled(next.telemetry)
        if (next.discordRichPresence != prev.discordRichPresence) {
            if (next.discordRichPresence) DiscordRpc.update("In the launcher") else DiscordRpc.stop()
        }
        if (next.hideRightSidebar != prev.hideRightSidebar) rightPanelOpen = !next.hideRightSidebar
        if (next.syncGameOptions != prev.syncGameOptions ||
            next.syncMultiplayer != prev.syncMultiplayer ||
            next.syncResourcePacks != prev.syncResourcePacks ||
            next.syncCommandHistory != prev.syncCommandHistory ||
            next.syncHotbars != prev.syncHotbars
        ) {
            scope.launch(Dispatchers.IO) { InstanceSync.syncAll(next) }
        }
    }

    var lastSettingsMtime by remember { mutableStateOf(-1L) }
    var lastInstancesMtime by remember { mutableStateOf(-1L) }

    fun settingsMtime(): Long = runCatching {
        Files.getLastModifiedTime(Launcher.gameDir.resolve("settings.json")).toMillis()
    }.getOrDefault(-1L)

    fun instancesMtime(): Long = runCatching {
        Files.getLastModifiedTime(Launcher.gameDir.resolve("instances.json")).toMillis()
    }.getOrDefault(-1L)

    fun updateSettings(block: Settings.() -> Unit) {
        val prev = settings
        settings = SettingsStore.update(block)
        lastSettingsMtime = settingsMtime()
        applySettingSideEffects(prev, settings)
    }

    // Hot-reload: pick up EXTERNAL settings.json / instances.json edits.
    // Guarded by file mtime so our own saves can't race a stale read and
    // revert in-flight UI changes.
    LaunchedEffect(Unit) {
        lastSettingsMtime = settingsMtime()
        lastInstancesMtime = instancesMtime()
        while (true) {
            kotlinx.coroutines.delay(1000)
            val m = withContext(Dispatchers.IO) { settingsMtime() }
            if (m != lastSettingsMtime) {
                lastSettingsMtime = m
                val disk = withContext(Dispatchers.IO) { SettingsStore.load() }
                if (disk != settings) {
                    val prev = settings
                    settings = disk
                    applySettingSideEffects(prev, disk)
                    log("Settings reloaded from disk")
                }
            }
            val im = withContext(Dispatchers.IO) { instancesMtime() }
            if (im != lastInstancesMtime) {
                lastInstancesMtime = im
                val diskInstances = withContext(Dispatchers.IO) { Instances.load() }
                if (diskInstances != instances) instances = diskInstances
            }
        }
    }

    val sysDark = isSystemInDarkTheme()
    LaunchedEffect(settings.theme, sysDark) {
        val effectiveTheme = when (settings.theme) {
            "system" -> if (sysDark) "dark" else "light"
            else -> settings.theme
        }
        applyTheme(effectiveTheme)
        val captionColor = toDwmColorRef(BgDark)
        val textColor = toDwmColorRef(TextPrimary)
        withContext(Dispatchers.IO) {
            applyWindowsTitleBarTheme(
                dark = effectiveTheme != "light",
                captionColor = captionColor,
                textColor = textColor,
            )
        }
    }
    LaunchedEffect(Unit) {
        settings = SettingsStore.load()
        I18n.set(settings.language)
        DiscordRpc.update("In the launcher")
        nickname = settings.nickname
        account = MicrosoftAuth.loadAccounts().firstOrNull()
        instances = Instances.load()
        if (nickname.isBlank() && account == null) showNameDialog = true
        try {
            val m = Mojang.fetchManifest()
            versions = m.versions.filter { it.type == "release" }.map { it.id }
            selectedVersion = m.latest.release
            log("Loaded ${versions.size} releases. Latest: ${m.latest.release}")
        } catch (e: Exception) {
            manifestError = e.message
            log("Failed to fetch versions: ${e.message}")
        }
    }

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) listState.animateScrollToItem(logs.size - 1)
    }
    LaunchedEffect(settings.hideRightSidebar) {
        rightPanelOpen = !settings.hideRightSidebar
    }

    MaterialTheme(colorScheme = darkColorScheme(background = BgDark, surface = PanelBg)) {
        Surface(modifier = Modifier.fillMaxSize().background(BgDark)) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (page == Page.SETTINGS && settings.advancedRendering) Modifier.blur(18.dp)
                        else Modifier,
                    ),
            ) {
                // ---------- Sidebar ----------
                Column(
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .background(SidebarBg)
                        .padding(vertical = 20.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AppLogo(56.dp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { page = Page.PROFILE }
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val uid = account?.uuid ?: Launcher.offlineUuid(nickname.ifBlank { "Player" })
                        val activeSkin = SkinStateStore.activeSkin.takeIf { SkinStateStore.activeOwner == skinOwner }
                        if (activeSkin != null) MinecraftHead(activeSkin, 36.dp)
                        else ModIcon("https://crafatar.com/avatars/$uid?size=64&overlay", 36.dp)
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(
                                account?.username ?: nickname.ifBlank { "Player" },
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.width(36.dp))
                    }
                    Spacer(Modifier.height(24.dp))
                    val navScrollState = rememberScrollState()
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            Modifier.fillMaxSize().verticalScroll(navScrollState).padding(bottom = 12.dp),
                        ) {
                            NavItem(I18n.tr("nav.play"), page == Page.PLAY) { page = Page.PLAY; instanceFormOpen = false }
                            InstancesNav(
                                instances = instances,
                                selected = selectedInstance,
                                expanded = instancesOpen || settings.quickInstances,
                                onToggle = { instancesOpen = !instancesOpen },
                                onSelect = { selectedInstance = it; page = Page.PLAY },
                                onOpenPage = { page = Page.INSTANCE; instanceFormOpen = false },
                            )
                            NavItem(I18n.tr("nav.versions"), page == Page.VERSIONS) { page = Page.VERSIONS }
                            NavItem(I18n.tr("nav.console"), page == Page.CONSOLE) { page = Page.CONSOLE }
                            if (settings.showAllScreenshots) {
                                NavItem(I18n.tr("nav.screenshots"), showScreenshots) { showScreenshots = true }
                            }
                        }
                        if (navScrollState.maxValue > 0) {
                            Canvas(
                                Modifier.align(Alignment.CenterEnd).width(5.dp).fillMaxHeight().padding(vertical = 3.dp),
                            ) {
                                val viewportHeight = size.height
                                val fraction = viewportHeight / (viewportHeight + navScrollState.maxValue).coerceAtLeast(1f)
                                val thumbHeight = (viewportHeight * fraction).coerceAtLeast(24.dp.toPx()).coerceAtMost(viewportHeight)
                                val thumbTravel = (viewportHeight - thumbHeight).coerceAtLeast(0f)
                                val scrollProgress = navScrollState.value.toFloat() / navScrollState.maxValue.coerceAtLeast(1)
                                drawRoundRect(
                                    color = TextDim.copy(alpha = 0.42f),
                                    topLeft = androidx.compose.ui.geometry.Offset(0f, thumbTravel * scrollProgress),
                                    size = androidx.compose.ui.geometry.Size(size.width, thumbHeight),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width / 2f),
                                )
                            }
                        }
                    }
                    NavItem(I18n.tr("nav.settings"), page == Page.SETTINGS) { page = Page.SETTINGS }
                    Text(
                        "v0.1.0",
                        color = TextDim,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(20.dp),
                    )
                }

                // ---------- Main ----------
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Crossfade(
                            targetState = page,
                            animationSpec = tween(180),
                            label = "launcher-page-transition",
                        ) { targetPage ->
                        when (targetPage) {
                            Page.PLAY -> PlayPage(
                                account = account,
                                nickname = nickname,
                                onNickname = { nickname = it },
                                versions = versions,
                                selectedVersion = selectedVersion,
                                onSelectVersion = { selectedVersion = it },
                                manifestError = manifestError,
                                busy = busy,
                                signingIn = signingIn,
                                onPlay = {
                                    val ver = selectedVersion
                                    val acc = account
                                    val inst = selectedInstance
                                    if (busy) return@PlayPage
                                    if (inst == null && ((acc == null && nickname.isBlank()) || ver == null)) return@PlayPage
                                    busy = true
                                    scope.launch {
                                        try {
                                            val prepared = withContext(Dispatchers.IO) {
                                                if (inst != null) {
                                                    log("Instance: ${inst.name} (${inst.loader} ${inst.versionId})")
                                                    Launcher.prepareInstance(inst) { msg ->
                                                        scope.launch(Dispatchers.Main) { log(msg) }
                                                    }
                                                } else {
                                                    log("=== Launching ${ver} ===")
                                                    Launcher.prepare(ver!!) { msg ->
                                                        scope.launch(Dispatchers.Main) { log(msg) }
                                                    }
                                                }
                                            }
                                            val auth = withContext(Dispatchers.IO) {
                                                if (acc != null) {
                                                    var a = acc
                                                    if (a.expiresAt < System.currentTimeMillis() / 1000) {
                                                        log("Refreshing Microsoft token…")
                                                        a = MicrosoftAuth.refresh(a)
                                                        MicrosoftAuth.addOrReplace(MicrosoftAuth.loadAccounts(), a)
                                                        account = a
                                                    }
                                                    log("Auth: Microsoft account ${a.username}")
                                                    Launcher.MsaAuth(a)
                                                } else {
                                                    log("Auth: offline as ${nickname.trim()}")
                                                    Launcher.OfflineAuth(nickname.trim())
                                                }
                                            }
                                            log("Starting game…")
                                            withContext(Dispatchers.IO) {
                                                inst?.let { InstanceSync.beforeLaunch(it, settings) }
                                            }
                                            val launchStart = System.currentTimeMillis()
                                            val process = withContext(Dispatchers.IO) { Launcher.launch(prepared, auth) }
                                            log("Game started (pid ${process.pid()})")
                                            DiscordRpc.update("Playing Minecraft ${prepared.versionId}")
                                            if (settings.minimizeOnLaunch) {
                                                scope.launch { minimizeLauncherWindow() }
                                            }
                                            launch(Dispatchers.IO) {
                                                BufferedReader(InputStreamReader(process.inputStream)).useLines { lines ->
                                                    val pending = ArrayDeque<String>()
                                                    fun flushPending() {
                                                        if (pending.isEmpty()) return
                                                        val chunk = pending.toList()
                                                        pending.clear()
                                                        scope.launch(Dispatchers.Main) { chunk.forEach { log(it) } }
                                                    }
                                                    lines.forEach { line ->
                                                        pending.addLast(line.take(300))
                                                        if (pending.size >= 100) flushPending()
                                                    }
                                                    flushPending()
                                                }
                                                val code = process.waitFor()
                                                scope.launch(Dispatchers.Main) {
                                                    log("Game exited with code $code")
                                                    if (SettingsStore.snapshot().refocusOnClose) refocusLauncherWindow()
                                                    DiscordRpc.update("In the launcher")
                                                    inst?.let { i ->
                                                        val played = (System.currentTimeMillis() - launchStart) / 1000
                                                        withContext(Dispatchers.IO) {
                                                            val list = Instances.load()
                                                            list.firstOrNull { it.id == i.id }?.let {
                                                                it.playSeconds += played
                                                                Instances.save(list)
                                                            }
                                                        }
                                                        instances = Instances.load()
                                                    }
                                                    if (inst != null) {
                                                        withContext(Dispatchers.IO) { InstanceSync.afterExit(inst, SettingsStore.snapshot()) }
                                                    }
                                                }
                                            }
                                        } catch (e: Exception) {
                                            log("ERROR: ${e.message}")
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                onSignIn = { startMicrosoftSignIn() },
                                onSignOut = {
                                    val acc = account ?: return@PlayPage
                                    MicrosoftAuth.remove(MicrosoftAuth.loadAccounts(), acc)
                                    account = null
                                    log("Signed out ${acc.username}")
                                },
                                instances = instances,
                                selectedInstance = selectedInstance,
                                onSelectInstance = { selectedInstance = it },
                                onOpenMods = { page = Page.MODS },
                            )
                            Page.VERSIONS -> VersionsPage(
                                versions = versions,
                                selectedVersion = selectedVersion,
                                onSelect = { selectedVersion = it; page = Page.PLAY },
                            )
                            Page.MODS -> ModsPage(
                                instance = selectedInstance,
                                gameVersion = selectedInstance?.versionId ?: selectedVersion,
                                modsDir = selectedInstance?.let { Instances.gameDir(it).resolve("mods") }
                                    ?: Launcher.gameDir.resolve("mods"),
                                alwaysInspect = settings.alwaysShowInspect,
                                onBack = { page = Page.PLAY },
                                log = { msg -> scope.launch(Dispatchers.Main) { log(msg) } },
                            )
                            Page.CONSOLE -> ConsolePage(logs, listState)
                            Page.PROFILE -> ProfilePage(
                                displayName = account?.username ?: nickname.ifBlank { "Player" },
                                uuid = account?.uuid ?: Launcher.offlineUuid(nickname.ifBlank { "Player" }),
                                isMsa = account != null,
                            )
                            Page.INSTANCE -> {
                                if (instanceFormOpen) {
                                    InstancePage(
                                        versions = versions,
                                        onCreate = { inst ->
                                            val list = Instances.load()
                                            list.add(inst)
                                            Instances.save(list)
                                            instances = list
                                            selectedInstance = inst
                                            instanceFormOpen = false
                                            page = Page.PLAY
                                            log("Created instance ${inst.name} (${inst.loader} ${inst.versionId})")
                                        },
                                        onCancel = { instanceFormOpen = false },
                                    )
                                } else {
                                    InstancesPage(
                                        instances = instances,
                                        selectedInstance = selectedInstance,
                                        compact = settings.compactMode,
                                        showPlayTime = settings.showPlayTime,
                                        showWorldsTab = settings.showWorldsTab,
                                        showFilesTab = settings.showFilesTab,
                                        showScreenshotsTab = settings.showScreenshotsTab,
                                        onSelect = { selectedInstance = it; page = Page.PLAY },
                                        onPlayInstance = { selectedInstance = it; page = Page.PLAY },
                                        onBrowseMods = { selectedInstance = it; page = Page.MODS },
                                        logs = logs,
                                        onCreate = { instanceFormOpen = true },
                                        onDelete = { inst ->
                                            val list = Instances.load().toMutableList()
                                            list.removeAll { it.id == inst.id }
                                            Instances.save(list)
                                            instances = list
                                            if (selectedInstance?.id == inst.id) selectedInstance = null
                                            log("Deleted instance ${inst.name}")
                                        },
                                    )
                                }
                            }
                            Page.SETTINGS -> {}
                        }
                        }
                    }
                }

                // ---------- Right sidebar ----------
                if (rightPanelOpen) {
                    RightPanel(
                        instance = selectedInstance,
                        showPlayTime = settings.showPlayTime,
                        onClose = { rightPanelOpen = false },
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxHeight()
                            .background(SidebarBg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "◀",
                            color = TextDim,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { rightPanelOpen = true }
                                .padding(8.dp),
                        )
                    }
                }
            }

            // ---------- Dialogs ----------
            AnimatedVisibility(
                visible = page == Page.SETTINGS,
                enter = fadeIn(tween(150)) + scaleIn(
                    initialScale = 0.97f,
                    animationSpec = spring(dampingRatio = 0.82f),
                ),
                exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.985f, animationSpec = tween(110)),
            ) {
                SettingsModal(
                    settings = settings,
                    accountName = account?.username,
                    isMsa = account != null,
                    onUpdate = { block -> updateSettings(block) },
                    onClose = { page = Page.PLAY },
                    onSignOut = {
                        val accs = MicrosoftAuth.loadAccounts()
                        account?.let { MicrosoftAuth.remove(accs, it) }
                        MicrosoftAuth.saveAccounts(accs)
                        account = null
                        log("Signed out")
                    },
                    onSignIn = { startMicrosoftSignIn() },
                    onReset = {
                        val prev = settings
                        settings = Settings()
                        SettingsStore.save(settings)
                        applySettingSideEffects(prev, settings)
                        lastSettingsMtime = settingsMtime()
                        log("Settings reset to defaults")
                    },
                    onExport = {
                        runCatching {
                            val dest = Launcher.gameDir.resolve("exported-settings.json")
                            SettingsStore.exportTo(dest)
                            log("Settings exported to $dest")
                        }
                    },
                    onImport = {
                        runCatching {
                            val fc = javax.swing.JFileChooser().apply {
                                dialogTitle = "Import settings"
                                fileFilter = javax.swing.filechooser.FileNameExtensionFilter("Settings JSON", "json")
                            }
                            if (fc.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                                if (SettingsStore.importFrom(fc.selectedFile.toPath())) {
                                    val prev = settings
                                    settings = SettingsStore.load()
                                    applySettingSideEffects(prev, settings)
                                    lastSettingsMtime = settingsMtime()
                                    log("Settings imported")
                                } else {
                                    log("Settings import failed: invalid file")
                                }
                            }
                        }
                    },
                )
            }
            if (showScreenshots) {
                ScreenshotsDialog(onClose = { showScreenshots = false })
            }
            if (showNameDialog) {
                NameDialog(
                    initial = nickname,
                    onSave = { name ->
                        nickname = name
                        settings = settings.copy(nickname = name)
                        SettingsStore.save(settings)
                        showNameDialog = false
                        log("Username set: $name")
                    },
                )
            }
        }
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val selection by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 500f),
        label = "nav-selection-$label",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) Color.White else TextDim,
        animationSpec = tween(140),
        label = "nav-label-$label",
    )
    Text(
        label,
        color = labelColor,
        fontSize = 14.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        AccentPurple.copy(alpha = selection),
                        AccentPink.copy(alpha = selection),
                    ),
                ),
                RoundedCornerShape(50),
            )
            .graphicsLayer {
                val scale = 0.985f + selection * 0.015f
                scaleX = scale
                scaleY = scale
            }
            .padding(horizontal = 20.dp, vertical = 10.dp),
    )
}

@Composable
private fun InstancesNav(
    instances: List<Instance>,
    selected: Instance?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (Instance) -> Unit,
    onOpenPage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f))
            .clip(if (expanded) RoundedCornerShape(24) else RoundedCornerShape(50))
            .background(PanelBg, if (expanded) RoundedCornerShape(24) else RoundedCornerShape(50))
            .clickable(onClick = onToggle)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Instances",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (instances.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${instances.size}",
                        color = AccentPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(CardBg, RoundedCornerShape(50))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                if (expanded) "▾" else "▸",
                color = TextDim,
                fontSize = 12.sp,
            )
        }
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            instances.forEach { inst ->
                val isSel = inst.id == selected?.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isSel) AccentPurpleDark else Color.Transparent, RoundedCornerShape(14))
                        .clickable { onSelect(inst) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isSel) AccentPurple else TextDim, RoundedCornerShape(50)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            inst.name,
                            color = if (isSel) Color.White else TextDim,
                            fontSize = 13.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                        )
                        Text("${inst.loader} · ${inst.versionId}", color = TextDim, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            if (instances.isEmpty()) {
                Text(I18n.tr("No instances yet"), color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp, horizontal = 10.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.08f)),
            )
            Text(
                I18n.tr("Manage instances →"),
                color = AccentPurple,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onOpenPage)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun RightPanel(instance: Instance?, showPlayTime: Boolean, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .width(210.dp)
            .fillMaxHeight()
            .background(SidebarBg)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Details"), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(
                "▶",
                color = TextDim,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClose)
                    .padding(6.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        if (instance == null) {
            Text(I18n.tr("Select an instance to see details."), color = TextDim, fontSize = 11.sp)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, RoundedCornerShape(10.dp))
                    .padding(12.dp),
            ) {
                Text(instance.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Minecraft ${instance.versionId}", color = TextDim, fontSize = 11.sp)
                Text("${I18n.tr("Loader")}: ${instance.loader}${instance.loaderVersion?.let { " $it" } ?: ""}", color = TextDim, fontSize = 11.sp)
                if (showPlayTime && instance.playSeconds > 0) {
                    Text("${I18n.tr("Playtime: ")}${fmtPlay(instance.playSeconds)}", color = AccentPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    I18n.tr("OPEN FOLDER"),
                    color = AccentPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AccentPurpleDark)
                        .clickable { runCatching { Desktop.getDesktop().open(Instances.gameDir(instance).toFile()) } }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/** Dialog showing screenshots from every instance + the quick-play dir. */
@Composable
private fun ScreenshotsDialog(onClose: () -> Unit) {
    var shots by remember { mutableStateOf<List<Path>>(emptyList()) }
    LaunchedEffect(Unit) {
        shots = withContext(Dispatchers.IO) {
            val dirs = Instances.load().map { Instances.gameDir(it).resolve("screenshots") } +
                listOf(Launcher.gameDir.resolve("screenshots"))
            dirs.flatMap { d ->
                runCatching {
                    if (d.isDirectory()) Files.list(d).use { it.toList() } else emptyList()
                }.getOrDefault(emptyList())
            }.filter { it.fileName.toString().endsWith(".png", true) }
                .sortedByDescending { Files.getLastModifiedTime(it).toMillis() }
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = PanelBg,
        title = { Text(I18n.tr("Screenshots"), color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.width(560.dp).height(400.dp)) {
                if (shots.isEmpty()) {
                    Text(I18n.tr("No screenshots yet — take one in-game with F2."), color = TextDim, fontSize = 12.sp)
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(110.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(shots.take(120)) { p ->
                            ScreenshotThumb(p)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(I18n.tr("Close"), color = AccentPurple) }
        },
    )
}

@Composable
private fun ScreenshotThumb(path: Path) {
    var bmp by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                org.jetbrains.skia.Image.makeFromEncoded(Files.readAllBytes(path)).toComposeImageBitmap()
            }.getOrNull()
        }
    }
    val img = bmp
    Box(
        modifier = Modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(6.dp))
            .background(CardBg)
            .clickable { runCatching { Desktop.getDesktop().open(path.toFile()) } },
        contentAlignment = Alignment.Center,
    ) {
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = path.fileName.toString(),
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            )
        } else {
            Text(path.fileName.toString().take(8), color = TextDim, fontSize = 9.sp)
        }
    }
}

@Composable
private fun PlayPage(
    account: McAccount?,
    nickname: String,
    onNickname: (String) -> Unit,
    versions: List<String>,
    selectedVersion: String?,
    onSelectVersion: (String) -> Unit,
    manifestError: String?,
    busy: Boolean,
    signingIn: Boolean,
    onPlay: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    instances: List<Instance>,
    selectedInstance: Instance?,
    onSelectInstance: (Instance?) -> Unit,
    onOpenMods: () -> Unit,
) {
    var versionDropdownOpen by remember { mutableStateOf(false) }
    var instanceDropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppLogo(96.dp)
        Spacer(Modifier.height(16.dp))
        Text("SEYRIX MC LAUNCHER", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(I18n.tr("offline edition"), color = AccentPurple, fontSize = 13.sp)
        Spacer(Modifier.height(36.dp))

        Column(
            modifier = Modifier
                .width(420.dp)
                .background(CardBg, RoundedCornerShape(10.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Account
            if (account != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(I18n.tr("Microsoft account"), color = TextDim, fontSize = 11.sp)
                        Text(account.username, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        I18n.tr("SIGN OUT"),
                        color = DangerRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onSignOut).padding(4.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { onNickname(it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(16)) },
                        label = { Text(I18n.tr("Nickname")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        if (signingIn) I18n.tr("Waiting for browser sign-in…") else I18n.tr("Have a Minecraft account? Sign in for online servers"),
                        color = TextDim,
                        fontSize = 11.sp,
                    )
                }
            }

            // Instance picker
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { instanceDropdownOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            selectedInstance?.let { "${it.name} · ${it.loader} ${it.versionId}" } ?: I18n.tr("Quick play (no instance)"),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                    }
                    DropdownMenu(expanded = instanceDropdownOpen, onDismissRequest = { instanceDropdownOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(I18n.tr("Quick play (no instance)")) },
                            onClick = { onSelectInstance(null); instanceDropdownOpen = false },
                        )
                        instances.forEach { inst ->
                            DropdownMenuItem(
                                text = { Text("${inst.name} · ${inst.loader} ${inst.versionId}") },
                                onClick = { onSelectInstance(inst); instanceDropdownOpen = false },
                            )
                        }
                    }
                }
                OutlinedButton(onClick = onOpenMods) { Text(I18n.tr("MODS")) }
            }

            // Version picker (only for quick play)
            if (selectedInstance == null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { versionDropdownOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(selectedVersion ?: I18n.tr("Select version"), color = TextPrimary)
                    }
                    DropdownMenu(expanded = versionDropdownOpen, onDismissRequest = { versionDropdownOpen = false }) {
                        versions.take(60).forEach { v ->
                            DropdownMenuItem(text = { Text(v) }, onClick = { onSelectVersion(v); versionDropdownOpen = false })
                        }
                        if (versions.size > 60) {
                            DropdownMenuItem(text = { Text("${I18n.tr("…and")} ${versions.size - 60} ${I18n.tr("older")}") }, onClick = {})
                        }
                    }
                }
            }

            if (manifestError != null) {
                Text("${I18n.tr("Version fetch failed: ")}$manifestError", color = DangerRed, fontSize = 12.sp)
            }

            // Sign in / Play buttons
            if (account == null) {
                OutlinedButton(onClick = onSignIn, enabled = !signingIn, modifier = Modifier.fillMaxWidth()) {
                    Text(if (signingIn) I18n.tr("WAITING FOR BROWSER…") else I18n.tr("SIGN IN WITH MICROSOFT"))
                }
            }

            Button(
                onClick = onPlay,
                enabled = !busy && (selectedInstance != null || ((account != null || nickname.isNotBlank()) && selectedVersion != null)),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(54.dp),
            ) {
                Text(
                    if (busy) I18n.tr("WORKING…") else I18n.tr("PLAY"),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VersionsPage(
    versions: List<String>,
    selectedVersion: String?,
    onSelect: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(I18n.tr("Versions"), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("${versions.size} ${I18n.tr("releases — click to play")}", color = TextDim, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(140.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(versions) { v ->
                val selected = v == selectedVersion
                Column(
                    modifier = Modifier
                        .background(if (selected) AccentPurpleDark else CardBg, RoundedCornerShape(8.dp))
                        .border(1.dp, if (selected) AccentPurple else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { onSelect(v) }
                        .padding(12.dp),
                ) {
                    Text(v, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (selected) Text(I18n.tr("selected"), color = AccentPurple, fontSize = 10.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModsPage(instance: Instance?, gameVersion: String?, modsDir: Path, alwaysInspect: Boolean, onBack: () -> Unit, log: (String) -> Unit) {
    val inst = instance
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("mod") }
    var loaderChoice by remember { mutableStateOf(inst?.loader) }
    var sort by remember { mutableStateOf("relevance") }
    var pageSize by remember { mutableStateOf(20) }
    var page by remember { mutableStateOf(0) }
    var results by remember { mutableStateOf<List<Modrinth.Hit>>(emptyList()) }
    var totalHits by remember { mutableStateOf(0) }
    var searching by remember { mutableStateOf(false) }
    var searchGeneration by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var installing by remember { mutableStateOf<Set<String>>(mutableSetOf()) }
    var activeJobs by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var selected by remember { mutableStateOf<Modrinth.Hit?>(null) }
    var showInstalled by remember { mutableStateOf(false) }
    var hideInstalled by remember { mutableStateOf(false) }
    var versionLocked by remember { mutableStateOf(true) }
    var loaderLocked by remember { mutableStateOf(inst?.loader != null) }
    var sideOpen by remember { mutableStateOf(true) }

    var installed by remember { mutableStateOf<List<Path>>(emptyList()) }
    var installedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val effVersion = if (versionLocked) gameVersion else null
    val effLoader = if (loaderLocked) inst?.loader else loaderChoice

    fun loadInstalledIds(): Set<String> = runCatching {
        Files.readAllLines(modsDir.resolve(".seyrix-installed.txt"))
            .map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }.getOrDefault(emptySet())

    fun refreshInstalled() {
        installed = if (modsDir.exists()) {
            Files.list(modsDir).use { s -> s.toList().filter { it.fileName.toString().endsWith(".jar") }.sortedBy { it.fileName.toString() } }
        } else emptyList()
        installedIds = loadInstalledIds()
    }
    fun markInstalled(id: String) {
        installedIds = installedIds + id
        runCatching {
            Files.createDirectories(modsDir)
            Files.write(modsDir.resolve(".seyrix-installed.txt"), installedIds.toList())
        }
    }
    LaunchedEffect(modsDir) { refreshInstalled() }

    fun doSearch() {
        val generation = searchGeneration + 1
        searchGeneration = generation
        searching = true
        error = null
        scope.launch(Dispatchers.IO) {
            try {
                val r = Modrinth.search(query, category, effVersion, effLoader, sort, pageSize, page * pageSize)
                if (searchGeneration == generation) {
                    results = r.hits
                    totalHits = r.total_hits
                }
            } catch (e: Exception) {
                if (searchGeneration == generation) error = e.message
            } finally {
                if (searchGeneration == generation) searching = false
            }
        }
    }

    // auto-search whenever filters/page change
    LaunchedEffect(effVersion, effLoader, category, sort, pageSize, page) { doSearch() }

    var skipInitialQuerySearch by remember { mutableStateOf(true) }
    LaunchedEffect(query) {
        if (skipInitialQuerySearch) {
            skipInitialQuerySearch = false
            return@LaunchedEffect
        }
        delay(350)
        if (page != 0) page = 0 else doSearch()
    }

    fun install(hit: Modrinth.Hit) {
        installing = installing + hit.project_id
        scope.launch(Dispatchers.IO) {
            try {
                val versions = Modrinth.versions(hit.project_id, effVersion, effLoader)
                val v = versions.firstOrNull()
                    ?: throw RuntimeException("No compatible version found")
                val file = v.files.firstOrNull { it.primary } ?: v.files.first()
                Files.createDirectories(modsDir)
                val dest = modsDir.resolve(file.filename)
                activeJobs = activeJobs + (hit.project_id to "${hit.title} ${v.name} → ${dest.fileName} (${file.size / 1024} KB)")
                log("Downloading ${hit.title} ${v.name}…")
                Modrinth.downloadFile(file, dest)
                log("Installed ${hit.title} → ${dest.fileName}")
                markInstalled(hit.project_id)
                refreshInstalled()
            } catch (e: Exception) {
                log("Install failed for ${hit.title}: ${e.message}")
            } finally {
                installing = installing - hit.project_id
                activeJobs = activeJobs - hit.project_id
            }
        }
    }

    val sel = selected
    if (sel != null) {
        ProjectDetail(
            hit = sel,
            gameVersion = effVersion,
            loader = effLoader,
            modsDir = modsDir,
            log = log,
            onBack = { selected = null },
            onInstalled = { refreshInstalled() },
        )
        return
    }

    val crumbName = inst?.name ?: I18n.tr("Quick play")
    val crumbVersion = inst?.versionId ?: gameVersion
    val instLoader = inst?.loader?.takeIf { it != "vanilla" }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 16.dp)) {
        // ---------- breadcrumb ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ChevronLeft, null, tint = TextDim, modifier = Modifier.size(18.dp))
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2A2D31)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF4A4F55), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("$crumbName", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("  >  ", color = TextDim, fontSize = 14.sp)
            Text(I18n.tr("Discover mods"), color = TextDim, fontSize = 14.sp)
        }

        Spacer(Modifier.height(14.dp))

        // ---------- instance header ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.horizontalGradient(listOf(AccentPurpleDark, AccentPink.copy(alpha = 0.6f))))
                    .border(1.dp, ModalBorder, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text((instLoader ?: "M").take(1).uppercase(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(crumbName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(I18n.tr("Installing content"), color = TextDim, fontSize = 11.sp)
                    Text("  •  ", color = TextDim, fontSize = 11.sp)
                    Icon(Icons.Filled.SportsEsports, null, tint = TextDim, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Minecraft ${crumbVersion ?: "?"}", color = TextDim, fontSize = 11.sp)
                    if (instLoader != null) {
                        Text("  •  ", color = TextDim, fontSize = 11.sp)
                        Icon(Icons.Filled.Extension, null, tint = TextDim, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(instLoader.replaceFirstChar { it.uppercase() }, color = TextDim, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            // installed toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (showInstalled) Color(0xFF1B4D32) else Color(0xFF2A2D31))
                    .clickable { showInstalled = !showInstalled }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    "${I18n.tr("Installed")} (${installed.size})",
                    color = if (showInstalled) Color(0xFF1BD96A) else TextDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (!sideOpen) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2A2D31))
                        .clickable { sideOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Tune, null, tint = TextDim, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // ---------- main column ----------
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // category pills
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        I18n.tr("Mods") to "mod",
                        I18n.tr("Resource Packs") to "resourcepack",
                        I18n.tr("Data Packs") to "datapack",
                        I18n.tr("Shaders") to "shader",
                    ).forEach { (label, key) ->
                        val selCat = category == key
                        Text(
                            label,
                            color = if (selCat) Color(0xFF1BD96A) else TextDim,
                            fontSize = 12.sp,
                            fontWeight = if (selCat) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selCat) Color(0xFF1B4D32) else Color(0xFF2A2D31))
                                .clickable { category = key; page = 0 }
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // search + sort + view
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(I18n.tr("Search mods..."), color = TextDim, fontSize = 13.sp) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextDim, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f),
                    )
                    FilterDropdown(
                        label = I18n.tr("Sort by:"),
                        options = listOf("relevance", "downloads", "follows", "updated", "new"),
                        selected = sort,
                        labels = mapOf(
                            "relevance" to I18n.tr("Relevance"),
                            "downloads" to I18n.tr("Most downloaded"),
                            "follows" to I18n.tr("Most followed"),
                            "updated" to I18n.tr("Recently updated"),
                            "new" to I18n.tr("Newest"),
                        ),
                        onSelect = { sort = it; page = 0 },
                    )
                    FilterDropdown(
                        label = I18n.tr("View:"),
                        options = listOf("20", "40"),
                        selected = pageSize.toString(),
                        onSelect = { pageSize = it.toInt(); page = 0 },
                    )
                }

                Spacer(Modifier.height(10.dp))

                // locked badges + pagination
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        LockedBadge(if (versionLocked) (crumbVersion ?: "?") else I18n.tr("Any version"), versionLocked)
                        if (instLoader != null || loaderChoice != null || !loaderLocked) {
                            LockedBadge(
                                if (loaderLocked) (instLoader ?: "?") else (loaderChoice ?: I18n.tr("Any loader")),
                                loaderLocked,
                            )
                        }
                    }
                    // pagination
                    val pageCount = maxOf(1, (totalHits + pageSize - 1) / pageSize)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PageArrow(I18n.tr("←"), enabled = page > 0) { page-- }
                        val pages = paginationWindow(page, pageCount)
                        pages.forEach { p ->
                            if (p == -1) {
                                Text("…", color = TextDim, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            } else {
                                val cur = p == page
                                Text(
                                    "${p + 1}",
                                    color = if (cur) Color(0xFF14181A) else TextDim,
                                    fontSize = 12.sp,
                                    fontWeight = if (cur) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (cur) Color(0xFF1BD96A) else Color.Transparent)
                                        .clickable { page = p }
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                        PageArrow(I18n.tr("→"), enabled = page < pageCount - 1) { page++ }
                    }
                }

                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("${I18n.tr("Error: ")}$error", color = DangerRed, fontSize = 12.sp)
                }

                Spacer(Modifier.height(10.dp))

                // active jobs
                if (activeJobs.isNotEmpty()) {
                    activeJobs.forEach { (id, info) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .background(Color(0xFF1B1D1F), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("⏳ $info", color = TextDim, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
                            if (alwaysInspect) {
                                Text(
                                    "INSPECT",
                                    color = AccentPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { log("Inspect: $info | modsDir=$modsDir") }.padding(4.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                if (showInstalled) {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (installed.isEmpty()) {
                            item { Text(I18n.tr("No mods installed yet."), color = TextDim) }
                        }
                        items(installed) { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFF1E2022), RoundedCornerShape(8.dp)).border(1.dp, Color(0xFF2A2D31), RoundedCornerShape(8.dp)).padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.fileName.toString(), color = TextPrimary, fontSize = 13.sp)
                                    Text("${Files.size(p) / 1024} KB", color = TextDim, fontSize = 10.sp)
                                }
                                Text(
                                    I18n.tr("REMOVE"),
                                    color = DangerRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        runCatching { Files.deleteIfExists(p) }
                                        refreshInstalled()
                                    }.padding(4.dp),
                                )
                            }
                        }
                    }
                } else {
                    val visible = if (hideInstalled) results.filterNot { it.project_id in installedIds } else results
                    val listState = rememberLazyListState()
                    LaunchedEffect(page) { listState.scrollToItem(0) }
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (searching && results.isEmpty()) {
                            item { Text(I18n.tr("Loading…"), color = TextDim, modifier = Modifier.padding(16.dp)) }
                        } else if (visible.isEmpty()) {
                            item { Text(I18n.tr("No results found."), color = TextDim, modifier = Modifier.padding(16.dp)) }
                        }
                        items(visible) { hit ->
                            ModCard(
                                hit = hit,
                                installing = installing.contains(hit.project_id),
                                installed = hit.project_id in installedIds,
                                onInstall = { install(hit) },
                                onOpen = { selected = hit },
                            )
                        }
                    }
                }
            }

            // ---------- right filter sidebar ----------
            if (sideOpen) {
                Spacer(Modifier.width(16.dp))
                ModsFilterSidebar(
                    versionLabel = crumbVersion,
                    loaderLabel = instLoader,
                    versionLocked = versionLocked,
                    loaderLocked = loaderLocked,
                    hideInstalled = hideInstalled,
                    onToggleHideInstalled = { hideInstalled = !hideInstalled },
                    onUnlockVersion = { versionLocked = false },
                    onUnlockLoader = { loaderLocked = false },
                    onRelockVersion = { versionLocked = true },
                    onRelockLoader = { loaderLocked = true },
                    loaderOptions = listOf(I18n.tr("Any loader"), "fabric", "forge", "neoforge", "quilt"),
                    loaderChoice = loaderChoice,
                    onLoaderChoice = { loaderChoice = if (it == I18n.tr("Any loader")) null else it },
                    onClose = { sideOpen = false },
                )
            }
        }
    }
}

@Composable
private fun LockedBadge(label: String, locked: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF2A2D31))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Icon(
            if (locked) Icons.Filled.Lock else Icons.Filled.VisibilityOff,
            null,
            tint = if (locked) Color(0xFF1BD96A) else TextDim,
            modifier = Modifier.size(11.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(label, color = TextDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PageArrow(label: String, enabled: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (enabled) AccentPurple else TextDim,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

private fun paginationWindow(current: Int, count: Int): List<Int> {
    if (count <= 7) return (0 until count).toList()
    val pages = sortedSetOf(0, count - 1, current - 1, current, current + 1)
    val out = mutableListOf<Int>()
    var prev = -2
    pages.filter { it in 0 until count }.forEach { p ->
        if (p - prev > 1) out.add(-1)
        out.add(p)
        prev = p
    }
    return out
}

@Composable
private fun ModCard(
    hit: Modrinth.Hit,
    installing: Boolean,
    installed: Boolean,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E2022), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF2A2D31), RoundedCornerShape(10.dp))
            .clickable(onClick = onOpen)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2A2D31)),
        ) {
            ModIcon(hit.icon_url, 58.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(hit.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            if (hit.description.isNotBlank()) {
                Text(hit.description, color = TextDim, fontSize = 11.sp, maxLines = 2)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val badges = (hit.display_categories.ifEmpty { hit.categories }).take(3)
                badges.forEach { c ->
                    Text(
                        c.replaceFirstChar { it.uppercase() },
                        color = TextDim,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A2D31))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                val extra = (hit.display_categories.ifEmpty { hit.categories }).size - badges.size
                if (extra > 0) {
                    Text(
                        "+$extra",
                        color = TextDim,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A2D31))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                Text(
                    hit.project_type.replaceFirstChar { it.uppercase() },
                    color = AccentPurple,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AccentPurple.copy(alpha = 0.12f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (installed) Color(0xFF2A2D31) else Color(0xFF1BD96A))
                    .clickable(enabled = !installing && !installed, onClick = onInstall)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    when {
                        installing -> "…"
                        installed -> I18n.tr("Installed")
                        else -> "+ ${I18n.tr("Install")}"
                    },
                    color = if (installed) TextDim else Color(0xFF14181A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            ModStat(Icons.Filled.Download, fmtCompact(hit.downloads.toLong()))
            ModStat(Icons.Filled.Favorite, fmtCompact(hit.follows.toLong()))
            if (hit.date_updated.isNotBlank()) ModStat(Icons.Filled.Schedule, timeAgo(hit.date_updated))
        }
    }
}

@Composable
private fun ModStat(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icon, null, tint = TextDim, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = TextDim, fontSize = 10.sp)
    }
}

private fun fmtCompact(n: Long): String = when {
    n >= 1_000_000 -> "${"%.2f".format(n / 1_000_000.0)}M"
    n >= 1_000 -> "${"%.1f".format(n / 1_000.0)}K"
    else -> n.toString()
}

private fun timeAgo(iso: String): String {
    val t = runCatching { java.time.Instant.parse(iso).toEpochMilli() }.getOrNull() ?: return ""
    val diff = System.currentTimeMillis() - t
    val mins = diff / 60_000
    val hours = mins / 60
    val days = hours / 24
    return when {
        mins < 1 -> "now"
        hours < 1 -> "${mins}m ago"
        days < 1 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        days < 30 -> "${days / 7}w ago"
        days < 365 -> "${days / 30}mo ago"
        else -> "${days / 365}y ago"
    }
}

@Composable
private fun ModsFilterSidebar(
    versionLabel: String?,
    loaderLabel: String?,
    versionLocked: Boolean,
    loaderLocked: Boolean,
    hideInstalled: Boolean,
    onToggleHideInstalled: () -> Unit,
    onUnlockVersion: () -> Unit,
    onUnlockLoader: () -> Unit,
    onRelockVersion: () -> Unit,
    onRelockLoader: () -> Unit,
    loaderOptions: List<String>,
    loaderChoice: String?,
    onLoaderChoice: (String) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(Color(0xFF1B1D1F), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF2A2D31), RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Filters"), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Icon(
                Icons.Filled.Close, null, tint = TextDim, modifier = Modifier.size(16.dp).clickable(onClick = onClose),
            )
        }
        Spacer(Modifier.height(12.dp))

        // hide installed toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onToggleHideInstalled)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(I18n.tr("Hide content already installed"), color = TextPrimary, fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (hideInstalled) Color(0xFF1BD96A) else Color(0xFF3A3D42)),
            ) {
                Box(
                    modifier = Modifier
                        .align(if (hideInstalled) Alignment.CenterEnd else Alignment.CenterStart)
                        .padding(2.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // game version section
        SidebarLockSection(
            title = I18n.tr("Game version"),
            badge = versionLabel,
            locked = versionLocked,
            lockedText = I18n.tr("The game version is provided by the instance."),
            onUnlock = onUnlockVersion,
            onRelock = onRelockVersion,
        )
        Spacer(Modifier.height(12.dp))
        SidebarLockSection(
            title = I18n.tr("Loader"),
            badge = loaderLabel,
            locked = loaderLocked,
            lockedText = I18n.tr("The loader is provided by the instance."),
            onUnlock = onUnlockLoader,
            onRelock = onRelockLoader,
        )
        if (!loaderLocked) {
            Spacer(Modifier.height(8.dp))
            FilterDropdown(
                label = I18n.tr("Loader"),
                options = loaderOptions,
                selected = loaderOptions.firstOrNull { it == (loaderChoice ?: "") } ?: loaderOptions.first(),
                labels = loaderOptions.associateWith {
                    if (it == "Any loader") I18n.tr("Any loader") else it.replaceFirstChar { c -> c.uppercase() }
                },
                onSelect = onLoaderChoice,
            )
        }
    }
}

@Composable
private fun SidebarLockSection(
    title: String,
    badge: String?,
    locked: Boolean,
    lockedText: String,
    onUnlock: () -> Unit,
    onRelock: () -> Unit,
) {
    Column {
        Text(title, color = TextDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (badge != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF2A2D31))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(Icons.Filled.Lock, null, tint = Color(0xFF1BD96A), modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(badge, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(I18n.tr("Any"), color = TextDim, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (locked) lockedText else I18n.tr("Filter unlocked — showing all compatible content."),
            color = TextDim,
            fontSize = 10.sp,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (locked) I18n.tr("Unlock filter") else I18n.tr("Lock filter"),
            color = AccentPurple,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AccentPurple.copy(alpha = 0.12f))
                .clickable { if (locked) onUnlock() else onRelock() }
                .padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

private object RemoteImageCache {
    private const val MAX_ENTRIES = 128
    private val lock = Any()
    private val cache = object : java.util.LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>): Boolean = size > MAX_ENTRIES
    }
    private val failed = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun peek(url: String): ImageBitmap? = synchronized(lock) { cache[url] }

    suspend fun load(url: String): ImageBitmap? {
        peek(url)?.let { return it }
        if (failed.contains(url)) return null
        val image = withContext(Dispatchers.IO) {
            runCatching {
                org.jetbrains.skia.Image.makeFromEncoded(Modrinth.fetchBytes(url)).toComposeImageBitmap()
            }.getOrNull()
        }
        if (image == null) {
            failed.add(url)
            if (failed.size > 1024) failed.clear()
        } else synchronized(lock) { cache[url] = image }
        return image
    }
}

@Composable
private fun ModIcon(url: String?, size: androidx.compose.ui.unit.Dp) {
    var bmp by remember(url) { mutableStateOf(url?.let { RemoteImageCache.peek(it) }) }
    LaunchedEffect(url) {
        if (url != null) bmp = RemoteImageCache.load(url)
    }
    val image = bmp
    if (image != null) {
        androidx.compose.foundation.Image(
            bitmap = image,
            contentDescription = null,
            modifier = Modifier.size(size),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .background(CardBg, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
        ) { Text("?", color = TextDim, fontSize = 14.sp) }
    }
}

private fun stripHtml(html: String): String =
    html.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim()

@Composable
private fun ProjectDetail(
    hit: Modrinth.Hit,
    gameVersion: String?,
    loader: String?,
    modsDir: Path,
    log: (String) -> Unit,
    onBack: () -> Unit,
    onInstalled: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var project by remember { mutableStateOf<Modrinth.Project?>(null) }
    var versions by remember { mutableStateOf<List<Modrinth.ProjectVersion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloading by remember { mutableStateOf<Set<String>>(mutableSetOf()) }

    LaunchedEffect(hit.project_id) {
        withContext(Dispatchers.IO) {
            try {
                project = Modrinth.project(hit.project_id)
                versions = Modrinth.versions(hit.project_id, gameVersion, loader)
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun download(v: Modrinth.ProjectVersion) {
        val file = v.files.firstOrNull { it.primary } ?: v.files.firstOrNull() ?: return
        downloading = downloading + v.id
        scope.launch(Dispatchers.IO) {
            try {
                Files.createDirectories(modsDir)
                val dest = modsDir.resolve(file.filename)
                log("Downloading ${hit.title} ${v.name}…")
                Modrinth.downloadFile(file, dest)
                log("Installed ${hit.title} → ${dest.fileName}")
                onInstalled()
            } catch (e: Exception) {
                log("Download failed: ${e.message}")
            } finally {
                downloading = downloading - v.id
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            I18n.tr("← Back"),
            color = AccentPurple,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onBack).padding(bottom = 8.dp),
        )
        if (loading) {
            Text(I18n.tr("Loading…"), color = TextDim)
            return@Column
        }
        if (error != null) {
            Text("${I18n.tr("Error: ")}$error", color = DangerRed)
            return@Column
        }
        val p = project
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModIcon(p?.icon_url ?: hit.icon_url, 56.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(p?.title ?: hit.title, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${p?.downloads ?: hit.downloads}${I18n.tr("downloads · ")}${p?.follows ?: 0}${I18n.tr(" followers")}",
                    color = TextDim,
                    fontSize = 12.sp,
                )
                Text(
                    (p?.categories ?: emptyList()).joinToString(", "),
                    color = AccentPurple,
                    fontSize = 11.sp,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            stripHtml(p?.body ?: ""),
            color = TextDim,
            fontSize = 12.sp,
            maxLines = 4,
        )
        Spacer(Modifier.height(16.dp))
        Text("${I18n.tr("Versions for ")}${gameVersion ?: I18n.tr("any")}", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(versions) { v ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(CardBg, RoundedCornerShape(6.dp)).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(v.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${v.loaders.joinToString()} · ${v.game_versions.take(3).joinToString()} · ${v.date_published.take(10)}",
                            color = TextDim,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                    val busy = downloading.contains(v.id)
                    OutlinedButton(onClick = { download(v) }, enabled = !busy) {
                        Text(if (busy) "…" else I18n.tr("Download"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    labels: Map<String, String> = emptyMap(),
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }) { Text(labels[selected] ?: label, fontSize = 12.sp) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(
                    text = { Text(labels[o] ?: o, fontSize = 12.sp) },
                    onClick = { onSelect(o); open = false },
                )
            }
        }
    }
}

@Composable
private fun ConsolePage(logs: androidx.compose.runtime.snapshots.SnapshotStateList<String>, listState: androidx.compose.foundation.lazy.LazyListState) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Console"), color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                I18n.tr("CLEAR"),
                color = TextDim,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { logs.clear() }.padding(4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black, RoundedCornerShape(8.dp))
                .padding(10.dp),
        ) {
            items(logs) { line ->
                Text(
                    line,
                    color = if (line.startsWith("ERROR") || line.contains("Exception")) DangerRed else AccentPink,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}


// ==================== Settings modal (Modrinth-style) ====================

private data class SettingItem(val id: String, val label: String, val icon: ImageVector, val badge: String? = null)
private data class SettingGroup(val title: String, val items: List<SettingItem>)

private val settingGroups = listOf(
    SettingGroup("group.display", listOf(
        SettingItem("appearance", "item.appearance", Icons.Filled.Brush),
        SettingItem("features", "item.features", Icons.Filled.Lightbulb),
        SettingItem("behavior", "item.behavior", Icons.Filled.Tune),
        SettingItem("language", "item.language", Icons.Filled.Translate, "beta"),
    )),
    SettingGroup("group.account", listOf(
        SettingItem("profile", "item.profile", Icons.Filled.Person),
        SettingItem("social", "item.social", Icons.Filled.Favorite),
        SettingItem("privacy", "item.privacy", Icons.Filled.VisibilityOff),
    )),
    SettingGroup("group.instance_defaults", listOf(
        SettingItem("java", "item.java", Icons.Filled.LocalCafe),
        SettingItem("window", "item.window", Icons.Filled.WebAsset),
        SettingItem("hooks", "item.hooks", Icons.Filled.Code),
        SettingItem("syncing", "item.syncing", Icons.Filled.Sync),
    )),
    SettingGroup("group.system", listOf(
        SettingItem("resources", "item.resources", Icons.Filled.Speed),
        SettingItem("troubleshooting", "item.troubleshooting", Icons.Filled.Build),
    )),
)

@Composable
private fun SettingsModal(
    settings: Settings,
    accountName: String?,
    isMsa: Boolean,
    onUpdate: (Settings.() -> Unit) -> Unit,
    onClose: () -> Unit,
    onSignOut: () -> Unit,
    onSignIn: () -> Unit,
    onReset: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    var section by remember { mutableStateOf("appearance") }
    val sectionLabel = settingGroups.flatMap { it.items }.firstOrNull { it.id == section }?.label?.let { I18n.tr(it) } ?: "Settings"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { if (it.key == Key.Escape) { onClose(); true } else false },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .width(880.dp)
                .height(560.dp)
                .background(ModalBg, RoundedCornerShape(14.dp))
                .border(1.dp, ModalBorder, RoundedCornerShape(14.dp)),
        ) {
            // ---------- Left nav ----------
            Column(
                modifier = Modifier
                    .width(230.dp)
                    .fillMaxHeight()
                    .background(ModalBg2)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Settings, null, tint = ModalAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(I18n.tr("Settings"), color = ModalText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                settingGroups.forEach { group ->
                    Text(
                        I18n.tr(group.title),
                        color = ModalDim,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 10.dp),
                    )
                    group.items.forEach { item ->
                        val sel = section == item.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (sel) Brush.horizontalGradient(listOf(ModalAccent, ModalPink))
                                    else SolidColor(Color.Transparent),
                                )
                                .clickable { section = item.id }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(item.icon, null, tint = if (sel) Color.White else ModalDim, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                I18n.tr(item.label),
                                color = if (sel) Color.White else ModalText,
                                fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            if (item.badge != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ModalAccentDark)
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                ) {
                                    Text(I18n.tr(item.badge), color = ModalAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // ---------- Divider ----------
            Box(Modifier.width(1.dp).fillMaxHeight().background(ModalBorder))

            // ---------- Right pane ----------
            Column(modifier = Modifier.weight(1f).fillMaxHeight().background(ModalBg)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sectionLabel, color = ModalText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E3138))
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Close, "Close", tint = ModalDim, modifier = Modifier.size(14.dp))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(ModalBorder))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val signedIn = accountName != null
                    when (section) {
                        "appearance" -> AppearanceTab(settings, onUpdate, signedIn)
                        "features" -> FeaturesTab(settings, onUpdate, signedIn)
                        "behavior" -> BehaviorTab(settings, onUpdate, signedIn)
                        "language" -> LanguageTab(settings, onUpdate)
                        "profile" -> AccountTab(accountName, isMsa, I18n.tr("customize your public profile"), onSignIn, onSignOut)
                        "social" -> AccountTab(accountName, isMsa, I18n.tr("control who can interact with you"), onSignIn, onSignOut)
                        "privacy" -> PrivacyTab(settings, onUpdate)
                        "java" -> JavaMemoryTab(settings, onUpdate)
                        "window" -> WindowTab(settings, onUpdate)
                        "hooks" -> HooksTab(settings, onUpdate)
                        "syncing" -> SyncingTab(settings, onUpdate)
                        "resources" -> ResourcesTab(settings, onUpdate)
                        "troubleshooting" -> TroubleshootingTab(settings, onUpdate, onReset, onExport, onImport)
                    }
                }
            }
        }
    }
}

// ---------- shared modal widgets ----------

@Composable
private fun modalFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color(0xFF14161C),
    unfocusedContainerColor = Color(0xFF14161C),
    disabledContainerColor = Color(0xFF14161C),
    focusedTextColor = ModalText,
    unfocusedTextColor = ModalText,
    disabledTextColor = ModalDim,
    cursorColor = ModalAccent,
    focusedBorderColor = ModalAccent,
    unfocusedBorderColor = ModalBorder,
    disabledBorderColor = ModalBorder,
    focusedLabelColor = ModalAccent,
    unfocusedLabelColor = ModalDim,
    focusedPlaceholderColor = ModalDim,
    unfocusedPlaceholderColor = ModalDim,
)

@Composable
private fun ModalScroll(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        content = content,
    )
}

@Composable
private fun ModalToggleRow(
    title: String,
    desc: String? = null,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, color = ModalText, fontSize = 13.sp)
            if (desc != null) Text(desc, color = ModalDim, fontSize = 11.sp)
        }
        ModalSwitch(checked, onChange)
    }
}

@Composable
private fun ModalSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .width(38.dp)
            .height(22.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) ModalAccent else Color(0xFF3A3D42))
            .clickable { onChange(!checked) },
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(3.dp)
                .size(16.dp)
                .background(Color.White, CircleShape),
        )
    }
}

@Composable
private fun ModalSectionTitle(text: String) {
    Text(text, color = ModalText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ModalDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(ModalBorder))
}

// ---------- tab: Appearance ----------

@Composable
private fun AppearanceTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit, signedIn: Boolean) {
    ModalScroll {
        ModalSectionTitle(I18n.tr("Color theme"))
        val themes = listOf(
            Triple("dark", I18n.tr("Dark"), Icons.Filled.DarkMode),
            Triple("light", I18n.tr("Light"), Icons.Filled.LightMode),
            Triple("oled", "OLED", Icons.Filled.Contrast),
            Triple("system", I18n.tr("Sync with system"), Icons.Filled.DesktopWindows),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            themes.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (id, label, icon) ->
                        ThemeCard(
                            label = label,
                            icon = icon,
                            selected = settings.theme == id,
                            modifier = Modifier.weight(1f),
                        ) {
                            onUpdate { theme = id }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        ModalDivider()
        ModalToggleRow(
            title = I18n.tr("Sync theme across devices"),
            desc = I18n.tr("Use this theme everywhere you're signed in. Turn this off to keep a separate theme on this device."),
            checked = settings.syncTheme,
        ) { onUpdate { syncTheme = it } }
        if (settings.syncTheme && !signedIn) {
            Text(I18n.tr("Cloud sync activates once you sign in."), color = ModalAccent, fontSize = 11.sp)
        }
        ModalToggleRow(
            title = I18n.tr("Advanced rendering"),
            desc = I18n.tr("Enables advanced rendering such as blur effects that may cause performance issues without hardware-accelerated rendering."),
            checked = settings.advancedRendering,
        ) { onUpdate { advancedRendering = it } }
    }
}

@Composable
private fun ThemeCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ModalBg2)
            .border(1.dp, if (selected) ModalAccent else ModalBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .border(1.dp, if (selected) ModalAccent else ModalDim, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Box(Modifier.size(8.dp).background(ModalAccent, CircleShape))
            }
            Spacer(Modifier.width(8.dp))
            Icon(icon, null, tint = if (selected) ModalAccent else ModalDim, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = ModalText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        // mini wireframe preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    when (label) {
                        "Light" -> Color(0xFFF5F6FA)
                        "OLED" -> Color.Black
                        else -> Color(0xFF14161C)
                    },
                )
                .border(1.dp, ModalBorder, RoundedCornerShape(6.dp)),
        ) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.width(18.dp).fillMaxHeight().background(if (label == "Light") Color(0xFFE4E6EE) else Color(0xFF1E212B)))
                Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.width(40.dp).height(5.dp).background(if (label == "Light") Color(0xFFCBD0DC) else Color(0xFF2E3240), RoundedCornerShape(50)))
                    Box(Modifier.fillMaxWidth().height(5.dp).background(if (label == "Light") Color(0xFFE4E6EE) else Color(0xFF232733), RoundedCornerShape(50)))
                    Box(Modifier.width(60.dp).height(5.dp).background(if (label == "Light") Color(0xFFE4E6EE) else Color(0xFF232733), RoundedCornerShape(50)))
                }
            }
        }
    }
}

// ---------- tab: Features ----------

@Composable
private fun FeaturesTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit, signedIn: Boolean) {
    ModalScroll {
        ModalToggleRow(I18n.tr("Sync features across devices"), checked = settings.syncFeatures) { onUpdate { syncFeatures = it } }
        if (settings.syncFeatures && !signedIn) {
            Text(I18n.tr("Cloud sync activates once you sign in."), color = ModalAccent, fontSize = 11.sp)
        }
        ModalSectionTitle(I18n.tr("Instances"))
        ModalToggleRow(I18n.tr("Show Worlds tab in instances"), checked = settings.showWorldsTab) { onUpdate { showWorldsTab = it } }
        ModalToggleRow(I18n.tr("Show Files tab in instances"), checked = settings.showFilesTab) { onUpdate { showFilesTab = it } }
        ModalToggleRow(I18n.tr("Show Screenshots tab in instances"), checked = settings.showScreenshotsTab) { onUpdate { showScreenshotsTab = it } }
        ModalSectionTitle(I18n.tr("Sidebar"))
        ModalToggleRow(I18n.tr("Show all screenshots in sidebar"), I18n.tr("Show a button in the left sidebar to view screenshots from all your instances."), settings.showAllScreenshots) { onUpdate { showAllScreenshots = it } }
        ModalToggleRow(I18n.tr("Quick instances in sidebar"), checked = settings.quickInstances) { onUpdate { quickInstances = it } }
    }
}

// ---------- tab: Behavior ----------

@Composable
private fun BehaviorTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit, signedIn: Boolean) {
    ModalScroll {
        ModalToggleRow(I18n.tr("Sync behavior across devices"), checked = settings.syncBehavior) { onUpdate { syncBehavior = it } }
        if (settings.syncBehavior && !signedIn) {
            Text(I18n.tr("Cloud sync activates once you sign in."), color = ModalAccent, fontSize = 11.sp)
        }
        ModalSectionTitle(I18n.tr("Startup and navigation"))
        ModalToggleRow(I18n.tr("Minimize app"), I18n.tr("Minimize Seyrix MC Launcher when Minecraft starts."), settings.minimizeOnLaunch) { onUpdate { minimizeOnLaunch = it } }
        ModalToggleRow(I18n.tr("Refocus app when Minecraft closes"), I18n.tr("Bring Seyrix MC Launcher to the foreground when Minecraft exits."), settings.refocusOnClose) { onUpdate { refocusOnClose = it } }
        ModalToggleRow(I18n.tr("Hide right sidebar"), I18n.tr("Hide the right sidebar by default and add a button to show or hide it."), settings.hideRightSidebar) { onUpdate { hideRightSidebar = it } }
        ModalSectionTitle(I18n.tr("Home and content"))
        ModalToggleRow(I18n.tr("Compact mode"), I18n.tr("Display library instances in a compact row layout."), settings.compactMode) { onUpdate { compactMode = it } }
        ModalToggleRow(I18n.tr("Show play time"), I18n.tr("Show how long you've played each instance."), settings.showPlayTime) { onUpdate { showPlayTime = it } }
    }
}

// ---------- tab: Language ----------

private data class Lang(val code: String, val native: String, val english: String, val pct: Int, val flag: String)

private val languages = listOf(
    Lang("en-US", "English (United States)", "English", 100, "\uD83C\uDDFA\uD83C\uDDF8"),
    Lang("de-CH", "Deutsch (Schweiz)", "German (Switzerland)", 90, "\uD83C\uDDE8\uD83C\uDDED"),
    Lang("de-DE", "Deutsch (Deutschland)", "German (Germany)", 90, "\uD83C\uDDE9\uD83C\uDDEA"),
    Lang("it-IT", "Italiano (Italia)", "Italian", 90, "\uD83C\uDDEE\uD83C\uDDF9"),
    Lang("ko-KR", "\uD55C\uAD6D\uC5B4 (\uB300\uD55C\uBBFC\uAD6D)", "Korean", 90, "\uD83C\uDDF0\uD83C\uDDF7"),
    Lang("pt-BR", "Portugu\u00eas (Brasil)", "Portuguese (Brazil)", 90, "\uD83C\uDDE7\uD83C\uDDF7"),
    Lang("uk-UA", "\u0423\u043A\u0440\u0430\u0457\u043D\u0441\u044C\u043A\u0430", "Ukrainian", 89, "\uD83C\uDDFA\uD83C\uDDE6"),
    Lang("es-ES", "Espa\u00f1ol (Espa\u00f1a)", "Spanish", 85, "\uD83C\uDDEA\uD83C\uDDF8"),
    Lang("fr-FR", "Fran\u00e7ais (France)", "French", 82, "\uD83C\uDDEB\uD83C\uDDF7"),
    Lang("pl-PL", "Polski", "Polish", 78, "\uD83C\uDDF5\uD83C\uDDF1"),
    Lang("ru-RU", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439", "Russian", 75, "\uD83C\uDDF7\uD83C\uDDFA"),
    Lang("tr-TR", "T\u00fcrk\u00e7e", "Turkish", 70, "\uD83C\uDDF9\uD83C\uDDF7"),
    Lang("sr-SP", "Srpski (latinica)", "Serbian", 80, "\uD83C\uDDF7\uD83C\uDDF8"),
)
@Composable
private fun LanguageTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = languages.filter {
        query.isBlank() || it.native.contains(query, true) || it.english.contains(query, true)
    }
    ModalScroll {
        // warning callout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF3A2E1A))
                .border(1.dp, Color(0xFF8A6D1F), RoundedCornerShape(8.dp))
                .padding(12.dp),
        ) {
            Text("⚠", fontSize = 16.sp)
            Spacer(Modifier.width(10.dp))
            Text(
                I18n.tr("Changing the app language may cause some content to appear in English if a translation is not available. The app is not yet fully translated, so some content may remain in English for certain languages."),
                color = Color(0xFFE8C97A),
                fontSize = 11.sp,
            )
        }
        Text(I18n.tr("Choose your preferred language for the app. Translations are contributed by volunteers."), color = ModalDim, fontSize = 12.sp)
        ModalSectionTitle(I18n.tr("Standard languages"))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(I18n.tr("Search for a language..."), color = ModalDim, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = ModalDim, modifier = Modifier.size(16.dp)) },
            singleLine = true,
            colors = modalFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        filtered.forEach { lang ->
            val sel = settings.language == lang.code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) ModalBg2 else Color.Transparent)
                    .border(1.dp, if (sel) ModalAccent else Color.Transparent, RoundedCornerShape(8.dp))
                    .clickable { onUpdate { language = lang.code } }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(lang.flag, fontSize = 18.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(lang.native, color = ModalText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(lang.english, color = ModalDim, fontSize = 11.sp)
                }
                Text("${lang.pct}%", color = ModalDim, fontSize = 11.sp)
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .border(1.dp, if (sel) ModalAccent else ModalDim, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (sel) Box(Modifier.size(8.dp).background(ModalAccent, CircleShape))
                }
            }
        }
    }
}

// ---------- tab: Profile / Social (account) ----------

@Composable
private fun AccountTab(accountName: String?, isMsa: Boolean, subtitle: String, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppLogo(72.dp)
        Spacer(Modifier.height(16.dp))
        Text(I18n.tr("Seyrix account"), color = ModalText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        if (accountName != null) {
            Text(accountName, color = ModalAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(if (isMsa) I18n.tr("Signed in with Microsoft") else I18n.tr("Offline player"), color = ModalDim, fontSize = 12.sp)
            if (isMsa) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF2E3138))
                        .border(1.dp, ModalBorder, RoundedCornerShape(50))
                        .clickable(onClick = onSignOut)
                        .padding(horizontal = 22.dp, vertical = 9.dp),
                ) {
                    Text(I18n.tr("Sign out"), color = ModalText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Text("${I18n.tr("Modrinth account required to ")}$subtitle.", color = ModalDim, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ModalAccent)
                    .clickable(onClick = onSignIn)
                    .padding(horizontal = 22.dp, vertical = 9.dp),
            ) {
                Text(I18n.tr("Sign in"), color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- tab: Privacy ----------

@Composable
private fun PrivacyTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    var showPrefs by remember { mutableStateOf(false) }
    ModalScroll {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                Text(I18n.tr("Your privacy and ad preferences"), color = ModalText, fontSize = 13.sp)
                Text(I18n.tr("Telemetry is optional. This build has no configured analytics endpoint."), color = ModalDim, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2E3138))
                    .border(1.dp, ModalBorder, RoundedCornerShape(50))
                    .clickable { showPrefs = true }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(I18n.tr("Manage preferences"), color = ModalText, fontSize = 12.sp)
            }
        }
        ModalDivider()
        ModalToggleRow(
            title = I18n.tr("Telemetry"),
            desc = I18n.tr("Allow optional telemetry integrations. Turning this off blocks telemetry dispatch immediately."),
            checked = settings.telemetry,
        ) { onUpdate { telemetry = it } }
        ModalToggleRow(
            title = "Discord Rich Presence",
            desc = I18n.tr("Show Seyrix MC Launcher as your current activity on Discord."),
            checked = settings.discordRichPresence,
        ) { onUpdate { discordRichPresence = it } }
    }
    if (showPrefs) {
        AlertDialog(
            onDismissRequest = { showPrefs = false },
            containerColor = ModalBg2,
            title = { Text(I18n.tr("Privacy preferences"), color = ModalText, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ModalToggleRow(
                        title = I18n.tr("Personalized ads"),
                        desc = I18n.tr("Allow ads to be tailored to your interests."),
                        checked = settings.adPersonalization,
                    ) { onUpdate { adPersonalization = it } }
                    ModalToggleRow(
                        title = I18n.tr("Cookies"),
                        desc = I18n.tr("Allow cookies used for preferences and analytics."),
                        checked = settings.cookieConsent,
                    ) { onUpdate { cookieConsent = it } }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrefs = false }) { Text(I18n.tr("Save preferences"), color = ModalAccent) }
            },
        )
    }
}

// ---------- tab: Java and memory ----------

@Composable
private fun JavaMemoryTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    ModalScroll {
        ModalSectionTitle(I18n.tr("Java installations"))
        listOf(
            Triple("java25Path", "Java 25", "25"),
            Triple("java21Path", "Java 21", "21"),
            Triple("java17Path", "Java 17", "17"),
        ).forEach { (field, label, ver) ->
            JavaCard(
                label = label,
                ver = ver,
                path = settings.javaField(field),
                onPath = { p -> onUpdate { setJavaField(field, p) } },
            )
        }
        ModalDivider()
        Column {
            Text(I18n.tr("Memory allocated"), color = ModalText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(I18n.tr("The memory allocated to each instance when it is ran."), color = ModalDim, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            MemoryControl(settings.ramMb) { mb -> onUpdate { ramMb = mb } }
        }
        ModalDivider()
        SettingTextField(I18n.tr("Java arguments"), I18n.tr("Extra JVM flags appended to the launch command."), I18n.tr("Enter java arguments..."), settings.javaArgs, singleLine = false) { v -> onUpdate { javaArgs = v } }
        SettingTextField(I18n.tr("Environmental variables"), I18n.tr("KEY=VALUE pairs separated by ; or new lines."), I18n.tr("Enter environmental variables..."), settings.envVars, singleLine = false) { v -> onUpdate { envVars = v } }
    }
}

private fun Settings.javaField(name: String): String = when (name) {
    "java25Path" -> java25Path
    "java21Path" -> java21Path
    else -> java17Path
}

private fun Settings.setJavaField(name: String, v: String) = when (name) {
    "java25Path" -> java25Path = v
    "java21Path" -> java21Path = v
    else -> java17Path = v
}

private fun launcherWindow(): java.awt.Window? =
    java.awt.Frame.getFrames()
        .filterIsInstance<java.awt.Frame>()
        .firstOrNull { it.isVisible && it.title.contains("Seyrix", ignoreCase = true) }

/** Round the native borderless window itself; Compose clipping alone only clips its content. */
private fun applyRoundedWindowShape(window: java.awt.Window, maximized: Boolean) {
    runCatching {
        if (maximized) {
            window.shape = null
        } else {
            val width = window.width.toFloat().coerceAtLeast(1f)
            val height = window.height.toFloat().coerceAtLeast(1f)
            val arc = 28f // 14 px corner radius in AWT logical coordinates
            window.shape = RoundRectangle2D.Float(0f, 0f, width, height, arc * 2, arc * 2)
        }
    }.onFailure { error ->
        System.err.println("Could not apply rounded launcher window shape: ${error.message}")
    }
}

private val launcherIconImages: List<Image> by lazy {
    val source = Settings::class.java.getResourceAsStream("/taskbar-icon.png")?.use(ImageIO::read)
        ?: return@lazy emptyList()
    listOf(16, 32, 48, 64, 128, 256).map { size ->
        BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).also { resized ->
            val graphics = resized.createGraphics()
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            graphics.drawImage(source, 0, 0, size, size, null)
            graphics.dispose()
        }
    }
}

private fun installLauncherTaskbarIcon() {
    runCatching {
        val icon = launcherIconImages.lastOrNull() ?: return
        if (Taskbar.isTaskbarSupported()) {
            val taskbar = Taskbar.getTaskbar()
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) taskbar.setIconImage(icon)
        }
    }
}

private fun installLauncherWindowIcons() {
    runCatching {
        val icons = launcherIconImages
        if (icons.isNotEmpty()) (launcherWindow() as? Frame)?.setIconImages(icons)
    }
}

private fun minimizeLauncherWindow() {
    runCatching {
        launcherWindow()?.let { w ->
            if (w is java.awt.Frame) w.extendedState = java.awt.Frame.ICONIFIED
        }
    }
}

private fun toDwmColorRef(color: Color): Int {
    val red = (color.red * 255f).roundToInt().coerceIn(0, 255)
    val green = (color.green * 255f).roundToInt().coerceIn(0, 255)
    val blue = (color.blue * 255f).roundToInt().coerceIn(0, 255)
    return (blue shl 16) or (green shl 8) or red
}

/** Apply live DWM caption theme attributes to the native Compose/AWT window on Windows. */
private fun applyWindowsTitleBarTheme(dark: Boolean, captionColor: Int, textColor: Int) {
    if (!System.getProperty("os.name", "").startsWith("Windows", ignoreCase = true)) return
    runCatching {
        val darkMode = if (dark) 1 else 0
        val ownPid = ProcessHandle.current().pid()
        val nativeCode = """
            using System;
            using System.Runtime.InteropServices;
            using System.Text;
            public static class SeyrixWindowCaption {
                public delegate bool EnumWindowsCallback(IntPtr hwnd, IntPtr state);
                [DllImport("user32.dll", EntryPoint="EnumWindows")]
                public static extern bool EnumWindows(EnumWindowsCallback callback, IntPtr state);
                [DllImport("user32.dll", EntryPoint="GetWindowThreadProcessId")]
                public static extern uint GetWindowThreadProcessId(IntPtr hwnd, out uint processId);
                [DllImport("user32.dll", CharSet=CharSet.Unicode, EntryPoint="GetWindowTextW")]
                public static extern int GetWindowText(IntPtr hwnd, StringBuilder title, int maxCount);
                [DllImport("user32.dll", EntryPoint="IsWindowVisible")]
                public static extern bool IsWindowVisible(IntPtr hwnd);
                [DllImport("dwmapi.dll", EntryPoint="DwmSetWindowAttribute")]
                public static extern int SetAttribute(IntPtr hwnd, int attribute, ref int value, int size);
                [DllImport("user32.dll", EntryPoint="SetWindowPos")]
                public static extern bool RefreshFrame(IntPtr hwnd, IntPtr after, int x, int y, int width, int height, uint flags);
                public static IntPtr FindLauncherWindow(int pid) {
                    IntPtr found = IntPtr.Zero;
                    EnumWindows(delegate(IntPtr hwnd, IntPtr state) {
                        if (!IsWindowVisible(hwnd)) return true;
                        uint ownerPid;
                        GetWindowThreadProcessId(hwnd, out ownerPid);
                        if (ownerPid != (uint)pid) return true;
                        StringBuilder title = new StringBuilder(512);
                        GetWindowText(hwnd, title, title.Capacity);
                        if (!title.ToString().Equals("Seyrix MC Launcher", StringComparison.OrdinalIgnoreCase)) return true;
                        found = hwnd;
                        return false;
                    }, IntPtr.Zero);
                    return found;
                }
                public static int Apply(int dark, int caption, int text, int pid) {
                    IntPtr hwnd = IntPtr.Zero;
                    for (int attempt = 0; attempt < 30 && hwnd == IntPtr.Zero; attempt++) {
                        hwnd = FindLauncherWindow(pid);
                        if (hwnd == IntPtr.Zero) System.Threading.Thread.Sleep(50);
                    }
                    if (hwnd == IntPtr.Zero) { Console.Error.WriteLine("Launcher HWND not found"); return 2; }
                    int hr20 = SetAttribute(hwnd, 20, ref dark, 4);
                    int hr19 = SetAttribute(hwnd, 19, ref dark, 4);
                    int hrCaption = SetAttribute(hwnd, 35, ref caption, 4);
                    int hrText = SetAttribute(hwnd, 36, ref text, 4);
                    int hrBorder = SetAttribute(hwnd, 34, ref caption, 4);
                    int corners = 2; // DWMWCP_ROUND
                    int hrCorners = SetAttribute(hwnd, 33, ref corners, 4);
                    bool refreshed = RefreshFrame(hwnd, IntPtr.Zero, 0, 0, 0, 0, 0x27);
                    Console.WriteLine("DWM hwnd=" + hwnd + " dark20=" + hr20 + " dark19=" + hr19 + " caption=" + hrCaption + " text=" + hrText + " border=" + hrBorder + " corners=" + hrCorners + " refreshed=" + refreshed);
                    return (hr20 == 0 || hr19 == 0) && refreshed ? 0 : 3;
                }
            }
        """.trimIndent()
        val script = "Add-Type -TypeDefinition '$nativeCode'; exit [SeyrixWindowCaption]::Apply($darkMode, $captionColor, $textColor, $ownPid)"
        val process = ProcessBuilder(
            "powershell.exe", "-NoLogo", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-Command", script,
        ).redirectErrorStream(true).start()
        if (!process.waitFor(3, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            error("DWM theme helper timed out")
        }
        val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
        check(process.exitValue() == 0) { "DWM theme helper failed (${process.exitValue()}): $output" }
        if (output.isNotEmpty()) System.err.println("Seyrix title bar theme: $output")
    }.onFailure { error ->
        System.err.println("Could not sync Seyrix title bar theme: ${error.message}")
    }
}

private fun refocusLauncherWindow() {
    runCatching {
        launcherWindow()?.let { w ->
            w.toFront()
            w.requestFocus()
        }
    }
}

private fun currentJavaPath(): String =
    (System.getProperty("java.home") + "\\bin\\java.exe").replace("/", "\\")

private fun detectJava(): String? {
    val roots = listOfNotNull(
        System.getenv("ProgramFiles"),
        System.getenv("ProgramFiles(x86)"),
        System.getenv("LOCALAPPDATA")?.let { "$it\\Programs" },
    )
    for (root in roots) {
        val f = java.io.File(root)
        if (!f.isDirectory) continue
        f.listFiles()?.sortedByDescending { it.name }?.forEach { d ->
            val j = java.io.File(d, "bin\\java.exe")
            if (j.exists()) return j.absolutePath
        }
    }
    val self = java.io.File(System.getProperty("java.home"), "bin\\java.exe")
    return if (self.exists()) self.absolutePath else null
}

@Composable
private fun JavaCard(label: String, ver: String, path: String, onPath: (String) -> Unit) {
    var detectMsg by remember { mutableStateOf<String?>(null) }
    var installing by remember { mutableStateOf(false) }
    LaunchedEffect(installing) {
        if (installing) {
            val result = withContext(Dispatchers.IO) {
                runCatching { JavaRuntimes.install(ver.toInt()) }
            }
            result.onSuccess {
                onPath(it.toAbsolutePath().toString())
                detectMsg = "${I18n.tr("Java ")}$ver${I18n.tr(" installed")}"
            }.onFailure {
                detectMsg = "${I18n.tr("Java installation failed: ")}${it.message}"
            }
            installing = false
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ModalBg2)
            .border(1.dp, ModalBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        Text(label, color = ModalText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = path,
                onValueChange = onPath,
                placeholder = { Text(I18n.tr("No Java selected"), color = ModalDim, fontSize = 12.sp) },
                singleLine = true,
                colors = modalFieldColors(),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            // browse
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2E3138))
                    .clickable {
                        runCatching {
                            val fd = java.awt.FileDialog(null as java.awt.Frame?, "Select java executable", java.awt.FileDialog.LOAD)
                            fd.file = "java.exe"
                            fd.isVisible = true
                            val dir = fd.directory; val f = fd.file
                            if (dir != null && f != null) onPath("$dir$f".replace("\\\\", "\\"))
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Folder, "Browse", tint = ModalDim, modifier = Modifier.size(16.dp))
            }
            if (path.isNotBlank()) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E3138))
                        .clickable { onPath("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, "Clear", tint = ModalDim, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (installing) Color(0xFF3A3D42) else ModalAccent)
                    .clickable(enabled = !installing) {
                        installing = true
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    if (installing) I18n.tr("Installing...") else "${I18n.tr("Install Java ")}$ver",
                    color = if (installing) ModalDim else Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2E3138))
                    .border(1.dp, ModalBorder, RoundedCornerShape(50))
                    .clickable {
                        val found = detectJava()
                        if (found != null) {
                            onPath(found)
                            detectMsg = "${I18n.tr("Detected: ")}$found"
                        } else {
                            detectMsg = I18n.tr("No Java installations found")
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(I18n.tr("Detect"), color = ModalText, fontSize = 12.sp)
            }
        }
        if (detectMsg != null) {
            Spacer(Modifier.height(4.dp))
            Text(detectMsg!!, color = ModalDim, fontSize = 10.sp)
        }
    }
}

// ---------- tab: Window ----------

@Composable
private fun WindowTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    ModalScroll {
        ModalToggleRow(
            title = I18n.tr("Fullscreen"),
            desc = I18n.tr("Start instances in fullscreen by updating their options.txt file."),
            checked = settings.fullscreen,
        ) { onUpdate { fullscreen = it } }
        ModalDivider()
        SettingNumberField(I18n.tr("Width"), I18n.tr("The width of the game window when launched."), settings.width, enabled = !settings.fullscreen) { v -> onUpdate { width = v.coerceIn(320, 8192) } }
        SettingNumberField(I18n.tr("Height"), I18n.tr("The height of the game window when launched."), settings.height, enabled = !settings.fullscreen) { v -> onUpdate { height = v.coerceIn(240, 4320) } }
    }
}

// ---------- tab: Launch hooks ----------

@Composable
private fun HooksTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf<String?>(null) }
    ModalScroll {
        SettingTextField(I18n.tr("Pre-launch hook"), I18n.tr("Runs before the instance starts."), I18n.tr("Enter pre-launch command..."), settings.preLaunchHook, singleLine = false) { v -> onUpdate { preLaunchHook = v } }
        SettingTextField(I18n.tr("Wrapper hook"), I18n.tr("Command used to wrap the Minecraft launch process."), I18n.tr("Enter wrapper command..."), settings.wrapperHook, singleLine = false) { v -> onUpdate { wrapperHook = v } }
        SettingTextField(I18n.tr("Post-exit hook"), I18n.tr("Runs after the game closes."), I18n.tr("Enter post-exit command..."), settings.postExitHook, singleLine = false) { v -> onUpdate { postExitHook = v } }
        ModalDivider()
        Text(I18n.tr("Hooks run in the working directory of the instance, with the following variables (click to copy):"), color = ModalDim, fontSize = 11.sp)
        val vars = listOf("\$INST_NAME", "\$INST_ID", "\$INST_DIR", "\$INST_MC_DIR", "\$INST_JAVA", "\$INST_JAVA_ARGS")
        vars.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { v ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2E3138))
                            .border(1.dp, if (copied == v) ModalAccent else ModalBorder, RoundedCornerShape(50))
                            .clickable {
                                clipboard.setText(AnnotatedString(v))
                                copied = v
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            if (copied == v) "${I18n.tr("Copied ")}$v" else v,
                            color = if (copied == v) ModalAccent else ModalText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
            }
        }
    }
}

// ---------- tab: Syncing ----------

@Composable
private fun SyncingTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    var editInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    data class SyncItem(val field: String, val title: String, val file: String, val desc: String)
    val syncItems = listOf(
        SyncItem("syncGameOptions", I18n.tr("Sync game options"), "options.txt", I18n.tr("Shares video, control, sound, language and other game settings between your instances.")),
        SyncItem("syncMultiplayer", I18n.tr("Sync multiplayer servers"), "servers.dat", I18n.tr("Shares your multiplayer server list between your instances.")),
        SyncItem("syncResourcePacks", I18n.tr("Sync resource packs"), "resourcepacks/", I18n.tr("Shares downloaded resource packs between your instances.")),
        SyncItem("syncCommandHistory", I18n.tr("Sync command history"), "command_history.txt", I18n.tr("Shares your multiplayer command history between your instances.")),
        SyncItem("syncHotbars", I18n.tr("Sync saved creative hotbars"), "hotbar.nbt", I18n.tr("Shares saved creative hotbar loadouts between your instances.")),
    )
    val fieldByName = mapOf(
        "syncGameOptions" to settings.syncGameOptions,
        "syncMultiplayer" to settings.syncMultiplayer,
        "syncResourcePacks" to settings.syncResourcePacks,
        "syncCommandHistory" to settings.syncCommandHistory,
        "syncHotbars" to settings.syncHotbars,
    )
    ModalScroll {
        syncItems.forEach { (field, title, file, desc) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 16.dp)) {
                    Text(title, color = ModalText, fontSize = 13.sp)
                    Text("$file — $desc", color = ModalDim, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (field != "syncHotbars") {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2E3138))
                                .clickable { editInfo = title to "$file\n\n$desc\n\n${I18n.tr("This file is kept in a shared location and applied to every instance on launch.")}" }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Edit, "Configure", tint = ModalDim, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    ModalSwitch(fieldByName[field] ?: false) { v ->
                        onUpdate {
                            when (field) {
                                "syncGameOptions" -> syncGameOptions = v
                                "syncMultiplayer" -> syncMultiplayer = v
                                "syncResourcePacks" -> syncResourcePacks = v
                                "syncCommandHistory" -> syncCommandHistory = v
                                else -> syncHotbars = v
                            }
                        }
                    }
                }
            }
        }
    }
    editInfo?.let { (title, info) ->
        AlertDialog(
            onDismissRequest = { editInfo = null },
            containerColor = ModalBg2,
            title = { Text(title, color = ModalText, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = { Text(info, color = ModalDim, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = { editInfo = null }) { Text(I18n.tr("Close"), color = ModalAccent) }
            },
        )
    }
}

// ---------- tab: Resources ----------

@Composable
private fun ResourcesTab(settings: Settings, onUpdate: (Settings.() -> Unit) -> Unit) {
    val scope = rememberCoroutineScope()
    var storageBytes by remember { mutableStateOf<Long?>(null) }
    var cacheMsg by remember { mutableStateOf<String?>(null) }
    var clearing by remember { mutableStateOf(false) }
    var dirMsg by remember { mutableStateOf<String?>(null) }
    var keepText by remember { mutableStateOf(settings.keepUnusedGiB.toString()) }
    LaunchedEffect(settings.keepUnusedGiB) { keepText = settings.keepUnusedGiB.toString() }
    LaunchedEffect(Unit) {
        storageBytes = withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { dirSize(Launcher.gameDir) }.getOrDefault(0L)
        }
    }
    LaunchedEffect(clearing) {
        if (clearing) {
            kotlinx.coroutines.delay(900)
            withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val keepBytes = settings.keepUnusedGiB * 1073741824L
                    val cache = Launcher.gameDir.resolve("cache")
                    if (cache.exists()) {
                        // delete partial downloads everywhere, then trim cache oldest-first
                        Files.walk(Launcher.gameDir).use { s ->
                            s.filter { Files.isRegularFile(it) && it.fileName.toString().endsWith(".part") }
                                .forEach { runCatching { Files.deleteIfExists(it) } }
                        }
                        val files = Files.walk(cache).use { s ->
                            s.filter { Files.isRegularFile(it) }.toList()
                        }
                        var total = files.sumOf { Files.size(it) }
                        files.sortedBy { Files.getLastModifiedTime(it).toMillis() }.forEach { f ->
                            if (total > keepBytes) {
                                val sz = Files.size(f)
                                runCatching { Files.deleteIfExists(f) }
                                total -= sz
                            }
                        }
                    }
                    storageBytes = runCatching { dirSize(Launcher.gameDir) }.getOrDefault(0L)
                }
            }
            clearing = false
            cacheMsg = I18n.tr("Cleared")
        }
    }
    ModalScroll {
        // Content storage
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Content storage"), color = ModalText, fontSize = 13.sp)
            Text(
                storageBytes?.let { "%.2f GiB ${I18n.tr("used")} • ${settings.keepUnusedGiB} GiB ${I18n.tr("kept")}".format(it / 1073741824.0) } ?: I18n.tr("Calculating"),
                color = ModalDim,
                fontSize = 12.sp,
            )
        }
        val frac = ((storageBytes ?: 0L) / 1073741824.0 / 100.0).toFloat().coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF2E3138)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(ModalAccent),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Keep unused downloads"), color = ModalText, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = keepText,
                    onValueChange = { t ->
                        keepText = t.filter { it.isDigit() }.take(3)
                        keepText.toIntOrNull()?.let { onUpdate { keepUnusedGiB = it.coerceIn(0, 100) } }
                    },
                    singleLine = true,
                    colors = modalFieldColors(),
                    modifier = Modifier.width(60.dp),
                    suffix = { Text("GiB", color = ModalDim, fontSize = 11.sp) },
                )
            }
        }
        Text(I18n.tr("Keep up to this much unused content for future installs. Keeping more can save download time."), color = ModalDim, fontSize = 11.sp)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF3A2A2A))
                .border(1.dp, Color(0xFF6E3A3A), RoundedCornerShape(50))
                .clickable(enabled = !clearing) { clearing = true }
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(if (clearing) I18n.tr("Clearing...") else (cacheMsg ?: I18n.tr("Clear unused")), color = Color(0xFFE8A0A0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        ModalDivider()
        // App directory
        ModalSectionTitle(I18n.tr("App directory"))
        val clipboard = LocalClipboardManager.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ModalBg2)
                .border(1.dp, ModalBorder, RoundedCornerShape(10.dp))
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF14161C))
                        .border(1.dp, ModalBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(Launcher.gameDir.toString(), color = ModalText, fontSize = 12.sp, maxLines = 1)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E3138))
                        .clickable {
                            clipboard.setText(AnnotatedString(Launcher.gameDir.toString()))
                            cacheMsg = I18n.tr("Copied")
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.ContentCopy, "Copy", tint = ModalDim, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf<Pair<String, () -> Unit>>(
                    I18n.tr("Open in File Explorer") to {
                        runCatching { Desktop.getDesktop().open(Launcher.gameDir.toFile()) }
                    },
                    I18n.tr("Change directory") to {
                        runCatching {
                            val fc = javax.swing.JFileChooser().apply {
                                dialogTitle = "Select app directory"
                                fileSelectionMode = javax.swing.JFileChooser.DIRECTORIES_ONLY
                            }
                            if (fc.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                                val dir = fc.selectedFile.toPath()
                                scope.launch(Dispatchers.IO) {
                                    Launcher.setGameDir(dir)
                                    onUpdate { appDir = dir.toString() }
                                    storageBytes = runCatching { dirSize(Launcher.gameDir) }.getOrDefault(0L)
                                    dirMsg = I18n.tr("Applied")
                                }
                            }
                        }
                    },
                ).forEach { (label, action) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2E3138))
                            .border(1.dp, ModalBorder, RoundedCornerShape(50))
                            .clickable(onClick = action)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(label, color = ModalText, fontSize = 12.sp)
                    }
                }
            }
            dirMsg?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = ModalAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        ModalDivider()
        // Concurrency sliders
        ConcurrencyRow(I18n.tr("Maximum concurrent downloads"), I18n.tr("Number of files the app can download at once. Lower this if downloads are unreliable on your connection."), 1..10, settings.maxDownloads) { onUpdate { maxDownloads = it } }
        ConcurrencyRow(I18n.tr("Maximum concurrent writes"), I18n.tr("Number of files the app can write to disk at once. Lower this if you frequently encounter I/O errors."), 1..50, settings.maxWrites) { onUpdate { maxWrites = it } }
    }
}

@Composable
private fun ConcurrencyRow(title: String, desc: String, range: IntRange, value: Int, onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(value.toString()) }
    var fromField by remember { mutableStateOf(false) }
    LaunchedEffect(value) {
        if (!fromField) text = value.toString()
        fromField = false
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, color = ModalText, fontSize = 13.sp)
            OutlinedTextField(
                value = text,
                onValueChange = { t ->
                    text = t.filter { it.isDigit() }.take(3)
                    val v = text.toIntOrNull()
                    if (v != null && v in range) { fromField = true; onChange(v) }
                },
                singleLine = true,
                colors = modalFieldColors(),
                modifier = Modifier.width(70.dp),
            )
        }
        Text(desc, color = ModalDim, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Slider(
            value = value.toFloat(),
            onValueChange = { nv -> onChange(nv.toInt().coerceIn(range)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            modifier = Modifier.fillMaxWidth().height(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = ModalAccent,
                inactiveTrackColor = Color(0xFF3A3D42),
                activeTickColor = ModalAccent,
                inactiveTickColor = Color.Transparent,
            ),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${range.first}", color = ModalDim, fontSize = 10.sp)
            Text("${range.last}", color = ModalDim, fontSize = 10.sp)
        }
    }
}

private fun dirSize(dir: Path): Long {
    var total = 0L
    Files.walk(dir).use { s ->
        s.filter { Files.isRegularFile(it) }.forEach { total += Files.size(it) }
    }
    return total
}

// ---------- tab: Troubleshooting ----------

@Composable
private fun TroubleshootingTab(
    settings: Settings,
    onUpdate: (Settings.() -> Unit) -> Unit,
    onReset: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var status by remember { mutableStateOf<String?>(null) }
    ModalScroll {
        TroubleRow(I18n.tr("Clear cache"), I18n.tr("Clear cached data and download it again. The app may load more slowly until the cache is rebuilt."), Icons.Filled.Delete, I18n.tr("Clear cache")) {
            runCatching {
                Launcher.gameDir.resolve("cache").toFile().deleteRecursively()
                status = I18n.tr("Cache cleared")
            }
        }
        TroubleRow(I18n.tr("Open backups folder"), I18n.tr("Backups of important app data are stored here in case you need to recover them later."), Icons.Filled.Folder, I18n.tr("Open backups folder")) {
            runCatching {
                val b = Launcher.gameDir.resolve("backups")
                Files.createDirectories(b)
                listOf("settings.json", "instances.json").forEach { f ->
                    val src = Launcher.gameDir.resolve(f)
                    if (src.exists()) Files.copy(src, b.resolve(f), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                }
                Desktop.getDesktop().open(b.toFile())
            }
        }
        TroubleRow(I18n.tr("Export debug info"), I18n.tr("Export app logs and diagnostic data as a ZIP file to share with support."), Icons.Filled.Share, I18n.tr("Export debug info")) {
            runCatching {
                val d = Launcher.gameDir.resolve("debug")
                Files.createDirectories(d)
                val zip = d.resolve("debug-info-${System.currentTimeMillis()}.zip")
                java.util.zip.ZipOutputStream(Files.newOutputStream(zip)).use { z ->
                    z.putNextEntry(java.util.zip.ZipEntry("debug-info.txt"))
                    z.write(
                        ("Seyrix MC Launcher 0.1.0\n" +
                            "OS: ${System.getProperty("os.name")} ${System.getProperty("os.version")}\n" +
                            "Java: ${System.getProperty("java.version")} ${System.getProperty("java.vendor")}\n" +
                            "Theme: ${settings.theme}\nRAM: ${settings.ramMb} MB\n" +
                            "Instances: ${Instances.load().size}\n").toByteArray()
                    )
                    z.closeEntry()
                    val sj = Launcher.gameDir.resolve("settings.json")
                    if (sj.exists()) {
                        z.putNextEntry(java.util.zip.ZipEntry("settings.json"))
                        z.write(Files.readAllBytes(sj))
                        z.closeEntry()
                    }
                }
                Desktop.getDesktop().open(d.toFile())
                status = I18n.tr("Debug info exported")
            }
        }
        TroubleRow(I18n.tr("Copy ad details"), I18n.tr("Seen an inappropriate ad? Copy its details and send them to support."), Icons.Filled.ContentCopy, I18n.tr("Copy ad details")) {
            clipboard.setText(AnnotatedString("Seyrix MC Launcher — no ads to report"))
            status = I18n.tr("Copied to clipboard")
        }
        status?.let { Text(it, color = ModalAccent, fontSize = 12.sp) }
        ModalDivider()
        ModalSectionTitle(I18n.tr("Settings backup"))
        TroubleRow(I18n.tr("Export settings"), I18n.tr("Save your current settings to exported-settings.json in the app directory."), Icons.Filled.Share, I18n.tr("Export")) {
            runCatching { onExport(); status = I18n.tr("Settings exported") }
        }
        TroubleRow(I18n.tr("Import settings"), I18n.tr("Load settings from a previously exported JSON file."), Icons.Filled.Folder, I18n.tr("Import")) {
            runCatching { onImport(); status = I18n.tr("Import dialog opened") }
        }
        TroubleRow(I18n.tr("Reset to defaults"), I18n.tr("Restore every setting to its default value."), Icons.Filled.Delete, I18n.tr("Reset")) {
            onReset()
            status = I18n.tr("Settings reset")
        }
        ModalDivider()
        ModalToggleRow(
            title = I18n.tr("Always show inspect details"),
            desc = I18n.tr("Show the Inspect details action while an install is queued or running. It is always available for failed or interrupted installs."),
            checked = settings.alwaysShowInspect,
        ) { onUpdate { alwaysShowInspect = it } }
    }
}

@Composable
private fun TroubleRow(title: String, desc: String, icon: ImageVector, buttonLabel: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, color = ModalText, fontSize = 13.sp)
            Text(desc, color = ModalDim, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF2E3138))
                .border(1.dp, ModalBorder, RoundedCornerShape(50))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(buttonLabel, color = ModalText, fontSize = 12.sp)
        }
    }
}

// ---------- shared field widgets ----------

@Composable
private fun SettingNumberField(label: String, helper: String, value: Int, enabled: Boolean = true, onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(value.toString()) }
    var fromField by remember { mutableStateOf(false) }
    LaunchedEffect(value) {
        if (!fromField) text = value.toString()
        fromField = false
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(label, color = ModalText, fontSize = 13.sp)
            Text(helper, color = ModalDim, fontSize = 11.sp)
        }
        OutlinedTextField(
            value = text,
            enabled = enabled,
            onValueChange = { t ->
                text = t.filter { it.isDigit() }.take(4)
                val v = text.toIntOrNull()
                if (v != null) {
                    fromField = true
                    onChange(v)
                }
            },
            singleLine = true,
            colors = modalFieldColors(),
            modifier = Modifier.width(90.dp),
        )
    }
}

@Composable
private fun MemoryControl(valueMb: Int, onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(valueMb.toString()) }
    var fromField by remember { mutableStateOf(false) }
    LaunchedEffect(valueMb) {
        if (!fromField) text = valueMb.toString()
        fromField = false
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                value = valueMb.toFloat(),
                onValueChange = { onChange((it / 128f).roundToInt() * 128) },
                valueRange = 512f..65253f,
                steps = ((65253 - 512) / 128) - 1,
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = ModalAccent,
                    inactiveTrackColor = Color(0xFF3A3D42),
                    activeTickColor = ModalAccent,
                    inactiveTickColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { t ->
                    text = t.filter { it.isDigit() }.take(5)
                    val v = text.toIntOrNull()
                    if (v != null && v in 512..65253) {
                        fromField = true
                        onChange(v)
                    }
                },
                singleLine = true,
                colors = modalFieldColors(),
                suffix = { Text("MB", color = ModalDim, fontSize = 11.sp) },
                modifier = Modifier.width(110.dp),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("512 MB", color = ModalDim, fontSize = 10.sp)
            Text("65253 MB", color = ModalDim, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SettingTextField(
    label: String,
    helper: String,
    placeholder: String,
    value: String,
    singleLine: Boolean,
    onChange: (String) -> Unit,
) {
    Column {
        Text(label, color = ModalText, fontSize = 13.sp)
        Text(helper, color = ModalDim, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder, color = ModalDim, fontSize = 12.sp) },
            singleLine = singleLine,
            colors = modalFieldColors(),
            minLines = if (singleLine) 1 else 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppLogo(size: Dp) {
    val bmp = remember {
        runCatching {
            Thread.currentThread().contextClassLoader.getResourceAsStream("logo.png")
                ?.use { org.jetbrains.skia.Image.makeFromEncoded(it.readBytes()).toComposeImageBitmap() }
        }.getOrNull()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = "Seyrix logo",
            modifier = Modifier.width(size).aspectRatio(bmp.width.toFloat() / bmp.height),
        )
    }
}

@Composable
private fun fmtPlay(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

@Composable
private fun InstancesPage(
    instances: List<Instance>,
    selectedInstance: Instance?,
    compact: Boolean,
    showPlayTime: Boolean,
    showWorldsTab: Boolean,
    showFilesTab: Boolean,
    showScreenshotsTab: Boolean,
    onSelect: (Instance) -> Unit,
    onPlayInstance: (Instance) -> Unit,
    onBrowseMods: (Instance) -> Unit,
    logs: androidx.compose.runtime.snapshots.SnapshotStateList<String>,
    onCreate: () -> Unit,
    onDelete: (Instance) -> Unit,
) {
    var detailFor by remember { mutableStateOf<Instance?>(null) }
    var detailTabKey by remember { mutableStateOf("Content") }
    Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(I18n.tr("Instances"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
            ) { Text(I18n.tr("+ NEW INSTANCE"), fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(20.dp))
        if (instances.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(I18n.tr("No instances yet"), color = TextDim, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                Text(I18n.tr("Create one to play with mods and separate saves."), color = TextDim, fontSize = 12.sp)
                Spacer(Modifier.height(20.dp))
                OutlinedButton(onClick = onCreate) { Text(I18n.tr("CREATE INSTANCE")) }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(instances) { inst ->
                    val isSel = inst.id == selectedInstance?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSel) AccentPurpleDark else CardBg, RoundedCornerShape(10.dp))
                            .border(1.dp, if (isSel) AccentPurple else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { detailFor = inst; detailTabKey = "Content" }
                            .padding(if (compact) 10.dp else 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    inst.name,
                                    color = TextPrimary,
                                    fontSize = if (compact) 14.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { detailFor = inst; detailTabKey = "Content" },
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    inst.loader.uppercase(),
                                    color = AccentPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(CardBg, RoundedCornerShape(50))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                                if (isSel) {
                                    Spacer(Modifier.width(10.dp))
                                    Text(I18n.tr("selected"), color = AccentPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                if (showPlayTime && inst.playSeconds > 0) {
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        "⏱ ${fmtPlay(inst.playSeconds)}",
                                        color = TextDim,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .background(CardBg, RoundedCornerShape(50))
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (!compact) {
                                Spacer(Modifier.height(4.dp))
                                Text("Minecraft ${inst.versionId}", color = TextDim, fontSize = 12.sp)
                                if (inst.loaderVersion != null) {
                                    Text("${I18n.tr("Loader")} ${inst.loader} ${inst.loaderVersion}", color = TextDim, fontSize = 11.sp)
                                }
                            } else {
                                Spacer(Modifier.width(8.dp))
                                Text("MC ${inst.versionId}", color = TextDim, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { onSelect(inst) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
                        ) { Text(I18n.tr("PLAY")) }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            I18n.tr("MODS"),
                            color = AccentPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onBrowseMods(inst) }.padding(8.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            I18n.tr("DELETE"),
                            color = DangerRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onDelete(inst) }.padding(8.dp),
                        )
                    }
                }
            }
        }
    }
    detailFor?.let { inst ->
        InstanceDetailPage(
            inst = inst,
            initialTabKey = detailTabKey,
            showWorldsTab = showWorldsTab,
            showFilesTab = showFilesTab,
            showScreenshotsTab = showScreenshotsTab,
            showPlayTime = showPlayTime,
            logs = logs,
            onClose = { detailFor = null },
            onPlay = { onPlayInstance(inst) },
            onBrowseMods = { onBrowseMods(inst) },
            onDelete = { onDelete(inst); detailFor = null },
        )
    }
}

/** Full instance detail page — Modrinth-style header, pill tabs, content manager. */
@Composable
private fun InstanceDetailPage(
    inst: Instance,
    initialTabKey: String = "Content",
    showWorldsTab: Boolean,
    showFilesTab: Boolean,
    showScreenshotsTab: Boolean,
    showPlayTime: Boolean,
    logs: androidx.compose.runtime.snapshots.SnapshotStateList<String>,
    onClose: () -> Unit,
    onPlay: () -> Unit,
    onBrowseMods: () -> Unit,
    onDelete: () -> Unit,
) {
    val dir = Instances.gameDir(inst)
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var moreOpen by remember { mutableStateOf(false) }
    var uploadMsg by remember { mutableStateOf<String?>(null) }

    data class TabDef(val key: String, val label: String, val icon: ImageVector)
    val tabDefs = buildList {
        add(TabDef("Content", I18n.tr("Content"), Icons.Filled.Home))
        if (showFilesTab) add(TabDef("Files", I18n.tr("Files"), Icons.Filled.Folder))
        if (showWorldsTab) add(TabDef("Worlds", I18n.tr("Worlds"), Icons.Filled.Public))
        add(TabDef("Logs", I18n.tr("Logs"), Icons.Filled.Terminal))
        if (showScreenshotsTab) add(TabDef("Screenshots", I18n.tr("Screenshots"), Icons.Filled.Collections))
        add(TabDef("Share", I18n.tr("Share"), Icons.Filled.Share))
    }
    if (tab >= tabDefs.size) tab = 0
    val current = tabDefs[tab].key
    LaunchedEffect(Unit) {
        tabDefs.indexOfFirst { it.key == initialTabKey }.takeIf { it >= 0 }?.let { tab = it }
    }

    fun uploadFiles() {
        runCatching {
            val fc = javax.swing.JFileChooser().apply {
                dialogTitle = "Upload files to ${inst.name}"
                isMultiSelectionEnabled = true
            }
            if (fc.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                val mods = dir.resolve("mods")
                Files.createDirectories(mods)
                fc.selectedFiles.forEach { f ->
                    Files.copy(f.toPath(), mods.resolve(f.name), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                }
                uploadMsg = "${fc.selectedFiles.size} file(s) uploaded"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF16181A))) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 20.dp)) {
            // ---------- header ----------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(AccentPurpleDark, AccentPink.copy(alpha = 0.6f))))
                        .border(1.dp, ModalBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(inst.loader.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(inst.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${inst.loader} ${inst.versionId}", color = Color(0xFF9AA0A6), fontSize = 12.sp)
                        if (showPlayTime) {
                            Text("  •  ", color = Color(0xFF9AA0A6), fontSize = 12.sp)
                            Text(
                                if (inst.playSeconds > 0) fmtPlay(inst.playSeconds) else I18n.tr("Never played"),
                                color = Color(0xFF9AA0A6),
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                // Play
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1BD96A))
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 22.dp, vertical = 9.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Color(0xFF14181A), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(I18n.tr("Play"), color = Color(0xFF14181A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(10.dp))
                // gear → open instance folder
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2A2D31))
                        .clickable { runCatching { Desktop.getDesktop().open(dir.toFile()) } },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Settings, I18n.tr("Settings"), tint = Color(0xFF9AA0A6), modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                // more options
                Box {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2A2D31))
                            .clickable { moreOpen = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.MoreVert, null, tint = Color(0xFF9AA0A6), modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(I18n.tr("Open folder")) },
                            onClick = { moreOpen = false; runCatching { Desktop.getDesktop().open(dir.toFile()) } },
                        )
                        DropdownMenuItem(
                            text = { Text(I18n.tr("Delete instance"), color = DangerRed) },
                            onClick = { moreOpen = false; onDelete() },
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // ---------- pill tab bar ----------
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1B1D1F))
                    .border(1.dp, Color(0xFF2A2D31), RoundedCornerShape(50))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                tabDefs.forEachIndexed { i, t ->
                    val sel = tab == i
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (sel) Color(0xFF1B4D32) else Color.Transparent)
                            .clickable { tab = i }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            t.icon, null,
                            tint = if (sel) Color(0xFF1BD96A) else Color(0xFF9AA0A6),
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            t.label,
                            color = if (sel) Color(0xFF1BD96A) else Color(0xFF9AA0A6),
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ---------- content ----------
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (current) {
                    "Content" -> Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF22252A)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Inventory2, null, tint = Color(0xFF4A4F55), modifier = Modifier.size(36.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(I18n.tr("No content installed"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(I18n.tr("Browse or upload projects to get started"), color = Color(0xFF9AA0A6), fontSize = 12.sp)
                        uploadMsg?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = Color(0xFF1BD96A), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF2A2D31))
                                    .border(1.dp, Color(0xFF3A3D42), RoundedCornerShape(50))
                                    .clickable { uploadFiles() }
                                    .padding(horizontal = 18.dp, vertical = 9.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Upload, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(I18n.tr("Upload files"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF1BD96A))
                                    .clickable(onClick = onBrowseMods)
                                    .padding(horizontal = 18.dp, vertical = 9.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Explore, null, tint = Color(0xFF14181A), modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text(I18n.tr("Browse content"), color = Color(0xFF14181A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    "Logs" -> LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(logs.takeLast(300)) { line ->
                            Text(
                                line,
                                color = if (line.startsWith("ERROR") || line.contains("Exception")) DangerRed else Color(0xFF1BD96A),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                    }
                    "Share" -> Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Filled.Share, null, tint = Color(0xFF4A4F55), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(I18n.tr("Sharing is not available yet"), color = Color(0xFF9AA0A6), fontSize = 13.sp)
                    }
                    else -> {
                        val sub = when (current) {
                            "Worlds" -> "saves"
                            "Screenshots" -> "screenshots"
                            else -> ""
                        }
                        val filter: (Path) -> Boolean = when (current) {
                            "Screenshots" -> ({ it.fileName.toString().endsWith(".png", true) })
                            else -> ({ true })
                        }
                        var files by remember { mutableStateOf<List<Path>>(emptyList()) }
                        LaunchedEffect(current, inst.id) {
                            files = withContext(Dispatchers.IO) {
                                runCatching {
                                    if (current == "Files") {
                                        Files.walk(dir).use { s -> s.filter { Files.isRegularFile(it) }.toList() }
                                    } else {
                                        Files.list(dir.resolve(sub)).use { it.toList() }
                                    }.filter(filter).sortedByDescending { Files.getLastModifiedTime(it).toMillis() }
                                }.getOrDefault(emptyList())
                            }
                        }
                        if (files.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(I18n.tr("Nothing here yet."), color = Color(0xFF9AA0A6), fontSize = 13.sp)
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(files.take(300)) { f ->
                                    val rel = runCatching { dir.relativize(f).toString() }.getOrDefault(f.fileName.toString())
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1B1D1F))
                                            .clickable { runCatching { Desktop.getDesktop().open(f.toFile()) } }
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(rel, color = Color.White, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                        Text(I18n.tr("OPEN"), color = Color(0xFF1BD96A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            Spacer(Modifier.height(10.dp))
            // ---------- close ----------
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    I18n.tr("Close"),
                    color = Color(0xFF9AA0A6),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF2A2D31))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstancePage(
    versions: List<String>,
    onCreate: (Instance) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var version by remember { mutableStateOf<String?>(null) }
    var loader by remember { mutableStateOf("vanilla") }
    var versionOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(I18n.tr("Create instance"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .width(440.dp)
                .background(CardBg, RoundedCornerShape(10.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(32) },
                label = { Text(I18n.tr("Instance name")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Version picker
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { versionOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(version ?: I18n.tr("Select Minecraft version"), color = TextPrimary)
                }
                DropdownMenu(expanded = versionOpen, onDismissRequest = { versionOpen = false }) {
                    versions.take(60).forEach { v ->
                        DropdownMenuItem(text = { Text(v) }, onClick = { version = v; versionOpen = false })
                    }
                }
            }

            // Loader picker
            Text(I18n.tr("Mod loader"), color = TextDim, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("vanilla" to "Vanilla", "fabric" to "Fabric").forEach { (id, label) ->
                    val selected = loader == id
                    Box(
                        modifier = Modifier
                            .background(if (selected) AccentPurpleDark else CardBg, RoundedCornerShape(8.dp))
                            .border(1.dp, if (selected) AccentPurple else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { loader = id }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(label, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (loader == "fabric") {
                Text(I18n.tr("Fabric loader will be downloaded automatically on first play."), color = TextDim, fontSize = 11.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text(I18n.tr("Cancel")) }
                Button(
                    onClick = {
                        if (name.isNotBlank() && version != null) {
                            onCreate(
                                Instance(
                                    id = "${Instances.slug(name)}-${System.currentTimeMillis() % 100000}",
                                    name = name.trim(),
                                    versionId = version!!,
                                    loader = loader,
                                )
                            )
                        }
                    },
                    enabled = name.isNotBlank() && version != null,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(46.dp),
                ) { Text(I18n.tr("Create"), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun NameDialog(initial: String, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = {},
        title = { Text(I18n.tr("Welcome!")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(I18n.tr("Pick a username to play offline:"))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(16) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onSave(text.trim()) }, enabled = text.isNotBlank()) {
                Text(I18n.tr("Save"))
            }
        },
    )
}

@Composable
private fun MinecraftHead(skin: ImageBitmap, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val pixelSize = this.size.width.roundToInt().coerceAtLeast(1)
        val target = IntSize(pixelSize, pixelSize)
        drawImage(
            image = skin,
            srcOffset = IntOffset(8, 8),
            srcSize = IntSize(8, 8),
            dstSize = target,
            filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
        )
        if (skin.height >= 64) {
            drawImage(
                image = skin,
                srcOffset = IntOffset(40, 8),
                srcSize = IntSize(8, 8),
                dstSize = target,
                filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
            )
        }
    }
}

@Composable
private fun ProfilePage(displayName: String, uuid: String, isMsa: Boolean) {
    val scope = rememberCoroutineScope()
    var customSkin by remember { mutableStateOf<ImageBitmap?>(null) }
    var skinTex by remember { mutableStateOf<ImageBitmap?>(null) }
    var skinChanged by remember { mutableStateOf(false) }
    var rotationReset by remember { mutableIntStateOf(0) }
    var skinAnimation by remember { mutableStateOf(true) }

    LaunchedEffect(displayName) {
        customSkin = null
        skinTex = null
        customSkin = withContext(Dispatchers.IO) { SkinStateStore.load(displayName) }
    }

    LaunchedEffect(displayName, skinTex, customSkin) {
        if (SkinStateStore.activeOwner == displayName) {
            SkinStateStore.publish(displayName, customSkin ?: skinTex)
        }
    }

    LaunchedEffect(uuid, customSkin) {
        val custom = customSkin
        skinTex = if (custom != null && custom.width == 64 && custom.height == 64) {
            custom
        } else {
            withContext(Dispatchers.IO) {
                listOf(
                    "https://crafatar.com/skins/$uuid",
                    "https://minotar.net/skin/$uuid",
                ).firstNotNullOfOrNull { url ->
                    runCatching {
                        org.jetbrains.skia.Image.makeFromEncoded(Modrinth.fetchBytes(url)).toComposeImageBitmap()
                    }.getOrNull()?.takeIf { it.width == 64 && it.height == 64 }
                }
            }
        }
    }

    fun pickSkin() {
        val dialog = java.awt.FileDialog(null as java.awt.Frame?, "Choose skin PNG", java.awt.FileDialog.LOAD)
        dialog.isVisible = true
        val dir = dialog.directory
        val file = dialog.file
        if (dir == null || file == null) return
        scope.launch(Dispatchers.IO) {
            val uploaded = SkinStateStore.persist(displayName, Path.of(dir, file))
            if (uploaded != null) withContext(Dispatchers.Main) {
                customSkin = uploaded
                SkinStateStore.publish(displayName, uploaded)
                skinChanged = true
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(I18n.tr("Profile"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(28.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(300.dp)
                        .background(CardBg, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val tex = customSkin?.takeIf { it.width == 64 && it.height in setOf(32, 64) } ?: skinTex
                    Skin3DViewer(
                        tex,
                        Modifier.fillMaxWidth().height(300.dp),
                        resetToken = rotationReset,
                        animate = skinAnimation,
                    )
                }
                TextButton(onClick = { rotationReset++ }) { Text("Reset rotation") }
                TextButton(onClick = { skinAnimation = !skinAnimation }) {
                    Text(if (skinAnimation) "Pause animation" else "Play animation")
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(displayName, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text(uuid, color = TextDim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text(
                    if (isMsa) I18n.tr("Microsoft account") else I18n.tr("Offline player"),
                    color = AccentPurple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (skinChanged) Text(I18n.tr("Custom skin set (preview)"), color = AccentPink, fontSize = 12.sp)
                Text(
                    if (isMsa) I18n.tr("Skin comes from your Microsoft account.")
                    else I18n.tr("Note: offline players can't change their in-game skin without a skin mod — this is a local preview."),
                    color = TextDim,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { pickSkin() }) { Text(I18n.tr("CHANGE SKIN (PNG)")) }
            }
        }
    }
}

fun main() = application {
    val state = rememberWindowState(size = DpSize(980.dp, 620.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "Seyrix MC Launcher",
        state = state,
        undecorated = true,
        transparent = true,
    ) {
        LaunchedEffect(Unit) {
            installLauncherTaskbarIcon()
            delay(250)
            installLauncherWindowIcons()
        }
        val windowShapeListener = remember {
            object : ComponentAdapter() {
                override fun componentResized(event: ComponentEvent) {
                    val resizedWindow = event.component as? java.awt.Window ?: return
                    val frame = resizedWindow as? Frame
                    val maximized = frame != null &&
                        (frame.extendedState and Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
                    applyRoundedWindowShape(resizedWindow, maximized)
                }
            }
        }
        LaunchedEffect(windowShapeListener) {
            repeat(20) {
                val targetWindow = launcherWindow()
                if (targetWindow != null) {
                    targetWindow.addComponentListener(windowShapeListener)
                    applyRoundedWindowShape(targetWindow, state.placement == WindowPlacement.Maximized)
                    return@LaunchedEffect
                }
                delay(50)
            }
            System.err.println("Could not find the launcher window to round its corners")
        }
        DisposableEffect(windowShapeListener) {
            onDispose { launcherWindow()?.removeComponentListener(windowShapeListener) }
        }
        LaunchedEffect(state.placement) {
            delay(60)
            launcherWindow()?.let { applyRoundedWindowShape(it, state.placement == WindowPlacement.Maximized) }
        }
        val titleBarLogo = remember {
            Settings::class.java.getResourceAsStream("/taskbar-icon.png")?.use(ImageIO::read)?.toComposeImageBitmap()
        }
        Box(
            Modifier.fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(BgDark),
        ) {
            Column(Modifier.fillMaxSize()) {
                WindowDraggableArea(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.fillMaxWidth().height(38.dp).background(BgDark),
                    ) {
                        Row(
                            Modifier.align(Alignment.CenterStart).padding(start = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TrafficLightButton(Color(0xFFFF5F57), "Close") { exitApplication() }
                            TrafficLightButton(Color(0xFFFEBC2E), "Minimize") { state.isMinimized = true }
                            TrafficLightButton(Color(0xFF28C840), "Maximize") {
                                state.placement = if (state.placement == WindowPlacement.Maximized) {
                                    WindowPlacement.Floating
                                } else {
                                    WindowPlacement.Maximized
                                }
                            }
                        }
                        Row(
                            Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            titleBarLogo?.let {
                                Image(it, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                "Seyrix MC Launcher",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) { App() }
            }
        }
    }
}

@Composable
private fun TrafficLightButton(color: Color, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(13.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClickLabel = label, onClick = onClick),
    )
}
