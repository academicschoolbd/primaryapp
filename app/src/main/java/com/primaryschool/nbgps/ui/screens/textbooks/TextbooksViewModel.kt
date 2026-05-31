package com.primaryschool.nbgps.ui.screens.textbooks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.Book
import com.primaryschool.nbgps.data.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TextbooksUiState(
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class TextbooksViewModel @Inject constructor(
    private val contentRepository: ContentRepository
) : ViewModel() {

    val books: StateFlow<List<Book>> = contentRepository.observeBooks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(TextbooksUiState())
    val uiState: StateFlow<TextbooksUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)
        viewModelScope.launch {
            val result = contentRepository.refreshBooks()
            _uiState.value = TextbooksUiState(
                isRefreshing = false,
                errorMessage = (result as? com.primaryschool.nbgps.data.remote.NetworkResponse.Error)?.message
            )
        }
    }
}
