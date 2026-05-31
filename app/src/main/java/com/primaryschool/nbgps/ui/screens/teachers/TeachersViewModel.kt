package com.primaryschool.nbgps.ui.screens.teachers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.Teacher
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.repository.AcademicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeachersUiState(
    val teachers: List<Teacher> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TeachersViewModel @Inject constructor(
    private val academicRepository: AcademicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeachersUiState())
    val uiState: StateFlow<TeachersUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val list = (academicRepository.getTeachers()
                as? NetworkResponse.Success)?.data.orEmpty()
            _uiState.value = TeachersUiState(teachers = list, isLoading = false)
        }
    }
}
