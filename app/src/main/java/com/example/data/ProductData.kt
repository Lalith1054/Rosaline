package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit
import kotlin.math.max

val DefaultProductTags = listOf(
    "Bodywash",
    "Shampoo",
    "Conditioner",
    "Toothpaste",
    "Face Cleanser",
    "Body Lotion",
    "Hand Soap",
    "Dish Soap"
)

@Entity(tableName = "product_entries")
data class ProductEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val isActive: Boolean = true,
    val tag: String? = null,
    val imageUri: String? = null,
    val cloudId: String = java.util.UUID.randomUUID().toString()
) {
    /**
     * Returns the elapsed time in milliseconds from startTimeMillis until endTimeMillis (if stopped)
     * or nowMillis (if still running).
     */
    fun elapsedMillis(nowMillis: Long): Long {
        val effectiveEnd = if (isActive || endTimeMillis == null) nowMillis else endTimeMillis
        return max(0L, effectiveEnd - startTimeMillis)
    }

    /**
     * Calculates the number of days the product has been used.
     * If countStartAsDayOne is true, Day 1 begins immediately upon starting.
     */
    fun elapsedDaysCount(nowMillis: Long, countStartAsDayOne: Boolean = false): Long {
        val millis = elapsedMillis(nowMillis)
        val fullDays = TimeUnit.MILLISECONDS.toDays(millis)
        return if (countStartAsDayOne) fullDays + 1L else fullDays
    }
}

enum class AppThemeOption(val displayName: String) {
    CLASSIC_WHITE("Classic White"),
    CHOCOLATE_MILKSHAKE("A Certain Chocolate Milkshake"),
    BREAD_OMELETTE("The Usual Bread Omelette");

    companion object {
        fun fromName(name: String?): AppThemeOption {
            return entries.firstOrNull { it.name == name } ?: CLASSIC_WHITE
        }
    }
}

enum class AppIconStyle(val displayName: String) {
    REGULAR("Regular"),
    FILLED("Filled"),
    BOLD("Bold"),
    LIGHT("Light"),
    THIN("Thin");

    companion object {
        fun fromName(name: String?): AppIconStyle {
            return entries.firstOrNull { it.name == name } ?: REGULAR
        }
    }
}

data class UserSettings(
    val countStartDayAsDayOne: Boolean = false,
    val selectedTheme: AppThemeOption = AppThemeOption.CLASSIC_WHITE,
    val darkModeEnabled: Boolean = false,
    val githubRepo: String = com.example.BuildConfig.GITHUB_REPOSITORY.ifBlank { "lalith0918/Rosaline" },
    val customTags: List<String> = emptyList(),
    val fontScale: Float = 1.0f,
    val selectedAppIcon: AppIconOption = AppIconOption.DEFAULT,
    val selectedIconStyle: AppIconStyle = AppIconStyle.REGULAR
) {
    val allAvailableTags: List<String>
        get() = (DefaultProductTags + customTags).distinctBy { it.lowercase() }
}

class SettingsPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("rosaline_settings", Context.MODE_PRIVATE)

    private val defaultRepo = com.example.BuildConfig.GITHUB_REPOSITORY.ifBlank { "lalith0918/Rosaline" }

    private fun loadCustomTags(): List<String> {
        val raw = prefs.getString(KEY_CUSTOM_TAGS, "") ?: ""
        return raw.split(CUSTOM_TAG_DELIMITER)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
    }

    private val _settingsFlow = MutableStateFlow(
        UserSettings(
            countStartDayAsDayOne = prefs.getBoolean(KEY_COUNT_DAY_ONE, false),
            selectedTheme = AppThemeOption.fromName(prefs.getString(KEY_SELECTED_THEME, AppThemeOption.CLASSIC_WHITE.name)),
            darkModeEnabled = prefs.getBoolean(KEY_DARK_MODE, false),
            githubRepo = prefs.getString(KEY_GITHUB_REPO, defaultRepo)?.ifBlank { defaultRepo } ?: defaultRepo,
            customTags = loadCustomTags(),
            fontScale = prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(0.85f, 1.25f),
            selectedAppIcon = AppIconOption.fromName(prefs.getString(KEY_SELECTED_APP_ICON, AppIconOption.DEFAULT.name)),
            selectedIconStyle = AppIconStyle.fromName(prefs.getString(KEY_SELECTED_ICON_STYLE, AppIconStyle.REGULAR.name))
        )
    )
    val settingsFlow: StateFlow<UserSettings> = _settingsFlow.asStateFlow()

    fun getLastCloudSyncMillis(): Long? {
        val value = prefs.getLong(KEY_LAST_CLOUD_SYNC, -1L)
        return if (value > 0L) value else null
    }

    fun setLastCloudSyncMillis(millis: Long?) {
        val editor = prefs.edit()
        if (millis == null || millis <= 0L) {
            editor.remove(KEY_LAST_CLOUD_SYNC)
        } else {
            editor.putLong(KEY_LAST_CLOUD_SYNC, millis)
        }
        editor.apply()
    }

    fun getFlatButtonsEnabled(): Boolean {
        return prefs.getBoolean(KEY_FLAT_BUTTONS, false)
    }

    fun setFlatButtonsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FLAT_BUTTONS, enabled).apply()
    }

    fun setCountStartDayAsDayOne(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_COUNT_DAY_ONE, enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(countStartDayAsDayOne = enabled)
    }

    fun setSelectedTheme(theme: AppThemeOption) {
        prefs.edit()
            .putString(KEY_SELECTED_THEME, theme.name)
            .putBoolean(KEY_DARK_MODE, false)
            .apply()
        _settingsFlow.value = _settingsFlow.value.copy(
            selectedTheme = theme,
            darkModeEnabled = false
        )
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(darkModeEnabled = enabled)
    }

    fun setGithubRepo(repo: String) {
        val cleaned = repo.trim().ifBlank { defaultRepo }
        prefs.edit().putString(KEY_GITHUB_REPO, cleaned).apply()
        _settingsFlow.value = _settingsFlow.value.copy(githubRepo = cleaned)
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.25f)
        prefs.edit().putFloat(KEY_FONT_SCALE, clamped).apply()
        _settingsFlow.value = _settingsFlow.value.copy(fontScale = clamped)
    }

    fun setSelectedAppIcon(icon: AppIconOption) {
        prefs.edit().putString(KEY_SELECTED_APP_ICON, icon.name).apply()
        _settingsFlow.value = _settingsFlow.value.copy(selectedAppIcon = icon)
    }

    fun setSelectedIconStyle(style: AppIconStyle) {
        prefs.edit().putString(KEY_SELECTED_ICON_STYLE, style.name).apply()
        _settingsFlow.value = _settingsFlow.value.copy(selectedIconStyle = style)
    }

    fun addCustomTag(newTag: String) {
        val cleaned = newTag.trim()
        if (cleaned.isEmpty()) return
        val existingAll = (DefaultProductTags + _settingsFlow.value.customTags).map { it.lowercase() }
        if (cleaned.lowercase() in existingAll) return

        val updatedCustom = _settingsFlow.value.customTags + cleaned
        prefs.edit()
            .putString(KEY_CUSTOM_TAGS, updatedCustom.joinToString(CUSTOM_TAG_DELIMITER))
            .apply()
        _settingsFlow.value = _settingsFlow.value.copy(customTags = updatedCustom)
    }

    fun applyCloudSettings(cloudSettings: UserSettings) {
        val cleanedRepo = cloudSettings.githubRepo.trim().ifBlank { defaultRepo }
        val cleanedTags = cloudSettings.customTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
        val clampedScale = cloudSettings.fontScale.coerceIn(0.85f, 1.25f)
        prefs.edit()
            .putBoolean(KEY_COUNT_DAY_ONE, cloudSettings.countStartDayAsDayOne)
            .putString(KEY_SELECTED_THEME, cloudSettings.selectedTheme.name)
            .putBoolean(KEY_DARK_MODE, cloudSettings.darkModeEnabled)
            .putString(KEY_GITHUB_REPO, cleanedRepo)
            .putString(KEY_CUSTOM_TAGS, cleanedTags.joinToString(CUSTOM_TAG_DELIMITER))
            .putFloat(KEY_FONT_SCALE, clampedScale)
            .putString(KEY_SELECTED_APP_ICON, cloudSettings.selectedAppIcon.name)
            .putString(KEY_SELECTED_ICON_STYLE, cloudSettings.selectedIconStyle.name)
            .apply()
        _settingsFlow.value = UserSettings(
            countStartDayAsDayOne = cloudSettings.countStartDayAsDayOne,
            selectedTheme = cloudSettings.selectedTheme,
            darkModeEnabled = cloudSettings.darkModeEnabled,
            githubRepo = cleanedRepo,
            customTags = cleanedTags,
            fontScale = clampedScale,
            selectedAppIcon = cloudSettings.selectedAppIcon,
            selectedIconStyle = cloudSettings.selectedIconStyle
        )
    }

    companion object {
        private const val KEY_COUNT_DAY_ONE = "count_start_day_as_day_one"
        private const val KEY_SELECTED_THEME = "selected_theme_option"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_GITHUB_REPO = "github_release_repo"
        private const val KEY_CUSTOM_TAGS = "custom_product_tags"
        private const val KEY_FONT_SCALE = "app_font_scale"
        private const val KEY_SELECTED_APP_ICON = "selected_app_icon_option"
        private const val KEY_SELECTED_ICON_STYLE = "selected_icon_style_option"
        private const val KEY_LAST_CLOUD_SYNC = "last_cloud_sync_millis"
        private const val KEY_FLAT_BUTTONS = "flat_buttons_enabled"
        private const val CUSTOM_TAG_DELIMITER = "|||"
    }
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM product_entries ORDER BY isActive DESC, startTimeMillis DESC, id DESC")
    fun observeAllProducts(): Flow<List<ProductEntry>>

    @Query("SELECT * FROM product_entries ORDER BY isActive DESC, startTimeMillis DESC, id DESC")
    suspend fun getAllProductsOnce(): List<ProductEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntry>)

    @Update
    suspend fun updateProduct(product: ProductEntry)

    @Query("DELETE FROM product_entries WHERE id = :id")
    suspend fun deleteProductById(id: Long)

    @Query("DELETE FROM product_entries WHERE isActive = 0")
    suspend fun deleteFinishedProducts()

    @Query("DELETE FROM product_entries")
    suspend fun deleteAllProducts()

    @Query("SELECT * FROM product_entries WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntry?
}

