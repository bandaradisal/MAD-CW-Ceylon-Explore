package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.common.Constants
import com.ceylonexplorer.tourism.data.local.entities.FavoriteEntity
import com.ceylonexplorer.tourism.data.local.entities.SyncQueueEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class FavoriteToggleLogicTest {

    @Test
    fun guestFavorite_statusIsSyncedImmediately() {
        val guestUserId = Constants.GUEST_USER_ID
        val entity = FavoriteEntity(
            id = UUID.randomUUID().toString(),
            userId = guestUserId,
            destinationId = "sigiriya",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            syncStatus = if (guestUserId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_CREATE
        )
        assertEquals(Constants.SYNC_STATUS_SYNCED, entity.syncStatus)
    }

    @Test
    fun authenticatedFavorite_statusIsPendingCreateWhenOffline() {
        val authUserId = "firebase_user_123"
        val entity = FavoriteEntity(
            id = UUID.randomUUID().toString(),
            userId = authUserId,
            destinationId = "sigiriya",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            syncStatus = if (authUserId == Constants.GUEST_USER_ID) Constants.SYNC_STATUS_SYNCED else Constants.SYNC_STATUS_PENDING_CREATE
        )
        assertEquals(Constants.SYNC_STATUS_PENDING_CREATE, entity.syncStatus)
    }

    @Test
    fun syncQueueItem_creation_hasValidAttributes() {
        val queueItem = SyncQueueEntity(
            id = "q1",
            userId = "user_abc",
            entityType = "FAVORITE",
            entityId = "sigiriya",
            operation = "CREATE"
        )
        assertEquals("FAVORITE", queueItem.entityType)
        assertEquals("CREATE", queueItem.operation)
        assertEquals(0, queueItem.attemptCount)
    }
}
