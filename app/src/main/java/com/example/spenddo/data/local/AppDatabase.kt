package com.example.spenddo.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.spenddo.data.local.dao.CategoryDao
import com.example.spenddo.data.local.dao.ExpenseDao
import com.example.spenddo.data.local.dao.TodoDao
import com.example.spenddo.data.local.entity.CategoryEntity
import com.example.spenddo.data.local.entity.ExpenseEntity
import com.example.spenddo.data.local.entity.TodoEntity
import com.example.spenddo.domain.model.CategoryName

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add the optional time column (NULL = no time set)
        db.execSQL("ALTER TABLE todos ADD COLUMN timeMinutes INTEGER")
    }
}

/** Adds the `categories` table and fills it with the categories already used by expenses. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`nameKey` TEXT NOT NULL)"
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_nameKey` ON `categories` (`nameKey`)")

        // Keys are computed in Kotlin (not SQL LOWER) so non-ASCII letters match the app's rules.
        // Oldest expenses go first, so the first spelling the user typed becomes the category name.
        db.query("SELECT category FROM expenses ORDER BY id ASC").use { cursor ->
            while (cursor.moveToNext()) {
                val name = CategoryName.clean(cursor.getString(0))
                if (name.isEmpty()) continue
                val values = ContentValues().apply {
                    put("name", name)
                    put("nameKey", CategoryName.key(name))
                }
                db.insert("categories", SQLiteDatabase.CONFLICT_IGNORE, values)
            }
        }
    }
}

@Database(
    entities = [ExpenseEntity::class, TodoEntity::class, CategoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun todoDao(): TodoDao
    abstract fun categoryDao(): CategoryDao
}
