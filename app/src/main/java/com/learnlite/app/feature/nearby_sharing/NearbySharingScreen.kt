package com.learnlite.app.feature.nearby_sharing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlite.app.domain.model.NearbyDevice
import com.learnlite.app.domain.model.NearbySharingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbySharingScreen(
    viewModel: NearbySharingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Connectivity") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Status and Messages
            if (uiState.message != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = uiState.message!!,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            when (uiState.state) {
                NearbySharingState.IDLE, NearbySharingState.CANCELLED, NearbySharingState.FAILED, NearbySharingState.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Share Learning Packs with nearby devices without internet.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Button(
                        onClick = { viewModel.startDiscovery() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Discover Nearby Devices")
                    }
                }
                
                NearbySharingState.DISCOVERING -> {
                    CircularProgressIndicator(modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Searching for devices...")
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (uiState.discoveredDevices.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.discoveredDevices) { device ->
                                DeviceCard(device = device, onClick = { viewModel.connectToDevice(device.endpointId) })
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.stopDiscovery() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Stop Search")
                    }
                }
                
                NearbySharingState.AWAITING_APPROVAL -> {
                    uiState.connectedDevice?.let { device ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Incoming from: ${device.deviceName}",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Button(onClick = { viewModel.rejectIncomingConnection() }) {
                                        Icon(Icons.Default.Close, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reject")
                                    }
                                    Button(onClick = { viewModel.approveIncomingConnection() }) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Accept")
                                    }
                                }
                            }
                        }
                    }
                }
                
                NearbySharingState.CONNECTING -> {
                    CircularProgressIndicator()
                    Text("Connecting...")
                }
                
                NearbySharingState.TRANSFERRING -> {
                    uiState.connectedDevice?.let { device ->
                        Text("Connected to ${device.deviceName}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (uiState.transferProgress != null) {
                            val progress = uiState.transferProgress!!
                            val percentage = if (progress.totalBytes > 0) progress.bytesTransferred.toFloat() / progress.totalBytes else 0f
                            LinearProgressIndicator(
                                progress = percentage,
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                            Text("${(percentage * 100).toInt()}% Transferred")
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            OutlinedButton(onClick = { viewModel.cancelTransfer() }, modifier = Modifier.fillMaxWidth()) {
                                Text("Cancel Transfer", color = MaterialTheme.colorScheme.error)
                            }
                        } else {
                            // Ready to send
                            Button(
                                onClick = { viewModel.sendPack("dummyPackId") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Send Demo Pack")
                            }
                        }
                    }
                }
            }
            
            if (uiState.state == NearbySharingState.COMPLETED || uiState.state == NearbySharingState.FAILED || uiState.state == NearbySharingState.CANCELLED) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { viewModel.resetState() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Start Over")
                }
            }
        }
    }
}

@Composable
fun DeviceCard(device: NearbyDevice, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Bluetooth, contentDescription = null)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = device.deviceName, style = MaterialTheme.typography.titleMedium)
        }
    }
}
