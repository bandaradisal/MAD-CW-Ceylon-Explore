package com.ceylonexplorer.tourism.domain.repository

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripBudgetSummary
import com.ceylonexplorer.tourism.domain.model.TripExpense
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun getBudget(tripId: String): Flow<TripBudget?>
    fun getExpenses(tripId: String): Flow<List<TripExpense>>
    fun getBudgetSummary(tripId: String, trip: Trip? = null): Flow<TripBudgetSummary>
    suspend fun saveBudget(budget: TripBudget): Resource<Unit>
    suspend fun saveExpense(expense: TripExpense): Resource<Unit>
    suspend fun deleteExpense(expenseId: String, tripId: String, userId: String): Resource<Unit>
    suspend fun syncBudgetWithCloud(userId: String, tripId: String): Resource<Unit>
}

