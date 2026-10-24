package com.ceylonexplorer.tourism.domain.model

enum class Category(val displayName: String, val iconResName: String) {
    ALL("All", "ic_all"),
    BEACHES("Beaches", "ic_beach"),
    MOUNTAINS("Mountains", "ic_mountain"),
    HISTORICAL_PLACES("Historical Places", "ic_history"),
    WILDLIFE("Wildlife", "ic_wildlife"),
    WATERFALLS("Waterfalls", "ic_waterfall"),
    RELIGIOUS_PLACES("Religious Places", "ic_religious"),
    ADVENTURE("Adventure", "ic_adventure"),
    NATURE("Nature", "ic_nature");

    companion object {
        fun fromString(value: String): Category {
            return entries.firstOrNull { 
                it.displayName.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) 
            } ?: ALL
        }
    }
}
