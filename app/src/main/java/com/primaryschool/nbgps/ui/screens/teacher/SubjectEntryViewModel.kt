package com.primaryschool.nbgps.ui.screens.teacher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.ClassLevel
import com.primaryschool.nbgps.data.model.SchoolCatalog
import com.primaryschool.nbgps.data.model.Student
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.remote.dto.SubjectMarkEntry
import com.primaryschool.nbgps.data.remote.dto.SubjectMarksBatchPayload
import com.primaryschool.nbgps.data.repository.AcademicRepository
import com.primaryschool.nbgps.di.NetworkConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One row in the subject batch — a student plus the obtained marks the teacher types. */
data class StudentMarkRow(
    val student: Student,
    val obtained: String = ""
)

data class SubjectEntryUiState(
    val classes: List<ClassLevel> = SchoolCatalog.classes,
    val selectedClass: ClassLevel = SchoolCatalog.classes.first(),
    val selectedSection: String = SchoolCatalog.classes.first().sections.first(),
    val selectedExam: String = SchoolCatalog.examTerms.first(),
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedSubject: String = SchoolCatalog.defaultSubjects.first(),
    val fullMarks: String = "100",
    val isLoadingStudents: Boolean = false,
    val studentRows: List<StudentMarkRow> = emptyList(),
    val isSubmitting: Boolean = false,
    val message: String? = null,
    val submitSuccess: Boolean = false,
    val noStudentsHint: Boolean = false
) {
    val canLoad: Boolean get() = !isLoadingStudents
    val canSubmit: Boolean
        get() = !isSubmitting &&
            studentRows.any { it.obtained.toIntOrNull() != null } &&
            (fullMarks.toIntOrNull() ?: 0) > 0
    val filledCount: Int get() = studentRows.count { it.obtained.toIntOrNull() != null }
}

@HiltViewModel
class SubjectEntryViewModel @Inject constructor(
    private val academicRepository: AcademicRepository,
    private val networkConfig: NetworkConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubjectEntryUiState())
    val uiState: StateFlow<SubjectEntryUiState> = _uiState.asStateFlow()

    val isBackendConfigured: Boolean get() = !networkConfig.isOffline

    fun selectClass(name: String) {
        val cls = SchoolCatalog.classByName(name) ?: return
        _uiState.update {
            it.copy(
                selectedClass = cls,
                selectedSection = cls.sections.firstOrNull().orEmpty(),
                studentRows = emptyList(),
                noStudentsHint = false
            )
        }
    }

    fun selectSection(value: String) =
        _uiState.update { it.copy(selectedSection = value, studentRows = emptyList(), noStudentsHint = false) }

    fun selectExam(value: String) = _uiState.update { it.copy(selectedExam = value) }
    fun selectSubject(value: String) = _uiState.update { it.copy(selectedSubject = value) }
    fun updateFullMarks(value: String) =
        _uiState.update { it.copy(fullMarks = value.filter(Char::isDigit).take(3)) }

    fun updateYear(value: String) {
        val parsed = value.toIntOrNull() ?: return
        _uiState.update { it.copy(year = parsed) }
    }

    fun updateObtained(studentId: String, value: String) {
        val cleaned = value.filter(Char::isDigit).take(3)
        _uiState.update { state ->
            state.copy(
                studentRows = state.studentRows.map { row ->
                    if (row.student.id == studentId) row.copy(obtained = cleaned) else row
                }
            )
        }
    }

    fun loadStudents() {
        val s = _uiState.value
        _uiState.update { it.copy(isLoadingStudents = true, message = null, noStudentsHint = false) }
        viewModelScope.launch {
            val result = academicRepository.getStudents(
                className = s.selectedClass.name,
                section = s.selectedSection
            )
            val list = (result as? NetworkResponse.Success)?.data.orEmpty()
            _uiState.update {
                it.copy(
                    isLoadingStudents = false,
                    studentRows = list.map { stu -> StudentMarkRow(stu) },
                    noStudentsHint = list.isEmpty()
                )
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(message = null, submitSuccess = false) }

    fun submit() {
        val s = _uiState.value
        if (!s.canSubmit) {
            _uiState.update { it.copy(message = "অন্তত একজন শিক্ষার্থীর নম্বর লিখুন।") }
            return
        }
        val full = s.fullMarks.toIntOrNull() ?: 100
        val entries = s.studentRows.mapNotNull { row ->
            val obtained = row.obtained.toIntOrNull() ?: return@mapNotNull null
            SubjectMarkEntry(
                studentId = row.student.id,
                studentName = row.student.name,
                roll = row.student.rollNumber,
                obtained = obtained
            )
        }
        if (entries.isEmpty()) {
            _uiState.update { it.copy(message = "অন্তত একজন শিক্ষার্থীর নম্বর লিখুন।") }
            return
        }
        val payload = SubjectMarksBatchPayload(
            className = s.selectedClass.name,
            section = s.selectedSection,
            examName = s.selectedExam,
            year = s.year,
            subject = s.selectedSubject,
            fullMarks = full,
            entries = entries
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, message = null) }
            val result = academicRepository.submitSubjectMarksBatch(networkConfig.teacherPin, payload)
            _uiState.update {
                when (result) {
                    is NetworkResponse.Success -> it.copy(
                        isSubmitting = false,
                        submitSuccess = true,
                        message = "${entries.size} জন শিক্ষার্থীর নম্বর সংরক্ষণ হয়েছে।"
                    )
                    is NetworkResponse.Error -> it.copy(
                        isSubmitting = false,
                        submitSuccess = false,
                        message = result.message
                    )
                    NetworkResponse.Loading -> it
                }
            }
        }
    }

    /** Clear the obtained marks column so the teacher can move to the next subject without changing filters. */
    fun resetMarks() {
        _uiState.update { state ->
            state.copy(
                studentRows = state.studentRows.map { it.copy(obtained = "") },
                message = null,
                submitSuccess = false
            )
        }
    }
}
