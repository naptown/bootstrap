package com.humanfind.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humanfind.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _hunterKey = MutableStateFlow("")
    val hunterKey: StateFlow<String> = _hunterKey

    private val _numverifyKey = MutableStateFlow("")
    val numverifyKey: StateFlow<String> = _numverifyKey

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved

    init {
        loadKeys()
    }

    private fun loadKeys() {
        viewModelScope.launch {
            _hunterKey.value = preferencesManager.getHunterApiKey()
            _numverifyKey.value = preferencesManager.getNumverifyApiKey()
        }
    }

    fun saveKeys(hunterKey: String, numverifyKey: String) {
        viewModelScope.launch {
            preferencesManager.saveHunterApiKey(hunterKey)
            preferencesManager.saveNumverifyApiKey(numverifyKey)
            _hunterKey.value = hunterKey
            _numverifyKey.value = numverifyKey
            _saved.value = true
        }
    }

    fun resetSaved() {
        _saved.value = false
    }
}
