package ir.pooyadev.isoproccessor.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageHistoryEntity)

    @Query("SELECT * FROM message_history_table ORDER BY id DESC")
    fun getAllMessages(): Flow<List<MessageHistoryEntity>>
}