package com.jherkenhoff.qalculate.data.repository

import androidx.room.withTransaction
import com.jherkenhoff.qalculate.data.database.QalculateDatabase
import com.jherkenhoff.qalculate.data.database.dao.CalculationHistoryItemDao
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItemData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CalculationListRepository(
    private val db: QalculateDatabase,
    private val dao: CalculationHistoryItemDao
) {
    fun allItemsSorted(): Flow<List<CalculationHistoryItemData>> = dao.getAllSorted()

    suspend fun getItem(id: Long) = dao.getItem(id)

    suspend fun addItem(item : CalculationHistoryItemData) = dao.insert(item)

    suspend fun updateItem(item: CalculationHistoryItemData) = dao.update(item)

    suspend fun deleteItem(item: CalculationHistoryItemData) = dao.delete(item)

    suspend fun deleteAll() = dao.deleteAll()

    suspend fun updateSortIndex(id: Long, sortIndex: Double) = dao.updateSortIndex(id, sortIndex)

    suspend fun updateSortIndex(ids: List<Long>) {
        db.withTransaction {
            ids.forEachIndexed { idx, id ->
                dao.updateSortIndex(id, idx.toDouble())
            }
        }
    }
}