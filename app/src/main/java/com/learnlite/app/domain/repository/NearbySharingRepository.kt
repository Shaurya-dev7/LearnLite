package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.NearbyDevice
import com.learnlite.app.domain.model.NearbySharingState
import com.learnlite.app.domain.model.TransferProgress
import kotlinx.coroutines.flow.Flow

interface NearbySharingRepository {
    val state: Flow<NearbySharingState>
    val discoveredDevices: Flow<List<NearbyDevice>>
    val transferProgress: Flow<TransferProgress?>
    val connectedDevice: Flow<NearbyDevice?>
    val message: Flow<String?>

    fun startDiscovery()
    fun stopDiscovery()
    fun connectToDevice(endpointId: String)
    fun approveIncomingConnection()
    fun rejectIncomingConnection()
    fun sendPack(packId: String)
    fun cancelTransfer()
    fun resetState()
}
