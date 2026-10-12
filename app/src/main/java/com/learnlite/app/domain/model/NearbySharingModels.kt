package com.learnlite.app.domain.model

enum class NearbySharingState {
    IDLE,
    DISCOVERING,
    CONNECTING,
    AWAITING_APPROVAL,
    TRANSFERRING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class NearbyDevice(
    val endpointId: String,
    val deviceName: String,
    val isIncoming: Boolean = false
)

data class TransferProgress(
    val bytesTransferred: Long,
    val totalBytes: Long
)
