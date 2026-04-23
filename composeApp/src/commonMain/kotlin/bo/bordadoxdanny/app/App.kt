package bo.bordadoxdanny.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import bo.bordadoxdanny.app.core.designsystem.theme.AppTheme
import bo.bordadoxdanny.app.core.designsystem.theme.DsTheme
import bo.bordadoxdanny.app.core.designsystem.theme.ThemeMode
import bo.bordadoxdanny.app.features.orders.presentation.OrdersScreen

@Composable
fun App() {
    DsTheme(mode = ThemeMode.HIGH_CONTRAST) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = AppTheme.colors.background
        ) {
            // Mostramos directamente la pantalla de Órdenes para ver el ejercicio
            OrdersScreen()
        }
    }
}
