package com.jherkenhoff.qalculate.data.repository

import com.jherkenhoff.qalculate.data.database.dao.CalculationHistoryItemDao
import com.jherkenhoff.qalculate.data.database.model.CalculationHistoryItem
import kotlinx.coroutines.flow.Flow

class CalculationHistoryRepository(
    private val dao: CalculationHistoryItemDao
) {
    fun allItems(): Flow<List<CalculationHistoryItem>> = dao.getAll()

    suspend fun getItem(id: Long) = dao.getItem(id)

    suspend fun addItem(item : CalculationHistoryItem) = dao.insert(item)

    suspend fun updateItem(item: CalculationHistoryItem) = dao.update(item)

    suspend fun deleteItem(item: CalculationHistoryItem) = dao.delete(item)

    suspend fun deleteAll() = dao.deleteAll()
}
