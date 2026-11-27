package com.ceylonexplorer.tourism.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ceylonexplorer.tourism.data.local.entities.TripBudgetEntity
import com.ceylonexplorer.tourism.data.local.entities.TripExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    // ========================================
    // TRIP BUDGET OPERATIONS
    // ========================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateBudget(budget: TripBudgetEntity): Long

    @Query("SELECT * FROM trip_budgets WHERE tripId = :tripId LIMIT 1")
    fun getBudgetForTripFlow(tripId: String): Flow<TripBudgetEntity?>

    @Query("SELECT * FROM trip_budgets WHERE tripId = :tripId LIMIT 1")
    suspend fun getBudgetForTrip(tripId: String): TripBudgetEntity?

    @Query("DELETE FROM trip_budgets WHERE tripId = :tripId")
    suspend fun deleteBudget(tripId: String): Int

    @Query("SELECT * FROM trip_budgets WHERE userId = :userId AND syncStatus != 'SYNCED'")
    suspend fun getUnsyncedBudgets(userId: String): List<TripBudgetEntity>

    @Query("UPDATE trip_budgets SET syncStatus = 'SYNCED' WHERE tripId = :tripId")
    suspend fun markBudgetSynced(tripId: String): Int

    // ========================================
    // TRIP EXPENSE OPERATIONS
    // ========================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: TripExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: TripExpenseEntity): Int

    @Query("SELECT * FROM trip_expenses WHERE tripId = :tripId AND deleted = 0 ORDER BY expenseDate DESC")
    fun getExpensesForTrip(tripId: String): Flow<List<TripExpenseEntity>>

    @Query("SELECT * FROM trip_expenses WHERE tripId = :tripId AND deleted = 0 ORDER BY expenseDate DESC")
    suspend fun getExpensesForTripSync(tripId: String): List<TripExpenseEntity>

    @Query("SELECT * FROM trip_expenses WHERE id = :expenseId LIMIT 1")
    suspend fun getExpenseById(expenseId: String): TripExpenseEntity?

    @Query("UPDATE trip_expenses SET deleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteExpense(id: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM trip_expenses WHERE id = :id")
    suspend fun hardDeleteExpense(id: String): Int

    @Query("SELECT * FROM trip_expenses WHERE userId = :userId AND deleted = 0 AND syncStatus != 'SYNCED'")
    suspend fun getPendingExpenses(userId: String): List<TripExpenseEntity>

    @Query("SELECT * FROM trip_expenses WHERE userId = :userId AND deleted = 1 AND syncStatus = 'PENDING_DELETE'")
    suspend fun getPendingDeletedExpenses(userId: String): List<TripExpenseEntity>

    @Query("UPDATE trip_expenses SET syncStatus = 'SYNCED' WHERE id = :expenseId")
    suspend fun markExpenseSynced(expenseId: String): Int
}

