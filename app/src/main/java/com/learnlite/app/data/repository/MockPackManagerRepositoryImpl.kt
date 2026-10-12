package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.*
import com.learnlite.app.domain.repository.PackManagerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject

class MockPackManagerRepositoryImpl @Inject constructor() : PackManagerRepository {

    private val packs = MutableStateFlow<List<LearningPack>>(
        listOf(
            LearningPack(
                id = UUID.randomUUID().toString(),
                title = "Basic Science Pack",
                description = "Fundamentals of science in Odia",
                subject = "Science",
                educationLevel = "Grade 6",
                language = "Odia",
                schemaVersion = 1,
                creationTimestamp = System.currentTimeMillis() - 86400000,
                sizeBytes = 25_000_000L,
                checksumSha256 = "dummyhash123"
            )
        )
    )

    private val storageInfo = MutableStateFlow(
        StorageInfo(
            totalAppSizeMb = 150.5,
            downloadedMediaSizeMb = 120.0,
            importedPacksSizeMb = 23.8, // Approx 25MB
            downloadedPacksCount = 1,
            offlineLessonsCount = 12
        )
    )

    override fun getStorageInfo(): Flow<StorageInfo> = storageInfo

    override fun getInstalledPacks(): Flow<List<LearningPack>> = packs

    override suspend fun deletePack(packId: String): Result<Unit> {
        val currentPacks = packs.value.toMutableList()
        val removed = currentPacks.removeIf { it.id == packId }
        
        if (removed) {
            packs.value = currentPacks
            updateStorageInfoMock(-25_000_000L)
            return Result.success(Unit)
        }
        return Result.failure(Exception("Pack not found"))
    }

    override suspend fun exportPack(courseId: String): Flow<PackOperationResult> = flow {
        emit(PackOperationResult.Progress(0, 100))
        for (i in 1..5) {
            delay(500)
            emit(PackOperationResult.Progress(i * 20L, 100))
        }
        emit(PackOperationResult.Success)
    }

    override suspend fun importPack(fileUri: String): Flow<PackOperationResult> = flow {
        // Validate mock archive (simulate path check, size check, manifest reading)
        emit(PackOperationResult.Progress(0, 100))
        delay(800)
        
        for (i in 1..4) {
            delay(500)
            emit(PackOperationResult.Progress(i * 25L, 100))
        }
        
        val newPack = LearningPack(
            id = UUID.randomUUID().toString(),
            title = "Imported Mathematics Pack",
            description = "Algebra and Geometry",
            subject = "Mathematics",
            educationLevel = "Grade 8",
            language = "English",
            schemaVersion = 1,
            creationTimestamp = System.currentTimeMillis(),
            sizeBytes = 45_000_000L,
            checksumSha256 = "verifiedhash456"
        )
        
        val current = packs.value.toMutableList()
        current.add(newPack)
        packs.value = current
        
        updateStorageInfoMock(45_000_000L)
        
        emit(PackOperationResult.Success)
    }
    
    private fun updateStorageInfoMock(bytesChange: Long) {
        val current = storageInfo.value
        val mbChange = bytesChange / (1024.0 * 1024.0)
        storageInfo.value = current.copy(
            importedPacksSizeMb = current.importedPacksSizeMb + mbChange,
            totalAppSizeMb = current.totalAppSizeMb + mbChange,
            downloadedPacksCount = packs.value.size
        )
    }
}
