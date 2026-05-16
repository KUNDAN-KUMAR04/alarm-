package cz.bornasp.charging.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.charging.data.db.AlarmEntity // Adjust if package path differs
import com.example.charging.data.db.AlarmDao
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Database(
    entities = [
        BatteryChargingSession::class, 
        AlarmEntity::class
    ],
    version = 2, // Incremented to 2
    exportSchema = true
)
@TypeConverters(OffsetDateTimeConverter::class)
abstract class Database : RoomDatabase() {
    
    abstract fun batteryChargingSessionDao(): BatteryChargingSessionDao
    abstract fun alarmDao(): AlarmDao

    companion object {
        @Volatile
        private var Instance: Database? = null

        // 1. Define the SQL Migration Strategy from Version 1 to 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Creates the exact SQLite alarms table layout structure safely
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `alarms` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                        `thresholdPercentage` INTEGER NOT NULL, 
                        `alarmType` TEXT NOT NULL, 
                        `isEnabled` INTEGER NOT NULL, 
                        `soundUri` TEXT, 
                        `vibrationPattern` TEXT, 
                        `volumeLevel` INTEGER NOT NULL, 
                        `repeatCount` INTEGER NOT NULL, 
                        `createdAt` TEXT NOT NULL
                    )
                """.trimIndent())
            }
        }

        fun getDatabase(context: Context): Database {
            return Instance ?: synchronized(this) {
                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    Database::class.java,
                    "charging_database"
                )
                // 2. Attach the manual migration script here
                .addMigrations(MIGRATION_1_2)
                // Keep this fallback as an emergency safety net if migrations fail
                .fallbackToDestructiveMigrationOnDowngrade() 
                .build()
                .also { Instance = it }
            }
        }
    }
}

/**
 * Type converter that enables saving [OffsetDateTime] as SQLite `TEXT`.
 */
object OffsetDateTimeConverter {
    private val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

    @TypeConverter
    @JvmStatic
    fun toOffsetDateTime(value: String?): OffsetDateTime? {
        return value?.let {
            formatter.parse(value, OffsetDateTime::from)
        }
    }

    @TypeConverter
    @JvmStatic
    fun fromOffsetDateTime(date: OffsetDateTime?): String? {
        return date?.format(formatter)
    }
}