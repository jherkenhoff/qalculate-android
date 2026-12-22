package com.jherkenhoff.qalculate.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationHistoryItemDao {

    @Query("SELECT * FROM calculation_history ORDER BY id ASC")
    fun getAll(): Flow<List<CalculationHistoryItem>>

    @Query("SELECT * FROM calculation_history WHERE id = :id")
    suspend fun getItem(id: Long): CalculationHistoryItem

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CalculationHistoryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg entity: CalculationHistoryItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: Collection<CalculationHistoryItem>)

    @Delete
    suspend fun delete(entity: CalculationHistoryItem): Int

    @Delete
    suspend fun delete(items: List<CalculationHistoryItem>)

    @Query("DELETE FROM calculation_history")
    suspend fun deleteAll()

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(entity: CalculationHistoryItem)

}