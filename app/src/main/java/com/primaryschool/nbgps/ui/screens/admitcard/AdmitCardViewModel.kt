package com.primaryschool.nbgps.ui.screens.admitcard

import androidx.lifecycle.ViewModel
import com.primaryschool.nbgps.data.model.Student
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdmitCardUiState(
    val student: Student? = null,
    val examName: String = "Annual Examination 2025",
    val center: String = "NBGPS Main Campus",
    val isLoading: Boolean = false
)

@HiltViewModel
class AdmitCardViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdmitCardUiState(
            student = Student(
                id = "S-001",
                name = "Tonima Akter",
                rollNumber = "07",
                className = "Class 5",
                section = "A",
                fatherName = "Md. Karim Uddin",
                motherName = "Mrs. Salma Begum",
                dateOfBirth = "12 Jan 2014",
                bloodGroup = "B+",
                photoUrl = null,
                address = "Rangpur, Bangladesh"
            )
        )
    )
    val uiState: StateFlow<AdmitCardUiState> = _uiState.asStateFlow()
}
