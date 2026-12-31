package com.tokodata.analytics.data.local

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "follows", primaryKeys = ["targetId", "targetType"])
data class FollowEntity(
    val targetId: String,
    val targetType: String, // PRODUCT, CREATOR, SHOP
    val title: String,
    val subtitle: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "filter_presets")
data class FilterPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryL1: String,
    val minCommission: Double,
    val maxPriceIdr: Long,
    val minGrowth: Double,
    val channelFilter: String,
    val sortName: String
)

@Entity(tableName = "outreach_entries")
data class OutreachEntity(
    @PrimaryKey val creatorId: String,
    val creatorHandle: String,
    val productName: String,
    val status: String, // OutreachStatus.name
    val note: String,
    val messageTemplate: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_schedules")
data class LiveScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetId: String,
    val hostHandle: String,
    val title: String,
    val scheduledLabel: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imported_products")
data class ImportedProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryL1: String,
    val shopName: String,
    val priceIdr: Long,
    val commissionPct: Double,
    val gmvIdr: Long,
    val unitsSold: Long,
    val growthPct: Double,
    val rating: Double,
    val importedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val content: String,
    val sourceLabel: String = "TokoPilot Lokal",
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface TokoDataDao {
    // Follows
    @Query("SELECT * FROM follows ORDER BY createdAt DESC")
    fun observeFollows(): Flow<List<FollowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(entity: FollowEntity)

    @Query("DELETE FROM follows WHERE targetId = :targetId AND targetType = :targetType")
    suspend fun deleteFollow(targetId: String, targetType: String)

    // Filter presets
    @Query("SELECT * FROM filter_presets ORDER BY id DESC")
    fun observePresets(): Flow<List<FilterPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(entity: FilterPresetEntity)

    @Query("DELETE FROM filter_presets WHERE id = :id")
    suspend fun deletePreset(id: Long)

    // Outreach CRM
    @Query("SELECT * FROM outreach_entries ORDER BY updatedAt DESC")
    fun observeOutreach(): Flow<List<OutreachEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOutreach(entity: OutreachEntity)

    @Query("DELETE FROM outreach_entries WHERE creatorId = :creatorId")
    suspend fun deleteOutreach(creatorId: String)

    // Live schedules
    @Query("SELECT * FROM live_schedules ORDER BY createdAt DESC")
    fun observeLiveSchedules(): Flow<List<LiveScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveSchedule(entity: LiveScheduleEntity)

    @Query("DELETE FROM live_schedules WHERE id = :id")
    suspend fun deleteLiveSchedule(id: Long)

    // Imported CSV products
    @Query("SELECT * FROM imported_products ORDER BY gmvIdr DESC")
    fun observeImportedProducts(): Flow<List<ImportedProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedProducts(items: List<ImportedProductEntity>)

    @Query("DELETE FROM imported_products")
    suspend fun clearImportedProducts()

    // AI Chat History
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}

@Database(
    entities = [
        FollowEntity::class,
        FilterPresetEntity::class,
        OutreachEntity::class,
        LiveScheduleEntity::class,
        ImportedProductEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): TokoDataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tokodata_free.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
