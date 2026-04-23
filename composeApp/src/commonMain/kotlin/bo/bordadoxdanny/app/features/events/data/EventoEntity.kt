package bo.bordadoxdanny.app.features.events.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eventos")
data class EventoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String, // "APERTURA" o "CIERRE"
    val timestamp: Long
)
