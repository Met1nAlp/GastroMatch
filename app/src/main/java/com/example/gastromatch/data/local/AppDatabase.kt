package com.example.gastromatch.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.gastromatch.data.model.Yemek
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Yemek::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun yemekDao(): YemekDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gastromatch_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(SeedDatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.yemekDao())
                }
            }
        }

        suspend fun populateDatabase(dao: YemekDao) {
            val foods = FoodDataLoader.loadFoods(context)
            if (foods.isNotEmpty()) {
                dao.deleteAll()
                dao.insertAll(foods)
            }
        }
    }
}
