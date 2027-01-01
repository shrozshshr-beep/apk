package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedSurahEntity::class,
        CachedAyahEntity::class,
        BookmarkEntity::class,
        PrayerLogEntity::class,
        TasbihCounterEntity::class,
        DhikrProgressEntity::class,
        AppPreferenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MihrabDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun dhikrProgressDao(): DhikrProgressDao
    abstract fun preferenceDao(): PreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: MihrabDatabase? = null

        fun getInstance(context: Context): MihrabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MihrabDatabase::class.java,
                    "mihrab_al_noor.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
