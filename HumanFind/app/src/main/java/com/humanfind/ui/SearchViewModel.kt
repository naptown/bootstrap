package com.humanfind.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humanfind.data.models.SearchResult
import com.humanfind.data.models.SearchType
import com.humanfind.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val results: List<SearchResult>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: SearchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    private val _currentQuery = MutableStateFlow("")
    val currentQuery: StateFlow<String> = _currentQuery

    private val _currentSearchType = MutableStateFlow(SearchType.NAME)
    val currentSearchType: StateFlow<SearchType> = _currentSearchType

    fun setSearchType(type: SearchType) {
        _currentSearchType.value = type
    }

    fun search(query: String) {
        if (query.isBlank()) return
        _currentQuery.value = query
        _uiState.value = SearchUiState.Loading

        viewModelScope.launch {
            val flow = when (_currentSearchType.value) {
                SearchType.NAME -> repository.searchByName(query)
                SearchType.EMAIL -> repository.searchByEmail(query)
                SearchType.PHONE -> repository.searchByPhone(query)
                SearchType.USERNAME -> repository.searchByUsername(query)
            }

            flow.catch { e ->
                _uiState.value = SearchUiState.Error(e.message ?: "Unknown error")
            }.collect { results ->
                _uiState.value = SearchUiState.Success(results)
            }
        }
    }

    fun reset() {
        _uiState.value = SearchUiState.Idle
        _currentQuery.value = ""
    }
}
