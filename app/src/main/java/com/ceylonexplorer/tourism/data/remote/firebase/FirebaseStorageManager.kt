package com.ceylonexplorer.tourism.data.remote.firebase

import android.content.Context
import android.net.Uri
import com.ceylonexplorer.tourism.core.common.Resource
import com.google.firebase.FirebaseApp
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseStorageManager(private val context: Context) {

    private val isFirebaseAvailable: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private val storage: FirebaseStorage?
        get() = if (isFirebaseAvailable) {
            try {
                FirebaseStorage.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    suspend fun uploadJournalImage(
        userId: String,
        journalId: String,
        imageUri: Uri
    ): Resource<String> {
        val currentStorage = storage ?: return Resource.Error("Firebase Storage is not configured.")

        return try {
            val imageId = UUID.randomUUID().toString()
            val remotePath = "users/$userId/journals/$journalId/$imageId.jpg"
            val imageRef = currentStorage.reference.child(remotePath)

            imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await().toString()

            Resource.Success(downloadUrl)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to upload journal photo.")
        }
    }

    suspend fun deleteJournalImage(remotePath: String): Resource<Unit> {
        val currentStorage = storage ?: return Resource.Error("Firebase Storage is not configured.")

        return try {
            val ref = currentStorage.getReferenceFromUrl(remotePath)
            ref.delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete remote image.")
        }
    }
}
