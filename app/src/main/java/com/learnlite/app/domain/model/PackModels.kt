package com.learnlite.app.domain.model

data class StorageInfo(
    val totalAppSizeMb: Double,
    val downloadedMediaSizeMb: Double,
    val importedPacksSizeMb: Double,
    val downloadedPacksCount: Int,
    val offlineLessonsCount: Int
)

data class LearningPack(
    val id: String,
    val title: String,
    val description: String,
    val subject: String,
    val educationLevel: String,
    val language: String,
    val schemaVersion: Int,
    val creationTimestamp: Long,
    val sizeBytes: Long,
    val checksumSha256: String
)

data class LearningPackManifest(
    val packId: String,
    val schemaVersion: Int,
    val title: String,
    val files: List<LearningPackFile>
)

data class LearningPackFile(
    val relativePath: String,
    val sizeBytes: Long,
    val checksumSha256: String
)

sealed interface PackOperationResult {
    object Success : PackOperationResult
    data class Error(val message: String) : PackOperationResult
    data class Progress(val bytesProcessed: Long, val totalBytes: Long) : PackOperationResult
}
