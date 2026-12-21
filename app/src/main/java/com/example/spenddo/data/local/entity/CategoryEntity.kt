package com.example.spenddo.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A saved expense category. [nameKey] is `CategoryName.key(name)`; its unique index is what prevents
 * duplicates like "Food" and "food" (SQLite's NOCASE only folds ASCII, so it's not used).
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["nameKey"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val nameKey: String
)
