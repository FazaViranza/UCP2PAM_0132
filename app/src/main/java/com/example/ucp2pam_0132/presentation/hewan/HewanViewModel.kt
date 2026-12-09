package com.example.ucp2pam_0132.presentation.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0132.data.remote.dto.HewanDto
import com.example.ucp2pam_0132.data.remote.dto.HewanRequest
import com.example.ucp2pam_0132.data.repository.HewanRepository
import com.example.ucp2pam_0132.domain.model.Hewan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    private fun mapToDomain(dto: HewanDto): Hewan {
        return Hewan(
            id = dto.id,
            nama = dto.nama,
            jenis = dto.jenis,
            tanggalLahir = dto.tanggal_lahir,
            harga = dto.harga,
            status = dto.status
        )
    }

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getAllHewan()
                .onSuccess { data ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        hewanList = data.map { mapToDomain(it) }
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getHewanById(id)
                .onSuccess { data ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedHewan = mapToDomain(data)
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun createHewan(request: HewanRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.createHewan(request)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = response.message,
                        selectedHewan = mapToDomain(response.data)
                    )

                    loadHewan()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun updateHewan(id: Int, request: HewanRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateHewan(id, request)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = response.message,
                        selectedHewan = mapToDomain(response.data)
                    )

                    loadHewan()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.deleteHewan(id)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = response.message,
                        selectedHewan = null
                    )

                    loadHewan()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun clearSelectedHewan() {
        _uiState.value = _uiState.value.copy(
            selectedHewan = null
        )
    }
}