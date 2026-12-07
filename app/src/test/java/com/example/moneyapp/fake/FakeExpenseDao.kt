package com.example.moneyapp.fake

import com.example.moneyapp.data.local.ExpenseDao
import com.example.moneyapp.data.local.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeExpenseDao : ExpenseDao {
    private val rows = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(expense: ExpenseEntity): Long {
        val id = nextId++
        rows.value += expense.copy(id = id)
        return id
    }

    override fun observeAll(): Flow<List<ExpenseEntity>> = rows

    override suspend fun delete(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }

    val all: List<ExpenseEntity> get() = rows.value
}