package com.learnlite.app.feature.nearby_sharing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.NearbyDevice
import com.learnlite.app.domain.model.NearbySharingState
import com.learnlite.app.domain.model.TransferProgress
import com.learnlite.app.domain.repository.NearbySharingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class NearbySharingUiState(
    val state: NearbySharingState = NearbySharingState.IDLE,
    val discoveredDevices: List<NearbyDevice> = emptyList(),
    val transferProgress: TransferProgress? = null,
    val connectedDevice: NearbyDevice? = null,
    val message: String? = null
)

@HiltViewModel
class NearbySharingViewModel @Inject constructor(
    private val repository: NearbySharingRepository
) : ViewModel() {

    val uiState: StateFlow<NearbySharingUiState> = combine(
        repository.state,
        repository.discoveredDevices,
        repository.transferProgress,
        repository.connectedDevice,
        repository.message
    ) { state, devices, progress, device, msg ->
        NearbySharingUiState(state, devices, progress, device, msg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NearbySharingUiState()
    )

    fun startDiscovery() = repository.startDiscovery()
    fun stopDiscovery() = repository.stopDiscovery()
    fun connectToDevice(endpointId: String) = repository.connectToDevice(endpointId)
    fun approveIncomingConnection() = repository.approveIncomingConnection()
    fun rejectIncomingConnection() = repository.rejectIncomingConnection()
    fun sendPack(packId: String) = repository.sendPack(packId)
    fun cancelTransfer() = repository.cancelTransfer()
    fun resetState() = repository.resetState()

    override fun onCleared() {
        super.onCleared()
        repository.resetState()
    }
}
