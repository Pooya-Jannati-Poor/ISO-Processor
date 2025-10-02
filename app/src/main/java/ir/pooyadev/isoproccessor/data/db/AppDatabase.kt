package ir.pooyadev.isoproccessor.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MessageHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageHistoryDao(): MessageHistoryDao
}