@Database(entities = [ProductEntry::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_entries ADD COLUMN tag TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_entries ADD COLUMN imageUri TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_entries ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lastdrop_products.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class ProductRepository(private val productDao: ProductDao) {
    val allProducts: Flow<List<ProductEntry>> = productDao.observeAllProducts()

    suspend fun getAllProductsOnce(): List<ProductEntry> = productDao.getAllProductsOnce()

    suspend fun ensureCloudIdsAssigned(): List<ProductEntry> {
        val current = productDao.getAllProductsOnce()
        val updated = current.map { entry ->
            if (entry.cloudId.isBlank()) {
                val fixed = entry.copy(cloudId = "legacy_${entry.id}_${entry.startTimeMillis}")
                productDao.updateProduct(fixed)
                fixed
            } else {
                entry
            }
        }
        return updated
    }

    suspend fun startNewProduct(
        name: String,
        startTimeMillis: Long = System.currentTimeMillis(),
        tag: String? = null,
        imageUri: String? = null
    ): ProductEntry? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val cleanedTag = tag?.trim()?.takeIf { it.isNotEmpty() }
        val cleanedImage = imageUri?.trim()?.takeIf { it.isNotEmpty() }
        val entry = ProductEntry(
            name = trimmed,
            startTimeMillis = startTimeMillis,
            endTimeMillis = null,
            isActive = true,
            tag = cleanedTag,
            imageUri = cleanedImage
        )
        val insertedId = productDao.insertProduct(entry)
        return entry.copy(id = insertedId)
    }

    suspend fun restoreProduct(product: ProductEntry): ProductEntry {
        val normalized = if (product.cloudId.isBlank()) {
            product.copy(cloudId = java.util.UUID.randomUUID().toString())
        } else {
            product
        }
        val insertedId = productDao.insertProduct(normalized)
        return normalized.copy(id = insertedId)
    }

    suspend fun stopProduct(
        product: ProductEntry,
        stopTimeMillis: Long = System.currentTimeMillis()
    ): ProductEntry? {
        if (!product.isActive) return null
        val normalizedCloudId = product.cloudId.ifBlank { "legacy_${product.id}_${product.startTimeMillis}" }
        val updated = product.copy(
            endTimeMillis = max(product.startTimeMillis, stopTimeMillis),
            isActive = false,
            cloudId = normalizedCloudId
        )
        productDao.updateProduct(updated)
        return updated
    }

    suspend fun updateProductDetails(
        product: ProductEntry,
        name: String,
        startTimeMillis: Long,
        tag: String?,
        imageUri: String?
    ): ProductEntry? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val cleanedTag = tag?.trim()?.takeIf { it.isNotEmpty() }
        val cleanedImage = imageUri?.trim()?.takeIf { it.isNotEmpty() }
        val adjustedEnd = product.endTimeMillis?.let { max(startTimeMillis, it) }
        val normalizedCloudId = product.cloudId.ifBlank { "legacy_${product.id}_${product.startTimeMillis}" }
        val updated = product.copy(
            name = trimmed,
            startTimeMillis = startTimeMillis,
            endTimeMillis = adjustedEnd,
            tag = cleanedTag,
            imageUri = cleanedImage,
            cloudId = normalizedCloudId
        )
        productDao.updateProduct(updated)
        return updated
    }

    suspend fun mergeCloudProducts(cloudProducts: List<CloudProductRecord>): Int {
        if (cloudProducts.isEmpty()) return 0
        val existing = ensureCloudIdsAssigned()
        val existingByCloudId = existing.associateBy { it.cloudId }
        val toInsert = cloudProducts
            .filter { it.cloudId !in existingByCloudId }
            .map { cloud ->
                ProductEntry(
                    name = cloud.name,
                    startTimeMillis = cloud.startTimeMillis,
                    endTimeMillis = cloud.endTimeMillis,
                    isActive = cloud.active,
                    tag = cloud.tag,
                    imageUri = null,
                    cloudId = cloud.cloudId
                )
            }
        if (toInsert.isNotEmpty()) {
            productDao.insertAll(toInsert)
        }
        return toInsert.size
    }

    suspend fun replaceAllFromCloud(cloudProducts: List<CloudProductRecord>): Int {
        val existingByCloudId = ensureCloudIdsAssigned().associateBy { it.cloudId }
        productDao.deleteAllProducts()
        val restored = cloudProducts.map { cloud ->
            val preservedImage = existingByCloudId[cloud.cloudId]?.imageUri
            ProductEntry(
                name = cloud.name,
                startTimeMillis = cloud.startTimeMillis,
                endTimeMillis = cloud.endTimeMillis,
                isActive = cloud.active,
                tag = cloud.tag,
                imageUri = preservedImage,
                cloudId = cloud.cloudId
            )
        }
        if (restored.isNotEmpty()) {
            productDao.insertAll(restored)
        }
        return restored.size
    }

    suspend fun deleteProduct(id: Long) {
        productDao.deleteProductById(id)
    }

    suspend fun clearFinishedProducts(): List<String> {
        val finishedCloudIds = productDao.getAllProductsOnce()
            .filter { !it.isActive && it.cloudId.isNotBlank() }
            .map { it.cloudId }
        productDao.deleteFinishedProducts()
        return finishedCloudIds
    }

    suspend fun clearAllProducts(): List<String> {
        val allCloudIds = productDao.getAllProductsOnce()
            .filter { it.cloudId.isNotBlank() }
            .map { it.cloudId }
        productDao.deleteAllProducts()
        return allCloudIds
    }
}
