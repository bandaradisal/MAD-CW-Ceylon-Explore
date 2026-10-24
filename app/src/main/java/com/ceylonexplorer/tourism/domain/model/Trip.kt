package com.ceylonexplorer.tourism.domain.model

data class Trip(
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val startDate: Long,
    val endDate: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED",
    val deleted: Boolean = false,
    val stops: List<TripStop> = emptyList()
) {
    val durationDays: Int
        get() {
            if (startDate <= 0 || endDate < startDate) return 1
            val diff = endDate - startDate
            return (diff / (1000 * 60 * 60 * 24)).toInt() + 1
        }

    val isUpcoming: Boolean
        get() = endDate >= System.currentTimeMillis()
}
