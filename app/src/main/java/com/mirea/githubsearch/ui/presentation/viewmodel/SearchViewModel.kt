package com.mirea.githubsearch.ui.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mirea.githubsearch.data.GithubRepo
import com.mirea.githubsearch.data.RepoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SearchUiState(
    val query: String = "",
    val searchResults: List<GithubRepo> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoaded: Boolean = false
)

class SearchViewModel (
    private val repository: RepoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    // Job — это объект, который представляет собой корутину (задачу).
    // Через него можно управлять её жизненным циклом.

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = repository.loadReposFromAssets()

            _uiState.update { state ->
                if (result.isSuccess) {
                    state.copy(
                        isLoading = false,
                        isLoaded = true,
                        errorMessage = null
                    )
                } else {
                    state.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message
                    )
                }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }

        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(500) // debounce

            if (newQuery.isBlank()) {
                _uiState.update {
                    it.copy(
                        searchResults = emptyList(),
                        isLoading = false
                    )
                }
                // Выходим только из launch блока, не из всей функции
                return@launch
            }
            _uiState.update { it.copy(isLoading = true) }

            val results = withContext(Dispatchers.Default) { //Default- Фильтрация, сортировка, парсинг
                repository.searchRepos(newQuery)
            }

            _uiState.update {
                it.copy(
                    searchResults = results,
                    isLoading = false,
                    isLoaded = false
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}