package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppIconOption
import com.example.data.AppIconStyle
import com.example.data.AppThemeOption
import com.example.data.ProductEntry
import com.example.data.ReleaseUpdateInfo
import com.example.data.UpdateCheckResult
import com.example.data.UpdateChecker
import com.example.data.UserSettings
import com.example.ui.theme.ChocolateBackground
import com.example.ui.theme.MonoBackground
import com.example.ui.theme.NewsreaderFontFamily
import com.example.ui.theme.OmeletteBackground
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.graphics.Shape

@Composable
fun SettingsScreen(
    settings: UserSettings,
    allProducts: List<ProductEntry>,
    nowMillis: Long,
    cloudSync: CloudSyncUiState = CloudSyncUiState(),
    flatButtonsEnabled: Boolean = false,
    onBackClick: () -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleFlatButtons: (Boolean) -> Unit = {},
    onToggleCountDayOne: (Boolean) -> Unit,
    onFontScaleChange: (Float) -> Unit = {},
    onSelectAppIcon: (AppIconOption) -> Unit = {},
    onSelectIconStyle: (AppIconStyle) -> Unit = {},
    onClearFinished: () -> Unit,
    onResetAllData: () -> Unit,
    onUpdateGithubRepo: (String) -> Unit = {},
    onSyncWithGmail: ((String) -> Unit) -> Unit = {},
    onRestoreFromGmail: ((String) -> Unit) -> Unit = {},
    onDisconnectGmail: (() -> Unit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackClick()
    }

    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showClearFinishedDialog by rememberSaveable { mutableStateOf(false) }
    var showResetAllDialog by rememberSaveable { mutableStateOf(false) }
    var showRestoreBackupDialog by rememberSaveable { mutableStateOf(false) }
    var footerTapCount by remember { mutableIntStateOf(0) }
    var showEasterEggDialog by rememberSaveable { mutableStateOf(false) }
    var isCheckingUpdates by remember { mutableStateOf(false) }
    var updateResultInfo by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
    var showConfigureRepoDialog by rememberSaveable { mutableStateOf(false) }
    var repoConfigError by rememberSaveable { mutableStateOf<String?>(null) }

    val finishedCount = allProducts.count { !it.isActive }

    val seamBackgroundColor = if (settings.darkModeEnabled) {
        Color(0xFF000000)
    } else {
        when (settings.selectedTheme) {
            AppThemeOption.CLASSIC_WHITE -> Color(0xFFF3F4F6)
            AppThemeOption.CHOCOLATE_MILKSHAKE -> Color(0xFFEBE0D3)
            AppThemeOption.BREAD_OMELETTE -> Color(0xFFF5ECCB)
        }
    }

    val cardSurfaceColor = if (settings.darkModeEnabled) {
        Color(0xFF141518)
    } else {
        when (settings.selectedTheme) {
            AppThemeOption.CLASSIC_WHITE -> Color(0xFFFFFFFF)
            AppThemeOption.CHOCOLATE_MILKSHAKE -> Color(0xFFF7EFE6)
            AppThemeOption.BREAD_OMELETTE -> Color(0xFFFFFAEA)
        }
    }

    fun performUpdateCheck(repoToCheck: String) {
        if (isCheckingUpdates) return
        isCheckingUpdates = true
        repoConfigError = null
        coroutineScope.launch {
            val result = UpdateChecker.checkForUpdates(
                rawRepoInput = repoToCheck,
                installedVersionName = BuildConfig.VERSION_NAME,
                installedRunNumber = BuildConfig.GITHUB_RUN_NUMBER
            )
            isCheckingUpdates = false
            when (result) {
                is UpdateCheckResult.Success -> {
                    onUpdateGithubRepo(result.resolvedRepo)
                    updateResultInfo = result.info
                }
                is UpdateCheckResult.Error -> {
                    repoConfigError = result.message
                    showConfigureRepoDialog = true
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = seamBackgroundColor,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        val listState = rememberLazyListState()
        val density = LocalDensity.current
        val expandRangeDp = 96.dp
        val expandRangePx = with(density) { expandRangeDp.toPx() }
        val collapseFraction by remember(expandRangePx) {
            derivedStateOf {
                if (listState.firstVisibleItemIndex > 0) {
                    1f
                } else {
                    (listState.firstVisibleItemScrollOffset.toFloat() / expandRangePx.coerceAtLeast(1f))
                        .coerceIn(0f, 1f)
                }
            }
        }
        val isScrolled by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
            }
        }
        val contentGraphicsLayer = rememberGraphicsLayer()
        val headerBlurLayer = rememberGraphicsLayer()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(seamBackgroundColor)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            contentGraphicsLayer.record {
                                drawRect(seamBackgroundColor)
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(contentGraphicsLayer)
                        },
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        end = 0.dp,
                        top = innerPadding.calculateTopPadding() + 84.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "header_expand_spacer") {
                        Spacer(modifier = Modifier.height(expandRangeDp))
                    }

                    // Card 0: Gmail Cloud Sync & Backup
                    item(key = "section_gmail_sync") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            GmailBackupSyncCardContent(
                                cloudSync = cloudSync,
                                onSyncClick = {
                                    onSyncWithGmail { msg ->
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = msg,
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                },
                                onRestoreClick = {
                                    if (allProducts.isNotEmpty()) {
                                        showRestoreBackupDialog = true
                                    } else {
                                        onRestoreFromGmail { msg ->
                                            coroutineScope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    message = msg,
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }
                                },
                                onDisconnectClick = {
                                    onDisconnectGmail {
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = "Disconnected Gmail sync. Local items kept on device.",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Card 1: Dark Mode (Appearance)
                    item(key = "section_dark_mode") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            SettingsCardHeader(
                                icon = appIconVector(AppIconId.Moon),
                                title = "Appearance"
                            )
                            SettingsToggleRow(
                                icon = null,
                                title = "Dark Mode",
                                subtitle = "Switch to a sleek dark surface palette",
                                checked = settings.darkModeEnabled,
                                onCheckedChange = onToggleDarkMode,
                                testTag = "toggle_dark_mode"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                            SettingsToggleRow(
                                icon = null,
                                title = "Flat Buttons",
                                subtitle = "Use classic flat buttons instead of pop-out shadows",
                                checked = flatButtonsEnabled,
                                onCheckedChange = onToggleFlatButtons,
                                testTag = "toggle_flat_buttons"
                            )
                        }
                    }

                    // Card 2: Background Atmosphere (Themes)
                    item(key = "section_themes") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            SettingsCardHeader(
                                icon = appIconVector(AppIconId.Palette),
                                title = "Background Atmosphere"
                            )
                            ThemeSelectorRow(
                                selectedTheme = settings.selectedTheme,
                                darkModeEnabled = settings.darkModeEnabled,
                                onSelectTheme = onSelectTheme
                            )
                        }
                    }

                    // Card 3: App Icons & In-App Icon Style
                    item(key = "section_app_icons") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            AppIconSelectorSection(
                                selectedIcon = settings.selectedAppIcon,
                                onSelectIcon = { option ->
                                    if (option != settings.selectedAppIcon) {
                                        onSelectAppIcon(option)
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = "App icon switched to ${option.displayName}",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                },
                                selectedIconStyle = settings.selectedIconStyle,
                                onSelectIconStyle = onSelectIconStyle
                            )
                        }
                    }

                    // Card 4: Display Preferences (Font Size Slider + Day 1 Toggle)
                    item(key = "pref_day_one") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            SettingsCardHeader(
                                icon = appIconVector(AppIconId.CalendarBlank),
                                title = "Display"
                            )
                            FontSizeSliderSection(
                                fontScale = settings.fontScale,
                                onFontScaleChange = onFontScaleChange
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                            SettingsToggleRow(
                                icon = null,
                                title = "Count start day as Day 1",
                                subtitle = "New products start at 1 day used instead of 0 days on the first day",
                                checked = settings.countStartDayAsDayOne,
                                onCheckedChange = onToggleCountDayOne,
                                testTag = "toggle_count_day_one"
                            )
                        }
                    }

                    // Card 4: Data & History Management
                    item(key = "section_data") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            SettingsCardHeader(
                                icon = appIconVector(AppIconId.Export),
                                title = "Data & History"
                            )
                            SettingsActionRow(
                                icon = appIconVector(AppIconId.Export),
                                title = "Export product log",
                                subtitle = if (allProducts.isEmpty()) {
                                    "No tracked products to export yet"
                                } else {
                                    "Share a summary of all ${allProducts.size} tracked products"
                                },
                                buttonLabel = "Export",
                                enabled = allProducts.isNotEmpty(),
                                onClick = {
                                    val exportText = buildExportSummary(
                                        products = allProducts,
                                        nowMillis = nowMillis,
                                        countStartAsDayOne = settings.countStartDayAsDayOne
                                    )
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Rosaline Product Lifespan Log")
                                        putExtra(Intent.EXTRA_TEXT, exportText)
                                    }
                                    val chooser = Intent.createChooser(sendIntent, "Export Product Log")
                                    runCatching { context.startActivity(chooser) }
                                },
                                testTag = "export_log_button"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                            SettingsActionRow(
                                icon = appIconVector(AppIconId.Broom),
                                title = "Clear finished products",
                                subtitle = if (finishedCount == 0) {
                                    "No finished items in your list"
                                } else {
                                    "Remove $finishedCount finished ${if (finishedCount == 1) "item" else "items"} while keeping active timers"
                                },
                                buttonLabel = "Clear",
                                enabled = finishedCount > 0,
                                onClick = { showClearFinishedDialog = true },
                                testTag = "clear_finished_button"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                            SettingsActionRow(
                                icon = appIconVector(AppIconId.Trash),
                                title = "Reset all product data",
                                subtitle = if (allProducts.isEmpty()) {
                                    "Database is currently empty"
                                } else {
                                    "Permanently delete all ${allProducts.size} active and finished items"
                                },
                                buttonLabel = "Reset",
                                enabled = allProducts.isNotEmpty(),
                                isDestructive = true,
                                onClick = { showResetAllDialog = true },
                                testTag = "reset_all_data_button"
                            )
                        }
                    }

                    // Card 5: About & Updates
                    item(key = "section_about") {
                        EdgeToEdgeSettingsCard(cardColor = cardSurfaceColor) {
                            SettingsCardHeader(
                                icon = appIconVector(AppIconId.Info),
                                title = "About"
                            )
                            SettingsActionRow(
                                icon = appIconVector(AppIconId.ArrowsClockwise),
                                title = "Check for updates",
                                subtitle = if (isCheckingUpdates) {
                                    "Checking github.com/${settings.githubRepo}/releases for new builds…"
                                } else {
                                    "Check GitHub Releases (${settings.githubRepo}) for a newer APK build"
                                },
                                buttonLabel = if (isCheckingUpdates) "Checking…" else "Check",
                                enabled = !isCheckingUpdates,
                                onClick = { performUpdateCheck(settings.githubRepo) },
                                testTag = "check_updates_button"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 36.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PopOutButton(
                                    onClick = {
                                        repoConfigError = null
                                        showConfigureRepoDialog = true
                                    },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = popOutLightContainerColor(),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = popOutLightBorderStroke(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    minWidth = 0.dp,
                                    minHeight = 36.dp,
                                    modifier = Modifier.testTag("set_release_repo_button")
                                ) {
                                    Text(
                                        text = "Set Release Repo",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                PopOutButton(
                                    onClick = {
                                        val repoSlug = UpdateChecker.parseRepoInput(settings.githubRepo)
                                            .ifBlank { "lalith0918/Rosaline" }
                                        val url = "https://github.com/$repoSlug/releases"
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = popOutLightContainerColor(),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = popOutLightBorderStroke(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    minWidth = 0.dp,
                                    minHeight = 36.dp,
                                    modifier = Modifier.testTag("open_releases_page_button")
                                ) {
                                    Text(
                                        text = "Open Release Page",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 16.dp),
                                thickness = 0.6.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.Info),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    val versionLabel = if (BuildConfig.GITHUB_RUN_NUMBER.isNotBlank()) {
                                        "Rosaline · Version ${BuildConfig.VERSION_NAME} (Build #${BuildConfig.GITHUB_RUN_NUMBER})"
                                    } else {
                                        "Rosaline · Version ${BuildConfig.VERSION_NAME}"
                                    }
                                    Text(
                                        text = versionLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Stored locally on your device with optional Gmail cloud backup.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Minimal left-aligned brand signature footer (21 taps unlocks the hidden dedication note)
                    item(key = "dedication_note") {
                        val footerInteractionSource = remember { MutableInteractionSource() }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .reboundPress(
                                    interactionSource = footerInteractionSource,
                                    pressedScale = 0.96f
                                )
                                .clickable(
                                    interactionSource = footerInteractionSource,
                                    indication = null,
                                    onClick = {
                                        val nextCount = footerTapCount + 1
                                        if (nextCount >= 21) {
                                            footerTapCount = 0
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                            showEasterEggDialog = true
                                        } else {
                                            footerTapCount = nextCount
                                        }
                                    }
                                )
                                .padding(top = 28.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
                                .testTag("dedication_note"),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Rosaline",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 46.sp,
                                    lineHeight = 48.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-1.4).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.52f)
                            )
                            Text(
                                text = "Crafted with Love, Abi",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                // Blurred sticky header overlay matching Home Page header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(seamBackgroundColor)
                            .clipToBounds()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .blur(
                                    radius = 6.dp,
                                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                                )
                                .drawBehind {
                                    val w = size.width.toInt()
                                    val h = size.height.toInt()
                                    if (w > 0 && h > 0) {
                                        headerBlurLayer.record(size = IntSize(w, h)) {
                                            drawRect(seamBackgroundColor)
                                            drawLayer(contentGraphicsLayer)
                                        }
                                        drawLayer(headerBlurLayer)
                                    }
                                }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to seamBackgroundColor.copy(alpha = 0.34f),
                                        0.75f to seamBackgroundColor.copy(alpha = 0.28f),
                                        1.0f to seamBackgroundColor.copy(alpha = 0.22f)
                                    )
                                )
                        )
                    }

                    val backButtonAlpha = (1f - collapseFraction * 1.6f).coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = innerPadding.calculateTopPadding() + lerp(36.dp, 14.dp, collapseFraction),
                                bottom = lerp(14.dp, 10.dp, collapseFraction),
                                start = 20.dp,
                                end = 20.dp
                            )
                            .height(lerp(110.dp, 46.dp, collapseFraction))
                    ) {
                        if (backButtonAlpha > 0f) {
                            val backInteractionSource = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = onBackClick,
                                enabled = collapseFraction < 0.6f,
                                interactionSource = backInteractionSource,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.TopStart)
                                    .offset(
                                        x = (-12).dp,
                                        y = lerp((-6).dp, (-48).dp, collapseFraction)
                                    )
                                    .alpha(backButtonAlpha)
                                    .reboundPress(
                                        interactionSource = backInteractionSource,
                                        pressedScale = 0.85f,
                                        enabled = collapseFraction < 0.6f
                                    )
                                    .testTag("settings_back_button")
                            ) {
                                Icon(
                                    imageVector = appIconVector(
                                        id = AppIconId.CaretLeft,
                                        style = com.example.data.AppIconStyle.BOLD
                                    ),
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.requiredSize(34.dp)
                                )
                            }
                        }

                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = lerp(34.sp, 24.sp, collapseFraction),
                                lineHeight = lerp(38.sp, 28.sp, collapseFraction),
                                letterSpacing = (-0.8).sp
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(y = lerp(56.dp, 8.dp, collapseFraction))
                                .testTag("settings_heading")
                        )
                    }

                    if (isScrolled) {
                        HorizontalDivider(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
    }

    if (showEasterEggDialog) {
        DedicationEasterEggDialog(
            onDismiss = { showEasterEggDialog = false }
        )
    }

    if (showRestoreBackupDialog) {
        ConfirmSettingsDialog(
            title = "Restore Gmail backup?",
            body = "This will replace your current items on this device with the backup stored in ${cloudSync.signedInEmail ?: "your Gmail account"}.",
            confirmText = "Restore",
            onDismiss = { showRestoreBackupDialog = false },
            onConfirm = {
                showRestoreBackupDialog = false
                onRestoreFromGmail { msg ->
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = msg,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        )
    }

    if (showClearFinishedDialog) {
        ConfirmSettingsDialog(
            title = "Clear finished products?",
            body = "This will remove all $finishedCount finished products from your list. Active timers will continue running.",
            confirmText = "Clear Finished",
            onDismiss = { showClearFinishedDialog = false },
            onConfirm = {
                showClearFinishedDialog = false
                onClearFinished()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Cleared finished products",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )
    }

    if (showResetAllDialog) {
        ConfirmSettingsDialog(
            title = "Reset all product data?",
            body = "This will permanently delete all active and finished products from your device.",
            confirmText = "Delete Everything",
            onDismiss = { showResetAllDialog = false },
            onConfirm = {
                showResetAllDialog = false
                onResetAllData()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "All product logs have been reset",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )
    }

    updateResultInfo?.let { info ->
        UpdateResultDialog(
            info = info,
            onDismiss = { updateResultInfo = null },
            onDownloadUpdate = {
                val targetUrl = info.apkDownloadUrl ?: info.htmlUrl
                updateResultInfo = null
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                }
            },
            onOpenReleasePage = {
                val pageUrl = info.htmlUrl
                updateResultInfo = null
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pageUrl)))
                }
            }
        )
    }

    if (showConfigureRepoDialog) {
        ConfigureRepoDialog(
            currentRepo = settings.githubRepo,
            errorMessage = repoConfigError,
            onDismiss = {
                showConfigureRepoDialog = false
                repoConfigError = null
            },
            onSaveAndCheck = { newRepo ->
                val parsed = UpdateChecker.parseRepoInput(newRepo).ifBlank { newRepo.trim() }
                onUpdateGithubRepo(parsed)
                showConfigureRepoDialog = false
                repoConfigError = null
                performUpdateCheck(parsed)
            }
        )
    }
}

@Composable
private fun EdgeToEdgeSettingsCard(
    cardColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(0.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = cardColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsCardHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GmailBackupSyncCardContent(
    cloudSync: CloudSyncUiState,
    onSyncClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onDisconnectClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = appIconVector(
                if (cloudSync.isSignedIn) AppIconId.CloudCheck else AppIconId.CloudArrowUp
            ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "Gmail Backup & Sync",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (!cloudSync.isSignedIn) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Back up with Gmail",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Sync your tracked products and settings with your Gmail account so your backup is automatically restored whenever you reinstall Rosaline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PopOutButton(
                onClick = onSyncClick,
                enabled = !cloudSync.isSyncing,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sync_gmail_button")
            ) {
                if (cloudSync.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Connecting & Syncing…",
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = appIconVector(AppIconId.EnvelopeSimple),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sync with Gmail",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    } else {
        val lastSyncedLabel = remember(cloudSync.lastSyncedMillis) {
            cloudSync.lastSyncedMillis?.let { millis ->
                val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                "Last synced · ${fmt.format(Date(millis))}"
            } ?: "Connected · Ready to back up"
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = cloudSync.signedInEmail ?: cloudSync.signedInDisplayName ?: "Connected Gmail Account",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$lastSyncedLabel · Auto-backup enabled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PopOutButton(
                    onClick = onSyncClick,
                    enabled = !cloudSync.isSyncing,
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_now_gmail_button")
                ) {
                    if (cloudSync.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Syncing…",
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Icon(
                            imageVector = appIconVector(AppIconId.CloudArrowUp),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sync Now",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                PopOutButton(
                    onClick = onRestoreClick,
                    enabled = !cloudSync.isSyncing,
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = popOutLightContainerColor(),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = popOutLightBorderStroke(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("restore_backup_button")
                ) {
                    Icon(
                        imageVector = appIconVector(AppIconId.CloudArrowDown),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Restore",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            PopOutButton(
                onClick = onDisconnectClick,
                enabled = !cloudSync.isSyncing,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = popOutLightContainerColor(),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                border = popOutLightBorderStroke(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                minHeight = 38.dp,
                modifier = Modifier.testTag("disconnect_gmail_button")
            ) {
                Text(
                    text = "Disconnect Gmail",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }

    cloudSync.errorMessage?.let { err ->
        Text(
            text = err,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppIconSelectorSection(
    selectedIcon: AppIconOption,
    onSelectIcon: (AppIconOption) -> Unit,
    selectedIconStyle: AppIconStyle,
    onSelectIconStyle: (AppIconStyle) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = appIconVector(AppIconId.AppWindow),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "Icons",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "App Icon",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Choose how Rosaline appears on your home screen",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppIconOption.entries.forEach { option ->
                val isSelected = option == selectedIcon
                val bgDrawable = when (option) {
                    AppIconOption.DEFAULT -> R.drawable.ic_launcher_background
                    AppIconOption.INVERTED -> R.drawable.ic_launcher_inverted_background
                }
                val fgDrawable = when (option) {
                    AppIconOption.DEFAULT -> R.drawable.ic_launcher_foreground
                    AppIconOption.INVERTED -> R.drawable.ic_launcher_inverted_foreground
                }

                val isFlat = LocalFlatButtonsEnabled.current
                val tileShape = RoundedCornerShape(18.dp)
                val tileColor = if (isFlat) {
                    if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                } else {
                    popOutLightContainerColor()
                }

                val tileInteractionSource = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onSelectIcon(option) },
                    shape = tileShape,
                    color = tileColor,
                    border = if (isSelected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else if (isFlat) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    } else {
                        popOutLightBorderStroke()
                    },
                    interactionSource = tileInteractionSource,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .reboundPress(
                            interactionSource = tileInteractionSource,
                            pressedScale = 0.94f
                        )
                        .testTag("app_icon_option_${option.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (!isFlat) {
                                    Modifier.popOutButtonShadow(
                                        shape = tileShape,
                                        isDarkFill = tileColor.luminance() < 0.35f
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = 0.8.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(18.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = bgDrawable),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Image(
                                painter = painterResource(id = fgDrawable),
                                contentDescription = "${option.displayName} app icon",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(1.32f)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.CheckCircle),
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Icon Style",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Choose Regular, Filled, Bold, Light, or Thin for in-app icons",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppIconStyle.entries.forEach { styleOption ->
                val isSelected = styleOption == selectedIconStyle
                PopOutButton(
                    onClick = { onSelectIconStyle(styleOption) },
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        popOutLightContainerColor()
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    border = if (isSelected) {
                        BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        popOutLightBorderStroke()
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("icon_style_option_${styleOption.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = appIconVector(id = AppIconId.Sparkle, style = styleOption),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = styleOption.displayName,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FontSizeSliderSection(
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit
) {
    val clampedScale = fontScale.coerceIn(0.85f, 1.25f)
    val percent = kotlin.math.round(clampedScale * 100f).toInt()
    val sizeDescriptor = when {
        percent <= 90 -> "Small"
        percent < 100 -> "Compact"
        percent == 100 -> "Default"
        percent <= 115 -> "Large"
        else -> "Extra Large"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = appIconVector(AppIconId.TextAa),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Font Size",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$percent% · $sizeDescriptor",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (percent != 100) {
                PopOutButton(
                    onClick = { onFontScaleChange(1.0f) },
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = popOutLightContainerColor(),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = popOutLightBorderStroke(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    minWidth = 0.dp,
                    minHeight = 34.dp,
                    modifier = Modifier.testTag("font_size_reset_button")
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "A",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Slider(
                value = clampedScale,
                onValueChange = { raw ->
                    val snapped = (kotlin.math.round(raw * 20f) / 20f).coerceIn(0.85f, 1.25f)
                    onFontScaleChange(snapped)
                },
                valueRange = 0.85f..1.25f,
                steps = 7,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    activeTickColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                    inactiveTickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("font_size_slider")
            )

            Text(
                text = "A",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Every bottle and routine, tracked with care.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeSelectorRow(
    selectedTheme: AppThemeOption,
    darkModeEnabled: Boolean,
    onSelectTheme: (AppThemeOption) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Choose your preferred light theme tone",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppThemeOption.entries.forEach { option ->
                val isSelected = !darkModeEnabled && option == selectedTheme
                val swatchColor = when (option) {
                    AppThemeOption.CLASSIC_WHITE -> MonoBackground
                    AppThemeOption.CHOCOLATE_MILKSHAKE -> ChocolateBackground
                    AppThemeOption.BREAD_OMELETTE -> OmeletteBackground
                }

                PopOutButton(
                    onClick = { onSelectTheme(option) },
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        popOutLightContainerColor()
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    border = if (isSelected) {
                        BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        popOutLightBorderStroke()
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("theme_option_${option.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(color = swatchColor, shape = CircleShape)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) {
                                    Color.White.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = option.displayName,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector?,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    enabled: Boolean,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isDestructive) {
            PopOutButton(
                onClick = onClick,
                enabled = enabled,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier.testTag(testTag)
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            PopOutButton(
                onClick = onClick,
                enabled = enabled,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = popOutLightContainerColor(),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = popOutLightBorderStroke(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier.testTag(testTag)
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ConfirmSettingsDialog(
    title: String,
    body: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(12.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            PopOutButton(
                onClick = onConfirm,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("confirm_settings_dialog_button")
            ) {
                Text(
                    text = confirmText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = com.example.ui.theme.AppButtonSquircle,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

private fun buildExportSummary(
    products: List<ProductEntry>,
    nowMillis: Long,
    countStartAsDayOne: Boolean
): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    val sb = StringBuilder()
    sb.appendLine("Rosaline. — Product Lifespan Log")
    sb.appendLine("--------------------------------")
    products.forEach { item ->
        val days = item.elapsedDaysCount(nowMillis, countStartAsDayOne)
        val startStr = formatter.format(Date(item.startTimeMillis))
        val statusStr = if (item.isActive) {
            "In Use (Started $startStr)"
        } else {
            val endStr = formatter.format(Date(item.endTimeMillis ?: nowMillis))
            "Finished ($startStr – $endStr)"
        }
        val tagSuffix = if (!item.tag.isNullOrBlank() && !item.tag.equals(item.name, ignoreCase = true)) {
            " (${item.tag})"
        } else {
            ""
        }
        sb.appendLine("• ${item.name}$tagSuffix: $days ${if (days == 1L) "day" else "days"} [$statusStr]")
    }
    return sb.toString()
}

@Composable
private fun UpdateResultDialog(
    info: ReleaseUpdateInfo,
    onDismiss: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onOpenReleasePage: () -> Unit
) {
    val sizeMbText = if (info.apkSizeBytes > 0L) {
        String.format(Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0))
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(12.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (info.isNewerThanInstalled) {
                    "New Update Available!"
                } else {
                    "You're Up to Date"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (info.isNewerThanInstalled) {
                        "A newer release (${info.latestVersionDisplay}) is available on your GitHub Release page."
                    } else {
                        "You are currently running the latest version (${info.installedVersionDisplay})."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Installed: ${info.installedVersionDisplay}\nLatest Release: ${info.releaseName} (${info.latestVersionDisplay})" +
                        (if (info.apkFileName != null) "\nAPK: ${info.apkFileName}${if (sizeMbText != null) " ($sizeMbText)" else ""}" else ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (info.body.isNotBlank()) {
                    Text(
                        text = info.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            PopOutButton(
                onClick = onDownloadUpdate,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("download_update_apk_button")
            ) {
                Text(
                    text = if (info.isNewerThanInstalled) {
                        if (info.apkDownloadUrl != null) "Update Now (APK)" else "Open Release"
                    } else {
                        if (info.apkDownloadUrl != null) "Download APK" else "View Release"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (info.apkDownloadUrl != null) {
                    TextButton(
                        onClick = onOpenReleasePage,
                        shape = com.example.ui.theme.AppButtonSquircle,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = "Release Page",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    shape = com.example.ui.theme.AppButtonSquircle,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    )
}

@Composable
private fun ConfigureRepoDialog(
    currentRepo: String,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSaveAndCheck: (String) -> Unit
) {
    var repoText by rememberSaveable(currentRepo) { mutableStateOf(currentRepo) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(12.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "GitHub Release Repository",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Enter your GitHub repository (owner/repo) or paste your GitHub Releases URL to check for new APK builds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = repoText,
                    onValueChange = { repoText = it },
                    label = { Text("GitHub Repo or Release URL") },
                    placeholder = { Text("lalith0918/Rosaline") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )
            }
        },
        confirmButton = {
            PopOutButton(
                onClick = { onSaveAndCheck(repoText) },
                enabled = repoText.isNotBlank(),
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("save_and_check_repo_button")
            ) {
                Text(
                    text = "Save & Check",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = com.example.ui.theme.AppButtonSquircle,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

@Composable
private fun DedicationEasterEggDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Surface(
                shape = com.example.ui.theme.SquircleShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = appIconVector(AppIconId.Heart),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = "For You, Ammu",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = NewsreaderFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dedication_easter_egg_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "I created this little app especially for you, Ammu. It's my way of putting a little thought and care into the everyday things you do. Thank you for being a part of my life and making it all the more beautiful. I hope this little creation reminds you how much your presence means to me.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 27.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "With love,\nAbi",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 26.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            PopOutButton(
                onClick = onDismiss,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("close_easter_egg_dialog_button")
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}


