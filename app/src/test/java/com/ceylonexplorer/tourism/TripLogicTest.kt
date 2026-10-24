package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripLogicTest {

    @Test
    fun tripDurationDays_singleDay_returnsOne() {
        val now = 1730000000000L
        val trip = Trip(
            id = "t1",
            userId = "u1",
            title = "Day trip to Galle",
            description = "",
            startDate = now,
            endDate = now
        )
        assertEquals(1, trip.durationDays)
    }

    @Test
    fun tripDurationDays_fourDays_returnsFour() {
        val start = 1730000000000L
        val fourDaysLater = start + (3 * 24 * 60 * 60 * 1000L) // 3 days difference = 4 days inclusive
        val trip = Trip(
            id = "t2",
            userId = "u1",
            title = "Hill country",
            description = "",
            startDate = start,
            endDate = fourDaysLater
        )
        assertEquals(4, trip.durationDays)
    }

    @Test
    fun isUpcoming_futureEndDate_returnsTrue() {
        val future = System.currentTimeMillis() + 10000000L
        val trip = Trip(
            id = "t3",
            userId = "u1",
            title = "Future adventure",
            description = "",
            startDate = future - 1000L,
            endDate = future
        )
        assertTrue(trip.isUpcoming)
    }

    @Test
    fun isUpcoming_pastEndDate_returnsFalse() {
        val past = System.currentTimeMillis() - 10000000L
        val trip = Trip(
            id = "t4",
            userId = "u1",
            title = "Old adventure",
            description = "",
            startDate = past - 1000L,
            endDate = past
        )
        assertFalse(trip.isUpcoming)
    }

    @Test
    fun tripStops_reordering_maintainsCorrectSequencing() {
        val stops = listOf(
            TripStop(id = "s1", tripId = "t1", destinationId = "sigiriya", visitOrder = 0),
            TripStop(id = "s2", tripId = "t1", destinationId = "dambulla", visitOrder = 1),
            TripStop(id = "s3", tripId = "t1", destinationId = "kandy", visitOrder = 2)
        )

        // Swap stop 0 and stop 1
        val mutable = stops.toMutableList()
        val moved = mutable.removeAt(0)
        mutable.add(1, moved)
        val reindexed = mutable.mapIndexed { index, stop -> stop.copy(visitOrder = index) }

        assertEquals("dambulla", reindexed[0].destinationId)
        assertEquals(0, reindexed[0].visitOrder)
        assertEquals("sigiriya", reindexed[1].destinationId)
        assertEquals(1, reindexed[1].visitOrder)
        assertEquals("kandy", reindexed[2].destinationId)
        assertEquals(2, reindexed[2].visitOrder)
    }
}
