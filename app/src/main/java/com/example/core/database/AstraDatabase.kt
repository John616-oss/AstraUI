package com.example.core.database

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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "launcher_items")
data class LauncherItemEntity(
    @PrimaryKey val componentKey: String,
    val packageName: String,
    val activityName: String,
    val pageIndex: Int,
    val position: Int,
    val isDock: Boolean,
    val customLabel: String? = null,
)

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val hiddenAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notification_history")
data class NotificationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notificationKey: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postedAt: Long,
    val isOngoing: Boolean = false,
)

@Dao
interface LauncherDao {
    @Query("SELECT * FROM launcher_items ORDER BY isDock DESC, pageIndex ASC, position ASC")
    fun observeAllItems(): Flow<List<LauncherItemEntity>>

    @Query("SELECT COUNT(*) FROM launcher_items")
    suspend fun getItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: LauncherItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LauncherItemEntity>)

    @Query("DELETE FROM launcher_items WHERE componentKey = :componentKey")
    suspend fun deleteItem(componentKey: String)

    @Query("DELETE FROM launcher_items")
    suspend fun clearAllItems()

    @Query("UPDATE launcher_items SET customLabel = :label WHERE componentKey = :componentKey")
    suspend fun updateCustomLabel(componentKey: String, label: String?)

    @Query("SELECT * FROM hidden_apps")
    fun observeHiddenApps(): Flow<List<HiddenAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hideApp(entity: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE packageName = :packageName")
    suspend fun unhideApp(packageName: String)

    @Query("DELETE FROM hidden_apps")
    suspend fun clearHiddenApps()
}

@Dao
interface NotificationHistoryDao {
    @Query("SELECT * FROM notification_history ORDER BY postedAt DESC LIMIT 120")
    fun observeHistory(): Flow<List<NotificationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NotificationHistoryEntity)

    @Query("DELETE FROM notification_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notification_history")
    suspend fun clearAll()

    @Query("DELETE FROM notification_history WHERE id NOT IN (SELECT id FROM notification_history ORDER BY postedAt DESC LIMIT 120)")
    suspend fun pruneOldEntries()
}

@Database(
    entities = [
        LauncherItemEntity::class,
        HiddenAppEntity::class,
        NotificationHistoryEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AstraDatabase : RoomDatabase() {
    abstract fun launcherDao(): LauncherDao
    abstract fun notificationHistoryDao(): NotificationHistoryDao

    companion object {
        @Volatile
        private var instance: AstraDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notification_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `notificationKey` TEXT NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `appLabel` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `postedAt` INTEGER NOT NULL,
                        `isOngoing` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AstraDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AstraDatabase::class.java,
                    "astra_ui.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
