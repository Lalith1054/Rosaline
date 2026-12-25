package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ProductEntry
import com.example.ui.theme.ChocolateSurface
import com.example.ui.theme.OmeletteSurface
import com.example.ui.theme.RosalineVermilion
import com.example.ui.theme.SoftCardChocolate
import com.example.ui.theme.SoftCardGreyDark
import com.example.ui.theme.SoftCardGreyLight
import com.example.ui.theme.SoftCardOmelette
import com.example.ui.theme.SoftSheetDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ProductTrackerScreen(
    viewModel: ProductTrackerViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Refresh timestamp whenever the user brings the app back to the foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Silently sign in & retrieve cloud backup on fresh install if previously authorized
    LaunchedEffect(Unit) {
        viewModel.attemptAutoSignInAndRestore(context) { restoredMessage ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = restoredMessage,
                    duration = SnackbarDuration.Long
                )
            }
        }
    }

    val isAddTakeoverOpen = uiState.isAddDialogOpen && uiState.editingProduct == null
    val isEditSheetOpen = uiState.editingProduct != null
    val activePage = if (uiState.isSettingsOpen) ActiveScreenPage.SETTINGS else ActiveScreenPage.HOME
    val isSecondPageOpen = isEditSheetOpen
    val sheetProgress by animateFloatAsState(
        targetValue = if (isSecondPageOpen) 1f else 0f,
        animationSpec = ReboundSprings.SheetProgress,
        label = "sheet_stack_progress"
    )
    val density = LocalDensity.current
    val topStatusInsetPx = WindowInsets.safeDrawing.getTop(density).toFloat()

    AnimatedContent(
        targetState = activePage,
        transitionSpec = {
            if (targetState == ActiveScreenPage.SETTINGS) {
                (slideInHorizontally(
                    initialOffsetX = { (it * 0.28f).toInt() },
                    animationSpec = ReboundSprings.PageOffset
                ) + fadeIn(ReboundSprings.PageFloat)) togetherWith
                    (slideOutHorizontally(
                        targetOffsetX = { -(it * 0.14f).toInt() },
                        animationSpec = ReboundSprings.PageOffset
                    ) + fadeOut(ReboundSprings.PageFloat))
            } else {
                (slideInHorizontally(
                    initialOffsetX = { -(it * 0.14f).toInt() },
                    animationSpec = ReboundSprings.PageOffset
                ) + fadeIn(ReboundSprings.PageFloat)) togetherWith
                    (slideOutHorizontally(
                        targetOffsetX = { (it * 0.28f).toInt() },
                        animationSpec = ReboundSprings.PageOffset
                    ) + fadeOut(ReboundSprings.PageFloat))
            }
        },
        label = "home_settings_page_transition",
        modifier = modifier.fillMaxSize()
    ) { page ->
        when (page) {
            ActiveScreenPage.SETTINGS -> {
                SettingsScreen(
                    settings = uiState.userSettings,
                    allProducts = uiState.allProducts,
                    nowMillis = uiState.nowMillis,
                    cloudSync = uiState.cloudSync,
                    flatButtonsEnabled = uiState.flatButtonsEnabled,
                    onBackClick = { viewModel.closeSettings() },
                    onSelectTheme = { viewModel.setSelectedTheme(it) },
                    onToggleDarkMode = { viewModel.setDarkModeEnabled(it) },
                    onToggleFlatButtons = { viewModel.setFlatButtonsEnabled(it) },
                    onToggleCountDayOne = { viewModel.setCountStartDayAsDayOne(it) },
                    onFontScaleChange = { viewModel.setFontScale(it) },
                    onSelectAppIcon = { viewModel.setSelectedAppIcon(context, it) },
                    onSelectIconStyle = { viewModel.setSelectedIconStyle(it) },
                    onClearFinished = { viewModel.clearFinishedProducts() },
                    onResetAllData = { viewModel.clearAllProducts() },
                    onUpdateGithubRepo = { viewModel.setGithubRepo(it) },
                    onSyncWithGmail = { onMessage -> viewModel.syncWithGmail(context, onMessage) },
                    onRestoreFromGmail = { onMessage -> viewModel.restoreBackupFromCloud(onMessage) },
                    onDisconnectGmail = { onDone -> viewModel.disconnectGmail(context, onDone) },
                    modifier = Modifier.fillMaxSize()
                )
            }

            ActiveScreenPage.HOME -> {
                val hapticFeedback = LocalHapticFeedback.current
                val takeoverExpansion = remember { Animatable(0f) }
                var containerHeightPx by remember { mutableFloatStateOf(0f) }
                val navBarBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
                val restTrayHeightDp = 78.dp + navBarBottomDp
                val restTrayHeightPx = with(density) { restTrayHeightDp.toPx() }
                val topInsetDp = WindowInsets.statusBars.let {
                    with(density) { it.getTop(density).toDp() }
                }

                // Keep expansion smoothly synced with ViewModel state (open via tap / close via back or save)
                LaunchedEffect(isAddTakeoverOpen) {
                    val target = if (isAddTakeoverOpen) 1f else 0f
                    if (kotlin.math.abs(takeoverExpansion.value - target) > 0.005f) {
                        takeoverExpansion.animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.86f,
                                stiffness = if (isAddTakeoverOpen) 310f else 340f
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .onSizeChanged { containerHeightPx = it.height.toFloat() }
                ) {
                    val expansion = takeoverExpansion.value
                    val travelDistancePx = (containerHeightPx - restTrayHeightPx).coerceAtLeast(1f)

                    // Layer 1: Full-screen black takeover sitting underneath and smoothly revealing as the white sheet rises
                    if (expansion > 0.01f || isAddTakeoverOpen) {
                        BlackAddProductTakeover(
                            availableTags = uiState.userSettings.allAvailableTags,
                            isFullyOpen = isAddTakeoverOpen && expansion > 0.94f,
                            onDismiss = {
                                coroutineScope.launch {
                                    viewModel.closeAddDialog()
                                    takeoverExpansion.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.86f,
                                            stiffness = 340f
                                        )
                                    )
                                }
                            },
                            onConfirmAdd = { productName, selectedTag, imageUri, startTimeMillis ->
                                viewModel.addProduct(productName, selectedTag, imageUri, startTimeMillis)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val revealAlpha = ((expansion - 0.14f) / 0.56f).coerceIn(0f, 1f)
                                    alpha = revealAlpha
                                    translationY = (1f - expansion) * 76.dp.toPx()
                                }
                        )
                    }

                    // Layer 2: Main white/themed rounded-bottom sheet — title, settings, filters & cards ALL glide upward with the swipe
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = restTrayHeightDp)
                            .graphicsLayer {
                                val clampedProgress = sheetProgress.coerceAtLeast(0f)
                                val scale = (1f - (0.09f * clampedProgress)).coerceIn(0.85f, 1.02f)
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                translationY = ((topStatusInsetPx + 6.dp.toPx()) * clampedProgress) - (expansion * travelDistancePx)
                                val topRadiusPx = (22.dp.toPx() * clampedProgress).coerceAtLeast(0f)
                                val bottomRadiusPx = 38.dp.toPx()
                                shape = RoundedCornerShape(
                                    topStart = topRadiusPx.toDp(),
                                    topEnd = topRadiusPx.toDp(),
                                    bottomStart = bottomRadiusPx.toDp(),
                                    bottomEnd = bottomRadiusPx.toDp()
                                )
                                clip = true
                            }
                    ) {
                        val sheetBackgroundColor = if (uiState.userSettings.darkModeEnabled) {
                            SoftSheetDark
                        } else {
                            when (uiState.userSettings.selectedTheme) {
                                com.example.data.AppThemeOption.CLASSIC_WHITE -> Color(0xFFFFFFFF)
                                com.example.data.AppThemeOption.CHOCOLATE_MILKSHAKE -> ChocolateSurface
                                com.example.data.AppThemeOption.BREAD_OMELETTE -> OmeletteSurface
                            }
                        }

                        val cardSurfaceColor = if (uiState.userSettings.darkModeEnabled) {
                            SoftCardGreyDark
                        } else {
                            when (uiState.userSettings.selectedTheme) {
                                com.example.data.AppThemeOption.CLASSIC_WHITE -> SoftCardGreyLight
                                com.example.data.AppThemeOption.CHOCOLATE_MILKSHAKE -> SoftCardChocolate
                                com.example.data.AppThemeOption.BREAD_OMELETTE -> SoftCardOmelette
                            }
                        }

                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                containerColor = sheetBackgroundColor,
                                snackbarHost = {
                                    SnackbarHost(
                                        hostState = snackbarHostState,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            ) { _ ->
                                val listState = rememberLazyListState()
                                val expandRangeDp = 44.dp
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
                                        .background(sheetBackgroundColor),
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
                                                        drawRect(sheetBackgroundColor)
                                                        this@drawWithContent.drawContent()
                                                    }
                                                    drawLayer(contentGraphicsLayer)
                                                }
                                                .testTag("product_list"),
                                            contentPadding = PaddingValues(
                                                start = 20.dp,
                                                end = 20.dp,
                                                top = topInsetDp + 96.dp,
                                                bottom = 24.dp
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)
                                        ) {
                                            if (uiState.allProducts.isNotEmpty()) {
                                                item(key = "summary_and_filters") {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(bottom = 4.dp)
                                                            .animateItem(
                                                                fadeInSpec = ReboundSprings.ItemFade,
                                                                placementSpec = ReboundSprings.ItemPlacement,
                                                                fadeOutSpec = ReboundSprings.ItemFade
                                                            ),
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        TrackerSummaryBanner(
                                                            activeCount = uiState.activeCount,
                                                            finishedCount = uiState.finishedCount
                                                        )
                                                        FilterPillsRow(
                                                            selectedFilter = uiState.selectedFilter,
                                                            onSelectFilter = viewModel::setFilter
                                                        )
                                                    }
                                                }
                                            }

                                            if (uiState.allProducts.isEmpty()) {
                                                item(key = "empty_all") {
                                                    EmptyProductsCard(
                                                        cardColor = cardSurfaceColor,
                                                        isSyncing = uiState.cloudSync.isSyncing,
                                                        isSignedIn = uiState.cloudSync.isSignedIn,
                                                        onRestoreFromGmail = {
                                                            viewModel.syncWithGmail(context) { message ->
                                                                coroutineScope.launch {
                                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                                    snackbarHostState.showSnackbar(
                                                                        message = message,
                                                                        duration = SnackbarDuration.Short
                                                                    )
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.animateItem(
                                                            fadeInSpec = ReboundSprings.ItemFade,
                                                            placementSpec = ReboundSprings.ItemPlacement,
                                                            fadeOutSpec = ReboundSprings.ItemFade
                                                        )
                                                    )
                                                }
                                            } else if (uiState.filteredProducts.isEmpty()) {
                                                item(key = "empty_filter") {
                                                    EmptyFilterCard(
                                                        cardColor = cardSurfaceColor,
                                                        onResetFilter = { viewModel.setFilter(ProductFilter.ALL) },
                                                        modifier = Modifier.animateItem(
                                                            fadeInSpec = ReboundSprings.ItemFade,
                                                            placementSpec = ReboundSprings.ItemPlacement,
                                                            fadeOutSpec = ReboundSprings.ItemFade
                                                        )
                                                    )
                                                }
                                            } else {
                                                items(
                                                    items = uiState.filteredProducts,
                                                    key = { it.id }
                                                ) { product ->
                                                    ProductItemCard(
                                                        product = product,
                                                        nowMillis = uiState.nowMillis,
                                                        countStartAsDayOne = uiState.userSettings.countStartDayAsDayOne,
                                                        cardColor = cardSurfaceColor,
                                                        onStopClick = {
                                                            viewModel.stopProduct(product) { stoppedItem, days ->
                                                                val unit = if (days == 1L) "day" else "days"
                                                                coroutineScope.launch {
                                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                                    snackbarHostState.showSnackbar(
                                                                        message = context.getString(
                                                                            R.string.snackbar_stopped,
                                                                            stoppedItem.name,
                                                                            days,
                                                                            unit
                                                                        ),
                                                                        duration = SnackbarDuration.Short
                                                                    )
                                                                }
                                                            }
                                                        },
                                                        onRestartClick = {
                                                            viewModel.restartProduct(product) { restartedName ->
                                                                coroutineScope.launch {
                                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                                    snackbarHostState.showSnackbar(
                                                                        message = context.getString(
                                                                            R.string.snackbar_restarted,
                                                                            restartedName
                                                                        ),
                                                                        duration = SnackbarDuration.Short
                                                                    )
                                                                }
                                                            }
                                                        },
                                                        onEditClick = {
                                                            viewModel.openEditDialog(product)
                                                        },
                                                        onDeleteClick = {
                                                            viewModel.deleteProduct(product) { deletedItem ->
                                                                coroutineScope.launch {
                                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                                    val result = snackbarHostState.showSnackbar(
                                                                        message = context.getString(
                                                                            R.string.snackbar_deleted,
                                                                            deletedItem.name
                                                                        ),
                                                                        actionLabel = context.getString(R.string.snackbar_undo),
                                                                        duration = SnackbarDuration.Short
                                                                    )
                                                                    if (result == SnackbarResult.ActionPerformed) {
                                                                        viewModel.undoDelete(deletedItem)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.animateItem(
                                                            fadeInSpec = ReboundSprings.ItemFade,
                                                            placementSpec = ReboundSprings.ItemPlacement,
                                                            fadeOutSpec = ReboundSprings.ItemFade
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        // Minimal translucent sticky header with vermilion Rosaline wordmark
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.TopCenter)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .background(sheetBackgroundColor.copy(alpha = if (isScrolled) 0.92f else 1f))
                                                    .clipToBounds()
                                            ) {
                                                if (isScrolled) {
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
                                                                        drawRect(sheetBackgroundColor)
                                                                        drawLayer(contentGraphicsLayer)
                                                                    }
                                                                    drawLayer(headerBlurLayer)
                                                                }
                                                            }
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(
                                                            Brush.verticalGradient(
                                                                0.0f to sheetBackgroundColor.copy(alpha = if (isScrolled) 0.45f else 1f),
                                                                1.0f to sheetBackgroundColor.copy(alpha = if (isScrolled) 0.30f else 1f)
                                                            )
                                                        )
                                                )
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(
                                                        top = topInsetDp + lerp(28.dp, 12.dp, collapseFraction),
                                                        bottom = lerp(16.dp, 10.dp, collapseFraction),
                                                        start = 20.dp,
                                                        end = 12.dp
                                                    )
                                            ) {
                                                TrackerGreetingBar(
                                                    collapseFraction = collapseFraction,
                                                    onOpenSettings = { viewModel.openSettings() }
                                                )
                                            }

                                            if (isScrolled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.align(Alignment.BottomCenter),
                                                    thickness = 0.6.dp,
                                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Dimming overlay inside the receded first page when Add/Edit sheet opens
                            if (sheetProgress > 0.01f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = (0.36f * sheetProgress).coerceIn(0f, 1f)))
                                        .clickable(
                                            enabled = isSecondPageOpen,
                                            onClick = {
                                                when {
                                                    uiState.editingProduct != null -> viewModel.closeEditDialog()
                                                    uiState.isAddDialogOpen -> viewModel.closeAddDialog()
                                                }
                                            }
                                        )
                                )
                            }
                        }

                    // Layer 3: Interactive bottom swipe/tap tray ("↑ swipe to add") — fades out immediately as user swipes up
                    var isDraggingTray by remember { mutableStateOf(false) }
                    if (!isAddTakeoverOpen || isDraggingTray) {
                        val swipeInteractionSource = remember { MutableInteractionSource() }
                        val trayFadeAlpha = (1f - expansion * 4.5f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(restTrayHeightDp)
                                .align(Alignment.BottomCenter)
                                .pointerInput(travelDistancePx) {
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            isDraggingTray = true
                                        },
                                        onVerticalDrag = { _, dragAmount ->
                                            val deltaFraction = -dragAmount / travelDistancePx
                                            val next = (takeoverExpansion.value + deltaFraction).coerceIn(0f, 1f)
                                            coroutineScope.launch {
                                                takeoverExpansion.snapTo(next)
                                            }
                                        },
                                        onDragCancel = {
                                            val shouldOpen = takeoverExpansion.value >= 0.22f
                                            isDraggingTray = false
                                            coroutineScope.launch {
                                                if (shouldOpen) {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewModel.openAddDialog()
                                                    takeoverExpansion.animateTo(
                                                        targetValue = 1f,
                                                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 310f)
                                                    )
                                                } else {
                                                    takeoverExpansion.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 340f)
                                                    )
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            val shouldOpen = takeoverExpansion.value >= 0.22f
                                            isDraggingTray = false
                                            coroutineScope.launch {
                                                if (shouldOpen) {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewModel.openAddDialog()
                                                    takeoverExpansion.animateTo(
                                                        targetValue = 1f,
                                                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 310f)
                                                    )
                                                } else {
                                                    takeoverExpansion.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 340f)
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                                .clickable(
                                    enabled = !isDraggingTray && expansion < 0.12f,
                                    interactionSource = swipeInteractionSource,
                                    indication = null,
                                    onClick = {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.openAddDialog()
                                    }
                                )
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_nav_bar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .graphicsLayer {
                                        alpha = trayFadeAlpha
                                        translationY = -expansion * 28.dp.toPx()
                                    }
                                    .testTag("add_product_fab")
                            ) {
                                Icon(
                                    imageVector = appIconVector(
                                        id = AppIconId.ArrowLeft,
                                        style = com.example.data.AppIconStyle.BOLD
                                    ),
                                    contentDescription = stringResource(R.string.fab_add_product),
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(90f)
                                )
                                Text(
                                    text = stringResource(R.string.swipe_to_record),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // Keep the last editingProduct remembered during exit animation so the sheet doesn't flicker
                    var activeSheetProduct by remember { mutableStateOf<ProductEntry?>(null) }
                    if (uiState.editingProduct != null) {
                        activeSheetProduct = uiState.editingProduct
                    }

                    // Bottom-to-top Second Page Sheet for editing an existing product
                    AnimatedVisibility(
                        visible = isEditSheetOpen,
                        enter = slideInVertically(
                            initialOffsetY = { fullHeight -> fullHeight },
                            animationSpec = ReboundSprings.SheetOffset
                        ),
                        exit = slideOutVertically(
                            targetOffsetY = { fullHeight -> fullHeight },
                            animationSpec = ReboundSprings.SheetOffset
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val productBeingEdited = uiState.editingProduct ?: activeSheetProduct
                        val sheetSeamColor = if (uiState.userSettings.darkModeEnabled) {
                            Color(0xFF000000)
                        } else {
                            when (uiState.userSettings.selectedTheme) {
                                com.example.data.AppThemeOption.CLASSIC_WHITE -> Color(0xFFF3F4F6)
                                com.example.data.AppThemeOption.CHOCOLATE_MILKSHAKE -> Color(0xFFEBE0D3)
                                com.example.data.AppThemeOption.BREAD_OMELETTE -> Color(0xFFF5ECCB)
                            }
                        }
                        val sheetCardColor = if (uiState.userSettings.darkModeEnabled) {
                            Color(0xFF141518)
                        } else {
                            when (uiState.userSettings.selectedTheme) {
                                com.example.data.AppThemeOption.CLASSIC_WHITE -> Color(0xFFFFFFFF)
                                com.example.data.AppThemeOption.CHOCOLATE_MILKSHAKE -> Color(0xFFF7EFE6)
                                com.example.data.AppThemeOption.BREAD_OMELETTE -> Color(0xFFFFFAEA)
                            }
                        }
                        AddProductDialog(
                            availableTags = uiState.userSettings.allAvailableTags,
                            initialProduct = productBeingEdited,
                            seamBackgroundColor = sheetSeamColor,
                            cardSurfaceColor = sheetCardColor,
                            onCreateCustomTag = { newTag ->
                                viewModel.addCustomTag(newTag)
                            },
                            onDismiss = {
                                viewModel.closeEditDialog()
                            },
                            onConfirmAdd = { productName, selectedTag, imageUri, startTimeMillis ->
                                val editingTarget = uiState.editingProduct
                                if (editingTarget != null) {
                                    viewModel.updateProduct(
                                        product = editingTarget,
                                        name = productName,
                                        tag = selectedTag,
                                        imageUri = imageUri,
                                        startTimeMillis = startTimeMillis
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private enum class ActiveScreenPage {
    HOME,
    SETTINGS
}


@Composable
private fun TrackerGreetingBar(
    collapseFraction: Float,
    onOpenSettings: () -> Unit
) {
    val headingFontSize = lerp(34.sp, 24.sp, collapseFraction)
    val headingLineHeight = lerp(38.sp, 28.sp, collapseFraction)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = headingFontSize,
                lineHeight = headingLineHeight,
                letterSpacing = (-0.8).sp
            ),
            fontWeight = FontWeight.ExtraBold,
            color = RosalineVermilion,
            modifier = Modifier
                .weight(1f)
                .testTag("greeting_heading")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            val settingsBtnInteractionSource = remember { MutableInteractionSource() }
            IconButton(
                onClick = onOpenSettings,
                interactionSource = settingsBtnInteractionSource,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .reboundPress(
                        interactionSource = settingsBtnInteractionSource,
                        pressedScale = 0.85f
                    )
                    .testTag("open_settings_button")
            ) {
                val settingsIconSize = with(androidx.compose.ui.platform.LocalDensity.current) {
                    headingFontSize.toDp() * 0.82f
                }
                Icon(
                    imageVector = appIconVector(AppIconId.Gear),
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    modifier = Modifier.size(settingsIconSize)
                )
            }
        }
    }
}

@Composable
private fun TrackerSummaryBanner(
    activeCount: Int,
    finishedCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .testTag("summary_banner"),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$activeCount ${stringResource(R.string.summary_active_label)}",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = RosalineVermilion
        )
        Text(
            text = "·",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$finishedCount ${stringResource(R.string.summary_finished_label)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FilterPillsRow(
    selectedFilter: ProductFilter,
    onSelectFilter: (ProductFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag("filter_pills_row"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SegmentedFilterItem(
            selected = selectedFilter == ProductFilter.ALL,
            label = stringResource(R.string.filter_all),
            onClick = { onSelectFilter(ProductFilter.ALL) },
            testTag = "filter_all_chip"
        )
        SegmentedFilterItem(
            selected = selectedFilter == ProductFilter.ACTIVE,
            label = stringResource(R.string.filter_active),
            onClick = { onSelectFilter(ProductFilter.ACTIVE) },
            testTag = "filter_active_chip"
        )
        SegmentedFilterItem(
            selected = selectedFilter == ProductFilter.FINISHED,
            label = stringResource(R.string.filter_finished),
            onClick = { onSelectFilter(ProductFilter.FINISHED) },
            testTag = "filter_finished_chip"
        )
    }
}

@Composable
private fun SegmentedFilterItem(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onBackground
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.85f,
            stiffness = 460f
        ),
        label = "filterContentColor"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium.copy(
            fontSize = if (selected) 16.sp else 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
        color = contentColor,
        maxLines = 1,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .reboundPress(interactionSource = interactionSource, pressedScale = 0.92f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag)
    )
}

@Composable
private fun ProductItemCard(
    product: ProductEntry,
    nowMillis: Long,
    countStartAsDayOne: Boolean,
    cardColor: Color,
    onStopClick: () -> Unit,
    onRestartClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysUsed = product.elapsedDaysCount(nowMillis, countStartAsDayOne)
    val productBitmap = remember(product.imageUri) {
        product.imageUri?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }.getOrNull()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor
    ) {
        if (productBitmap != null) {
            val imageSquareSize = 104.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: 1:1 Square product photo with top-right circular tag badge
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, end = 4.dp)
                        .size(imageSquareSize)
                        .testTag("product_image_container_${product.id}")
                ) {
                    Image(
                        bitmap = productBitmap,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp)
                            )
                    )

                    if (!product.tag.isNullOrBlank()) {
                        Surface(
                            shape = com.example.ui.theme.SquircleShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(1.8.dp, cardColor),
                            modifier = Modifier
                                .size(26.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 5.dp, y = (-5).dp)
                                .testTag("product_tag_icon_${product.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = resolveTagIcon(product.tag),
                                    contentDescription = product.tag,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                // Right Side: Spacious layout matching the default card's breathing room
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .alignByBaseline()
                                        .testTag("product_name_${product.id}")
                                )

                                if (!product.tag.isNullOrBlank()) {
                                    ProductTagBadge(
                                        tag = product.tag,
                                        modifier = Modifier
                                            .alignByBaseline()
                                            .testTag("product_tag_${product.id}")
                                    )
                                }
                            }

                            Text(
                                text = formatDateRangeText(
                                    startMillis = product.startTimeMillis,
                                    endMillis = product.endTimeMillis,
                                    isActive = product.isActive
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        DaysUsedBadge(
                            days = daysUsed,
                            isActive = product.isActive,
                            productId = product.id,
                            topPadding = 2.dp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PopOutCircleIconButton(
                                onClick = onEditClick,
                                containerColor = popOutLightContainerColor(),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("edit_product_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.PencilSimple),
                                    contentDescription = "Edit product",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            PopOutCircleIconButton(
                                onClick = onDeleteClick,
                                containerColor = popOutLightContainerColor(),
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("delete_product_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.Trash),
                                    contentDescription = stringResource(R.string.btn_delete_product),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(2.dp))

                            if (product.isActive) {
                                PopOutButton(
                                    onClick = onStopClick,
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("stop_timer_button_${product.id}")
                                ) {
                                    Icon(
                                        imageVector = appIconVector(AppIconId.Stop),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.btn_stop_timer),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                PopOutButton(
                                    onClick = onRestartClick,
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = popOutLightContainerColor(),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = popOutLightBorderStroke(),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("restart_product_button_${product.id}")
                                ) {
                                    Icon(
                                        imageVector = appIconVector(AppIconId.ArrowsClockwise),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.btn_restart_product),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top Row: Tag Icon + Name + Category Tag + Date on Left, Days Used Hero Counter on Right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!product.tag.isNullOrBlank()) {
                            Icon(
                                imageVector = resolveTagIcon(product.tag),
                                contentDescription = product.tag,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("product_tag_icon_${product.id}")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .alignByBaseline()
                                    .testTag("product_name_${product.id}")
                            )

                            if (!product.tag.isNullOrBlank()) {
                                ProductTagBadge(
                                    tag = product.tag,
                                    modifier = Modifier
                                        .alignByBaseline()
                                        .testTag("product_tag_${product.id}")
                                )
                            }
                        }

                        Text(
                            text = formatDateRangeText(
                                startMillis = product.startTimeMillis,
                                endMillis = product.endTimeMillis,
                                isActive = product.isActive
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DaysUsedBadge(
                        days = daysUsed,
                        isActive = product.isActive,
                        productId = product.id,
                        topPadding = 16.dp
                    )
                }

                // Bottom Row: Action Buttons on Right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PopOutCircleIconButton(
                            onClick = onEditClick,
                            containerColor = popOutLightContainerColor(),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("edit_product_button_${product.id}")
                        ) {
                            Icon(
                                imageVector = appIconVector(AppIconId.PencilSimple),
                                contentDescription = "Edit product",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        PopOutCircleIconButton(
                            onClick = onDeleteClick,
                            containerColor = popOutLightContainerColor(),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("delete_product_button_${product.id}")
                        ) {
                            Icon(
                                imageVector = appIconVector(AppIconId.Trash),
                                contentDescription = stringResource(R.string.btn_delete_product),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        if (product.isActive) {
                            PopOutButton(
                                onClick = onStopClick,
                                shape = com.example.ui.theme.AppButtonSquircle,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("stop_timer_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.Stop),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.btn_stop_timer),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else {
                            PopOutButton(
                                onClick = onRestartClick,
                                shape = com.example.ui.theme.AppButtonSquircle,
                                containerColor = popOutLightContainerColor(),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = popOutLightBorderStroke(),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("restart_product_button_${product.id}")
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.ArrowsClockwise),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.btn_restart_product),
                                    style = MaterialTheme.typography.labelLarge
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
private fun ProductTagBadge(
    tag: String,
    modifier: Modifier = Modifier
) {
    val capitalCaseTag = remember(tag) {
        tag.trim().split(Regex("\\s+")).joinToString(" ") { word ->
            word.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
        }
    }
    Text(
        text = capitalCaseTag,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
internal fun resolveTagIcon(tag: String): ImageVector {
    val normalized = remember(tag) { tag.trim().lowercase(Locale.ROOT) }
    val iconId = when {
        normalized == "bodywash" || normalized.contains("body wash") || normalized.contains("shower") ->
            AppIconId.Shower
        normalized == "shampoo" || normalized.contains("shampoo") || normalized.contains("hair wash") ->
            AppIconId.SprayBottle
        normalized == "conditioner" || normalized.contains("conditioner") || normalized.contains("serum") ->
            AppIconId.Sparkle
        normalized == "toothpaste" || normalized.contains("tooth") || normalized.contains("mouth") || normalized.contains("dental") ->
            AppIconId.Tooth
        normalized == "face cleanser" || normalized.contains("face") || normalized.contains("cleanser") || normalized.contains("toner") ->
            AppIconId.Smiley
        normalized == "body lotion" || normalized.contains("lotion") || normalized.contains("cream") || normalized.contains("moisturizer") || normalized.contains("sunscreen") ->
            AppIconId.Drop
        normalized == "hand soap" || normalized.contains("hand") ->
            AppIconId.HandSoap
        normalized == "dish soap" || normalized.contains("dish") || normalized.contains("detergent") ->
            AppIconId.ForkKnife
        else -> AppIconId.Tag
    }
    return appIconVector(iconId)
}



@Composable
private fun DaysUsedBadge(
    days: Long,
    isActive: Boolean,
    productId: Long,
    topPadding: androidx.compose.ui.unit.Dp = 18.dp
) {
    val unitLabel = if (days == 1L) "day" else "days"

    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier.padding(top = topPadding)
    ) {
        Text(
            text = days.toString(),
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Black,
                lineHeight = 36.sp
            ),
            color = if (isActive) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.testTag("days_counter_${productId}")
        )
        Text(
            text = unitLabel.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyProductsCard(
    cardColor: Color,
    isSyncing: Boolean = false,
    isSignedIn: Boolean = false,
    onRestoreFromGmail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("empty_state_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Custom monochrome vector bottles & timer illustration
            MonochromeBottlesIllustration(
                modifier = Modifier.size(140.dp)
            )

            Text(
                text = stringResource(R.string.empty_state_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.empty_state_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            PopOutButton(
                onClick = onRestoreFromGmail,
                enabled = !isSyncing,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = popOutLightContainerColor(),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = popOutLightBorderStroke(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = Modifier.testTag("empty_state_restore_gmail_button")
            ) {
                Text(
                    text = when {
                        isSyncing -> "Checking Gmail backup…"
                        isSignedIn -> "Restore from Gmail Backup"
                        else -> "Sign in with Gmail to Restore Backup"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyFilterCard(
    cardColor: Color,
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = cardColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.empty_filter_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_filter_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            PopOutButton(
                onClick = onResetFilter,
                shape = com.example.ui.theme.AppButtonSquircle,
                containerColor = popOutLightContainerColor(),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = popOutLightBorderStroke(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.filter_all),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun MonochromeBottlesIllustration(
    modifier: Modifier = Modifier
) {
    val blackColor = MaterialTheme.colorScheme.primary
    val lightGreyContainer = MaterialTheme.colorScheme.primaryContainer
    val midGrey = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft circular light-grey backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lightGreyContainer, lightGreyContainer.copy(alpha = 0.1f))
            ),
            radius = w * 0.46f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Left tall pump bottle (Body wash)
        val bottle1Left = w * 0.24f
        val bottle1Top = h * 0.36f
        val bottle1Width = w * 0.24f
        val bottle1Height = h * 0.44f

        // Pump neck & nozzle
        drawRoundRect(
            color = blackColor,
            topLeft = Offset(bottle1Left + bottle1Width * 0.36f, bottle1Top - h * 0.11f),
            size = Size(bottle1Width * 0.28f, h * 0.12f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        val nozzlePath = Path().apply {
            moveTo(bottle1Left + bottle1Width * 0.35f, bottle1Top - h * 0.09f)
            lineTo(bottle1Left + bottle1Width * 0.85f, bottle1Top - h * 0.09f)
            lineTo(bottle1Left + bottle1Width * 0.92f, bottle1Top - h * 0.05f)
            lineTo(bottle1Left + bottle1Width * 0.35f, bottle1Top - h * 0.05f)
            close()
        }
        drawPath(nozzlePath, color = blackColor)

        // Pump bottle body
        drawRoundRect(
            color = blackColor,
            topLeft = Offset(bottle1Left, bottle1Top),
            size = Size(bottle1Width, bottle1Height),
            cornerRadius = CornerRadius(28f, 28f)
        )
        // Bottle label
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(bottle1Left + bottle1Width * 0.15f, bottle1Top + bottle1Height * 0.26f),
            size = Size(bottle1Width * 0.7f, bottle1Height * 0.46f),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Right shorter jar / bottle in medium grey
        val bottle2Left = w * 0.53f
        val bottle2Top = h * 0.46f
        val bottle2Width = w * 0.23f
        val bottle2Height = h * 0.34f

        drawRoundRect(
            color = midGrey.copy(alpha = 0.35f),
            topLeft = Offset(bottle2Left, bottle2Top),
            size = Size(bottle2Width, bottle2Height),
            cornerRadius = CornerRadius(26f, 26f)
        )
        drawRoundRect(
            color = blackColor,
            topLeft = Offset(bottle2Left + bottle2Width * 0.2f, bottle2Top - h * 0.06f),
            size = Size(bottle2Width * 0.6f, h * 0.065f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Floating monochrome timer badge on top right
        val badgeCenter = Offset(w * 0.68f, h * 0.30f)
        val badgeRadius = w * 0.13f
        drawCircle(
            color = Color.White,
            radius = badgeRadius,
            center = badgeCenter
        )
        drawCircle(
            color = blackColor,
            radius = badgeRadius,
            center = badgeCenter,
            style = Stroke(width = 6f)
        )
        // Clock hands inside badge
        drawLine(
            color = blackColor,
            start = badgeCenter,
            end = Offset(badgeCenter.x, badgeCenter.y - badgeRadius * 0.55f),
            strokeWidth = 5f
        )
        drawLine(
            color = blackColor,
            start = badgeCenter,
            end = Offset(badgeCenter.x + badgeRadius * 0.45f, badgeCenter.y),
            strokeWidth = 5f
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AddProductDialog(
    availableTags: List<String>,
    initialProduct: ProductEntry? = null,
    seamBackgroundColor: Color = Color(0xFFF3F4F6),
    cardSurfaceColor: Color = Color(0xFFFFFFFF),
    onCreateCustomTag: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirmAdd: (String, String?, String?, Long?) -> Unit
) {
    val context = LocalContext.current
    val isEditing = initialProduct != null
    val initialStartDateOverride = remember(initialProduct?.id, initialProduct?.startTimeMillis) {
        initialProduct?.startTimeMillis?.let { startMillis ->
            val startCal = Calendar.getInstance().apply { timeInMillis = startMillis }
            val todayCal = Calendar.getInstance()
            val isSameDayAsToday =
                startCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                    startCal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH) &&
                    startCal.get(Calendar.DAY_OF_MONTH) == todayCal.get(Calendar.DAY_OF_MONTH)
            if (isSameDayAsToday) null else startMillis
        }
    }
    var productName by rememberSaveable(initialProduct?.id) {
        mutableStateOf(initialProduct?.name ?: "")
    }
    var selectedTag by rememberSaveable(initialProduct?.id) {
        mutableStateOf<String?>(initialProduct?.tag)
    }
    var selectedImagePath by rememberSaveable(initialProduct?.id) {
        mutableStateOf<String?>(initialProduct?.imageUri)
    }
    var selectedStartDateMillis by rememberSaveable(initialProduct?.id) {
        mutableStateOf<Long?>(initialStartDateOverride)
    }
    var isDatePickerOpen by rememberSaveable(initialProduct?.id) { mutableStateOf(false) }
    var showError by rememberSaveable(initialProduct?.id) { mutableStateOf(false) }
    var isCreatingCustomTag by rememberSaveable(initialProduct?.id) { mutableStateOf(false) }
    var customTagInput by rememberSaveable(initialProduct?.id) { mutableStateOf("") }

    val formattedSelectedDate = remember(selectedStartDateMillis) {
        selectedStartDateMillis?.let { millis ->
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            val savedPath = savePickedImageToInternalStorage(context, pickedUri)
            if (savedPath != null) {
                selectedImagePath = savedPath
            }
        }
    }

    val previewBitmap = remember(selectedImagePath) {
        selectedImagePath?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }.getOrNull()
        }
    }

    val submitCustomTag = {
        val cleaned = customTagInput.trim()
        if (cleaned.isNotEmpty()) {
            onCreateCustomTag(cleaned)
            selectedTag = cleaned
            customTagInput = ""
            isCreatingCustomTag = false
        }
    }

    val submitProduct = {
        val finalName = productName.trim()
        if (finalName.isEmpty()) {
            showError = true
        } else {
            onConfirmAdd(finalName, selectedTag, selectedImagePath, selectedStartDateMillis)
        }
    }

    if (isDatePickerOpen) {
        val todayEndUtcMillis = remember {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        }
        val initialUtcMillis = remember(selectedStartDateMillis) {
            val localCal = Calendar.getInstance().apply {
                timeInMillis = selectedStartDateMillis ?: System.currentTimeMillis()
            }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localCal.get(Calendar.YEAR),
                    localCal.get(Calendar.MONTH),
                    localCal.get(Calendar.DAY_OF_MONTH),
                    12,
                    0,
                    0
                )
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayEndUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    return year <= currentYear
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { isDatePickerOpen = false },
            shape = RoundedCornerShape(12.dp),
            confirmButton = {
                PopOutButton(
                    onClick = {
                        val pickedUtc = datePickerState.selectedDateMillis
                        if (pickedUtc != null) {
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtc
                            }
                            val todayLocal = Calendar.getInstance()
                            val isTodayPicked =
                                utcCal.get(Calendar.YEAR) == todayLocal.get(Calendar.YEAR) &&
                                    utcCal.get(Calendar.MONTH) == todayLocal.get(Calendar.MONTH) &&
                                    utcCal.get(Calendar.DAY_OF_MONTH) == todayLocal.get(Calendar.DAY_OF_MONTH)

                            selectedStartDateMillis = if (isTodayPicked) {
                                null
                            } else {
                                Calendar.getInstance().apply {
                                    set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                    set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                    set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                    set(Calendar.HOUR_OF_DAY, 0)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                            }
                        }
                        isDatePickerOpen = false
                    },
                    shape = com.example.ui.theme.AppButtonSquircle,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("confirm_start_date_button")
                ) {
                    Text(
                        text = "Select",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { isDatePickerOpen = false },
                    shape = com.example.ui.theme.AppButtonSquircle
                ) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    BackHandler(onBack = onDismiss)

    val safeInsets = WindowInsets.safeDrawing
    val density = LocalDensity.current
    val topStatusInsetDp = with(density) { safeInsets.getTop(density).toDp() }
    val bottomNavInsetDp = with(density) { safeInsets.getBottom(density).toDp() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topStatusInsetDp + 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("add_product_sheet_page"),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = seamBackgroundColor,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomNavInsetDp)
            ) {
                // Top Center Downward Chevron Header (supports both tap and downward swipe to dismiss)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(onDismiss) {
                            var dragAccumulator = 0f
                            detectVerticalDragGestures(
                                onDragStart = { dragAccumulator = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    dragAccumulator += dragAmount
                                    if (dragAccumulator > 70f) {
                                        dragAccumulator = 0f
                                        onDismiss()
                                    }
                                }
                            )
                        }
                        .padding(top = 8.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val closeSheetInteractionSource = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onDismiss,
                        interactionSource = closeSheetInteractionSource,
                        modifier = Modifier
                            .size(48.dp)
                            .minimumInteractiveComponentSize()
                            .reboundPress(
                                interactionSource = closeSheetInteractionSource,
                                pressedScale = 0.85f
                            )
                            .testTag("cancel_add_product_button")
                    ) {
                        Icon(
                            imageVector = appIconVector(AppIconId.CaretDown),
                            contentDescription = stringResource(R.string.btn_cancel),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.requiredSize(34.dp)
                        )
                    }
                }

                // Scrollable Sheet Content with Edge-to-Edge 24.dp Rounded Cards matching Home & Settings
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Two-line Bold Heading directly on the sheet background
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isEditing) "Edit\nProduct" else "Start tracking a\nProduct",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 40.sp,
                                lineHeight = 45.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.6).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isEditing) {
                                "Update product details, photo, tag, or start date."
                            } else {
                                stringResource(R.string.dialog_add_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Card 1: Product Name Input
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        color = cardSurfaceColor
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.input_product_name_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = productName,
                                onValueChange = {
                                    productName = it
                                    if (showError && it.trim().isNotEmpty()) {
                                        showError = false
                                    }
                                },
                                label = {
                                    Text(text = stringResource(R.string.input_product_name_label))
                                },
                                placeholder = {
                                    Text(text = stringResource(R.string.input_product_name_placeholder))
                                },
                                isError = showError,
                                supportingText = if (showError) {
                                    {
                                        Text(
                                            text = stringResource(R.string.error_empty_name),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedContainerColor = cardSurfaceColor,
                                    unfocusedContainerColor = cardSurfaceColor
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitProduct() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("product_name_input")
                            )
                        }
                    }

                    // Card 2: Start Date Selector (Today or Previous Date)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        color = cardSurfaceColor
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = appIconVector(AppIconId.CalendarBlank),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Start date",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isTodaySelected = selectedStartDateMillis == null

                                PopOutButton(
                                    onClick = { selectedStartDateMillis = null },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = if (isTodaySelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        popOutLightContainerColor()
                                    },
                                    contentColor = if (isTodaySelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    border = if (isTodaySelected) {
                                        BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        popOutLightBorderStroke()
                                    },
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("start_date_today_button")
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                PopOutButton(
                                    onClick = { isDatePickerOpen = true },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = if (!isTodaySelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        popOutLightContainerColor()
                                    },
                                    contentColor = if (!isTodaySelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    border = if (!isTodaySelected) {
                                        BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        popOutLightBorderStroke()
                                    },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("start_date_picker_button")
                                ) {
                                    Icon(
                                        imageVector = appIconVector(AppIconId.CalendarBlank),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formattedSelectedDate ?: "Previous Date",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Card 3: Optional Product Photo Picker
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        color = cardSurfaceColor
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Product photo (optional)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (previewBitmap != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp, end = 4.dp)
                                            .size(64.dp)
                                    ) {
                                        Image(
                                            bitmap = previewBitmap,
                                            contentDescription = "Selected product photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    width = 0.8.dp,
                                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                        )
                                        val currentTag = selectedTag
                                        if (!currentTag.isNullOrBlank()) {
                                            Surface(
                                                shape = com.example.ui.theme.SquircleShape(11.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                border = BorderStroke(1.5.dp, cardSurfaceColor),
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 6.dp, y = (-6).dp)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.fillMaxSize()
                                                ) {
                                                    Icon(
                                                        imageVector = resolveTagIcon(currentTag),
                                                        contentDescription = currentTag,
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PopOutButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = com.example.ui.theme.AppButtonSquircle,
                                            containerColor = popOutLightContainerColor(),
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            border = popOutLightBorderStroke(),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("change_product_photo_button")
                                        ) {
                                            Text(
                                                text = "Change",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }

                                        TextButton(
                                            onClick = { selectedImagePath = null },
                                            shape = com.example.ui.theme.AppButtonSquircle,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("remove_product_photo_button")
                                        ) {
                                            Text(
                                                text = "Remove",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                PopOutButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = popOutLightContainerColor(),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = popOutLightBorderStroke(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("pick_product_photo_button")
                                ) {
                                    Icon(
                                        imageVector = appIconVector(AppIconId.Plus),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Add Photo (Optional)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Card 4: Quick-Pick Category Tags + Custom Tag
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        color = cardSurfaceColor
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.quick_pick_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                availableTags.forEach { tag ->
                                    val isSelected = selectedTag?.equals(tag, ignoreCase = true) == true

                                    PopOutButton(
                                        onClick = {
                                            selectedTag = if (isSelected) null else tag
                                        },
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
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        minWidth = 0.dp,
                                        minHeight = 36.dp,
                                        modifier = Modifier.testTag("tag_chip_${tag.lowercase().replace(" ", "_")}")
                                    ) {
                                        Icon(
                                            imageVector = resolveTagIcon(tag),
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }

                            // Bottom option to create a custom tag
                            if (isCreatingCustomTag) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customTagInput,
                                        onValueChange = { customTagInput = it },
                                        label = {
                                            Text(text = stringResource(R.string.input_custom_tag_label))
                                        },
                                        placeholder = {
                                            Text(text = stringResource(R.string.input_custom_tag_placeholder))
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                            focusedContainerColor = cardSurfaceColor,
                                            unfocusedContainerColor = cardSurfaceColor
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { submitCustomTag() }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("custom_tag_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                isCreatingCustomTag = false
                                                customTagInput = ""
                                            },
                                            shape = com.example.ui.theme.AppButtonSquircle,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = stringResource(R.string.btn_cancel),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        PopOutButton(
                                            onClick = submitCustomTag,
                                            enabled = customTagInput.trim().isNotEmpty(),
                                            shape = com.example.ui.theme.AppButtonSquircle,
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.testTag("confirm_custom_tag_button")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.btn_add_custom_tag),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            } else {
                                PopOutButton(
                                    onClick = { isCreatingCustomTag = true },
                                    shape = com.example.ui.theme.AppButtonSquircle,
                                    containerColor = popOutLightContainerColor(),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    border = popOutLightBorderStroke(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    minHeight = 38.dp,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("create_custom_tag_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.btn_create_custom_tag),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bottom Sticky Action Bar inside the Second Page
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(0.dp),
                    color = cardSurfaceColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        PopOutButton(
                            onClick = submitProduct,
                            shape = com.example.ui.theme.AppButtonSquircle,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_start_timer_button")
                        ) {
                            Text(
                                text = if (isEditing) "Save Changes" else stringResource(R.string.btn_start_timer),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun savePickedImageToInternalStorage(context: Context, uri: Uri): String? {
    return runCatching {
        val originalBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null

        val maxSide = 512
        val width = originalBitmap.width
        val height = originalBitmap.height
        val scaledBitmap = if (width > maxSide || height > maxSide) {
            val ratio = width.toFloat() / height.toFloat()
            val targetW = if (ratio >= 1f) maxSide else (maxSide * ratio).toInt().coerceAtLeast(1)
            val targetH = if (ratio >= 1f) (maxSide / ratio).toInt().coerceAtLeast(1) else maxSide
            Bitmap.createScaledBitmap(originalBitmap, targetW, targetH, true)
        } else {
            originalBitmap
        }

        val dir = File(context.filesDir, "product_images").apply {
            if (!exists()) mkdirs()
        }
        val destFile = File(dir, "product_${System.currentTimeMillis()}.jpg")
        FileOutputStream(destFile).use { out ->
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        destFile.absolutePath
    }.getOrNull()
}

private fun formatDateRangeText(
    startMillis: Long,
    endMillis: Long?,
    isActive: Boolean
): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    val startStr = formatter.format(Date(startMillis))
    return if (isActive || endMillis == null) {
        "Started $startStr"
    } else {
        val endStr = formatter.format(Date(endMillis))
        if (startStr == endStr) {
            "Used on $startStr"
        } else {
            "$startStr – $endStr"
        }
    }
}
