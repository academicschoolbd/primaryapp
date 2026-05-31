package com.primaryschool.nbgps.ui.screens.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.repository.AcademicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResultsUiState(
    val results: List<ExamResult> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val academicRepository: AcademicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    init {
        load(studentId = "demo-student")
    }

    fun load(studentId: String, year: Int? = null) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            when (val res = academicRepository.getResults(studentId = studentId, year = year)) {
                is NetworkResponse.Success ->
                    _uiState.value = ResultsUiState(results = res.data, isLoading = false)
                is NetworkResponse.Error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = res.message)
                NetworkResponse.Loading -> Unit
            }
        }
    }
}
