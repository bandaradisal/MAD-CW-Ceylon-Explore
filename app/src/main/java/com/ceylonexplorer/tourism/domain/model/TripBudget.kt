package com.ceylonexplorer.tourism.domain.model

import com.ceylonexplorer.tourism.core.common.Constants
import java.text.NumberFormat
import java.util.Locale

/**
 * Monetary representation for Ceylon Explorer.
 * All monetary amounts are stored internally as integer minor units (cents / 100ths of LKR)
 * to prevent floating-point rounding discrepancies during financial calculations.
 */
fun formatLkr(minorAmount: Long): String {
    val rupees = minorAmount / 100.0
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "Rs. ${formatter.format(rupees)}"
}

data class TripBudget(
    val tripId: String,
    val userId: String,
    val totalBudgetMinor: Long = 0L,
    val currencyCode: String = "LKR",
    val numberOfTravellers: Int = 1,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = Constants.SYNC_STATUS_SYNCED
) {
    val totalBudgetAmount: Double get() = totalBudgetMinor / 100.0
    val formattedTotalBudget: String get() = formatLkr(totalBudgetMinor)
}

data class CategorySpending(
    val category: ExpenseCategory,
    val totalMinor: Long,
    val percentageOfTotalSpent: Float
) {
    val amount: Double get() = totalMinor / 100.0
    val formattedAmount: String get() = formatLkr(totalMinor)
}

data class TripBudgetSummary(
    val tripId: String,
    val budget: TripBudget?,
    val expenses: List<TripExpense> = emptyList(),
    val totalBudgetMinor: Long = 0L,
    val totalSpentMinor: Long = 0L,
    val remainingBudgetMinor: Long = 0L,
    val spentPercentage: Float = 0f,
    val isOverBudget: Boolean = false,
    val costPerTravellerMinor: Long = 0L,
    val costPerDayMinor: Long = 0L,
    val categoryBreakdown: List<CategorySpending> = emptyList()
) {
    val totalBudget: Double get() = totalBudgetMinor / 100.0
    val totalSpent: Double get() = totalSpentMinor / 100.0
    val remainingBudget: Double get() = remainingBudgetMinor / 100.0
    val costPerTraveller: Double get() = costPerTravellerMinor / 100.0
    val formattedTotalBudget: String get() = formatLkr(totalBudgetMinor)
    val formattedTotalSpent: String get() = formatLkr(totalSpentMinor)
    val formattedRemaining: String get() = formatLkr(remainingBudgetMinor)
    val formattedCostPerTraveller: String get() = formatLkr(costPerTravellerMinor)
    val formattedCostPerDay: String get() = formatLkr(costPerDayMinor)
}

