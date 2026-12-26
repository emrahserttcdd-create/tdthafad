package com.tdth.spectrum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(
        val data: SpectrumResponse,
        val lat: Double,
        val lon: Double,
        val soil: String,
        val level: String
    ) : UiState()
    data class Error(val message: String) : UiState()
}

class SpectrumViewModel : ViewModel() {
    private val api = TdthApiService.create()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    fun fetchSpectrum(lat: Double, lon: Double, soil: String, level: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val response = api.getSpectrum(lon = lon, lat = lat, soil = soil, level = level)
                _uiState.value = UiState.Success(response, lat, lon, soil, level)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("AFAD servisinden veri alinamadi: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }
}
