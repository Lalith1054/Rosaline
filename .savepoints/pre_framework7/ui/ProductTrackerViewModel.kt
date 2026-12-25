package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppIconManager
import com.example.data.AppIconOption
import com.example.data.AppIconStyle
import com.example.data.AppThemeOption
import com.example.data.CloudBackupRepository
import com.example.data.GoogleAuthHelper
import com.example.data.GoogleSignInCancelledException
import com.example.data.ProductEntry
import com.example.data.ProductRepository
import com.example.data.SettingsPreferences
import com.example.data.UserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class ProductFilter {
    ALL,
    ACTIVE,
    FINISHED
}

data class CloudSyncUiState(
    val isSignedIn: Boolean = false,
    val signedInEmail: String? = null,
    val signedInDisplayName: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedMillis: Long? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class ProductTrackerUiState(
    val allProducts: List<ProductEntry> = emptyList(),
    val filteredProducts: List<ProductEntry> = emptyList(),
    val selectedFilter: ProductFilter = ProductFilter.ALL,
    val nowMillis: Long = System.currentTimeMillis(),
    val activeCount: Int = 0,
    val finishedCount: Int = 0,
    val averageFinishedDays: Int = 0,
    val isAddDialogOpen: Boolean = false,
    val editingProduct: ProductEntry? = null,
    val isSettingsOpen: Boolean = false,
    val isGridView: Boolean = false,
    val flatButtonsEnabled: Boolean = false,
    val userSettings: UserSettings = UserSettings(),
    val cloudSync: CloudSyncUiState = CloudSyncUiState()
)

class ProductTrackerViewModel(
    private val repository: ProductRepository,
    private val settingsPreferences: SettingsPreferences? = null,
    private val cloudBackupRepository: CloudBackupRepository? = null
) : ViewModel() {

    private val selectedFilterFlow = MutableStateFlow(ProductFilter.ALL)
    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val isAddDialogOpenFlow = MutableStateFlow(false)
    private val editingProductFlow = MutableStateFlow<ProductEntry?>(null)
    private val isSettingsOpenFlow = MutableStateFlow(false)
    private val isGridViewFlow = MutableStateFlow(settingsPreferences?.getHomeGridViewEnabled() ?: false)
    private val flatButtonsEnabledFlow = MutableStateFlow(settingsPreferences?.getFlatButtonsEnabled() ?: false)
    private val fallbackSettingsFlow = MutableStateFlow(UserSettings())
    private val cloudSyncFlow = MutableStateFlow(
        CloudSyncUiState(
            lastSyncedMillis = settingsPreferences?.getLastCloudSyncMillis()
        )
    )
    private var hasAttemptedAutoRestore = false

    private val activeSettingsFlow: StateFlow<UserSettings> =
        settingsPreferences?.settingsFlow ?: fallbackSettingsFlow

    init {
        viewModelScope.launch {
            while (isActive) {
                nowMillisFlow.value = System.currentTimeMillis()
                delay(60_000L)
            }
        }

        if (cloudBackupRepository != null) {
            viewModelScope.launch {
                GoogleAuthHelper.authStateFlow().collect { user ->
                    val current = cloudSyncFlow.value
                    cloudSyncFlow.value = if (user != null) {
                        current.copy(
                            isSignedIn = true,
                            signedInEmail = user.email,
                            signedInDisplayName = user.displayName,
                            lastSyncedMillis = current.lastSyncedMillis ?: settingsPreferences?.getLastCloudSyncMillis(),
                            errorMessage = null
                        )
                    } else {
                        CloudSyncUiState(
                            isSignedIn = false,
                            signedInEmail = null,
                            signedInDisplayName = null,
                            isSyncing = false,
                            lastSyncedMillis = null,
                            statusMessage = null,
                            errorMessage = null
                        )
                    }
                }
            }
        }
    }

    val uiState: StateFlow<ProductTrackerUiState> = combine(
        repository.allProducts,
        selectedFilterFlow,
        nowMillisFlow,
        combine(
            isAddDialogOpenFlow,
            editingProductFlow,
            combine(isGridViewFlow, flatButtonsEnabledFlow) { gridView, flatButtons ->
                Pair(gridView, flatButtons)
            }
        ) { isAddOpen, editing, (gridView, flatButtons) ->
            Triple(isAddOpen, editing, Pair(gridView, flatButtons))
        },
        combine(isSettingsOpenFlow, activeSettingsFlow, cloudSyncFlow) { isSettings, settings, cloud ->
            Triple(isSettings, settings, cloud)
        }
    ) { products, filter, now, (isDialogOpen, editing, visualPrefs), (isSettings, settings, cloud) ->
        val (gridView, flatButtons) = visualPrefs
        val filtered = when (filter) {
            ProductFilter.ALL -> products
            ProductFilter.ACTIVE -> products.filter { it.isActive }
            ProductFilter.FINISHED -> products.filter { !it.isActive }
        }
        val activeItems = products.filter { it.isActive }
        val finishedItems = products.filter { !it.isActive }

        val avgDays = if (finishedItems.isNotEmpty()) {
            finishedItems.map {
                it.elapsedDaysCount(now, settings.countStartDayAsDayOne).toDouble()
            }.average().roundToInt()
        } else {
            0
        }

        ProductTrackerUiState(
            allProducts = products,
            filteredProducts = filtered,
            selectedFilter = filter,
            nowMillis = now,
            activeCount = activeItems.size,
            finishedCount = finishedItems.size,
            averageFinishedDays = avgDays,
            isAddDialogOpen = isDialogOpen,
            editingProduct = editing,
            isSettingsOpen = isSettings,
            isGridView = gridView,
            flatButtonsEnabled = flatButtons,
            userSettings = settings,
            cloudSync = cloud
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductTrackerUiState()
    )

    fun refreshNow() {
        nowMillisFlow.value = System.currentTimeMillis()
    }

    fun setFilter(filter: ProductFilter) {
        selectedFilterFlow.value = filter
    }

    fun openAddDialog() {
        isAddDialogOpenFlow.value = true
    }

    fun closeAddDialog() {
        isAddDialogOpenFlow.value = false
    }

    fun openEditDialog(product: ProductEntry) {
        editingProductFlow.value = product
    }

    fun closeEditDialog() {
        editingProductFlow.value = null
    }

    fun openSettings() {
        isSettingsOpenFlow.value = true
    }

    fun closeSettings() {
        isSettingsOpenFlow.value = false
    }

    fun toggleGridView() {
        val next = !isGridViewFlow.value
        isGridViewFlow.value = next
        settingsPreferences?.setHomeGridViewEnabled(next)
    }

    fun setFlatButtonsEnabled(enabled: Boolean) {
        flatButtonsEnabledFlow.value = enabled
        settingsPreferences?.setFlatButtonsEnabled(enabled)
    }

    /**
     * Called once at startup. If the user previously authorized Google Sign-In on this device
     * (e.g., after reinstalling the app), silently signs them in and automatically retrieves
     * their Firestore backup when the local database is empty.
     */
    fun attemptAutoSignInAndRestore(
        activityContext: Context,
        onRestored: (String) -> Unit = {}
    ) {
        val cloudRepo = cloudBackupRepository ?: return
        if (hasAttemptedAutoRestore) return
        hasAttemptedAutoRestore = true

        viewModelScope.launch {
            val authResult = GoogleAuthHelper.attemptAutoSignIn(activityContext)
            val user = authResult.getOrNull() ?: return@launch

            val localProducts = repository.getAllProductsOnce()
            if (localProducts.isNotEmpty()) return@launch

            cloudSyncFlow.value = cloudSyncFlow.value.copy(isSyncing = true, errorMessage = null)
            val backupResult = cloudRepo.fetchCloudBackup()
            backupResult.fold(
                onSuccess = { snapshot ->
                    val restoredProducts = if (snapshot.products.isNotEmpty()) {
                        repository.replaceAllFromCloud(snapshot.products)
                    } else {
                        0
                    }
                    if (snapshot.settings != null) {
                        applyRestoredSettings(snapshot.settings)
                    }
                    val syncTime = snapshot.lastSyncedMillis ?: System.currentTimeMillis()
                    settingsPreferences?.setLastCloudSyncMillis(syncTime)

                    val msg = when {
                        restoredProducts > 0 -> {
                            val label = if (restoredProducts == 1) "product" else "products"
                            "Restored $restoredProducts $label from ${user.email ?: "Gmail backup"}"
                        }
                        snapshot.settings != null -> {
                            "Restored preferences from ${user.email ?: "Gmail backup"}"
                        }
                        else -> null
                    }
                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSignedIn = true,
                        signedInEmail = user.email,
                        signedInDisplayName = user.displayName,
                        isSyncing = false,
                        lastSyncedMillis = syncTime,
                        statusMessage = msg,
                        errorMessage = null
                    )
                    if (msg != null) {
                        onRestored(msg)
                    }
                },
                onFailure = {
                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSyncing = false
                    )
                }
            )
        }
    }

    /**
     * Triggered when the user clicks "Sync with Gmail" / "Sync Now".
     * Signs in via Google Credential Manager if needed, then either restores a fresh install
     * backup from Firestore or merges & backs up local products and settings to Firestore.
     */
    fun syncWithGmail(
        activityContext: Context,
        onMessage: (String) -> Unit = {}
    ) {
        val cloudRepo = cloudBackupRepository ?: return
        if (cloudSyncFlow.value.isSyncing) return

        viewModelScope.launch {
            cloudSyncFlow.value = cloudSyncFlow.value.copy(
                isSyncing = true,
                errorMessage = null,
                statusMessage = null
            )

            val user = GoogleAuthHelper.currentUserOrNull() ?: run {
                val signInResult = GoogleAuthHelper.signInWithGoogle(activityContext)
                signInResult.getOrElse { err ->
                    if (err is GoogleSignInCancelledException) {
                        cloudSyncFlow.value = cloudSyncFlow.value.copy(
                            isSyncing = false,
                            errorMessage = null
                        )
                    } else {
                        val friendly = "Could not sign in with Gmail. Please check your Google account and try again."
                        cloudSyncFlow.value = cloudSyncFlow.value.copy(
                            isSyncing = false,
                            errorMessage = friendly
                        )
                        onMessage(friendly)
                    }
                    return@launch
                }
            }

            val localProducts = repository.ensureCloudIdsAssigned()
            val syncResult = cloudRepo.syncWithCloud(
                localProducts = localProducts,
                localSettings = activeSettingsFlow.value,
                userEmail = user.email
            )

            syncResult.fold(
                onSuccess = { outcome ->
                    if (outcome.mergedCloudProducts.isNotEmpty()) {
                        if (localProducts.isEmpty()) {
                            repository.replaceAllFromCloud(outcome.mergedCloudProducts)
                        } else {
                            repository.mergeCloudProducts(outcome.mergedCloudProducts)
                        }
                    }
                    if (outcome.restoredSettings != null) {
                        applyRestoredSettings(outcome.restoredSettings)
                    }
                    settingsPreferences?.setLastCloudSyncMillis(outcome.syncedAtMillis)

                    val summary = when {
                        localProducts.isEmpty() && outcome.restoredCount > 0 -> {
                            val label = if (outcome.restoredCount == 1) "product" else "products"
                            "Restored ${outcome.restoredCount} $label from Gmail backup"
                        }
                        localProducts.isEmpty() && outcome.settingsRestored -> {
                            "Restored preferences from Gmail backup"
                        }
                        outcome.restoredCount > 0 -> {
                            "Synced with Gmail · ${outcome.uploadedCount} backed up, ${outcome.restoredCount} restored"
                        }
                        else -> {
                            val label = if (outcome.uploadedCount == 1) "product" else "products"
                            "Synced ${outcome.uploadedCount} $label with Gmail"
                        }
                    }

                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSignedIn = true,
                        signedInEmail = user.email,
                        signedInDisplayName = user.displayName,
                        isSyncing = false,
                        lastSyncedMillis = outcome.syncedAtMillis,
                        statusMessage = summary,
                        errorMessage = null
                    )
                    onMessage(summary)
                },
                onFailure = {
                    val errText = "Sync failed. Please check your internet connection and try again."
                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSyncing = false,
                        errorMessage = errText
                    )
                    onMessage(errText)
                }
            )
        }
    }

    /**
     * Explicitly pulls the latest backup from Firestore for the currently signed-in Gmail account
     * and restores products and preferences locally.
     */
    fun restoreBackupFromCloud(onMessage: (String) -> Unit = {}) {
        val cloudRepo = cloudBackupRepository ?: return
        if (cloudSyncFlow.value.isSyncing) return
        val user = GoogleAuthHelper.currentUserOrNull()
        if (user == null) {
            onMessage("Please sign in with Gmail first.")
            return
        }

        viewModelScope.launch {
            cloudSyncFlow.value = cloudSyncFlow.value.copy(
                isSyncing = true,
                errorMessage = null,
                statusMessage = null
            )

            val result = cloudRepo.fetchCloudBackup()
            result.fold(
                onSuccess = { snapshot ->
                    if (snapshot.products.isEmpty() && snapshot.settings == null) {
                        val msg = "No cloud backup found for ${user.email ?: "this account"} yet."
                        cloudSyncFlow.value = cloudSyncFlow.value.copy(
                            isSyncing = false,
                            statusMessage = msg
                        )
                        onMessage(msg)
                        return@launch
                    }

                    val restoredCount = repository.replaceAllFromCloud(snapshot.products)
                    if (snapshot.settings != null) {
                        applyRestoredSettings(snapshot.settings)
                    }
                    val syncTime = snapshot.lastSyncedMillis ?: System.currentTimeMillis()
                    settingsPreferences?.setLastCloudSyncMillis(syncTime)

                    val label = if (restoredCount == 1) "product" else "products"
                    val msg = "Restored $restoredCount $label from Gmail backup"
                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSyncing = false,
                        lastSyncedMillis = syncTime,
                        statusMessage = msg,
                        errorMessage = null
                    )
                    onMessage(msg)
                },
                onFailure = {
                    val errText = "Could not retrieve backup. Please check your connection and try again."
                    cloudSyncFlow.value = cloudSyncFlow.value.copy(
                        isSyncing = false,
                        errorMessage = errText
                    )
                    onMessage(errText)
                }
            )
        }
    }

    fun disconnectGmail(context: Context, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            GoogleAuthHelper.signOut(context)
            settingsPreferences?.setLastCloudSyncMillis(null)
            cloudSyncFlow.value = CloudSyncUiState()
            onComplete()
        }
    }

    private fun applyRestoredSettings(cloudSettings: UserSettings) {
        if (settingsPreferences != null) {
            settingsPreferences.applyCloudSettings(cloudSettings)
        } else {
            fallbackSettingsFlow.value = cloudSettings
        }
    }

    private fun backgroundSyncSettings() {
        val cloudRepo = cloudBackupRepository ?: return
        val user = GoogleAuthHelper.currentUserOrNull() ?: return
        val currentSettings = activeSettingsFlow.value
        viewModelScope.launch {
            val res = cloudRepo.syncSettingsToCloud(currentSettings, user.email)
            if (res.isSuccess) {
                val now = System.currentTimeMillis()
                settingsPreferences?.setLastCloudSyncMillis(now)
                cloudSyncFlow.value = cloudSyncFlow.value.copy(lastSyncedMillis = now)
            }
        }
    }

    private fun backgroundUpsertProduct(product: ProductEntry?) {
        if (product == null) return
        val cloudRepo = cloudBackupRepository ?: return
        if (GoogleAuthHelper.currentUserOrNull() == null) return
        viewModelScope.launch {
            val res = cloudRepo.upsertProductInCloud(product)
            if (res.isSuccess) {
                val now = System.currentTimeMillis()
                settingsPreferences?.setLastCloudSyncMillis(now)
                cloudSyncFlow.value = cloudSyncFlow.value.copy(lastSyncedMillis = now)
            }
        }
    }

    private fun backgroundDeleteCloudIds(cloudIds: List<String>) {
        if (cloudIds.isEmpty()) return
        val cloudRepo = cloudBackupRepository ?: return
        if (GoogleAuthHelper.currentUserOrNull() == null) return
        viewModelScope.launch {
            val res = cloudRepo.deleteProductsFromCloud(cloudIds)
            if (res.isSuccess) {
                val now = System.currentTimeMillis()
                settingsPreferences?.setLastCloudSyncMillis(now)
                cloudSyncFlow.value = cloudSyncFlow.value.copy(lastSyncedMillis = now)
            }
        }
    }

    fun setCountStartDayAsDayOne(enabled: Boolean) {
        if (settingsPreferences != null) {
            settingsPreferences.setCountStartDayAsDayOne(enabled)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(countStartDayAsDayOne = enabled)
        }
        backgroundSyncSettings()
    }

    fun setSelectedTheme(theme: AppThemeOption) {
        if (settingsPreferences != null) {
            settingsPreferences.setSelectedTheme(theme)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(
                selectedTheme = theme,
                darkModeEnabled = false
            )
        }
        backgroundSyncSettings()
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        if (settingsPreferences != null) {
            settingsPreferences.setDarkModeEnabled(enabled)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(darkModeEnabled = enabled)
        }
        backgroundSyncSettings()
    }

    fun setGithubRepo(repo: String) {
        if (settingsPreferences != null) {
            settingsPreferences.setGithubRepo(repo)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(githubRepo = repo.trim())
        }
        backgroundSyncSettings()
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.25f)
        if (settingsPreferences != null) {
            settingsPreferences.setFontScale(clamped)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(fontScale = clamped)
        }
        backgroundSyncSettings()
    }

    fun setSelectedAppIcon(context: Context, icon: AppIconOption) {
        if (settingsPreferences != null) {
            settingsPreferences.setSelectedAppIcon(icon)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(selectedAppIcon = icon)
        }
        AppIconManager.applyAppIcon(context, icon)
        backgroundSyncSettings()
    }

    fun setSelectedIconStyle(style: AppIconStyle) {
        if (settingsPreferences != null) {
            settingsPreferences.setSelectedIconStyle(style)
        } else {
            fallbackSettingsFlow.value = fallbackSettingsFlow.value.copy(selectedIconStyle = style)
        }
        backgroundSyncSettings()
    }

    fun addCustomTag(newTag: String) {
        val cleaned = newTag.trim()
        if (cleaned.isEmpty()) return
        if (settingsPreferences != null) {
            settingsPreferences.addCustomTag(cleaned)
        } else {
            val current = fallbackSettingsFlow.value
            if (cleaned.lowercase() !in current.allAvailableTags.map { it.lowercase() }) {
                fallbackSettingsFlow.value = current.copy(customTags = current.customTags + cleaned)
            }
        }
        backgroundSyncSettings()
    }

    fun addProduct(
        name: String,
        tag: String? = null,
        imageUri: String? = null,
        startTimeMillis: Long? = null,
        onAdded: (String) -> Unit = {}
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            nowMillisFlow.value = now
            val effectiveStart = startTimeMillis?.coerceAtMost(now) ?: now
            val created = repository.startNewProduct(trimmed, effectiveStart, tag, imageUri)
            isAddDialogOpenFlow.value = false
            if (selectedFilterFlow.value == ProductFilter.FINISHED) {
                selectedFilterFlow.value = ProductFilter.ALL
            }
            onAdded(trimmed)
            backgroundUpsertProduct(created)
        }
    }

    fun updateProduct(
        product: ProductEntry,
        name: String,
        tag: String? = null,
        imageUri: String? = null,
        startTimeMillis: Long? = null,
        onUpdated: (String) -> Unit = {}
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            nowMillisFlow.value = now
            val effectiveStart = startTimeMillis?.coerceAtMost(now) ?: now
            val updated = repository.updateProductDetails(
                product = product,
                name = trimmed,
                startTimeMillis = effectiveStart,
                tag = tag,
                imageUri = imageUri
            )
            editingProductFlow.value = null
            onUpdated(trimmed)
            backgroundUpsertProduct(updated)
        }
    }

    fun stopProduct(product: ProductEntry, onStopped: (ProductEntry, Long) -> Unit = { _, _ -> }) {
        if (!product.isActive) return
        viewModelScope.launch {
            val stopTime = System.currentTimeMillis()
            nowMillisFlow.value = stopTime
            val updated = repository.stopProduct(product, stopTime)
            val countDayOne = activeSettingsFlow.value.countStartDayAsDayOne
            val daysUsed = product.copy(endTimeMillis = stopTime, isActive = false)
                .elapsedDaysCount(stopTime, countDayOne)
            onStopped(product, daysUsed)
            backgroundUpsertProduct(updated)
        }
    }

    fun restartProduct(product: ProductEntry, onRestarted: (String) -> Unit = {}) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            nowMillisFlow.value = now
            val created = repository.startNewProduct(product.name, now, product.tag, product.imageUri)
            onRestarted(product.name)
            backgroundUpsertProduct(created)
        }
    }

    fun deleteProduct(product: ProductEntry, onDeleted: (ProductEntry) -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            onDeleted(product)
            if (product.cloudId.isNotBlank()) {
                backgroundDeleteCloudIds(listOf(product.cloudId))
            }
        }
    }

    fun undoDelete(product: ProductEntry) {
        viewModelScope.launch {
            val restored = repository.restoreProduct(product)
            backgroundUpsertProduct(restored)
        }
    }

    fun clearFinishedProducts(onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            val deletedCloudIds = repository.clearFinishedProducts()
            onCleared()
            backgroundDeleteCloudIds(deletedCloudIds)
        }
    }

    fun clearAllProducts(onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            val deletedCloudIds = repository.clearAllProducts()
            onCleared()
            backgroundDeleteCloudIds(deletedCloudIds)
        }
    }

    companion object {
        fun provideFactory(
            repository: ProductRepository,
            settingsPreferences: SettingsPreferences? = null,
            cloudBackupRepository: CloudBackupRepository? = null
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProductTrackerViewModel(
                        repository = repository,
                        settingsPreferences = settingsPreferences,
                        cloudBackupRepository = cloudBackupRepository
                    ) as T
                }
            }
    }
}
