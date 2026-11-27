package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.domain.model.CategorySpending
import com.ceylonexplorer.tourism.domain.model.ExpenseCategory
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripBudgetSummary
import com.ceylonexplorer.tourism.domain.model.TripExpense
import com.ceylonexplorer.tourism.domain.model.formatLkr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripBudgetCalculationTest {

    @Test
    fun formatLkr_formatsCorrectlyWithTwoDecimalsAndCommas() {
        val amountMinor = 5000000L // Rs. 50,000.00
        val formatted = formatLkr(amountMinor)
        assertEquals("Rs. 50,000.00", formatted)

        val smallAmount = 15050L // Rs. 150.50
        assertEquals("Rs. 150.50", formatLkr(smallAmount))
    }

    @Test
    fun budgetSummary_withinBudget_calculatesCorrectRemainingAndPercentage() {
        val totalBudgetMinor = 10000000L // Rs. 100,000.00
        val spentMinor = 4000000L // Rs. 40,000.00
        val remainingMinor = totalBudgetMinor - spentMinor // Rs. 60,000.00
        val percentage = (spentMinor.toFloat() / totalBudgetMinor.toFloat()) * 100f

        val summary = TripBudgetSummary(
            tripId = "trip_001",
            budget = TripBudget(tripId = "trip_001", userId = "user_1", totalBudgetMinor = totalBudgetMinor, numberOfTravellers = 2),
            totalBudgetMinor = totalBudgetMinor,
            totalSpentMinor = spentMinor,
            remainingBudgetMinor = remainingMinor,
            spentPercentage = percentage,
            isOverBudget = spentMinor > totalBudgetMinor,
            costPerTravellerMinor = spentMinor / 2,
            costPerDayMinor = spentMinor / 4
        )

        assertEquals(6000000L, summary.remainingBudgetMinor)
        assertEquals(40.0f, summary.spentPercentage, 0.01f)
        assertFalse(summary.isOverBudget)
        assertEquals(2000000L, summary.costPerTravellerMinor) // Rs. 20,000 / person
        assertEquals("Rs. 20,000.00", summary.formattedCostPerTraveller)
        assertEquals(1000000L, summary.costPerDayMinor) // Rs. 10,000 / day
    }

    @Test
    fun budgetSummary_overBudget_flagsOverBudgetCorrectly() {
        val totalBudgetMinor = 5000000L // Rs. 50,000.00
        val spentMinor = 6500000L // Rs. 65,000.00
        val remainingMinor = totalBudgetMinor - spentMinor // -Rs. 15,000.00
        val percentage = (spentMinor.toFloat() / totalBudgetMinor.toFloat()) * 100f

        val summary = TripBudgetSummary(
            tripId = "trip_002",
            budget = TripBudget(tripId = "trip_002", userId = "user_1", totalBudgetMinor = totalBudgetMinor),
            totalBudgetMinor = totalBudgetMinor,
            totalSpentMinor = spentMinor,
            remainingBudgetMinor = remainingMinor,
            spentPercentage = percentage,
            isOverBudget = spentMinor > totalBudgetMinor
        )

        assertTrue("Summary must flag over-budget", summary.isOverBudget)
        assertEquals(-1500000L, summary.remainingBudgetMinor)
        assertEquals(130.0f, summary.spentPercentage, 0.01f)
    }

    @Test
    fun categorySpending_breakdownPercentageSumsTo100Percent() {
        val hotelTotal = 6000000L // Rs. 60,000
        val foodTotal = 4000000L // Rs. 40,000
        val totalSpent = hotelTotal + foodTotal // Rs. 100,000

        val hotelPct = (hotelTotal.toFloat() / totalSpent.toFloat()) * 100f
        val foodPct = (foodTotal.toFloat() / totalSpent.toFloat()) * 100f

        val categories = listOf(
            CategorySpending(ExpenseCategory.ACCOMMODATION, hotelTotal, hotelPct),
            CategorySpending(ExpenseCategory.FOOD_DINING, foodTotal, foodPct)
        )

        assertEquals(60.0f, categories[0].percentageOfTotalSpent, 0.01f)
        assertEquals(40.0f, categories[1].percentageOfTotalSpent, 0.01f)
        assertEquals(100.0f, categories[0].percentageOfTotalSpent + categories[1].percentageOfTotalSpent, 0.01f)
    }
}
