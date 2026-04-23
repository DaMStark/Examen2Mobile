package bo.bordadoxdanny.app.di

import androidx.work.WorkerParameters
import bo.bordadoxdanny.app.workers.LogUploadWorker
import bo.bordadoxdanny.app.workers.LogScheduler
import bo.bordadoxdanny.app.workers.WorkerScheduler
import bo.bordadoxdanny.app.worker.EventoWorker
import bo.bordadoxdanny.app.firebase.FirebaseManager
import org.koin.androidx.workmanager.dsl.worker
import org.koin.dsl.module
import org.koin.android.ext.koin.androidContext

val androidModule = module {
    single { FirebaseManager() }

    // FACTORY para los workers
    worker { (params: WorkerParameters) ->
        LogUploadWorker(get(), params, get())
    }
    
    worker { (params: WorkerParameters) ->
        EventoWorker(get(), params)
    }

    // Vinculamos la interfaz común con la implementación de Android
    single<WorkerScheduler> { LogScheduler(androidContext()) }
}
