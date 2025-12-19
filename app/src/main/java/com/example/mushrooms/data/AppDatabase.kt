package com.example.mushrooms.data

import android.content.Context
import androidx.room.*
import com.example.mushrooms.data.entity.*
import com.example.mushrooms.data.dao.*


@Database(
    entities = [
        Mushroom::class,
        EdibilityType::class,
        Season::class,
        Color::class,
        CapForm::class,
        CapSurface::class,
        CapEdge::class,
        BackcapHymenophoreType::class,
        BackcapPlateAttachment::class,
        BackcapPlateFrequency::class,
        StemForm::class,
        StemSurface::class,
        RingType::class,
        CutColorChange::class,
        CutFleshConsistency::class,
        GrowthSurface::class,
        GrowthEnvironment::class,
        GrowthPattern::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mushroomDao(): MushroomDao
    abstract fun filterDao(): FilterDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mushroom_data.db"
                )
                    .createFromAsset("databases/mushroom_data.db")  // ← Загружаем из assets
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}