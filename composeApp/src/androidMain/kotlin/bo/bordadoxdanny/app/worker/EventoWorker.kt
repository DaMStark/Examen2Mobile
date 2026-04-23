package bo.bordadoxdanny.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import bo.bordadoxdanny.app.features.events.data.EventoDao
import bo.bordadoxdanny.app.features.events.data.EventoEntity
import bo.bordadoxdanny.app.firebase.FirebaseManager
import kotlinx.datetime.Clock
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class EventoWorker(
    appContext: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(appContext, workerParameters), KoinComponent {

    private val eventoDao: EventoDao by inject()
    private val firebaseManager: FirebaseManager by inject()

    override suspend fun doWork(): Result {
        val tipo = inputData.getString("TIPO_EVENTO") ?: return Result.failure()
        val timestamp = Clock.System.now().toEpochMilliseconds()

        return try {
            // 1. Guardar en Room
            eventoDao.insert(EventoEntity(tipo = tipo, timestamp = timestamp))

            // 2. Replicar en Firebase (FirebaseManager ya maneja la lógica)
            val path = "eventos/$timestamp"
            val data = mapOf("tipo" to tipo, "timestamp" to timestamp)
            firebaseManager.saveData(path, data)
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
