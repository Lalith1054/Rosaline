package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.math.max

data class CloudProductRecord(
    val cloudId: String,
    val name: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long?,
    val active: Boolean,
    val tag: String?
)

data class CloudBackupSnapshot(
    val products: List<CloudProductRecord>,
    val settings: UserSettings?,
    val lastSyncedMillis: Long?
)

data class CloudSyncOutcome(
    val uploadedCount: Int,
    val restoredCount: Int,
    val settingsRestored: Boolean,
    val syncedAtMillis: Long,
    val mergedCloudProducts: List<CloudProductRecord> = emptyList(),
    val restoredSettings: UserSettings? = null
)

class CloudBackupRepository(context: Context) {

    private val appContext = context.applicationContext

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(
            appContext.getString(R.string.firestore_database_id)
        )
    }

    private fun requireUserId(): String {
        return GoogleAuthHelper.currentUserOrNull()?.uid
            ?: throw IllegalStateException("Please sign in with your Gmail account to sync backups.")
    }

    private fun productsCollectionPath(uid: String) = "users/$uid/products"
    private fun productDocPath(uid: String, cloudId: String) = "users/$uid/products/$cloudId"
    private fun settingsDocPath(uid: String) = "users/$uid/settings/preferences"

    suspend fun fetchCloudBackup(): Result<CloudBackupSnapshot> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val productsPath = productsCollectionPath(uid)
        val settingsPath = settingsDocPath(uid)

        return try {
            val productSnap = try {
                db.collection("users").document(uid)
                    .collection("products")
                    .get()
                    .await()
            } catch (e: Exception) {
                logFirestoreError(e, OperationType.LIST, productsPath)
                return Result.failure(e)
            }

            val cloudProducts = productSnap.documents.mapNotNull { doc ->
                val name = doc.getString("name")?.trim().orEmpty()
                val startMillis = doc.getLong("startTimeMillis") ?: return@mapNotNull null
                if (name.isEmpty() || startMillis < 0L) return@mapNotNull null
                val active = doc.getBoolean("active") ?: true
                val endMillis = doc.getLong("endTimeMillis")?.let { max(startMillis, it) }
                val tag = doc.getString("tag")?.trim()?.takeIf { it.isNotEmpty() }
                CloudProductRecord(
                    cloudId = doc.id,
                    name = name,
                    startTimeMillis = startMillis,
                    endTimeMillis = if (active) null else endMillis,
                    active = active,
                    tag = tag
                )
            }

            val settingsDoc = try {
                db.collection("users").document(uid)
                    .collection("settings")
                    .document("preferences")
                    .get()
                    .await()
            } catch (e: Exception) {
                logFirestoreError(e, OperationType.GET, settingsPath)
                return Result.failure(e)
            }

            val cloudSettings = if (settingsDoc.exists()) {
                val rawTags = (settingsDoc.get("customTags") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?.distinctBy { it.lowercase() }
                    ?.take(50)
                    ?: emptyList()
                val defaultRepo = com.example.BuildConfig.GITHUB_REPOSITORY.ifBlank { "lalith0918/Rosaline" }
                val rawFontScale = (settingsDoc.getDouble("fontScale")?.toFloat() ?: 1.0f).coerceIn(0.85f, 1.25f)
                val rawAppIcon = AppIconOption.fromName(settingsDoc.getString("selectedAppIcon"))
                val rawIconStyle = AppIconStyle.fromName(settingsDoc.getString("selectedIconStyle"))
                UserSettings(
                    countStartDayAsDayOne = settingsDoc.getBoolean("countStartDayAsDayOne") ?: false,
                    selectedTheme = AppThemeOption.fromName(settingsDoc.getString("selectedTheme")),
                    darkModeEnabled = settingsDoc.getBoolean("darkModeEnabled") ?: false,
                    githubRepo = settingsDoc.getString("githubRepo")?.trim()?.ifBlank { defaultRepo } ?: defaultRepo,
                    customTags = rawTags,
                    fontScale = rawFontScale,
                    selectedAppIcon = rawAppIcon,
                    selectedIconStyle = rawIconStyle
                )
            } else {
                null
            }

            val lastSyncedMillis = settingsDoc.getTimestamp("updatedAt")?.toDate()?.time

            Result.success(
                CloudBackupSnapshot(
                    products = cloudProducts,
                    settings = cloudSettings,
                    lastSyncedMillis = lastSyncedMillis
                )
            )
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.GET, productsPath)
            Result.failure(e)
        }
    }

    /**
     * Synchronizes local products & settings with Firestore.
     * - If local DB is empty (e.g. fresh install) and cloud has backup data, restores from cloud
     *   instead of overwriting cloud with an empty state.
     * - Otherwise merges missing cloud items down and pushes local items & settings up.
     */
    suspend fun syncWithCloud(
        localProducts: List<ProductEntry>,
        localSettings: UserSettings,
        userEmail: String?
    ): Result<CloudSyncOutcome> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val existingResult = fetchCloudBackup()
        val existingSnapshot = existingResult.getOrElse { return Result.failure(it) }

        val nowMillis = System.currentTimeMillis()

        // Fresh install scenario: local database is empty and cloud already has a backup
        if (localProducts.isEmpty() && (existingSnapshot.products.isNotEmpty() || existingSnapshot.settings != null)) {
            return Result.success(
                CloudSyncOutcome(
                    uploadedCount = 0,
                    restoredCount = existingSnapshot.products.size,
                    settingsRestored = existingSnapshot.settings != null,
                    syncedAtMillis = existingSnapshot.lastSyncedMillis ?: nowMillis,
                    mergedCloudProducts = existingSnapshot.products,
                    restoredSettings = existingSnapshot.settings
                )
            )
        }

        val existingCloudIds = existingSnapshot.products.map { it.cloudId }.toSet()
        val localCloudIds = localProducts.map { it.cloudId }.toSet()
        val cloudOnlyProducts = existingSnapshot.products.filter { it.cloudId !in localCloudIds }

        val productsCol = db.collection("users").document(uid).collection("products")
        var uploadedCount = 0

        for (product in localProducts) {
            val docId = product.cloudId.take(128)
            if (docId.isBlank()) continue
            val docPath = productDocPath(uid, docId)
            val isExisting = docId in existingCloudIds
            try {
                if (isExisting) {
                    productsCol.document(docId)
                        .update(buildProductUpdateMap(product))
                        .await()
                } else {
                    productsCol.document(docId)
                        .set(buildProductCreateMap(product))
                        .await()
                }
                uploadedCount++
            } catch (e: Exception) {
                logFirestoreError(
                    e,
                    if (isExisting) OperationType.UPDATE else OperationType.CREATE,
                    docPath
                )
                return Result.failure(e)
            }
        }

        // Sync user settings (merging any custom tags from cloud so nothing is lost)
        val mergedTags = ((existingSnapshot.settings?.customTags ?: emptyList()) + localSettings.customTags)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(50)
        val mergedSettings = localSettings.copy(customTags = mergedTags)

        val settingsResult = syncSettingsToCloud(
            settings = mergedSettings,
            userEmail = userEmail,
            knownExists = existingSnapshot.settings != null
        )
        if (settingsResult.isFailure) {
            return Result.failure(settingsResult.exceptionOrNull() ?: IllegalStateException("Settings sync failed"))
        }

        return Result.success(
            CloudSyncOutcome(
                uploadedCount = uploadedCount,
                restoredCount = cloudOnlyProducts.size,
                settingsRestored = mergedTags.size > localSettings.customTags.size,
                syncedAtMillis = nowMillis,
                mergedCloudProducts = cloudOnlyProducts,
                restoredSettings = if (mergedTags.size > localSettings.customTags.size) mergedSettings else null
            )
        )
    }

    suspend fun upsertProductInCloud(product: ProductEntry): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = product.cloudId.take(128)
        if (docId.isBlank()) return Result.success(Unit)
        val docPath = productDocPath(uid, docId)
        val docRef = db.collection("users").document(uid).collection("products").document(docId)

        return try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(buildProductUpdateMap(product)).await()
            } else {
                docRef.set(buildProductCreateMap(product)).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProductFromCloud(cloudId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = cloudId.take(128)
        if (docId.isBlank()) return Result.success(Unit)
        val docPath = productDocPath(uid, docId)

        return try {
            db.collection("users").document(uid)
                .collection("products")
                .document(docId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProductsFromCloud(cloudIds: List<String>): Result<Unit> {
        for (id in cloudIds) {
            val res = deleteProductFromCloud(id)
            if (res.isFailure) return res
        }
        return Result.success(Unit)
    }

    suspend fun syncSettingsToCloud(
        settings: UserSettings,
        userEmail: String?,
        knownExists: Boolean? = null
    ): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = settingsDocPath(uid)
        val docRef = db.collection("users").document(uid).collection("settings").document("preferences")

        return try {
            val exists = knownExists ?: docRef.get().await().exists()
            if (exists) {
                docRef.update(buildSettingsUpdateMap(settings, userEmail)).await()
            } else {
                docRef.set(buildSettingsCreateMap(settings, userEmail)).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun buildProductCreateMap(product: ProductEntry): Map<String, Any> {
        val sanitizedName = product.name.trim().take(200)
        val sanitizedStart = max(0L, product.startTimeMillis)
        val sanitizedEnd = if (!product.isActive && product.endTimeMillis != null) {
            max(sanitizedStart, product.endTimeMillis)
        } else {
            null
        }
        val sanitizedTag = product.tag?.trim()?.takeIf { it.isNotEmpty() }?.take(80)

        return mapOf<String, Any?>(
            "name" to sanitizedName,
            "startTimeMillis" to sanitizedStart,
            "endTimeMillis" to sanitizedEnd,
            "active" to product.isActive,
            "tag" to sanitizedTag,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
    }

    private fun buildProductUpdateMap(product: ProductEntry): Map<String, Any> {
        val sanitizedName = product.name.trim().take(200)
        val sanitizedStart = max(0L, product.startTimeMillis)
        val sanitizedEnd: Any = if (!product.isActive && product.endTimeMillis != null) {
            max(sanitizedStart, product.endTimeMillis)
        } else {
            FieldValue.delete()
        }
        val sanitizedTag: Any = product.tag?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
            ?: FieldValue.delete()

        return mapOf(
            "name" to sanitizedName,
            "startTimeMillis" to sanitizedStart,
            "endTimeMillis" to sanitizedEnd,
            "active" to product.isActive,
            "tag" to sanitizedTag,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun buildSettingsCreateMap(settings: UserSettings, userEmail: String?): Map<String, Any> {
        val sanitizedRepo = settings.githubRepo.trim().ifBlank { "lalith0918/Rosaline" }.take(200)
        val sanitizedTags = settings.customTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(50)
        val sanitizedEmail = userEmail?.trim()?.takeIf { it.isNotEmpty() }?.take(320)
        val clampedFontScale = settings.fontScale.coerceIn(0.85f, 1.25f).toDouble()

        return mapOf<String, Any?>(
            "selectedTheme" to settings.selectedTheme.name,
            "darkModeEnabled" to settings.darkModeEnabled,
            "countStartDayAsDayOne" to settings.countStartDayAsDayOne,
            "githubRepo" to sanitizedRepo,
            "customTags" to sanitizedTags,
            "fontScale" to clampedFontScale,
            "selectedAppIcon" to settings.selectedAppIcon.name,
            "selectedIconStyle" to settings.selectedIconStyle.name,
            "email" to sanitizedEmail,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
    }

    private fun buildSettingsUpdateMap(settings: UserSettings, userEmail: String?): Map<String, Any> {
        val sanitizedRepo = settings.githubRepo.trim().ifBlank { "lalith0918/Rosaline" }.take(200)
        val sanitizedTags = settings.customTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(50)
        val sanitizedEmail: Any = userEmail?.trim()?.takeIf { it.isNotEmpty() }?.take(320)
            ?: FieldValue.delete()
        val clampedFontScale = settings.fontScale.coerceIn(0.85f, 1.25f).toDouble()

        return mapOf(
            "selectedTheme" to settings.selectedTheme.name,
            "darkModeEnabled" to settings.darkModeEnabled,
            "countStartDayAsDayOne" to settings.countStartDayAsDayOne,
            "githubRepo" to sanitizedRepo,
            "customTags" to sanitizedTags,
            "fontScale" to clampedFontScale,
            "selectedAppIcon" to settings.selectedAppIcon.name,
            "selectedIconStyle" to settings.selectedIconStyle.name,
            "email" to sanitizedEmail,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
