package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.domain.model.Destination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DestinationFilteringTest {

    private val sampleDestinations = listOf(
        Destination(
            id = "sigiriya",
            name = "Sigiriya Rock Fortress",
            district = "Matale",
            province = "Central",
            category = "Historical Places",
            description = "Ancient rock fortress",
            highlights = listOf("UNESCO", "Frescoes"),
            latitude = 7.957,
            longitude = 80.760,
            imageReference = "sigiriya",
            featured = true
        ),
        Destination(
            id = "mirissa",
            name = "Mirissa Beach",
            district = "Matara",
            province = "Southern",
            category = "Beaches",
            description = "Golden bay with whale watching",
            highlights = listOf("Whales", "Surfing"),
            latitude = 5.948,
            longitude = 80.457,
            imageReference = "mirissa",
            featured = true
        ),
        Destination(
            id = "ella_rock",
            name = "Ella Rock",
            district = "Badulla",
            province = "Uva",
            category = "Mountains",
            description = "Highland cliff hike",
            highlights = listOf("Hiking", "Views"),
            latitude = 6.857,
            longitude = 81.047,
            imageReference = "ella_rock",
            featured = false
        )
    )

    @Test
    fun categoryFilter_beaches_returnsOnlyMirissa() {
        val filtered = sampleDestinations.filter { it.category == "Beaches" }
        assertEquals(1, filtered.size)
        assertEquals("mirissa", filtered[0].id)
    }

    @Test
    fun categoryFilter_all_returnsAllDestinations() {
        val category = "All"
        val filtered = if (category == "All") sampleDestinations else sampleDestinations.filter { it.category == category }
        assertEquals(3, filtered.size)
    }

    @Test
    fun searchQuery_caseInsensitive_matchesNameAndDistrict() {
        val query = "MAT"
        val filtered = sampleDestinations.filter {
            it.name.contains(query, ignoreCase = true) || it.district.contains(query, ignoreCase = true)
        }
        // Should match "Matale" (Sigiriya) and "Matara" (Mirissa)
        assertEquals(2, filtered.size)
    }

    @Test
    fun featuredFilter_returnsOnlyFeatured() {
        val featured = sampleDestinations.filter { it.featured }
        assertEquals(2, featured.size)
        assertTrue(featured.all { it.featured })
    }
}
