package bo.bordadoxdanny.app.features.orders.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "draft_orders")
data class DraftOrderEntity(
    @PrimaryKey val id: Int = 1, // Only one draft at a time for simplicity
    val description: String,
    val amount: String,
    val lastUpdated: Long
)
