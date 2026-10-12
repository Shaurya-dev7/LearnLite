package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.LearningPack
import com.learnlite.app.domain.model.PackOperationResult
import com.learnlite.app.domain.model.StorageInfo
import kotlinx.coroutines.flow.Flow

interface PackManagerRepository {
    fun getStorageInfo(): Flow<StorageInfo>
    fun getInstalledPacks(): Flow<List<LearningPack>>
    
    suspend fun deletePack(packId: String): Result<Unit>
    suspend fun exportPack(courseId: String): Flow<PackOperationResult>
    suspend fun importPack(fileUri: String): Flow<PackOperationResult>
}
