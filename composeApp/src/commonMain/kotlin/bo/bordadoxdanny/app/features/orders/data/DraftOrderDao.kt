package bo.bordadoxdanny.app.features.orders.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DraftOrderDao {
    @Query("SELECT * FROM draft_orders WHERE id = 1")
    fun getDraft(): Flow<DraftOrderEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: DraftOrderEntity)

    @Query("DELETE FROM draft_orders WHERE id = 1")
    suspend fun clearDraft()
}
