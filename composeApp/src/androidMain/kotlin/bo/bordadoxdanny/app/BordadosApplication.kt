package bo.bordadoxdanny.app

import android.app.Application
import android.util.Log
import bo.bordadoxdanny.app.di.commonModules
import bo.bordadoxdanny.app.di.androidModule
import bo.bordadoxdanny.app.workers.WorkerScheduler
import com.google.firebase.FirebaseApp
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class BordadosApplication : Application(), Application.ActivityLifecycleCallbacks {

    private val workerScheduler: WorkerScheduler by inject()
    private var activityCount = 0

    override fun onCreate() {
        super.onCreate()
        
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("BORDADOS", "Firebase error: ${e.message}")
        }

        ContextProvider.init(this)

        startKoin {
            androidContext(this@BordadosApplication)
            workManagerFactory()
            modules(commonModules + androidModule)
        }

        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityStarted(activity: android.app.Activity) {
        if (activityCount == 0) {
            workerScheduler.registrarEvento("APERTURA")
        }
        activityCount++
    }

    override fun onActivityStopped(activity: android.app.Activity) {
        activityCount--
        if (activityCount == 0) {
            workerScheduler.registrarEvento("CIERRE")
        }
    }

    override fun onActivityCreated(activity: android.app.Activity, savedInstanceState: android.os.Bundle?) {}
    override fun onActivityResumed(activity: android.app.Activity) {}
    override fun onActivityPaused(activity: android.app.Activity) {}
    override fun onActivitySaveInstanceState(activity: android.app.Activity, outState: android.os.Bundle) {}
    override fun onActivityDestroyed(activity: android.app.Activity) {}
}
