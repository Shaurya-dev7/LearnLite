package com.learnlite.app.feature.pack_manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.LearningPack
import com.learnlite.app.domain.model.PackOperationResult
import com.learnlite.app.domain.model.StorageInfo
import com.learnlite.app.domain.repository.PackManagerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PackManagerUiState(
    val storageInfo: StorageInfo? = null,
    val installedPacks: List<LearningPack> = emptyList(),
    val isOperationRunning: Boolean = false,
    val operationProgress: Float = 0f,
    val message: String? = null
)

@HiltViewModel
class PackManagerViewModel @Inject constructor(
    private val packManagerRepository: PackManagerRepository
) : ViewModel() {

    private val _isOperationRunning = MutableStateFlow(false)
    private val _operationProgress = MutableStateFlow(0f)
    private val _message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PackManagerUiState> = combine(
        packManagerRepository.getStorageInfo(),
        packManagerRepository.getInstalledPacks(),
        _isOperationRunning,
        _operationProgress,
        _message
    ) { storage, packs, isRunning, progress, msg ->
        PackManagerUiState(
            storageInfo = storage,
            installedPacks = packs,
            isOperationRunning = isRunning,
            operationProgress = progress,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PackManagerUiState()
    )

    fun importPack() {
        if (_isOperationRunning.value) return
        
        viewModelScope.launch {
            _isOperationRunning.value = true
            _message.value = "Importing pack..."
            _operationProgress.value = 0f
            
            packManagerRepository.importPack("mock://uri/file.zip").collect { result ->
                when (result) {
                    is PackOperationResult.Progress -> {
                        _operationProgress.value = if (result.totalBytes > 0) {
                            result.bytesProcessed.toFloat() / result.totalBytes
                        } else 0f
                    }
                    is PackOperationResult.Success -> {
                        _message.value = "Pack imported successfully!"
                        _isOperationRunning.value = false
                    }
                    is PackOperationResult.Error -> {
                        _message.value = "Error: ${result.message}"
                        _isOperationRunning.value = false
                    }
                }
            }
        }
    }
    
    fun exportPack() {
        if (_isOperationRunning.value) return
        
        viewModelScope.launch {
            _isOperationRunning.value = true
            _message.value = "Exporting demo pack..."
            _operationProgress.value = 0f
            
            packManagerRepository.exportPack("demoCourse1").collect { result ->
                when (result) {
                    is PackOperationResult.Progress -> {
                        _operationProgress.value = if (result.totalBytes > 0) {
                            result.bytesProcessed.toFloat() / result.totalBytes
                        } else 0f
                    }
                    is PackOperationResult.Success -> {
                        _message.value = "Pack exported successfully to Downloads!"
                        _isOperationRunning.value = false
                    }
                    is PackOperationResult.Error -> {
                        _message.value = "Export Error: ${result.message}"
                        _isOperationRunning.value = false
                    }
                }
            }
        }
    }

    fun deletePack(packId: String) {
        viewModelScope.launch {
            packManagerRepository.deletePack(packId)
            _message.value = "Pack deleted"
        }
    }
    
    fun clearMessage() {
        _message.value = null
    }
}
