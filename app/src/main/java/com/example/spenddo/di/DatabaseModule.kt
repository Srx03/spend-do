package com.example.spenddo.di

import android.content.Context
import androidx.room.Room
import com.example.spenddo.data.local.AppDatabase
import com.example.spenddo.data.local.MIGRATION_1_2
import com.example.spenddo.data.local.MIGRATION_2_3
import com.example.spenddo.data.local.dao.CategoryDao
import com.example.spenddo.data.local.dao.ExpenseDao
import com.example.spenddo.data.local.dao.TodoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "spend_do_db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideTodoDao(db: AppDatabase): TodoDao = db.todoDao()
}
