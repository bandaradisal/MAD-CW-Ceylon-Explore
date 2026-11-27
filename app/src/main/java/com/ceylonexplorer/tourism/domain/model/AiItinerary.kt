package com.ceylonexplorer.tourism.domain.model

data class AiItineraryDay(
    var dayNumber: Int = 1,
    var title: String = "",
    var morningActivity: String = "",
    var afternoonActivity: String = "",
    var eveningActivity: String = "",
    var placesToVisit: List<String> = emptyList()
)

data class AiItinerary(
    var title: String = "",
    var summary: String = "",
    var days: List<AiItineraryDay> = emptyList(),
    var packingList: List<String> = emptyList()
)
