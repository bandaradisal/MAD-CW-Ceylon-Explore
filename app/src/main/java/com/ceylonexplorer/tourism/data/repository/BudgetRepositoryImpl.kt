package com.ceylonexplorer.tourism.data.repository

import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.data.local.dao.BudgetDao
import com.ceylonexplorer.tourism.data.local.dao.DestinationDao
import com.ceylonexplorer.tourism.data.local.dao.TripDao
import com.ceylonexplorer.tourism.data.local.entities.TripBudgetEntity
import com.ceylonexplorer.tourism.data.local.entities.TripExpenseEntity
import com.ceylonexplorer.tourism.data.remote.firebase.FirestoreManager
import com.ceylonexplorer.tourism.domain.model.CategorySpending
import com.ceylonexplorer.tourism.domain.model.ExpenseCategory
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripBudgetSummary
import com.ceylonexplorer.tourism.domain.model.TripExpense
import com.ceylonexplorer.tourism.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl(
    private val budgetDao: BudgetDao,
    private val tripDao: TripDao,
    private val destinationDao: DestinationDao,
    private val firestoreManager: FirestoreManager,
    private val syncScheduler: () -> Unit = {}
) : BudgetRepository {

    override fun getBudget(tripId: String): Flow<TripBudget?> {
        return budgetDao.getBudgetForTripFlow(tripId).map { it?.toDomainModel() }
    }

    override fun getExpenses(tripId: String): Flow<List<TripExpense>> {
        return budgetDao.getExpensesForTrip(tripId).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun getBudgetSummary(tripId: String, trip: Trip?): Flow<TripBudgetSummary> {
        return combine(
            budgetDao.getBudgetForTripFlow(tripId),
            budgetDao.getExpensesForTrip(tripId)
        ) { budgetEntity, expenseEntities ->
            val budget = budgetEntity?.toDomainModel()
            val expenses = expenseEntities.map { it.toDomainModel() }

            val totalBudgetMinor = budget?.totalBudgetMinor ?: 0L
            val totalSpentMinor = expenses.sumOf { it.amountMinor }
            val remainingBudgetMinor = totalBudgetMinor - totalSpentMinor

            val spentPercentage = if (totalBudgetMinor > 0L) {
                (totalSpentMinor.toFloat() / totalBudgetMinor.toFloat()) * 100f
            } else 0f

            val isOverBudget = totalBudgetMinor > 0L && totalSpentMinor > totalBudgetMinor

            val travellers = budget?.numberOfTravellers?.coerceAtLeast(1) ?: 1
            val costPerTravellerMinor = totalSpentMinor / travellers

            val durationDays = trip?.durationDays?.coerceAtLeast(1) ?: 1
            val costPerDayMinor = totalSpentMinor / durationDays

            val categoryGroups = expenses.groupBy { it.category }
            val categoryBreakdown = ExpenseCategory.entries.mapNotNull { cat ->
                val catExpenses = categoryGroups[cat] ?: return@mapNotNull null
                val catTotal = catExpenses.sumOf { it.amountMinor }
                val catPct = if (totalSpentMinor > 0L) {
                    (catTotal.toFloat() / totalSpentMinor.toFloat()) * 100f
                } else 0f
                CategorySpending(category = cat, totalMinor = catTotal, percentageOfTotalSpent = catPct)
            }.sortedByDescending { it.totalMinor }

            TripBudgetSummary(
                tripId = tripId,
                budget = budget,
                expenses = expenses,
                totalBudgetMinor = totalBudgetMinor,
                totalSpentMinor = totalSpentMinor,
                remainingBudgetMinor = remainingBudgetMinor,
                spentPercentage = spentPercentage,
                isOverBudget = isOverBudget,
                costPerTravellerMinor = costPerTravellerMinor,
                costPerDayMinor = costPerDayMinor,
                categoryBreakdown = categoryBreakdown
            )
        }
    }

    override suspend fun saveBudget(budget: TripBudget): Resource<Unit> {
        val initialStatus = if (budget.userId == Constants.GUEST_USER_ID) {
            Constants.SYNC_STATUS_SYNCED
        } else {
            Constants.SYNC_STATUS_PENDING_UPDATE
        }

        val entity = TripBudgetEntity.fromDomainModel(budget.copy(syncStatus = initialStatus))
        budgetDao.insertOrUpdateBudget(entity)

        if (budget.userId != Constants.GUEST_USER_ID) {
            val syncResult = firestoreManager.syncBudgetToCloud(budget.userId, budget.tripId, budget)
            if (syncResult is Resource.Success) {
                budgetDao.markBudgetSynced(budget.tripId)
            } else {
                syncScheduler()
            }
        }
        return Resource.Success(Unit)
    }

    override suspend fun saveExpense(expense: TripExpense): Resource<Unit> {
        val initialStatus = if (expense.userId == Constants.GUEST_USER_ID) {
            Constants.SYNC_STATUS_SYNCED
        } else {
            Constants.SYNC_STATUS_PENDING_CREATE
        }

        // Fill destination name if destination ID is present and name is missing
        val resolvedExpense = if (expense.destinationId != null && expense.destinationName.isNullOrBlank()) {
            val dest = destinationDao.getDestinationByIdSync(expense.destinationId)
            expense.copy(destinationName = dest?.name)
        } else expense

        val entity = TripExpenseEntity.fromDomainModel(resolvedExpense.copy(syncStatus = initialStatus))
        budgetDao.insertExpense(entity)

        if (resolvedExpense.userId != Constants.GUEST_USER_ID) {
            val syncResult = firestoreManager.syncExpenseToCloud(resolvedExpense.userId, resolvedExpense.tripId, resolvedExpense)
            if (syncResult is Resource.Success) {
                budgetDao.markExpenseSynced(resolvedExpense.id)
            } else {
                syncScheduler()
            }
        }
        return Resource.Success(Unit)
    }

    override suspend fun deleteExpense(expenseId: String, tripId: String, userId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) {
            budgetDao.hardDeleteExpense(expenseId)
            return Resource.Success(Unit)
        }

        budgetDao.softDeleteExpense(expenseId)
        val cloudResult = firestoreManager.deleteExpenseFromCloud(userId, tripId, expenseId)
        if (cloudResult is Resource.Success) {
            budgetDao.hardDeleteExpense(expenseId)
        } else {
            syncScheduler()
        }
        return Resource.Success(Unit)
    }

    override suspend fun syncBudgetWithCloud(userId: String, tripId: String): Resource<Unit> {
        if (userId == Constants.GUEST_USER_ID) return Resource.Success(Unit)

        // 1. Sync pending local budget to cloud
        val localBudget = budgetDao.getBudgetForTrip(tripId)
        if (localBudget != null && localBudget.syncStatus != Constants.SYNC_STATUS_SYNCED) {
            val result = firestoreManager.syncBudgetToCloud(userId, tripId, localBudget.toDomainModel())
            if (result is Resource.Success) {
                budgetDao.markBudgetSynced(tripId)
            }
        } else if (localBudget == null) {
            // Check if cloud has budget
            val cloudBudgetRes = firestoreManager.fetchCloudBudget(userId, tripId)
            if (cloudBudgetRes is Resource.Success && cloudBudgetRes.data != null) {
                budgetDao.insertOrUpdateBudget(TripBudgetEntity.fromDomainModel(cloudBudgetRes.data))
            }
        }

        // 2. Sync pending expenses
        val pendingExpenses = budgetDao.getPendingExpenses(userId).filter { it.tripId == tripId }
        for (expense in pendingExpenses) {
            val result = firestoreManager.syncExpenseToCloud(userId, tripId, expense.toDomainModel())
            if (result is Resource.Success) {
                budgetDao.markExpenseSynced(expense.id)
            }
        }

        // 3. Sync pending deleted expenses
        val pendingDeletions = budgetDao.getPendingDeletedExpenses(userId).filter { it.tripId == tripId }
        for (expense in pendingDeletions) {
            val result = firestoreManager.deleteExpenseFromCloud(userId, tripId, expense.id)
            if (result is Resource.Success) {
                budgetDao.hardDeleteExpense(expense.id)
            }
        }

        // 4. Download remote expenses
        val cloudExpensesRes = firestoreManager.fetchCloudExpenses(userId, tripId)
        if (cloudExpensesRes is Resource.Success) {
            for (cloudExpense in cloudExpensesRes.data) {
                val local = budgetDao.getExpenseById(cloudExpense.id)
                if (local == null) {
                    budgetDao.insertExpense(TripExpenseEntity.fromDomainModel(cloudExpense))
                }
            }
        }

        return Resource.Success(Unit)
    }
}

