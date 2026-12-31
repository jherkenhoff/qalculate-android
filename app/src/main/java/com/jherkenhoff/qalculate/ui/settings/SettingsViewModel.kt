package com.jherkenhoff.qalculate.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jherkenhoff.qalculate.data.repository.SettingsRepository
import com.jherkenhoff.qalculate.model.Settings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

interface SettingsCallbacks {
    fun onSyncUnitsChanged(newValue: Boolean) {}
    fun onAbbreviateNamesChanged(newValue: Boolean) {}
    fun onNegativeExponentsChanged(newValue: Boolean) {}
    fun onSpaciousChanged(newValue: Boolean) {}
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings = settingsRepository.settingsFlow.stateIn(
        viewModelScope,
        WhileSubscribed(5000),
        Settings()
    )

    fun updateSettings(settings: Settings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(settings)
        }
    }
}