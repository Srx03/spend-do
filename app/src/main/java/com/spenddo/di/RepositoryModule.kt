package com.spenddo.di

import com.spenddo.data.repository.CategoryRepositoryImpl
import com.spenddo.data.repository.ExpenseRepositoryImpl
import com.spenddo.data.repository.TodoRepositoryImpl
import com.spenddo.domain.repository.CategoryRepository
import com.spenddo.domain.repository.ExpenseRepository
import com.spenddo.domain.repository.TodoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
}
