package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.Destination
import com.ceylonexplorer.tourism.domain.model.Trip
import com.ceylonexplorer.tourism.domain.model.TripStop
import com.ceylonexplorer.tourism.domain.model.UserProfile
import com.ceylonexplorer.tourism.domain.repository.AuthRepository
import com.ceylonexplorer.tourism.domain.repository.DestinationRepository
import com.ceylonexplorer.tourism.domain.repository.TripRepository
import com.ceylonexplorer.tourism.viewmodel.TripViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TripSyncAndSaveTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeTripRepository : TripRepository {
        val savedTrips = mutableListOf<Trip>()
        val updatedTrips = mutableListOf<Trip>()
        var saveCallCount = 0
        var updateCallCount = 0
        var shouldFail = false

        override fun getUserTrips(userId: String): Flow<List<Trip>> = flowOf(savedTrips)

        override fun getTripWithStops(tripId: String): Flow<Trip?> {
            val trip = (savedTrips + updatedTrips).find { it.id == tripId }
            return flowOf(trip)
        }

        override suspend fun createTrip(trip: Trip, stops: List<TripStop>): Resource<String> {
            saveCallCount++
            if (shouldFail) return Resource.Error("Room insert failed")
            savedTrips.add(trip)
            return Resource.Success(trip.id)
        }

        override suspend fun updateTrip(trip: Trip, stops: List<TripStop>): Resource<Unit> {
            updateCallCount++
            if (shouldFail) return Resource.Error("Room update failed")
            updatedTrips.add(trip)
            return Resource.Success(Unit)
        }

        override suspend fun deleteTrip(tripId: String, userId: String): Resource<Unit> {
            savedTrips.removeAll { it.id == tripId }
            updatedTrips.removeAll { it.id == tripId }
            return Resource.Success(Unit)
        }

        override fun countTrips(userId: String): Flow<Int> = flowOf(savedTrips.size)

        override suspend fun syncTripsWithCloud(userId: String): Resource<Unit> = Resource.Success(Unit)
    }

    private class FakeDestinationRepository : DestinationRepository {
        override fun getAllDestinations(): Flow<List<Destination>> = flowOf(emptyList())
        override fun getAllDestinationsAdmin(): Flow<List<Destination>> = flowOf(emptyList())
        override fun getFeaturedDestinations(): Flow<List<Destination>> = flowOf(emptyList())
        override fun getDestinationById(id: String): Flow<Destination?> = flowOf(null)
        override suspend fun getDestinationByIdSync(id: String): Destination? = null
        override fun searchDestinations(query: String, category: String?): Flow<List<Destination>> = flowOf(emptyList())
        override fun getNearbyDestinations(latitude: Double, longitude: Double): Flow<List<Destination>> = flowOf(emptyList())
        override suspend fun syncDestinationsFromRemote(): Resource<Unit> = Resource.Success(Unit)
        override suspend fun saveDestination(destination: Destination): Resource<Unit> = Resource.Success(Unit)
        override suspend fun deleteDestination(destinationId: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun setPublishedStatus(destinationId: String, isPublished: Boolean): Resource<Unit> = Resource.Success(Unit)
    }

    private class FakeAuthRepository : AuthRepository {
        override val currentUser: UserProfile
            get() = UserProfile(uid = "test-uid-123", email = "test@ceylon.com", displayName = "Tester")
        override val authStateFlow: Flow<UserProfile?> = flowOf(currentUser)
        override val isGuestMode: Flow<Boolean> = flowOf(false)

        override suspend fun register(name: String, email: String, pass: String): Resource<UserProfile> = Resource.Success(currentUser)
        override suspend fun login(email: String, pass: String): Resource<UserProfile> = Resource.Success(currentUser)
        override suspend fun sendPasswordReset(email: String): Resource<Unit> = Resource.Success(Unit)
        override suspend fun continueAsGuest(): UserProfile = currentUser
        override suspend fun logout() {}
    }

    @Test
    fun saveTrip_offlineSuccess_stopsLoadingAndSignalsSaved() = testScope.runTest {
        val fakeRepo = FakeTripRepository()
        val viewModel = TripViewModel(fakeRepo, FakeDestinationRepository(), FakeAuthRepository())

        viewModel.onTitleChange("Cloud Sync Test")
        viewModel.onDescriptionChange("Offline Test 5 - Antigravity Fix Verified")

        var receivedEvent = false
        val collectJob = launch {
            viewModel.saveEvent.collect {
                receivedEvent = true
            }
        }

        viewModel.saveTrip(existingTripId = "test-trip-id")
        advanceUntilIdle()

        val state = viewModel.plannerState.value
        assertFalse("isLoading must be false after save completes", state.isLoading)
        assertTrue("isSaved must be true after local save", state.isSaved)
        assertNull("errorMessage must be null on success", state.errorMessage)
        assertTrue("saveEvent channel must emit success event", receivedEvent)
        assertEquals("Repository updateTrip must be called once", 1, fakeRepo.updateCallCount)

        collectJob.cancel()
    }

    @Test
    fun saveTrip_emptyTitle_validationFailsWithoutLoading() = testScope.runTest {
        val fakeRepo = FakeTripRepository()
        val viewModel = TripViewModel(fakeRepo, FakeDestinationRepository(), FakeAuthRepository())

        viewModel.onTitleChange("   ")
        viewModel.saveTrip()
        advanceUntilIdle()

        val state = viewModel.plannerState.value
        assertFalse("isLoading must remain false on validation error", state.isLoading)
        assertFalse("isSaved must remain false on validation error", state.isSaved)
        assertNotNull("errorMessage must be set for empty title", state.errorMessage)
        assertEquals(0, fakeRepo.saveCallCount)
    }

    @Test
    fun saveTrip_duplicateTaps_debouncedSafely() = testScope.runTest {
        val fakeRepo = FakeTripRepository()
        val viewModel = TripViewModel(fakeRepo, FakeDestinationRepository(), FakeAuthRepository())

        viewModel.onTitleChange("New Expedition")
        viewModel.onDescriptionChange("Double tap test")

        // Call twice immediately
        viewModel.saveTrip()
        viewModel.saveTrip()
        advanceUntilIdle()

        assertEquals("Only one save operation must execute", 1, fakeRepo.saveCallCount)
        assertFalse("isLoading must be false after completion", viewModel.plannerState.value.isLoading)
        assertTrue("isSaved must be true", viewModel.plannerState.value.isSaved)
    }

    @Test
    fun saveTrip_repositoryError_clearsLoadingAndShowsError() = testScope.runTest {
        val fakeRepo = FakeTripRepository().apply { shouldFail = true }
        val viewModel = TripViewModel(fakeRepo, FakeDestinationRepository(), FakeAuthRepository())

        viewModel.onTitleChange("Error Trip")
        viewModel.saveTrip()
        advanceUntilIdle()

        val state = viewModel.plannerState.value
        assertFalse("isLoading must be false even if saving fails", state.isLoading)
        assertFalse("isSaved must be false when saving fails", state.isSaved)
        assertNotNull("errorMessage must describe failure", state.errorMessage)
    }
}
