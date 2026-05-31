package com.primaryschool.nbgps.ui.screens.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.ClassLevel
import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.SchoolCatalog
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.repository.AcademicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResultsUiState(
    val classes: List<ClassLevel> = SchoolCatalog.classes,
    // Filter form state
    val selectedClass: ClassLevel? = null,
    val selectedSection: String = "",
    val selectedExam: String = "",
    val year: String = Calendar.getInstance().get(Calendar.YEAR).toString(),
    val roll: String = "",
    val studentId: String = "",
    // Search state
    val isLoading: Boolean = false,
    val searched: Boolean = false,
    val results: List<ExamResult> = emptyList(),
    val error: String? = null
) {
    /** True when the form has enough info to launch a search. */
    val canSearch: Boolean
        get() = !isLoading && (selectedClass != null || studentId.isNotBlank() || roll.isNotBlank())
}

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val academicRepository: AcademicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    fun selectClass(name: String) {
        val cls = SchoolCatalog.classByName(name)
        _uiState.update {
            it.copy(
                selectedClass = cls,
                selectedSection = cls?.sections?.firstOrNull().orEmpty(),
                searched = false
            )
        }
    }

    fun clearClass() = _uiState.update {
        it.copy(selectedClass = null, selectedSection = "", searched = false)
    }

    fun selectSection(value: String) =
        _uiState.update { it.copy(selectedSection = value, searched = false) }

    fun selectExam(value: String) =
        _uiState.update { it.copy(selectedExam = value, searched = false) }

    fun updateYear(value: String) =
        _uiState.update { it.copy(year = value.filter(Char::isDigit).take(4), searched = false) }

    fun updateRoll(value: String) =
        _uiState.update { it.copy(roll = value.filter(Char::isDigit).take(3), searched = false) }

    fun updateStudentId(value: String) =
        _uiState.update { it.copy(studentId = value.trim(), searched = false) }

    fun resetFilters() = _uiState.update { ResultsUiState() }

    fun search() {
        val s = _uiState.value
        if (!s.canSearch) return
        _uiState.update { it.copy(isLoading = true, error = null, results = emptyList()) }
        viewModelScope.launch {
            val result = academicRepository.getResults(
                studentId = s.studentId.ifBlank { null },
                className = s.selectedClass?.name,
                section = s.selectedSection.ifBlank { null },
                year = s.year.toIntOrNull()
            )
            val raw = (result as? NetworkResponse.Success)?.data.orEmpty()
            // Apply roll + exam filters client-side (the script doesn't filter on these).
            val filtered = raw
                .filter { s.roll.isBlank() || it.rollNumber == s.roll }
                .filter { s.selectedExam.isBlank() || it.examName == s.selectedExam }
            val errMsg = (result as? NetworkResponse.Error)?.message
            _uiState.update {
                it.copy(
                    isLoading = false,
                    searched = true,
                    results = filtered,
                    error = errMsg
                )
            }
        }
    }
}
