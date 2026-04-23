package bo.bordadoxdanny.app.features.events.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface EventoDao {
    @Insert
    suspend fun insert(evento: EventoEntity)

    @Query("SELECT * FROM eventos ORDER BY timestamp DESC")
    suspend fun getAllEventos(): List<EventoEntity>
}
