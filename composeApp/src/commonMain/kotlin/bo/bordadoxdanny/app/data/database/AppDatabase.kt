package bo.bordadoxdanny.app.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import bo.bordadoxdanny.app.features.orders.data.OrderEntity
import bo.bordadoxdanny.app.features.orders.data.OrderDao
import bo.bordadoxdanny.app.features.orders.data.DraftOrderEntity
import bo.bordadoxdanny.app.features.orders.data.DraftOrderDao
import bo.bordadoxdanny.app.features.cash.data.CashEntity
import bo.bordadoxdanny.app.features.cash.data.CashDao
import bo.bordadoxdanny.app.features.reports.data.ReportEntity
import bo.bordadoxdanny.app.features.reports.data.ReportDao
import bo.bordadoxdanny.app.features.profile.data.ProfileEntity
import bo.bordadoxdanny.app.features.profile.data.ProfileDao
import bo.bordadoxdanny.app.features.events.data.EventoEntity
import bo.bordadoxdanny.app.features.events.data.EventoDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(
    entities = [
        OrderEntity::class,
        DraftOrderEntity::class,
        CashEntity::class,
        ReportEntity::class,
        ProfileEntity::class,
        EventoEntity::class
    ],
    version = 3
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun draftOrderDao(): DraftOrderDao
    abstract fun cashDao(): CashDao
    abstract fun reportDao(): ReportDao
    abstract fun profileDao(): ProfileDao
    abstract fun eventoDao(): EventoDao
}

// Room 2.7.0+ KMP standard
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

expect fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase>

fun createRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase {
    return builder
        .setDriver(BundledSQLiteDriver()) // Use the KMP driver consistently
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
