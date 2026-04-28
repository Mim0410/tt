package com.example.takatracker.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.takatracker.data.local.TakaDatabase
import com.example.takatracker.data.remote.FirebaseRepository
import com.example.takatracker.data.remote.TransactionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.takatracker.data.remote.GoalRepository


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Migration 1 → 2: added userId column
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                "ALTER TABLE transactions ADD COLUMN userId TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    // Migration 2 → 3: added goals table
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS goals (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    userId TEXT NOT NULL DEFAULT '',
                    title TEXT NOT NULL,
                    targetAmount REAL NOT NULL,
                    savedAmount REAL NOT NULL DEFAULT 0.0,
                    emoji TEXT NOT NULL DEFAULT '🎯',
                    isCompleted INTEGER NOT NULL DEFAULT 0,
                    createdAt INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TakaDatabase {
        return Room.databaseBuilder(
            context,
            TakaDatabase::class.java,
            "taka_database"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(db: TakaDatabase) = db.transactionDao()

    @Provides
    @Singleton
    fun provideGoalDao(db: TakaDatabase) = db.goalDao()

    @Provides
    @Singleton
    fun provideFirebaseRepository(): FirebaseRepository = FirebaseRepository()

    @Provides
    @Singleton
    fun provideTransactionRepository(
        db: TakaDatabase,
        firebaseRepository: FirebaseRepository
    ): TransactionRepository {
        return TransactionRepository(db.transactionDao(), firebaseRepository)


    }

    @Provides
    @Singleton
    fun provideGoalRepository(
        db: TakaDatabase,
        firebaseRepository: FirebaseRepository
    ): GoalRepository {
        return GoalRepository(db.goalDao(), firebaseRepository)
    }




}