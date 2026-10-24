package com.ceylonexplorer.tourism.domain.repository

import android.net.Uri
import com.ceylonexplorer.tourism.core.common.Resource
import com.ceylonexplorer.tourism.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getUserJournals(userId: String): Flow<List<JournalEntry>>
    fun getJournalById(id: String): Flow<JournalEntry?>
    suspend fun createJournal(entry: JournalEntry, localImageUri: Uri?): Resource<String>
    suspend fun updateJournal(entry: JournalEntry, localImageUri: Uri?): Resource<Unit>
    suspend fun deleteJournal(id: String, userId: String): Resource<Unit>
    fun countJournals(userId: String): Flow<Int>
    suspend fun syncJournalsWithCloud(userId: String): Resource<Unit>
}
