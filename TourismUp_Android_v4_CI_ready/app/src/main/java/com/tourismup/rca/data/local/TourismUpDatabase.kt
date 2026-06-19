package com.tourismup.rca.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tourismup.rca.data.local.dao.*
import com.tourismup.rca.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        ArtisanEntity::class,
        CircuitEntity::class,
        ProductEntity::class,
        GuideEntity::class,
        BookingEntity::class,
        OrderEntity::class,
        CartItemEntity::class,
        WalletTransactionEntity::class
    ],
    version = 2,
    // CORRECTION : exportSchema = true nécessite de déclarer un dossier de sortie
    // via l'argument KSP "room.schemaLocation" dans app/build.gradle.kts. Ce dossier
    // n'était pas configuré dans le pack original, ce qui produit un avertissement
    // de build ("schema export directory was not provided"). Mis à false ici car
    // ce projet ne possède pas (encore) de suite de tests de migration Room ;
    // si vous ajoutez des migrations testées plus tard, remettez à true et ajoutez :
    //   ksp { arg("room.schemaLocation", "$projectDir/schemas") }
    // dans app/build.gradle.kts.
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TourismUpDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun artisanDao(): ArtisanDao
    abstract fun circuitDao(): CircuitDao
    abstract fun productDao(): ProductDao
    abstract fun guideDao(): GuideDao
    abstract fun bookingDao(): BookingDao
    abstract fun orderDao(): OrderDao
    abstract fun cartItemDao(): CartItemDao
    abstract fun walletTransactionDao(): WalletTransactionDao
}
