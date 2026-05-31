package com.primaryschool.nbgps.ui.screens.teacher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.primaryschool.nbgps.data.model.ClassLevel
import com.primaryschool.nbgps.data.model.SchoolCatalog
import com.primaryschool.nbgps.data.model.SubjectMark
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.remote.dto.ResultPayload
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

/** One row in the result entry form (per subject). */
data class SubjectInputRow(
    val subject: String,
    val fullMarks: String = "100",
    val obtained: String = "",
    val grade: String = ""
)

data class TeacherPanelUiState(
    val classes: List<ClassLevel> = SchoolCatalog.classes,
    val selectedClass: ClassLevel = SchoolCatalog.classes.first(),
    val selectedSection: String = SchoolCatalog.classes.first().sections.first(),
    val selectedExam: String = SchoolCatalog.examTerms.first(),
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val studentId: String = "",
    val studentName: String = "",
    val roll: String = "",
    val subjects: List<SubjectInputRow> =
        SchoolCatalog.defaultSubjects.map { SubjectInputRow(subject = it) },
    val isSubmitting: Boolean = false,
    val submitMessage: String? = null,
    val submitSuccess: Boolean = false
) {
    val canSubmit: Boolean
        get() = !isSubmitting &&
            studentId.isNotBlank() &&
            studentName.isNotBlank() &&
            subjects.any { it.obtained.toIntOrNull() != null }
}

@HiltViewModel
class TeacherPanelViewModel @Inject constructor(
    private val academicRepository: AcademicRepository,
    private val networkConfig: NetworkConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherPanelUiState())
    val uiState: StateFlow<TeacherPanelUiState> = _uiState.asStateFlow()

    /** Exposes the configured backend URL state to the UI. */
    val isBackendConfigured: Boolean get() = !networkConfig.isOffline

    fun selectClass(name: String) {
        val cls = SchoolCatalog.classByName(name) ?: return
        _uiState.update {
            it.copy(
                selectedClass = cls,
                selectedSection = cls.sections.firstOrNull().orEmpty()
            )
        }
    }

    fun selectSection(value: String) =
        _uiState.update { it.copy(selectedSection = value) }

    fun selectExam(value: String) =
        _uiState.update { it.copy(selectedExam = value) }

    fun updateYear(value: String) {
        val parsed = value.toIntOrNull() ?: return
        _uiState.update { it.copy(year = parsed) }
    }

    fun updateStudentId(value: String) =
        _uiState.update { it.copy(studentId = value.trim()) }

    fun updateStudentName(value: String) =
        _uiState.update { it.copy(studentName = value) }

    fun updateRoll(value: String) =
        _uiState.update { it.copy(roll = value.trim()) }

    fun updateSubjectFullMarks(index: Int, value: String) = updateSubjectRow(index) {
        it.copy(fullMarks = value.filter(Char::isDigit).take(3))
    }

    fun updateSubjectObtained(index: Int, value: String) = updateSubjectRow(index) {
        it.copy(obtained = value.filter(Char::isDigit).take(3))
    }

    fun updateSubjectGrade(index: Int, value: String) = updateSubjectRow(index) {
        it.copy(grade = value.take(3).uppercase())
    }

    private inline fun updateSubjectRow(
        index: Int,
        transform: (SubjectInputRow) -> SubjectInputRow
    ) {
        _uiState.update { state ->
            val rows = state.subjects.toMutableList()
            if (index !in rows.indices) return
            rows[index] = transform(rows[index])
            state.copy(subjects = rows)
        }
    }

    fun clearMessage() =
        _uiState.update { it.copy(submitMessage = null, submitSuccess = false) }

    fun resetFormForNextStudent() = _uiState.update {
        it.copy(
            studentId = "",
            studentName = "",
            roll = "",
            subjects = SchoolCatalog.defaultSubjects.map { name -> SubjectInputRow(name) },
            submitMessage = null,
            submitSuccess = false
        )
    }

    fun submit() {
        val s = _uiState.value
        if (!s.canSubmit) {
            _uiState.update { it.copy(submitMessage = "সব আবশ্যক ফিল্ড পূরণ করুন।") }
            return
        }
        val rows = s.subjects.mapNotNull { row ->
            val full = row.fullMarks.toIntOrNull() ?: return@mapNotNull null
            val obtained = row.obtained.toIntOrNull() ?: return@mapNotNull null
            if (full <= 0) return@mapNotNull null
            val percent = obtained * 100.0 / full
            val (_, autoGrade) = gradeForPercent(percent)
            SubjectMark(
                subject = row.subject,
                fullMarks = full,
                obtained = obtained,
                grade = row.grade.ifBlank { autoGrade }
            )
        }
        if (rows.isEmpty()) {
            _uiState.update { it.copy(submitMessage = "অন্তত একটি বিষয়ের নম্বর দিন।") }
            return
        }
        val totalObtained = rows.sumOf { it.obtained }
        val totalFull = rows.sumOf { it.fullMarks }
        val avgPercent = if (totalFull > 0) totalObtained * 100.0 / totalFull else 0.0
        val (overallGpa, overallGrade) = gradeForPercent(avgPercent)
        val payload = ResultPayload(
            studentId = s.studentId,
            studentName = s.studentName,
            className = s.selectedClass.name,
            section = s.selectedSection,
            roll = s.roll,
            examName = s.selectedExam,
            year = s.year,
            marks = rows,
            totalObtained = totalObtained,
            totalFull = totalFull,
            gpa = overallGpa,
            overallGrade = overallGrade
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitMessage = null) }
            val result = academicRepository.submitResult(networkConfig.teacherPin, payload)
            _uiState.update {
                when (result) {
                    is NetworkResponse.Success -> it.copy(
                        isSubmitting = false,
                        submitSuccess = true,
                        submitMessage = "সফলভাবে সংরক্ষণ করা হয়েছে।"
                    )
                    is NetworkResponse.Error -> it.copy(
                        isSubmitting = false,
                        submitSuccess = false,
                        submitMessage = result.message
                    )
                    NetworkResponse.Loading -> it
                }
            }
        }
    }

    /**
     * Bangladeshi 5-grade scale used by primary schools.
     */
    private fun gradeForPercent(percent: Double): Pair<Double, String> = when {
        percent >= 80.0 -> 5.0 to "A+"
        percent >= 70.0 -> 4.0 to "A"
        percent >= 60.0 -> 3.5 to "A-"
        percent >= 50.0 -> 3.0 to "B"
        percent >= 40.0 -> 2.0 to "C"
        percent >= 33.0 -> 1.0 to "D"
        else -> 0.0 to "F"
    }
}
