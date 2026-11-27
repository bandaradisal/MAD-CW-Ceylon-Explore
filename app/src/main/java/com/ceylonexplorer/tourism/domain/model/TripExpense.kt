package com.ceylonexplorer.tourism.domain.model

import com.ceylonexplorer.tourism.core.common.Constants
import java.util.UUID

enum class ExpenseCategory(val displayName: String, val iconCode: String) {
    ACCOMMODATION("Accommodation", "hotel"),
    FOOD_DINING("Food & Dining", "restaurant"),
    TRANSPORT("Transport & Fuel", "directions_car"),
    ACTIVITIES("Activities & Fees", "confirmation_number"),
    SHOPPING("Shopping & Souvenirs", "shopping_bag"),
    EMERGENCY("Health & Emergency", "local_hospital"),
    MISCELLANEOUS("Miscellaneous", "more_horiz");

    companion object {
        fun fromString(value: String): ExpenseCategory =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                it.displayName.equals(value, ignoreCase = true)
            } ?: MISCELLANEOUS
    }
}

data class TripExpense(
    val id: String = UUID.randomUUID().toString(),
    val tripId: String,
    val userId: String,
    val destinationId: String? = null,
    val destinationName: String? = null,
    val title: String,
    val category: ExpenseCategory,
    val amountMinor: Long,
    val currencyCode: String = "LKR",
    val expenseDate: Long = System.currentTimeMillis(),
    val notes: String = "",
    val receiptUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = Constants.SYNC_STATUS_SYNCED,
    val deleted: Boolean = false
) {
    val amount: Double get() = amountMinor / 100.0
    val formattedAmount: String get() = formatLkr(amountMinor)
}

