package ir.pooyadev.isoproccessor.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_history_table")
data class MessageHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullMessage: String,
    val pan: String,
    val amount: String,
    val dateTime: String,
    val stan: String
)
