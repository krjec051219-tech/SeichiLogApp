package com.example.seichilogapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.seichilogapp.data.dao.BookmarkDao
import com.example.seichilogapp.data.dao.SpotDao
import com.example.seichilogapp.data.dao.VisitRecordDao
import com.example.seichilogapp.data.entity.BookmarkEntity
import com.example.seichilogapp.data.entity.SpotEntity
import com.example.seichilogapp.data.entity.VisitRecordEntity

@Database(
    entities = [SpotEntity::class, VisitRecordEntity::class, BookmarkEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun spotDao(): SpotDao
    abstract fun visitRecordDao(): VisitRecordDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "anime_pilgrimage_database"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            SampleData.spots.forEach { spot ->
                val values = ContentValues().apply {
                    put("animeTitle", spot.animeTitle)
                    put("spotName", spot.spotName)
                    put("region", spot.region)
                    put("address", spot.address)
                    put("sceneDescription", spot.sceneDescription)
                    put("isVisited", if (spot.isVisited) 1 else 0)
                }
                db.insert("pilgrimage_spots", SQLiteDatabase.CONFLICT_REPLACE, values)
            }
        }
    }
}