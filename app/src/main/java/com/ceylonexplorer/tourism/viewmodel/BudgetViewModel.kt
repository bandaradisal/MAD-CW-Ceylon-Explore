package com.ceylonexplorer.tourism.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.domain.model.ExpenseCategory
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripBudget
import com.ceylonexplorer.tourism.domain.model.TripBudgetSummary
import com.ceylonexplorer.tourism.domain.model.TripExpense
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.BudgetRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TripBudgetUiState(
    val isLoading: Boolean = false,
    val trip: Trip? = null,
    val summary: TripBudgetSummary? = null,
    val selectedCategory: ExpenseCategory? = null,
    val filteredExpenses: List<TripExpense> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val tripRepository: TripRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripBudgetUiState())
    val uiState: StateFlow<TripBudgetUiState> = _uiState.asStateFlow()

    private var currentTripId: String = ""

    private val currentUserId: String
        get() = authRepository.currentUser?.uid ?: Constants.GUEST_USER_ID

    fun loadBudgetForTrip(tripId: String) {
        currentTripId = tripId
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            tripRepository.getTripWithStops(tripId).collectLatest { trip ->
                _uiState.update { it.copy(trip = trip) }
                if (trip != null) {
                    budgetRepository.getBudgetSummary(tripId, trip).collectLatest { summary ->
                        _uiState.update { current ->
                            val filtered = if (current.selectedCategory != null) {
                                summary.expenses.filter { it.category == current.selectedCategory }
                            } else {
                                summary.expenses
                            }
                            current.copy(
                                isLoading = false,
                                summary = summary,
                                filteredExpenses = filtered
                            )
                        }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun setTripBudget(
        totalRupees: Double,
        numberOfTravellers: Int,
        notes: String = ""
    ) {
        val tripId = currentTripId.ifBlank { return }
        val minor = (totalRupees * 100.0).toLong().coerceAtLeast(0L)
        val travellers = numberOfTravellers.coerceAtLeast(1)

        viewModelScope.launch {
            val budget = TripBudget(
                tripId = tripId,
                userId = currentUserId,
                totalBudgetMinor = minor,
                currencyCode = "LKR",
                numberOfTravellers = travellers,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            budgetRepository.saveBudget(budget)
            _uiState.update { it.copy(successMessage = "Trip budget updated successfully") }
        }
    }

    fun addExpense(
        title: String,
        category: ExpenseCategory,
        amountRupees: Double,
        expenseDate: Long = System.currentTimeMillis(),
        destinationId: String? = null,
        notes: String = ""
    ) {
        val tripId = currentTripId.ifBlank { return }
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter an expense title") }
            return
        }
        if (amountRupees <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid amount greater than zero") }
            return
        }

        val minorAmount = (amountRupees * 100.0).toLong()

        viewModelScope.launch {
            val expense = TripExpense(
                id = UUID.randomUUID().toString(),
                tripId = tripId,
                userId = currentUserId,
                destinationId = destinationId,
                title = title.trim(),
                category = category,
                amountMinor = minorAmount,
                currencyCode = "LKR",
                expenseDate = expenseDate,
                notes = notes.trim()
            )
            budgetRepository.saveExpense(expense)
            _uiState.update { it.copy(successMessage = "Expense added successfully") }
        }
    }

    fun deleteExpense(expenseId: String) {
        val tripId = currentTripId.ifBlank { return }
        viewModelScope.launch {
            budgetRepository.deleteExpense(expenseId, tripId, currentUserId)
            _uiState.update { it.copy(successMessage = "Expense deleted") }
        }
    }

    fun filterByCategory(category: ExpenseCategory?) {
        _uiState.update { current ->
            val allExpenses = current.summary?.expenses ?: emptyList()
            val filtered = if (category != null) {
                allExpenses.filter { it.category == category }
            } else {
                allExpenses
            }
            current.copy(
                selectedCategory = category,
                filteredExpenses = filtered
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

