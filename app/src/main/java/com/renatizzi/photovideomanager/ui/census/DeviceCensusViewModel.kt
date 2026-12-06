package com.renatizzi.photovideomanager.ui.census

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renatizzi.photovideomanager.application.CatalogFacade
import com.renatizzi.photovideomanager.data.storage.SafPathLabels
import com.renatizzi.photovideomanager.domain.device.AcquisisciKnownDevices
import com.renatizzi.photovideomanager.domain.device.DeviceKind
import com.renatizzi.photovideomanager.domain.device.DeviceProfile
import com.renatizzi.photovideomanager.domain.hub.CatalogSeatStatus
import com.renatizzi.photovideomanager.domain.model.AcquisisciAddKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DeviceCensusUiState(
    val loading: Boolean = true,
    val seatStatus: CatalogSeatStatus? = null,
    val profiles: List<DeviceProfile> = emptyList(),
    val message: String? = null,
    /** Profilo in corso di Ricollega (picker SAF). */
    val reconnectProfileId: String? = null,
) {
    val seatConfigured: Boolean get() = seatStatus?.configured == true
    val pcProfiles: List<DeviceProfile>
        get() = AcquisisciKnownDevices.knownForAcquire(profiles, DeviceKind.PC_WINDOWS)
    val nasProfiles: List<DeviceProfile>
        get() = AcquisisciKnownDevices.knownForAcquire(profiles, DeviceKind.NAS)
    val tabletProfiles: List<DeviceProfile>
        get() = AcquisisciKnownDevices.knownForAcquire(profiles, DeviceKind.TABLET)
    val hasAnySourceDevice: Boolean
        get() = pcProfiles.isNotEmpty() || nasProfiles.isNotEmpty() ||
            tabletProfiles.isNotEmpty() ||
            profiles.any {
                it.kind == DeviceKind.PHONE || it.kind == DeviceKind.USB_DRIVE ||
                    it.kind == DeviceKind.UNKNOWN
            }
    /** Fase 3: sede ok + almeno un dispositivo sorgente. */
    val firstCensusComplete: Boolean
        get() = seatConfigured && hasAnySourceDevice
}

class DeviceCensusViewModel(
    private val catalogFacade: CatalogFacade,
) : ViewModel() {
    private val _state = MutableStateFlow(DeviceCensusUiState())
    val state: StateFlow<DeviceCensusUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, message = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    val seat = catalogFacade.catalogSeatStatus()
                    val profiles = catalogFacade.listDeviceProfiles()
                    seat to profiles
                }
            }.onSuccess { (seat, profiles) ->
                _state.update {
                    it.copy(
                        loading = false,
                        seatStatus = seat,
                        profiles = profiles,
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        loading = false,
                        message = err.message ?: "Impossibile caricare i dispositivi",
                    )
                }
            }
        }
    }

    fun beginReconnect(profileId: String) {
        _state.update { it.copy(reconnectProfileId = profileId, message = null) }
    }

    fun cancelReconnect() {
        _state.update { it.copy(reconnectProfileId = null) }
    }

    fun completeReconnect(treeUri: Uri) {
        val profileId = _state.value.reconnectProfileId ?: return
        viewModelScope.launch {
            val uriStr = treeUri.toString()
            val rootKey = SafPathLabels.cifsConnectionRootKey(uriStr)
            runCatching {
                withContext(Dispatchers.IO) {
                    catalogFacade.reconnectDevice(
                        profileId = profileId,
                        newRootKey = rootKey,
                        newTreeUri = uriStr,
                    )
                }
            }.onSuccess { updated ->
                _state.update {
                    it.copy(
                        reconnectProfileId = null,
                        message = if (updated != null) {
                            "Ricollegato: ${AcquisisciKnownDevices.diskLabel(updated)}"
                        } else {
                            "Profilo non trovato"
                        },
                    )
                }
                refresh()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        reconnectProfileId = null,
                        message = err.message ?: "Ricollega non riuscito",
                    )
                }
            }
        }
    }

    fun addSourceFolder(uri: Uri, displayName: String, addKind: AcquisisciAddKind) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, message = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    catalogFacade.registerSafFolder(uri, displayName, addKind)
                }
            }.onSuccess { result ->
                _state.update {
                    it.copy(
                        loading = false,
                        message = if (result.alreadyPresent) {
                            "Già presente: ${result.source.displayName}"
                        } else {
                            "Dispositivo/cartella aggiunto: ${result.source.displayName}"
                        },
                    )
                }
                refresh()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        loading = false,
                        message = err.message ?: "Impossibile aggiungere",
                    )
                }
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    companion object {
        fun factory(catalogFacade: CatalogFacade): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DeviceCensusViewModel(catalogFacade) as T
                }
            }
    }
}
