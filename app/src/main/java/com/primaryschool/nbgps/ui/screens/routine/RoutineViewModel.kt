package com.primaryschool.nbgps.ui.screens.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.RoutineEntry
import com.primaryschool.nbgps.data.model.SyllabusEntry
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.repository.AcademicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RoutineUiState(
    val routine: List<RoutineEntry> = emptyList(),
    val syllabus: List<SyllabusEntry> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val academicRepository: AcademicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineUiState())
    val uiState: StateFlow<RoutineUiState> = _uiState.asStateFlow()

    init {
        load("Class 5")
    }

    fun load(className: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val routine = (academicRepository.getRoutine(className)
                as? NetworkResponse.Success)?.data.orEmpty()
            val syllabus = (academicRepository.getSyllabus(className)
                as? NetworkResponse.Success)?.data.orEmpty()
            _uiState.value = RoutineUiState(routine, syllabus, isLoading = false)
        }
    }
}
