package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.NearbyDevice
import com.learnlite.app.domain.model.NearbySharingState
import com.learnlite.app.domain.model.TransferProgress
import com.learnlite.app.domain.repository.NearbySharingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class MockNearbySharingRepositoryImpl @Inject constructor() : NearbySharingRepository {

    private val _state = MutableStateFlow(NearbySharingState.IDLE)
    override val state: Flow<NearbySharingState> = _state

    private val _discoveredDevices = MutableStateFlow<List<NearbyDevice>>(emptyList())
    override val discoveredDevices: Flow<List<NearbyDevice>> = _discoveredDevices

    private val _transferProgress = MutableStateFlow<TransferProgress?>(null)
    override val transferProgress: Flow<TransferProgress?> = _transferProgress

    private val _connectedDevice = MutableStateFlow<NearbyDevice?>(null)
    override val connectedDevice: Flow<NearbyDevice?> = _connectedDevice

    private val _message = MutableStateFlow<String?>(null)
    override val message: Flow<String?> = _message

    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    override fun startDiscovery() {
        _state.value = NearbySharingState.DISCOVERING
        _message.value = "[Demo] Searching for nearby devices..."
        _discoveredDevices.value = emptyList()

        job?.cancel()
        job = scope.launch {
            delay(1500)
            _discoveredDevices.value = listOf(
                NearbyDevice("ep-1", "Teacher's Tablet"),
                NearbyDevice("ep-2", "Student Phone (Rahul)")
            )
            
            // Randomly simulate an incoming connection during discovery
            delay(3000)
            if (_state.value == NearbySharingState.DISCOVERING) {
                _connectedDevice.value = NearbyDevice("ep-3", "Classroom Hub", isIncoming = true)
                _state.value = NearbySharingState.AWAITING_APPROVAL
                _message.value = "[Demo] Classroom Hub wants to send you a Learning Pack."
            }
        }
    }

    override fun stopDiscovery() {
        job?.cancel()
        _state.value = NearbySharingState.IDLE
        _message.value = "Discovery stopped."
    }

    override fun connectToDevice(endpointId: String) {
        val device = _discoveredDevices.value.find { it.endpointId == endpointId } ?: return
        
        job?.cancel()
        job = scope.launch {
            _state.value = NearbySharingState.CONNECTING
            _connectedDevice.value = device
            _message.value = "Connecting to ${device.deviceName}..."
            
            delay(1500)
            _state.value = NearbySharingState.TRANSFERRING // Ready to transfer
            _message.value = "Connected! Select a pack to send."
        }
    }

    override fun approveIncomingConnection() {
        job?.cancel()
        job = scope.launch {
            _state.value = NearbySharingState.TRANSFERRING
            _message.value = "Receiving pack..."
            simulateTransfer(25_000_000L) // Simulate receiving 25MB
        }
    }

    override fun rejectIncomingConnection() {
        _state.value = NearbySharingState.IDLE
        _connectedDevice.value = null
        _message.value = "Connection rejected."
    }

    override fun sendPack(packId: String) {
        if (_state.value != NearbySharingState.TRANSFERRING) return
        
        job?.cancel()
        job = scope.launch {
            _message.value = "Sending pack..."
            simulateTransfer(45_000_000L) // Simulate sending 45MB
        }
    }
    
    private suspend fun simulateTransfer(totalBytes: Long) {
        val chunk = totalBytes / 10
        for (i in 1..10) {
            _transferProgress.value = TransferProgress(chunk * i, totalBytes)
            delay(400)
        }
        _state.value = NearbySharingState.COMPLETED
        _message.value = "Transfer completed successfully!"
    }

    override fun cancelTransfer() {
        job?.cancel()
        _state.value = NearbySharingState.CANCELLED
        _message.value = "Transfer cancelled."
    }

    override fun resetState() {
        job?.cancel()
        _state.value = NearbySharingState.IDLE
        _discoveredDevices.value = emptyList()
        _transferProgress.value = null
        _connectedDevice.value = null
        _message.value = null
    }
}
