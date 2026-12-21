package com.jherkenhoff.qalculate.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jherkenhoff.qalculate.data.database.dao.CalculationHistoryItemDao
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItemData

@Database(
    version = 3,
    exportSchema = true,
    entities = [CalculationHistoryItemData::class],
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = QalculateDatabase.Migration1to2::class),
        AutoMigration(from = 2, to = 3, spec = QalculateDatabase.Migration2to3::class)
    ]
)
@TypeConverters(DateTimeTypeConverters::class)
abstract class QalculateDatabase : RoomDatabase() {
    abstract fun calculationHistoryItemDao(): CalculationHistoryItemDao

    class Migration1to2 : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                UPDATE calculation_history
                SET modified = created
                WHERE modified = 0 OR modified IS NULL
            """.trimIndent())

            db.execSQL("""
                UPDATE calculation_history
                SET sort_index = id
                WHERE sort_index IS NULL
            """.trimIndent())

            super.onPostMigrate(db)
        }
    }

    // v2 -> v3: drops the calculation_history.sort_index column.
    @DeleteColumn(
        tableName = "calculation_history",
        columnName = "sort_index"
    )
    class Migration2to3 : AutoMigrationSpec
}
