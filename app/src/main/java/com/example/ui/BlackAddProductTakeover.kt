package com.example.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class TakeoverStep {
    NAME,
    PHOTO,
    DATE
}

private enum class DateSelectionMode {
    TODAY,
    YESTERDAY,
    CUSTOM
}

/**
 * Infers the best matching category tag directly from the typed product name.
 * For example: "cetaphil super clean bodywash" -> "Bodywash".
 */
internal fun inferTagFromProductName(
    rawName: String,
    availableTags: List<String>
): String? {
    val normalized = rawName.trim().lowercase(Locale.ROOT)
    if (normalized.isEmpty()) return null
    val compact = normalized.replace(Regex("[\\s_-]+"), "")

    // 1. Direct match against available tags (including custom tags), longest first
    val directMatch = availableTags
        .sortedByDescending { it.length }
        .firstOrNull { tag ->
            val tagLower = tag.trim().lowercase(Locale.ROOT)
            val tagCompact = tagLower.replace(Regex("[\\s_-]+"), "")
            tagLower.isNotEmpty() && (normalized.contains(tagLower) || compact.contains(tagCompact))
        }
    if (directMatch != null) return directMatch

    // 2. Smart alias dictionary mapped to standard Rosaline categories
    val aliasRules: List<Pair<List<String>, String>> = listOf(
        listOf("bodywash", "body wash", "shower gel", "shower cream", "bath gel", "bath wash", "body cleanser", "shower") to "Bodywash",
        listOf("dry shampoo", "shampoo", "hair wash", "hair cleanser", "scalp wash") to "Shampoo",
        listOf("leave-in", "leave in", "hair mask", "conditioner") to "Conditioner",
        listOf("toothpaste", "tooth paste", "mouthwash", "dental", "oral") to "Toothpaste",
        listOf("face cleanser", "facewash", "face wash", "facial cleanser", "facial wash", "micellar", "cleanser", "toner", "scrub", "exfoliant") to "Face Cleanser",
        listOf("body lotion", "body butter", "moisturizer", "moisturiser", "sunscreen", "lotion", "cream", "serum", "spf", "balm", "ointment") to "Body Lotion",
        listOf("hand soap", "handwash", "hand wash", "sanitizer", "sanitiser") to "Hand Soap",
        listOf("dish soap", "dishwash", "dish wash", "dish liquid", "detergent", "laundry") to "Dish Soap"
    )

    for ((keywords, targetTag) in aliasRules) {
        if (keywords.any { kw -> normalized.contains(kw) || compact.contains(kw.replace(" ", "")) }) {
            return availableTags.firstOrNull { it.equals(targetTag, ignoreCase = true) } ?: targetTag
        }
    }

    return null
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BlackAddProductTakeover(
    availableTags: List<String>,
    onDismiss: () -> Unit,
    onConfirmAdd: (name: String, tag: String?, imageUri: String?, startTimeMillis: Long) -> Unit,
    isFullyOpen: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    var currentStep by rememberSaveable { mutableStateOf(TakeoverStep.NAME) }
    var productName by rememberSaveable { mutableStateOf("") }
    var manualTagOverride by rememberSaveable { mutableStateOf<String?>(null) }
    var isTagPickerExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedImagePath by rememberSaveable { mutableStateOf<String?>(null) }
    var dateSelectionMode by rememberSaveable { mutableStateOf(DateSelectionMode.TODAY) }
    var customStartDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var isDatePickerOpen by rememberSaveable { mutableStateOf(false) }
    var showEmptyNameHint by rememberSaveable { mutableStateOf(false) }

    val inferredTag = remember(productName, availableTags) {
        inferTagFromProductName(productName, availableTags)
    }
    val effectiveTag = manualTagOverride ?: inferredTag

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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            savePickedImageToInternalStorage(context, uri)?.let { savedPath ->
                selectedImagePath = savedPath
            }
        }
    }

    val activeDateLabel = remember(dateSelectionMode, customStartDateMillis) {
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        when (dateSelectionMode) {
            DateSelectionMode.TODAY -> "Today · ${formatter.format(Date())}"
            DateSelectionMode.YESTERDAY -> {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                "Yesterday · ${formatter.format(cal.time)}"
            }
            DateSelectionMode.CUSTOM -> {
                val millis = customStartDateMillis ?: System.currentTimeMillis()
                formatter.format(Date(millis))
            }
        }
    }

    val formattedCustomDate = remember(customStartDateMillis) {
        customStartDateMillis?.let { millis ->
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
        }
    }

    val stepBack: () -> Unit = {
        when (currentStep) {
            TakeoverStep.DATE -> currentStep = TakeoverStep.PHOTO
            TakeoverStep.PHOTO -> currentStep = TakeoverStep.NAME
            TakeoverStep.NAME -> {
                keyboardController?.hide()
                onDismiss()
            }
        }
    }

    BackHandler(enabled = isFullyOpen, onBack = stepBack)

    LaunchedEffect(currentStep, isFullyOpen) {
        if (isFullyOpen && currentStep == TakeoverStep.NAME) {
            delay(80L)
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    val proceedToPhoto: () -> Unit = {
        val trimmed = productName.trim()
        if (trimmed.isEmpty()) {
            showEmptyNameHint = true
        } else {
            showEmptyNameHint = false
            keyboardController?.hide()
            currentStep = TakeoverStep.PHOTO
        }
    }

    val proceedToDate: () -> Unit = {
        isTagPickerExpanded = false
        currentStep = TakeoverStep.DATE
    }

    val finishAndSave: () -> Unit = {
        val trimmed = productName.trim()
        if (trimmed.isEmpty()) {
            currentStep = TakeoverStep.NAME
            showEmptyNameHint = true
        } else {
            val chosenStartMillis = when (dateSelectionMode) {
                DateSelectionMode.TODAY -> System.currentTimeMillis()
                DateSelectionMode.YESTERDAY -> {
                    Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
                }
                DateSelectionMode.CUSTOM -> customStartDateMillis ?: System.currentTimeMillis()
            }
            keyboardController?.hide()
            onConfirmAdd(trimmed, effectiveTag, selectedImagePath, chosenStartMillis)
        }
    }

    if (isDatePickerOpen) {
        val todayEndMillis = remember {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        }
        val initialUtcMillis = remember(customStartDateMillis, dateSelectionMode) {
            val baseCal = Calendar.getInstance().apply {
                when (dateSelectionMode) {
                    DateSelectionMode.YESTERDAY -> add(Calendar.DAY_OF_YEAR, -1)
                    DateSelectionMode.CUSTOM -> customStartDateMillis?.let { timeInMillis = it }
                    DateSelectionMode.TODAY -> Unit
                }
            }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    baseCal.get(Calendar.YEAR),
                    baseCal.get(Calendar.MONTH),
                    baseCal.get(Calendar.DAY_OF_MONTH)
                )
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayEndMillis
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { isDatePickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = utcMillis
                            }
                            val nowCal = Calendar.getInstance()
                            val localCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                set(Calendar.HOUR_OF_DAY, nowCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, nowCal.get(Calendar.MINUTE))
                                set(Calendar.SECOND, nowCal.get(Calendar.SECOND))
                                set(Calendar.MILLISECOND, 0)
                            }
                            customStartDateMillis = minOf(localCal.timeInMillis, System.currentTimeMillis())
                            dateSelectionMode = DateSelectionMode.CUSTOM
                        }
                        isDatePickerOpen = false
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(text = "Select")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { isDatePickerOpen = false },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(text = "Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val darkSurface = Color(0xFF17171A)
    val darkOutline = Color.White.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .testTag("black_add_takeover")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Full-width 3-segment thin line page indicator right under the status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 4.dp)
                    .testTag("takeover_page_indicator"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TakeoverStep.entries.forEach { step ->
                    val isActive = step == currentStep
                    val barColor by animateColorAsState(
                        targetValue = if (isActive) Color.White else Color.White.copy(alpha = 0.34f),
                        label = "step_bar_color_${step.name}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                    )
                }
            }

            // Minimal back/close action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val navButtonInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = stepBack,
                    interactionSource = navButtonInteraction,
                    modifier = Modifier
                        .size(48.dp)
                        .reboundPress(interactionSource = navButtonInteraction, pressedScale = 0.9f)
                        .testTag("takeover_back_or_close_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(com.example.ui.theme.AppIconSquircle)
                            .background(Color(0xFF2C2C2E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = appIconVector(
                                id = if (currentStep != TakeoverStep.NAME) AppIconId.CaretLeft else AppIconId.X,
                                style = com.example.data.AppIconStyle.BOLD
                            ),
                            contentDescription = if (currentStep != TakeoverStep.NAME) "Back" else "Close",
                            tint = Color(0xFFE5E5EA),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val isForward = targetState.ordinal >= initialState.ordinal
                    if (isForward) {
                        (slideInHorizontally(
                            initialOffsetX = { (it * 0.25f).toInt() },
                            animationSpec = ReboundSprings.PageOffset
                        ) + fadeIn(ReboundSprings.PageFloat)) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { -(it * 0.2f).toInt() },
                                animationSpec = ReboundSprings.PageOffset
                            ) + fadeOut(ReboundSprings.PageFloat))
                    } else {
                        (slideInHorizontally(
                            initialOffsetX = { -(it * 0.25f).toInt() },
                            animationSpec = ReboundSprings.PageOffset
                        ) + fadeIn(ReboundSprings.PageFloat)) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { (it * 0.2f).toInt() },
                                animationSpec = ReboundSprings.PageOffset
                            ) + fadeOut(ReboundSprings.PageFloat))
                    }
                },
                label = "black_takeover_step_transition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { step ->
                when (step) {
                    TakeoverStep.NAME -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.weight(1f))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (productName.isEmpty()) {
                                    Text(
                                        text = "Cetaphil Bodywash",
                                        style = TextStyle(
                                            fontSize = 31.sp,
                                            lineHeight = 38.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = (-0.6).sp,
                                            textAlign = TextAlign.Center
                                        ),
                                        color = Color.White.copy(alpha = 0.26f),
                                        maxLines = 2
                                    )
                                }
                                BasicTextField(
                                    value = productName,
                                    onValueChange = {
                                        productName = it
                                        if (showEmptyNameHint && it.isNotBlank()) {
                                            showEmptyNameHint = false
                                        }
                                    },
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontSize = 31.sp,
                                        lineHeight = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.6).sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(Color.White),
                                    singleLine = false,
                                    maxLines = 3,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { proceedToPhoto() },
                                        onDone = { proceedToPhoto() }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .testTag("product_name_input")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (showEmptyNameHint) {
                                    "Enter a product name to continue"
                                } else {
                                    "Type the product name"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (showEmptyNameHint) {
                                    Color.White
                                } else {
                                    Color.White.copy(alpha = 0.56f)
                                },
                                textAlign = TextAlign.Center
                            )

                            if (!showEmptyNameHint) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Dove Bodywash, Rosaline",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = Color.White.copy(alpha = 0.4f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Live auto-detected tag chip right beneath the prompt
                            Spacer(modifier = Modifier.height(22.dp))
                            AnimatedVisibility(
                                visible = effectiveTag != null,
                                enter = fadeIn(ReboundSprings.ItemFade) + scaleIn(initialScale = 0.86f, animationSpec = ReboundSprings.SelectionFloat),
                                exit = fadeOut(ReboundSprings.ItemFade) + scaleOut(targetScale = 0.86f)
                            ) {
                                effectiveTag?.let { detected ->
                                    Surface(
                                        shape = com.example.ui.theme.AppCompactSquircle,
                                        color = darkSurface,
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.42f)),
                                        modifier = Modifier.testTag("auto_detected_tag_chip")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = resolveTagIcon(detected),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Tag: $detected",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = Color.White.copy(alpha = 0.94f)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1.1f))

                            val canContinue = productName.trim().isNotEmpty()
                            PopOutButton(
                                onClick = proceedToPhoto,
                                shape = com.example.ui.theme.AppButtonSquircle,
                                containerColor = if (canContinue) Color.White else darkSurface,
                                contentColor = if (canContinue) Color.Black else Color.White.copy(alpha = 0.35f),
                                border = if (canContinue) null else BorderStroke(0.8.dp, darkOutline),
                                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 360.dp)
                                    .padding(bottom = 18.dp)
                                    .testTag("takeover_next_button")
                            ) {
                                Text(
                                    text = "Next",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    TakeoverStep.PHOTO -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 460.dp)
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Want to add a photo?",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 28.sp,
                                        lineHeight = 34.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("takeover_step2_question")
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Product summary + tappable auto-tag chip
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = productName.trim(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = Color.White.copy(alpha = 0.68f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )

                                    val tagInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        shape = com.example.ui.theme.AppCompactSquircle,
                                        color = darkSurface,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (effectiveTag != null) Color.White.copy(alpha = 0.42f) else darkOutline
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .reboundPress(interactionSource = tagInteraction, pressedScale = 0.94f)
                                            .clickable(
                                                interactionSource = tagInteraction,
                                                indication = null,
                                                onClick = { isTagPickerExpanded = !isTagPickerExpanded }
                                            )
                                            .testTag("takeover_tag_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (effectiveTag != null) {
                                                    resolveTagIcon(effectiveTag)
                                                } else {
                                                    appIconVector(AppIconId.Tag)
                                                },
                                                contentDescription = null,
                                                tint = if (effectiveTag != null) Color.White else Color.White.copy(alpha = 0.65f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = effectiveTag ?: "Add tag",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = Color.White.copy(alpha = 0.92f)
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = isTagPickerExpanded) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            availableTags.forEach { option ->
                                                val selected = effectiveTag.equals(option, ignoreCase = true)
                                                Surface(
                                                    onClick = {
                                                        manualTagOverride = if (selected) null else option
                                                        isTagPickerExpanded = false
                                                    },
                                                    shape = com.example.ui.theme.AppCompactSquircle,
                                                    color = if (selected) Color.White else darkSurface,
                                                    border = if (selected) null else BorderStroke(0.7.dp, darkOutline),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text(
                                                        text = option,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.SemiBold
                                                        ),
                                                        color = if (selected) Color.Black else Color.White,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                // Photo Card
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = darkSurface,
                                    border = BorderStroke(0.7.dp, darkOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (previewBitmap != null) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Image(
                                                bitmap = previewBitmap,
                                                contentDescription = "Selected product photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(132.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .border(0.7.dp, darkOutline, RoundedCornerShape(18.dp))
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        photoPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("change_product_photo_button")
                                                ) {
                                                    Text("Change", color = Color.White, fontWeight = FontWeight.SemiBold)
                                                }
                                                TextButton(
                                                    onClick = { selectedImagePath = null },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("remove_product_photo_button")
                                                ) {
                                                    Text("Remove", color = Color.White.copy(alpha = 0.62f))
                                                }
                                            }
                                        }
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .padding(horizontal = 24.dp, vertical = 34.dp)
                                                .testTag("pick_product_photo_button")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(com.example.ui.theme.SquircleShape(22.dp))
                                                    .background(Color.White.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = appIconVector(AppIconId.Plus),
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Text(
                                                text = "Add a photo",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Optional",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            PopOutButton(
                                onClick = proceedToDate,
                                shape = com.example.ui.theme.AppButtonSquircle,
                                containerColor = Color.White,
                                contentColor = Color.Black,
                                border = null,
                                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 360.dp)
                                    .padding(bottom = 18.dp)
                                    .testTag("takeover_photo_next_button")
                            ) {
                                Text(
                                    text = "Next",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    TakeoverStep.DATE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 460.dp)
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "When did you start\nusing it?",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 28.sp,
                                        lineHeight = 34.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("takeover_step3_question")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = buildString {
                                        append(productName.trim())
                                        if (effectiveTag != null) {
                                            append(" · ")
                                            append(effectiveTag)
                                        }
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.62f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(28.dp))

                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = darkSurface,
                                    border = BorderStroke(0.7.dp, darkOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = appIconVector(AppIconId.CalendarBlank),
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.85f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = activeDateLabel,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = Color.White
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val isToday = dateSelectionMode == DateSelectionMode.TODAY
                                            Surface(
                                                onClick = { dateSelectionMode = DateSelectionMode.TODAY },
                                                shape = com.example.ui.theme.AppCompactSquircle,
                                                color = if (isToday) Color.White else Color.White.copy(alpha = 0.08f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("start_date_today_button")
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Today",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (isToday) Color.Black else Color.White
                                                    )
                                                }
                                            }

                                            val isYesterday = dateSelectionMode == DateSelectionMode.YESTERDAY
                                            Surface(
                                                onClick = { dateSelectionMode = DateSelectionMode.YESTERDAY },
                                                shape = com.example.ui.theme.AppCompactSquircle,
                                                color = if (isYesterday) Color.White else Color.White.copy(alpha = 0.08f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("start_date_yesterday_button")
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Yesterday",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (isYesterday) Color.Black else Color.White,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        val isCustom = dateSelectionMode == DateSelectionMode.CUSTOM
                                        Surface(
                                            onClick = { isDatePickerOpen = true },
                                            shape = com.example.ui.theme.AppCompactSquircle,
                                            color = if (isCustom) Color.White else Color.White.copy(alpha = 0.08f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("start_date_picker_button")
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = formattedCustomDate ?: "Pick another date",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                    color = if (isCustom) Color.Black else Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            PopOutButton(
                                onClick = finishAndSave,
                                shape = com.example.ui.theme.AppButtonSquircle,
                                containerColor = Color.White,
                                contentColor = Color.Black,
                                border = null,
                                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 360.dp)
                                    .padding(bottom = 18.dp)
                                    .testTag("confirm_start_timer_button")
                            ) {
                                Text(
                                    text = "Start Tracking",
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
}
