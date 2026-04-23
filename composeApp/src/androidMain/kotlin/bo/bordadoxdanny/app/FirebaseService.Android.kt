package bo.bordadoxdanny.app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

actual class FirebaseService actual constructor() {

    actual suspend fun getToken(): String {
        var currentRetry = 0
        val maxRetries = 3
        
        while (currentRetry < maxRetries) {
            try {
                return fetchToken()
            } catch (e: Exception) {
                currentRetry++
                val msg = e.message ?: ""
                if (msg.contains("SERVICE_NOT_AVAILABLE") || msg.contains("FIS_AUTH_ERROR")) {
                    Log.w("FirebaseService", "Intento $currentRetry fallido (Service Unavailable). Reintentando en 2s...")
                    delay(2000)
                } else {
                    Log.e("FirebaseService", "Error no recuperable al obtener token", e)
                    throw e
                }
            }
        }
        throw Exception("No se pudo obtener el token después de $maxRetries intentos")
    }

    private suspend fun fetchToken(): String = suspendCoroutine { continuation ->
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    val exception = task.exception ?: Exception("Error desconocido en Firebase")
                    continuation.resumeWithException(exception)
                    return@addOnCompleteListener
                }

                val token = task.result
                Log.d("FirebaseService", "Token FCM obtenido exitosamente")
                continuation.resume(token ?: "")
            }
    }
}
